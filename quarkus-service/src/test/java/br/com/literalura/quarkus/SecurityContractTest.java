package br.com.literalura.quarkus;
import io.quarkus.test.junit.QuarkusTest;
import io.smallrye.jwt.build.Jwt;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import java.util.*;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
@QuarkusTest
class SecurityContractTest {
    static final String A="/api/v1/autores",L="/api/v1/livros",LOGIN="/api/v1/auth/login";
    static String signed(String issuer,String audience,long expiry,String role) {
        long now=Instant.now().getEpochSecond();
        return Jwt.issuer(issuer).subject("lab").upn("lab").audience(audience).issuedAt(now-120)
            .claim("nbf",now-120).expiresAt(expiry).claim("jti",UUID.randomUUID().toString()).claim("roles",Set.of(role)).sign();
    }
    @Test void validLogin(){
        given().contentType("application/json").body(Map.of("username",System.getenv("V40_ADMIN_USERNAME"),"password",System.getenv("V40_ADMIN_PASSWORD")))
            .post(LOGIN).then().statusCode(200).body("accessToken",notNullValue()).body("tokenType",equalTo("Bearer")).body("expiresIn",equalTo(900)).header("Cache-Control",containsString("no-store"));
    }
    @Test void badPassword(){given().contentType("application/json").body(Map.of("username",System.getenv("V40_ADMIN_USERNAME"),"password","wrong-password")).post(LOGIN).then().statusCode(401).header("Cache-Control",containsString("no-store"));}
    @Test void anonymousDenied(){given().get(A).then().statusCode(401);given().get(L).then().statusCode(401);}
    @Test void userCanRead(){String tok=TestLogin.login("USER");given().auth().oauth2(tok).get(A).then().statusCode(200);given().auth().oauth2(tok).get(L).then().statusCode(200);}
    @Test void userCannotWrite(){String tok=TestLogin.login("USER");for(String path:List.of(A,L)){given().auth().oauth2(tok).contentType("application/json").body("{}").post(path).then().statusCode(403);given().auth().oauth2(tok).contentType("application/json").body("{}").put(path+"/1").then().statusCode(403);given().auth().oauth2(tok).delete(path+"/1").then().statusCode(403);}}
    @Test void adminCanRead(){TestLogin.admin().get(A).then().statusCode(200);}
    @Test void invalidToken(){given().auth().oauth2("bad.token.value").get(A).then().statusCode(401);}
    @Test void expired(){given().auth().oauth2(signed("https://literalura-v40.local","literalura-v40-clients",Instant.now().getEpochSecond()-60,"ROLE_ADMIN")).get(A).then().statusCode(401);}
    @Test void wrongIssuer(){given().auth().oauth2(signed("https://other.local","literalura-v40-clients",Instant.now().getEpochSecond()+900,"ROLE_ADMIN")).get(A).then().statusCode(401);}
    @Test void wrongAudience(){given().auth().oauth2(signed("https://literalura-v40.local","other",Instant.now().getEpochSecond()+900,"ROLE_ADMIN")).get(A).then().statusCode(401);}
    @Test void unknownRole(){given().auth().oauth2(signed("https://literalura-v40.local","literalura-v40-clients",Instant.now().getEpochSecond()+900,"ROLE_OTHER")).get(A).then().statusCode(403);}
    @Test void defaultDeny(){given().auth().oauth2(TestLogin.login("ADMIN")).get("/unlisted").then().statusCode(403);}
    @Test void tamperedSignature(){String tok=TestLogin.login("ADMIN");int index=tok.lastIndexOf('.')+1;String broken=tok.substring(0,index)+(tok.charAt(index)=='A'?'B':'A')+tok.substring(index+1);given().auth().oauth2(broken).get(A).then().statusCode(401);}
}
