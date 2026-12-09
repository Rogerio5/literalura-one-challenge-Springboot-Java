package br.com.literalura.quarkus;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/api/v1/status")
@Produces(MediaType.APPLICATION_JSON)
public class StatusResource {
    public record Status(String service, String version, String phase) {}
    @jakarta.annotation.security.PermitAll
    @GET
    public Status status() {
        return new Status("literalura-quarkus", "4.0.0-SNAPSHOT", "bootstrap");
    }
}
