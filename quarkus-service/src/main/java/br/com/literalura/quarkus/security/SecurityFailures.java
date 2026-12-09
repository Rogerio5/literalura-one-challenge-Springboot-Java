package br.com.literalura.quarkus.security;
import jakarta.ws.rs.core.*;
import jakarta.ws.rs.ext.*;
import io.quarkus.security.UnauthorizedException;
import io.quarkus.security.ForbiddenException;
import io.quarkus.security.AuthenticationFailedException;
import br.com.literalura.quarkus.api.CatalogErrors.ErrorResponse;
import java.time.LocalDateTime;

public final class SecurityFailures {
    static Response error(UriInfo uri,int status) {
        var b=Response.status(status).type(MediaType.APPLICATION_JSON_TYPE).header("Cache-Control","no-store");
        if(status==401)b.header("WWW-Authenticate","Bearer");
        return b.entity(new ErrorResponse(LocalDateTime.now(),status,status==401?"Nao autorizado":"Acesso proibido",status==401?"Autenticacao obrigatoria ou invalida":"Permissao insuficiente",uri.getRequestUri().getRawPath(),null)).build();
    }
    @Provider public static class Unauthorized implements ExceptionMapper<UnauthorizedException> {
        @Context UriInfo uri;
        public Response toResponse(UnauthorizedException e){return error(uri,401);}
    }
    @Provider public static class Forbidden implements ExceptionMapper<ForbiddenException> {
        @Context UriInfo uri;
        public Response toResponse(ForbiddenException e){return error(uri,403);}
    }
    @Provider public static class InvalidToken implements ExceptionMapper<AuthenticationFailedException> {
        @Context UriInfo uri;
        public Response toResponse(AuthenticationFailedException e){return error(uri,401);}
    }
}
