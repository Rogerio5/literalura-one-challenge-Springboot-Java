package br.com.literalura.quarkus.security;
import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
@Path("/api/v1/auth/login")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class AuthResource {
    @Inject AuthService service;
    public record Login(@NotBlank @Size(max=100) String username,@NotBlank @Size(max=72) String password) {}
    @POST @PermitAll public Response login(@NotNull @Valid Login input) {
        return Response.ok(service.login(input.username(),input.password())).header("Cache-Control","no-store").build();
    }
}
