package br.com.literalura.quarkus.service;
import br.com.literalura.quarkus.api.*;
import br.com.literalura.quarkus.api.CatalogDto.*;
import br.com.literalura.quarkus.model.*;
import br.com.literalura.quarkus.repository.*;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.persistence.LockModeType;
import jakarta.persistence.EntityManager;
import java.util.List;

@ApplicationScoped
@Transactional
public class CatalogService {
    @Inject AutorRepository autores;
    @Inject LivroRepository livros;
    @Inject EntityManager em;
    @Inject jakarta.enterprise.event.Event<br.com.literalura.quarkus.kafka.LivroCriadoEvent> events;
    private Autor autor(long id) { Autor a=autores.findById(id); if(a==null) throw ApiFailure.missing("Autor"); return a; }
    private Autor lockedAutor(long id) { Autor a=autores.findById(id,LockModeType.PESSIMISTIC_WRITE); if(a==null) throw ApiFailure.missing("Autor"); return a; }
    private Livro livro(long id) { Livro l=livros.findById(id); if(l==null) throw ApiFailure.missing("Livro"); return l; }
    private void fill(Autor a,AutorInput i) { a.nome=i.nome();a.anoNascimento=i.anoNascimento();a.anoFalecimento=i.anoFalecimento(); }
    private void fill(Livro l,LivroInput i) { l.titulo=i.titulo();l.anoPublicacao=i.anoPublicacao();l.autor=lockedAutor(i.autor().id()); }
    public List<AutorOutput> autores() { return autores.listAll(io.quarkus.panache.common.Sort.by("id")).stream().map(AutorOutput::from).toList(); }
    public AutorOutput autorById(long id) { return AutorOutput.from(autor(id)); }
    public AutorOutput createAutor(AutorInput i) { Autor a=new Autor();fill(a,i);autores.persistAndFlush(a);return AutorOutput.from(a); }
    public AutorOutput updateAutor(long id,AutorInput i) { Autor a=lockedAutor(id);fill(a,i);em.flush();return AutorOutput.from(a); }
    public void deleteAutor(long id) { Autor a=lockedAutor(id);if(livros.existsByAutorId(id))throw ApiFailure.conflict();autores.delete(a);em.flush(); }
    public List<LivroOutput> livros() { return livros.list("select l from Livro l join fetch l.autor order by l.id").stream().map(LivroOutput::from).toList(); }
    public LivroOutput livroById(long id) { Livro l=livros.find("select l from Livro l join fetch l.autor where l.id=?1",id).firstResult();if(l==null)throw ApiFailure.missing("Livro");return LivroOutput.from(l); }
    public LivroOutput createLivro(LivroInput i) { Livro l=new Livro();fill(l,i);livros.persistAndFlush(l);events.fire(new br.com.literalura.quarkus.kafka.LivroCriadoEvent(l.id,l.titulo,l.anoPublicacao));return LivroOutput.from(l); }
    public LivroOutput updateLivro(long id,LivroInput i) { Livro l=livro(id);fill(l,i);em.flush();return LivroOutput.from(l); }
    public void deleteLivro(long id) { livros.delete(livro(id));em.flush(); }
}
