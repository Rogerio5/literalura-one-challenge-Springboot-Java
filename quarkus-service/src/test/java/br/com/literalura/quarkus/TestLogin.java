package br.com.literalura.quarkus;
import static io.restassured.RestAssured.given;
import java.util.Map;
import io.restassured.specification.RequestSpecification;
final class TestLogin {
    static String login(String role) {
        return given().contentType("application/json").body(Map.of(
            "username",System.getenv("V40_"+role+"_USERNAME"),"password",System.getenv("V40_"+role+"_PASSWORD")))
            .post("/api/v1/auth/login").then().statusCode(200).extract().path("accessToken");
    }
    static RequestSpecification admin(){return given().auth().oauth2(login("ADMIN"));}
}
