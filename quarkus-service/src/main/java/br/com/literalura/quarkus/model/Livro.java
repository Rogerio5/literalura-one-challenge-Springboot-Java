package br.com.literalura.quarkus.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.Year;

@Entity
@Table(name="livro")
public class Livro {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    public Long id;
    @NotBlank @Size(min=2,max=200) @Column(nullable=false,length=200)
    public String titulo;
    @NotNull @Min(1000) @Column(name="ano_publicacao",nullable=false)
    public Integer anoPublicacao;
    @NotNull @ManyToOne(fetch=FetchType.LAZY,optional=false)
    @JoinColumn(name="autor_id",nullable=false)
    public Autor autor;
    @AssertTrue
    public boolean isPublicacaoValida() {
        return anoPublicacao!=null && anoPublicacao<=Year.now().getValue();
    }
}
