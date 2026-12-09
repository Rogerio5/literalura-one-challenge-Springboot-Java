package br.com.literalura.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import br.com.literalura.exception.ErrorResponse;


import br.com.literalura.exception.ResourceNotFoundException;

import br.com.literalura.dto.AutorDTO;
import br.com.literalura.model.Autor;
import br.com.literalura.service.AutorService;
import br.com.literalura.repository.LivroRepository;
import br.com.literalura.exception.ReferentialConflictException;
import org.springframework.dao.DataIntegrityViolationException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Tag(name = "Autores", description = "Operacoes de gerenciamento de autores")
@RestController
@RequestMapping({"/autores", "/api/v1/autores"})
public class AutorController {

    @Autowired
    private AutorService service;

    @Autowired
    private LivroRepository livroRepository;

    // Cadastrar novo autor
    @Operation(
            summary = "Cadastrar autor",
            description = "Cadastra um autor com validacao dos campos obrigatorios e das datas."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201",
                    description = "Autor cadastrado com sucesso"),
            @ApiResponse(responseCode = "400",
                    description = "Dados invalidos ou JSON malformado",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "415",
                    description = "Formato de conteudo nao suportado",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500",
                    description = "Erro interno do servidor",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping
    public ResponseEntity<AutorDTO> cadastrar(@Valid @RequestBody Autor autor) {
        Autor salvo = service.salvar(autor);
        return ResponseEntity.status(201).body(new AutorDTO(salvo));
    }

    // Listar todos os autores
    @Operation(
            summary = "Listar autores",
            description = "Retorna os autores cadastrados na plataforma."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "Autores consultados com sucesso"),
            @ApiResponse(responseCode = "500",
                    description = "Erro interno do servidor",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping
    public List<AutorDTO> listar() {
        return service.listarTodos()
                .stream()
                .map(AutorDTO::new)
                .toList();
    }

    // Buscar autor por ID
    @Operation(
            summary = "Consultar autor por ID",
            description = "Retorna um autor a partir de seu identificador."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "Autor encontrado"),
            @ApiResponse(responseCode = "400",
                    description = "Identificador invalido",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404",
                    description = "Autor nao encontrado",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500",
                    description = "Erro interno do servidor",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<AutorDTO> buscarPorId(@PathVariable Long id) {
        Optional<Autor> autor = service.buscarPorId(id);
        return autor.map(value -> ResponseEntity.ok(new AutorDTO(value)))
                .orElseThrow(() -> new ResourceNotFoundException("Autor nao encontrado"));
    }

    // Atualizar autor por ID
    @Operation(
            summary = "Atualizar autor",
            description = "Atualiza os dados de um autor existente."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "Autor atualizado com sucesso"),
            @ApiResponse(responseCode = "400",
                    description = "Identificador ou dados invalidos",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404",
                    description = "Autor nao encontrado",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "415",
                    description = "Formato de conteudo nao suportado",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500",
                    description = "Erro interno do servidor",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PutMapping("/{id}")
    public ResponseEntity<AutorDTO> atualizar(@PathVariable Long id, @Valid @RequestBody Autor autorAtualizado) {
        Optional<Autor> autorExistente = service.buscarPorId(id);

        if (autorExistente.isPresent()) {
            Autor autor = autorExistente.get();
            autor.setNome(autorAtualizado.getNome());
            autor.setAnoNascimento(autorAtualizado.getAnoNascimento());
            autor.setAnoFalecimento(autorAtualizado.getAnoFalecimento());

            Autor salvo = service.atualizar(autor);
            return ResponseEntity.ok(new AutorDTO(salvo));
        } else {
            throw new ResourceNotFoundException("Autor nao encontrado");
        }
    }

    // Excluir autor por ID
    @Operation(
            summary = "Excluir autor",
            description = "Remove um autor existente pelo identificador, respeitando as regras de integridade."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204",
                    description = "Autor excluido com sucesso",
                    content = @Content),
            @ApiResponse(responseCode = "400",
                    description = "Identificador invalido",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404",
                    description = "Autor nao encontrado",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409",
                    description = "Autor possui livros vinculados",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500",
                    description = "Erro interno do servidor",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        Optional<Autor> autor = service.buscarPorId(id);
        if (autor.isPresent()) {
            if (livroRepository.existsByAutor_Id(id)) {
                throw new ReferentialConflictException(
                        "Autor possui livros vinculados");
            }

            try {
                service.excluir(id);
            } catch (DataIntegrityViolationException ex) {
                throw new ReferentialConflictException(
                        "Autor possui vinculos que impedem a exclusao");
            }
            return ResponseEntity.noContent().build(); // 204 No Content
        } else {
            throw new ResourceNotFoundException("Autor nao encontrado");
        }
    }
}


