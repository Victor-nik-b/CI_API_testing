package ru.netology.service;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.*;

class MobileBankApiTest {

    private final RequestSpecification requestSpec = new RequestSpecBuilder()
            .setBaseUri("http://localhost")
            .setBasePath("/api/v1")
            .setPort(9999)
            .setAccept(ContentType.JSON)
            .setContentType(ContentType.JSON)
            .log(LogDetail.ALL)
            .build();

    // проверим статус в ответе
    @Test
    void shouldGetStatus() {
        given()
                .spec(requestSpec)
                .when()
                .get("/demo/accounts")
                .then()
                .log()
                .all()
                .statusCode(200);
    }

    //  проверим заголовок и тип содержимого в ответе
    @Test
    void shouldGetJsonSchemaHeaderContentType() {
        given()
                .spec(requestSpec)
                .when()
                .get("/demo/accounts")
                .then()
                .header("Content-Type", "application/json; charset=UTF-8")
                .contentType(ContentType.JSON);
    }

    // проверим значения некоторых полей в теле ответа
    @Test
    void shouldGetPropertiesOfBodyVerified() {
        given()
                .spec(requestSpec)
                .when()
                .get("/demo/accounts")
                .then()
                .body("", hasSize(3))
                .body("[0].currency", equalTo("RUB"))
                .body("[1].balance", greaterThanOrEqualTo(0))
                .body("[1].currency", equalTo("USD"))
                .body("[2].name", equalTo("Текущий зарплатный счёт"));

    }

    // проверим значения всех полей balance на соответвие условию равно или больше нуля
    @Test
    void shouldGetBalanceVerified() {
        given()
                .spec(requestSpec)
                .when()
                .get("/demo/accounts")
                .then()
                .body("every{ it.balance >= 0}", is(true));
    }

    // проверим значения полей на соответствие json-схеме - enum для поля currency и pattern для поля name
    @Test
    void shouldGetJsonSchemaVerified() {
        given()
                .spec(requestSpec)
                .when()
                .get("/demo/accounts")
                .then()
                .body(matchesJsonSchemaInClasspath("accounts.schema.json"));
    }

}
