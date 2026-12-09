package br.com.literalura.quarkus;

import br.com.literalura.quarkus.model.*;
import br.com.literalura.quarkus.repository.*;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.TestTransaction;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import java.sql.*;
import javax.sql.DataSource;
import java.time.Year;
import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
class PersistenceTest {
    @Inject AutorRepository autores;
    @Inject LivroRepository livros;
    @Inject EntityManager em;
    @Inject Validator validator;
    @Inject DataSource datasource;

    Autor autor() {
        Autor a=new Autor(); a.nome="Autor CI"; a.anoNascimento=1980; return a;
    }
    Livro livro(Autor a) {
        Livro l=new Livro(); l.titulo="Livro CI"; l.anoPublicacao=2020; l.autor=a; return l;
    }
    @Test @TestTransaction void persistAndReload() {
        Autor a=autor(); autores.persistAndFlush(a);
        Livro l=livro(a); livros.persistAndFlush(l);
        Long id=l.id, aid=a.id;
        em.clear();
        Livro loaded=livros.findById(id);
        assertEquals("Livro CI",loaded.titulo);
        assertEquals(aid,loaded.autor.id);
        assertTrue(livros.existsByAutorId(aid));
    }
    @Test @TestTransaction void updateAndDelete() {
        Autor a=autor(); autores.persistAndFlush(a);
        Livro l=livro(a); livros.persistAndFlush(l);
        l.titulo="Atualizado"; em.flush(); em.clear();
        assertEquals("Atualizado",livros.findById(l.id).titulo);
        assertTrue(livros.deleteById(l.id)); em.flush();
        assertFalse(livros.existsByAutorId(a.id));
        assertTrue(autores.deleteById(a.id)); em.flush();
    }
    @Test void validateChronology() {
        Autor a=autor(); a.anoFalecimento=1979;
        assertFalse(validator.validate(a).isEmpty());
        a.anoFalecimento=null; a.anoNascimento=Year.now().getValue()+1;
        assertFalse(validator.validate(a).isEmpty());
        a.anoNascimento=null; a.anoFalecimento=2000;
        assertFalse(validator.validate(a).isEmpty());
    }
    @Test void validateBook() {
        Livro l=livro(null); l.anoPublicacao=Year.now().getValue()+1;
        assertFalse(validator.validate(l).isEmpty());
        l.autor=autor(); l.anoPublicacao=2020;
        assertTrue(validator.validate(l).isEmpty());
    }
    @Test void databaseAndMigration() throws Exception {
        try(Connection c=datasource.getConnection(); Statement s=c.createStatement()) {
            assertEquals("PostgreSQL",c.getMetaData().getDatabaseProductName());
            try(ResultSet r=s.executeQuery("SELECT current_database()")) {
                assertTrue(r.next()); assertEquals("literalura_v40_ci",r.getString(1));
            }
            try(ResultSet r=s.executeQuery("SELECT count(*) FROM flyway_schema_history WHERE version='1' AND success")) {
                assertTrue(r.next()); assertEquals(1,r.getInt(1));
            }
        }
    }
    @Test void foreignKeyRejectsOrphanAndAuthorDeletion() throws Exception {
        try(Connection c=datasource.getConnection(); Statement s=c.createStatement()) {
            c.setAutoCommit(false);
            try {
                Savepoint initial=c.setSavepoint();
                SQLException orphan=assertThrows(SQLException.class,()->s.executeUpdate("INSERT INTO livro(titulo,ano_publicacao,autor_id) VALUES ('Orfao',2020,-1)"));
                assertEquals("23503",orphan.getSQLState()); c.rollback(initial);
                long id;
                try(ResultSet r=s.executeQuery("INSERT INTO autor(nome,ano_nascimento) VALUES ('Autor FK',1980) RETURNING id")) {assertTrue(r.next());id=r.getLong(1);}
                s.executeUpdate("INSERT INTO livro(titulo,ano_publicacao,autor_id) VALUES ('Livro FK',2020,"+id+")");
                Savepoint linked=c.setSavepoint();
                SQLException restrict=assertThrows(SQLException.class,()->s.executeUpdate("DELETE FROM autor WHERE id="+id));
                assertEquals("23503",restrict.getSQLState()); c.rollback(linked);
            } finally {c.rollback();}
        }
    }
}
