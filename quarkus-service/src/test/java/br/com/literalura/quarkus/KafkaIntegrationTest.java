package br.com.literalura.quarkus;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.narayana.jta.QuarkusTransaction;
import jakarta.inject.Inject;
import jakarta.enterprise.event.Event;
import br.com.literalura.quarkus.kafka.*;
import org.junit.jupiter.api.Test;
import java.util.*;
import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;
@QuarkusTest
class KafkaIntegrationTest {
    static final String M="/api/v1/monitoramento/kafka", A="/api/v1/autores", L="/api/v1/livros";
    @Inject KafkaMonitor monitor;
    @Inject Event<LivroCriadoEvent> events;
    @Test void monitorRbac(){
        given().get(M).then().statusCode(401);
        given().auth().oauth2(TestLogin.login("USER")).get(M).then().statusCode(403);
        TestLogin.admin().get(M).then().statusCode(200);
    }
    @Test void realDelivery() throws Exception {
        String token=TestLogin.login("ADMIN");
        long a=given().auth().oauth2(token).contentType("application/json").body(Map.of("nome","Autor Kafka","anoNascimento",1980)).post(A).then().statusCode(201).extract().jsonPath().getLong("id");
        long l=given().auth().oauth2(token).contentType("application/json").body(Map.of("titulo","Livro Kafka","anoPublicacao",2020,"autor",Map.of("id",a))).post(L).then().statusCode(201).extract().jsonPath().getLong("id");
        try {
            Set<String> states=new HashSet<>();
            for(int i=0;i<120;i++){
                states.clear();
                monitor.list().stream().filter(x->x.livroId().equals(l)).forEach(x->states.add(x.status()));
                if(states.containsAll(Set.of("PUBLICADO","CONSUMIDO")))break;
                Thread.sleep(250);
            }
            assertTrue(states.containsAll(Set.of("PUBLICADO","CONSUMIDO")),states.toString());
            assertFalse(states.contains("FALHA_ENVIO"));
        } finally {
            given().auth().oauth2(token).delete(L+"/"+l).then().statusCode(204);
            given().auth().oauth2(token).delete(A+"/"+a).then().statusCode(204);
        }
    }
    @Test void rollbackDoesNotPublish() throws Exception {
        assertThrows(IllegalStateException.class,()->QuarkusTransaction.requiringNew().run(()->{
            events.fire(new LivroCriadoEvent(-99L,"Rollback",2020));
            throw new IllegalStateException("intentional rollback");
        }));
        Thread.sleep(1000);
        assertTrue(monitor.list().stream().noneMatch(x->x.livroId().equals(-99L)));
    }
}
