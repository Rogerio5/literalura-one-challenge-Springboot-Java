package br.com.literalura.quarkus.kafka;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import java.time.Instant;
import java.util.*;
@ApplicationScoped
public class KafkaMonitor {
    @ConfigProperty(name="V40_KAFKA_TOPIC") String topic;
    public record Entry(long id,Long livroId,String titulo,String status,String topico,Instant ocorridoEm) {}
    private final Deque<Entry> entries=new ArrayDeque<>();
    private long seq;
    public synchronized void record(String status,LivroCriadoEvent event) {
        entries.addFirst(new Entry(++seq,event.id(),event.titulo(),status,topic,Instant.now()));
        while(entries.size()>100)entries.removeLast();
    }
    public synchronized List<Entry> list(){return List.copyOf(entries);}
}
