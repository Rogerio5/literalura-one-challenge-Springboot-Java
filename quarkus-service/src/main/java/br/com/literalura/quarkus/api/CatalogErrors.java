package br.com.literalura.quarkus.api;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import jakarta.ws.rs.ext.*;
import jakarta.validation.ConstraintViolationException;
import java.time.LocalDateTime;
import java.util.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.jboss.logging.Logger;

public final class CatalogErrors {
    private static final Logger LOG=Logger.getLogger(CatalogErrors.class);
    public record ErrorResponse(LocalDateTime timestamp,int status,String error,String message,String path,Map<String,String> fieldErrors) {}
    static Response response(UriInfo uri,int status,String error,String message,Map<String,String> fields,Response original) {
        Response.ResponseBuilder b=original==null?Response.status(status):Response.fromResponse(original);
        if(status==401||status==403) b.header("Cache-Control","no-store");
        if(status==401) b.header("WWW-Authenticate","Bearer");
        return b.type(MediaType.APPLICATION_JSON_TYPE).entity(new ErrorResponse(LocalDateTime.now(),status,error,message,uri.getRequestUri().getRawPath(),fields)).build();
    }
    @Provider public static class Business implements ExceptionMapper<ApiFailure> {
        @Context UriInfo uri;
        public Response toResponse(ApiFailure e) { return response(uri,e.status,e.error,e.getMessage(),null,null); }
    }
    @Provider public static class Validation implements ExceptionMapper<ConstraintViolationException> {
        @Context UriInfo uri;
        public Response toResponse(ConstraintViolationException e) {
            Map<String,String> fields=new TreeMap<>();
            e.getConstraintViolations().forEach(v->{
                String path=v.getPropertyPath().toString();
                String field=path.substring(path.lastIndexOf('.')+1);
                if(path.endsWith(".autor.id")) field="autor.id";
                fields.put(field,v.getMessage());
            });
            return response(uri,400,"Erro de validacao","Verifique os campos enviados",fields,null);
        }
    }
    @Provider public static class Json implements ExceptionMapper<JsonProcessingException> {
        @Context UriInfo uri;
        public Response toResponse(JsonProcessingException e) { return response(uri,400,"Corpo da requisicao invalido","Verifique o formato do JSON enviado",null,null); }
    }
    @Provider public static class Http implements ExceptionMapper<WebApplicationException> {
        @Context UriInfo uri;
        public Response toResponse(WebApplicationException e) {
            int s=e.getResponse().getStatus();
            String error=switch(s){case 400->"Corpo da requisicao invalido";case 404->"Recurso nao encontrado";case 405->"Metodo nao permitido";case 415->"Formato nao suportado";default->"Erro HTTP";};
            String msg=switch(s){case 400->"Verifique o formato do JSON enviado";case 404->"O endereco solicitado nao existe";case 405->"O metodo HTTP nao e suportado neste endpoint";case 415->"Verifique o Content-Type da requisicao";default->"Nao foi possivel processar a requisicao";};
            return response(uri,s,error,msg,null,e.getResponse());
        }
    }
    @Provider public static class Unexpected implements ExceptionMapper<Exception> {
        @Context UriInfo uri;
        public Response toResponse(Exception e) {
            LOG.error("Unhandled catalog exception",e);
            return response(uri,500,"Erro interno no servidor","Nao foi possivel processar a requisicao",null,null);
        }
    }
}
