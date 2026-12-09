package br.com.literalura.quarkus;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

@QuarkusTest
class StatusResourceTest {
    @Test void status() {
        given().when().get("/api/v1/status").then().statusCode(200)
            .contentType("application/json")
            .body("service", equalTo("literalura-quarkus"))
            .body("version", equalTo("4.0.0-SNAPSHOT"))
            .body("phase", equalTo("bootstrap"));
    }
    @Test void ready() {
        given().when().get("/q/health/ready").then().statusCode(200).body("status", equalTo("UP"));
    }
    @Test void live() {
        given().when().get("/q/health/live").then().statusCode(200).body("status", equalTo("UP"));
    }
    @Test void catalogNotYetExposed() {
        given().when().get("/api/v1/livros").then().statusCode(404);
    }
    @Test void unsupportedMethod() {
        given().when().post("/api/v1/status").then().statusCode(405);
    }
}
