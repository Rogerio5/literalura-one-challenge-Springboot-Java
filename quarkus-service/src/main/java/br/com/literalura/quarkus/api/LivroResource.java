package br.com.literalura.quarkus.api;
import br.com.literalura.quarkus.api.CatalogDto.*;
import br.com.literalura.quarkus.service.CatalogService;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import java.util.List;
@Path("/api/v1/livros")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class LivroResource {
    @Inject CatalogService service;
    @GET public List<LivroOutput> list() { return service.livros(); }
    @GET @Path("/{id}") public LivroOutput get(@PathParam("id") String id) { return service.livroById(ApiFailure.id(id)); }
    @POST public Response create(@NotNull @Valid LivroInput body) { return Response.status(201).entity(service.createLivro(body)).build(); }
    @PUT @Path("/{id}") public LivroOutput update(@PathParam("id") String id,@NotNull @Valid LivroInput body) { return service.updateLivro(ApiFailure.id(id),body); }
    @DELETE @Path("/{id}") public Response delete(@PathParam("id") String id) { service.deleteLivro(ApiFailure.id(id));return Response.noContent().build(); }
}
