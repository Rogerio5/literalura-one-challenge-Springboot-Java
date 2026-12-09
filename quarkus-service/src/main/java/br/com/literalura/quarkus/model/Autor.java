package br.com.literalura.quarkus.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.Year;

@Entity
@Table(name="autor")
public class Autor {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    public Long id;
    @NotBlank @Size(min=2,max=100) @Column(nullable=false,length=100)
    public String nome;
    @NotNull @Min(1000) @Column(name="ano_nascimento",nullable=false)
    public Integer anoNascimento;
    @Min(1000) @Column(name="ano_falecimento")
    public Integer anoFalecimento;
    @AssertTrue
    public boolean isCronologiaValida() {
        int atual=Year.now().getValue();
        return anoNascimento!=null && anoNascimento<=atual &&
            (anoFalecimento==null || (anoFalecimento>anoNascimento && anoFalecimento<=atual));
    }
}
