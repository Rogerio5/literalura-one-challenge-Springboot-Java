package br.com.literalura.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import br.com.literalura.exception.ErrorResponse;


import br.com.literalura.exception.ResourceNotFoundException;

import br.com.literalura.dto.LivroDTO;
import br.com.literalura.model.Livro;
import br.com.literalura.service.LivroService;
import br.com.literalura.service.AutorService;
import br.com.literalura.model.Autor;
import br.com.literalura.exception.InvalidReferenceException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Tag(name = "Livros", description = "Operacoes de gerenciamento de livros")
@RestController
@RequestMapping({"/livros", "/api/v1/livros"})
public class LivroController {

    @Autowired
    private LivroService service;

    @Autowired
    private AutorService autorService;

    private Autor validarAutor(Autor autor) {

        if (autor == null || autor.getId() == null || autor.getId() <= 0) {
            throw new InvalidReferenceException(
                    "Informe um identificador de autor valido");
        }

        return autorService.buscarPorId(autor.getId())
                .orElseThrow(() ->
                    new ResourceNotFoundException("Autor nao encontrado"));
    }

    @Operation(
            summary = "Cadastrar livro",
            description = "Cadastra um livro mediante validacao dos dados."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201",
                    description = "Livro cadastrado com sucesso"),
            @ApiResponse(responseCode = "400",
                    description = "Dados invalidos ou JSON malformado",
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
    @PostMapping
    public ResponseEntity<LivroDTO> cadastrar(@Valid @RequestBody Livro livro) {
        livro.setAutor(validarAutor(livro.getAutor()));
        Livro salvo = service.salvar(livro);
        return ResponseEntity.status(201).body(new LivroDTO(salvo));
    }

    @Operation(
            summary = "Listar livros",
            description = "Retorna os livros cadastrados na plataforma."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "Livros consultados com sucesso"),
            @ApiResponse(responseCode = "500",
                    description = "Erro interno do servidor",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping
    public List<LivroDTO> listar() {
        return service.listarTodos().stream().map(LivroDTO::new).toList();
    }

    @Operation(
            summary = "Consultar livro por ID",
            description = "Retorna um livro a partir de seu identificador."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "Livro encontrado"),
            @ApiResponse(responseCode = "400",
                    description = "Identificador invalido",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404",
                    description = "Livro nao encontrado",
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
    public ResponseEntity<LivroDTO> buscarPorId(@PathVariable Long id) {
        Optional<Livro> livro = service.buscarPorId(id);
        return livro.map(value -> ResponseEntity.ok(new LivroDTO(value)))
                .orElseThrow(() -> new ResourceNotFoundException("Livro nao encontrado"));
    }

    @Operation(
            summary = "Atualizar livro",
            description = "Atualiza os dados de um livro existente."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "Livro atualizado com sucesso"),
            @ApiResponse(responseCode = "400",
                    description = "Identificador ou dados invalidos",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404",
                    description = "Livro ou autor nao encontrado",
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
    public ResponseEntity<LivroDTO> atualizar(@PathVariable Long id, @Valid @RequestBody Livro livroAtualizado) {
        Optional<Livro> livroExistente = service.buscarPorId(id);
        if (livroExistente.isPresent()) {
            Autor autorValidado = validarAutor(livroAtualizado.getAutor());
            Livro livro = livroExistente.get();
            livro.setTitulo(livroAtualizado.getTitulo());
            livro.setAutor(autorValidado);
            livro.setAnoPublicacao(livroAtualizado.getAnoPublicacao());
            Livro salvo = service.atualizar(livro);
            return ResponseEntity.ok(new LivroDTO(salvo));
        } else {
            throw new ResourceNotFoundException("Livro nao encontrado");
        }
    }

    @Operation(
            summary = "Excluir livro",
            description = "Remove um livro existente pelo identificador."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204",
                    description = "Livro excluido com sucesso",
                    content = @Content),
            @ApiResponse(responseCode = "400",
                    description = "Identificador invalido",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404",
                    description = "Livro nao encontrado",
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
        Optional<Livro> livro = service.buscarPorId(id);
        if (livro.isPresent()) {
            service.excluir(id);
            return ResponseEntity.noContent().build();
        } else {
            throw new ResourceNotFoundException("Livro nao encontrado");
        }
    }
}





