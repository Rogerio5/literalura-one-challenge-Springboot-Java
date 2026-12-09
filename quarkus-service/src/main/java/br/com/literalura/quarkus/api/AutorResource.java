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
@Tag(name="autores")
@Path("/api/v1/autores")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AutorResource {
    @Inject CatalogService service;
    @Operation(summary="Listar autores")
    @SecurityRequirement(name="bearerAuth")
    @APIResponse(responseCode="200",description="Sucesso")
    @APIResponse(responseCode="401",description="Autenticacao obrigatoria ou invalida")
    @APIResponse(responseCode="403",description="Permissao insuficiente")
    @RolesAllowed({"ROLE_ADMIN","ROLE_USER"}) @GET public List<AutorOutput> list() { return service.autores(); }
    @Operation(summary="Consultar Autor")
    @SecurityRequirement(name="bearerAuth")
    @APIResponse(responseCode="200",description="Sucesso")
    @APIResponse(responseCode="401",description="Autenticacao obrigatoria ou invalida")
    @APIResponse(responseCode="403",description="Permissao insuficiente")
    @RolesAllowed({"ROLE_ADMIN","ROLE_USER"}) @GET @Path("/{id}") public AutorOutput get(@PathParam("id") String id) { return service.autorById(ApiFailure.id(id)); }
    @Operation(summary="Cadastrar Autor")
    @SecurityRequirement(name="bearerAuth")
    @APIResponse(responseCode="201",description="Sucesso")
    @APIResponse(responseCode="401",description="Autenticacao obrigatoria ou invalida")
    @APIResponse(responseCode="403",description="Permissao insuficiente")
    @RolesAllowed("ROLE_ADMIN") @POST public Response create(@NotNull @Valid AutorInput body) { return Response.status(201).entity(service.createAutor(body)).build(); }
    @Operation(summary="Atualizar Autor")
    @SecurityRequirement(name="bearerAuth")
    @APIResponse(responseCode="200",description="Sucesso")
    @APIResponse(responseCode="401",description="Autenticacao obrigatoria ou invalida")
    @APIResponse(responseCode="403",description="Permissao insuficiente")
    @RolesAllowed("ROLE_ADMIN") @PUT @Path("/{id}") public AutorOutput update(@PathParam("id") String id,@NotNull @Valid AutorInput body) { return service.updateAutor(ApiFailure.id(id),body); }
    @Operation(summary="Excluir Autor")
    @SecurityRequirement(name="bearerAuth")
    @APIResponse(responseCode="204",description="Sucesso")
    @APIResponse(responseCode="401",description="Autenticacao obrigatoria ou invalida")
    @APIResponse(responseCode="403",description="Permissao insuficiente")
    @RolesAllowed("ROLE_ADMIN") @DELETE @Path("/{id}") public Response delete(@PathParam("id") String id) { service.deleteAutor(ApiFailure.id(id));return Response.noContent().build(); }
}
