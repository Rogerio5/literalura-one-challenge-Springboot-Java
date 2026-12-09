package br.com.literalura.quarkus.api;
import jakarta.ws.rs.container.*;
import jakarta.ws.rs.ext.Provider;
import java.util.UUID;
@Provider
public class RequestIdFilter implements ContainerResponseFilter {
    public void filter(ContainerRequestContext req,ContainerResponseContext res) {
        res.getHeaders().putSingle("X-Request-ID",UUID.randomUUID().toString());
    }
}
