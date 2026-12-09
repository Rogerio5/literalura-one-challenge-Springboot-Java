package br.com.literalura.quarkus.repository;
import br.com.literalura.quarkus.model.Autor;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
@ApplicationScoped
public class AutorRepository implements PanacheRepository<Autor> {}
