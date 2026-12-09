package br.com.literalura.quarkus;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import io.restassured.path.json.JsonPath;
import java.util.Map;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
@QuarkusTest
class OpenApiAccessTest {
    static final String SPEC="/q/openapi", UI="/q/swagger-ui/";
    @Test void anonymousSpec(){given().get(SPEC).then().statusCode(401);}
    @Test void userSpec(){given().auth().oauth2(TestLogin.login("USER")).get(SPEC).then().statusCode(403);}
    @Test void anonymousUi(){given().get(UI).then().statusCode(401);}
    @Test void userUi(){given().auth().oauth2(TestLogin.login("USER")).get(UI).then().statusCode(403);}
    @Test void adminUi(){TestLogin.admin().get(UI).then().statusCode(200).contentType("text/html").body(containsString("id=\"swagger-ui\"")).body(containsString("swagger-ui-bundle.js")).body(containsString("SwaggerUIBundle("));}
    @Test void assetsProtected(){given().get(UI+"swagger-ui.css").then().statusCode(401);given().auth().oauth2(TestLogin.login("USER")).get(UI+"swagger-ui.css").then().statusCode(403);TestLogin.admin().get(UI+"swagger-ui.css").then().statusCode(200);}
    @Test void specContract(){
        JsonPath spec=TestLogin.admin().accept("application/json").get(SPEC).then().statusCode(200).extract().jsonPath();
        Map<String,Object> scheme=spec.getMap("components.securitySchemes.bearerAuth");
        assertEquals("http",scheme.get("type"));assertEquals("bearer",scheme.get("scheme"));assertEquals("JWT",scheme.get("bearerFormat"));
        Map<String,Map<String,Object>> paths=spec.getMap("paths");
        for(String entity:List.of("autores","livros")){
            String root="/api/v1/"+entity;
            for(String method:List.of("get","post"))check(paths.get(root),method);
            for(String method:List.of("get","put","delete"))check(paths.get(root+"/{id}"),method);
        }
        assertTrue(paths.get("/api/v1/auth/login").containsKey("post"));
    }
    static void check(Map<String,Object> path,String method){
        assertNotNull(path);Map<?,?> op=(Map<?,?>)path.get(method);assertNotNull(op);
        assertTrue(((List<?>)op.get("security")).stream().anyMatch(x->((Map<?,?>)x).containsKey("bearerAuth")));
    }
}
