package br.com.literalura.quarkus.kafka;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.event.TransactionPhase;
import jakarta.inject.Inject;
import org.eclipse.microprofile.reactive.messaging.*;
import io.smallrye.reactive.messaging.kafka.api.OutgoingKafkaRecordMetadata;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.jboss.logging.Logger;

@ApplicationScoped
public class LivroMessaging {
    private static final Logger LOG=Logger.getLogger(LivroMessaging.class);
    @Inject ObjectMapper mapper;
    @Inject KafkaMonitor monitor;
    @Inject @Channel("livros-out") Emitter<String> emitter;
    public void publish(@Observes(during=TransactionPhase.AFTER_SUCCESS) LivroCriadoEvent event) {
        try {
            String json=mapper.writeValueAsString(event);
            Message<String> message=Message.of(json)
                .addMetadata(OutgoingKafkaRecordMetadata.<String>builder().withKey(String.valueOf(event.id())).build())
                .withAck(()->{monitor.record("PUBLICADO",event);return java.util.concurrent.CompletableFuture.completedFuture(null);})
                .withNack(error->{monitor.record("FALHA_ENVIO",event);LOG.error("Kafka send failed",error);return java.util.concurrent.CompletableFuture.completedFuture(null);});
            emitter.send(message);
        } catch(Exception error) {monitor.record("FALHA_ENVIO",event);LOG.error("Kafka send failed",error);}
    }
    @Incoming("livros-in")
    @Acknowledgment(Acknowledgment.Strategy.POST_PROCESSING)
    public void consume(String json) throws Exception {
        LivroCriadoEvent event=mapper.readValue(json,LivroCriadoEvent.class);
        if(event.id()==null||event.titulo()==null||event.anoPublicacao()==null)throw new IllegalArgumentException("Invalid book event");
        monitor.record("CONSUMIDO",event);
    }
}
