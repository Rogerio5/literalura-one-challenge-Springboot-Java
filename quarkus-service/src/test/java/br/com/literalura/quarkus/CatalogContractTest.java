package br.com.literalura.quarkus;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.*;
import io.restassured.response.Response;
import java.util.Map;
import java.time.Year;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
@QuarkusTest
class CatalogContractTest {
    static final String A="/api/v1/autores",L="/api/v1/livros";
    static Map<String,Object> autor(String nome) {return Map.of("nome",nome,"anoNascimento",1980);}
    static Map<String,Object> livro(String title,long id) {return Map.of("titulo",title,"anoPublicacao",2020,"autor",Map.of("id",id));}
    long createAutor() {return given().contentType("application/json").body(autor("Autor contrato")).post(A).then().statusCode(201).extract().jsonPath().getLong("id");}
    long createLivro(long a) {return given().contentType("application/json").body(livro("Livro contrato",a)).post(L).then().statusCode(201).extract().jsonPath().getLong("id");}
    void delete(String path,long id) {given().delete(path+"/"+id).then().statusCode(204).body(isEmptyString());}
    void error(Response r,int status,String path) {r.then().statusCode(status).contentType("application/json").body("status",equalTo(status)).body("path",equalTo(path)).body("timestamp",notNullValue()).body("message",notNullValue()).body("error",notNullValue());}
    @Test void autorCrud() {
        long a=createAutor();
        try {
            given().get(A+"/"+a).then().statusCode(200).body("nome",equalTo("Autor contrato")).body("anoNascimento",equalTo(1980)).body("anoFalecimento",nullValue()).header("X-Request-ID",notNullValue());
            given().get(A).then().statusCode(200).body("id",hasItem((int)a));
            given().contentType("application/json").body(autor("Autor atualizado")).put(A+"/"+a).then().statusCode(200).body("nome",equalTo("Autor atualizado"));
        } finally {delete(A,a);}
        error(given().get(A+"/"+a),404,A+"/"+a);
    }
    @Test void livroCrudAndConflict() {
        long a=createAutor();long b=createAutor();long l=createLivro(a);
        try {
            given().get(L+"/"+l).then().statusCode(200).body("autor.id",equalTo((int)a)).body("autor.nome",equalTo("Autor contrato")).body("titulo",equalTo("Livro contrato"));
            given().get(L).then().statusCode(200).body("id",hasItem((int)l));
            error(given().delete(A+"/"+a),409,A+"/"+a);
            given().contentType("application/json").body(livro("Livro atualizado",b)).put(L+"/"+l).then().statusCode(200).body("autor.id",equalTo((int)b));
        } finally {delete(L,l);delete(A,a);delete(A,b);}
        error(given().get(L+"/"+l),404,L+"/"+l);
    }
    @Test void invalidAuthor() {
        Response r=given().contentType("application/json").body(Map.of("nome"," ","anoNascimento",Year.now().getValue()+1)).post(A);
        error(r,400,A);r.then().body("fieldErrors.nome",notNullValue());
    }
    @Test void invalidBook() {error(given().contentType("application/json").body(livro("Livro",0)).post(L),400,L);}
    @Test void missingReference() {error(given().contentType("application/json").body(livro("Livro",Long.MAX_VALUE)).post(L),404,L);}
    @Test void invalidId() {error(given().get(A+"/abc"),400,A+"/abc");error(given().get(L+"/0"),400,L+"/0");}
    @Test void missingResources() {error(given().delete(A+"/"+Long.MAX_VALUE),404,A+"/"+Long.MAX_VALUE);error(given().delete(L+"/"+Long.MAX_VALUE),404,L+"/"+Long.MAX_VALUE);}
    @Test void malformedJson() {error(given().contentType("application/json").body("{").post(A),400,A);}
    @Test void unsupportedMedia() {given().contentType("text/plain").body("invalid").post(A).then().statusCode(415);}
    @Test void unsupportedMethod() {given().patch(A).then().statusCode(405);}
    @Test void emptyBody() {given().contentType("application/json").body("null").post(A).then().statusCode(400);}
    @Test void listEmpty() {given().get(A).then().statusCode(200).body("size()",equalTo(0));given().get(L).then().statusCode(200).body("size()",equalTo(0));}
}
