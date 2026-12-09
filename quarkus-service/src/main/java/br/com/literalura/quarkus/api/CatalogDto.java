package br.com.literalura.quarkus.api;
import br.com.literalura.quarkus.model.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.Year;

public final class CatalogDto {
    private CatalogDto() {}
    public record AutorInput(@NotBlank @Size(min=2,max=100) String nome,
        @NotNull @Min(1000) Integer anoNascimento, @Min(1000) Integer anoFalecimento) {
        @AssertTrue public boolean isCronologiaValida() {
            int now=Year.now().getValue();
            return anoNascimento!=null && anoNascimento<=now &&
                (anoFalecimento==null || (anoFalecimento>anoNascimento && anoFalecimento<=now));
        }
    }
    public record AutorRef(@NotNull @Positive Long id) {}
    public record LivroInput(@NotBlank @Size(min=2,max=200) String titulo,
        @NotNull @Min(1000) Integer anoPublicacao, @NotNull @Valid AutorRef autor) {
        @AssertTrue public boolean isPublicacaoValida() {
            return anoPublicacao!=null && anoPublicacao<=Year.now().getValue();
        }
    }
    public record AutorOutput(Long id,String nome,Integer anoNascimento,Integer anoFalecimento) {
        public static AutorOutput from(Autor a) { return new AutorOutput(a.id,a.nome,a.anoNascimento,a.anoFalecimento); }
    }
    public record LivroOutput(Long id,String titulo,Integer anoPublicacao,AutorOutput autor) {
        public static LivroOutput from(Livro l) { return new LivroOutput(l.id,l.titulo,l.anoPublicacao,AutorOutput.from(l.autor)); }
    }
}
