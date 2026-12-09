package br.com.literalura.quarkus.api;
import br.com.literalura.quarkus.api.CatalogDto.*;
import br.com.literalura.quarkus.service.CatalogService;
import jakarta.inject.Inject;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import java.util.List;
@Tag(name="livros")
@Path("/api/v1/livros")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class LivroResource {
    @Inject CatalogService service;
    @Operation(summary="Listar livros")
    @SecurityRequirement(name="bearerAuth")
    @APIResponse(responseCode="200",description="Sucesso")
    @APIResponse(responseCode="401",description="Autenticacao obrigatoria ou invalida")
    @APIResponse(responseCode="403",description="Permissao insuficiente")
    @RolesAllowed({"ROLE_ADMIN","ROLE_USER"}) @GET public List<LivroOutput> list() { return service.livros(); }
    @Operation(summary="Consultar Livro")
    @SecurityRequirement(name="bearerAuth")
    @APIResponse(responseCode="200",description="Sucesso")
    @APIResponse(responseCode="401",description="Autenticacao obrigatoria ou invalida")
    @APIResponse(responseCode="403",description="Permissao insuficiente")
    @RolesAllowed({"ROLE_ADMIN","ROLE_USER"}) @GET @Path("/{id}") public LivroOutput get(@PathParam("id") String id) { return service.livroById(ApiFailure.id(id)); }
    @Operation(summary="Cadastrar Livro")
    @SecurityRequirement(name="bearerAuth")
    @APIResponse(responseCode="201",description="Sucesso")
    @APIResponse(responseCode="401",description="Autenticacao obrigatoria ou invalida")
    @APIResponse(responseCode="403",description="Permissao insuficiente")
    @RolesAllowed("ROLE_ADMIN") @POST public Response create(@NotNull @Valid LivroInput body) { return Response.status(201).entity(service.createLivro(body)).build(); }
    @Operation(summary="Atualizar Livro")
    @SecurityRequirement(name="bearerAuth")
    @APIResponse(responseCode="200",description="Sucesso")
    @APIResponse(responseCode="401",description="Autenticacao obrigatoria ou invalida")
    @APIResponse(responseCode="403",description="Permissao insuficiente")
    @RolesAllowed("ROLE_ADMIN") @PUT @Path("/{id}") public LivroOutput update(@PathParam("id") String id,@NotNull @Valid LivroInput body) { return service.updateLivro(ApiFailure.id(id),body); }
    @Operation(summary="Excluir Livro")
    @SecurityRequirement(name="bearerAuth")
    @APIResponse(responseCode="204",description="Sucesso")
    @APIResponse(responseCode="401",description="Autenticacao obrigatoria ou invalida")
    @APIResponse(responseCode="403",description="Permissao insuficiente")
    @RolesAllowed("ROLE_ADMIN") @DELETE @Path("/{id}") public Response delete(@PathParam("id") String id) { service.deleteLivro(ApiFailure.id(id));return Response.noContent().build(); }
}
