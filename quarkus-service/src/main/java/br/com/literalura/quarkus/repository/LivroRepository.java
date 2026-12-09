package br.com.literalura.quarkus.repository;
import br.com.literalura.quarkus.model.Livro;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
@ApplicationScoped
public class LivroRepository implements PanacheRepository<Livro> {
    public boolean existsByAutorId(Long id) {
        return count("autor.id",id)>0;
    }
}
