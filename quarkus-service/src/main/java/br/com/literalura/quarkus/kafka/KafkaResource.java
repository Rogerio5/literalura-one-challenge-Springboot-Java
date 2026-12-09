package br.com.literalura.quarkus.kafka;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;
import java.util.List;
@Path("/api/v1/monitoramento/kafka")
@Produces(MediaType.APPLICATION_JSON)
public class KafkaResource {
    @Inject KafkaMonitor monitor;
    @GET @RolesAllowed("ROLE_ADMIN") @SecurityRequirement(name="bearerAuth")
    @Operation(summary="Consultar monitoramento Kafka")
    public List<KafkaMonitor.Entry> list(){return monitor.list();}
}
