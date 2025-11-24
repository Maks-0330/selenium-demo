package org.example;

import io.restassured.RestAssured;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;

public class ApiTests {
    @Test
    public void getPetTest() {
        RestAssured.baseURI = "https://petstore.swagger.io/v2";

        var response = RestAssured
                .given()
                .when()
                .get("/pet/1")
                .then()
                .extract()
                .response();
        assertEquals(response.statusCode(), 200);

    }

    @Test
    public void postRequestTest() {
        RestAssured.baseURI = "https://jsonplaceholder.typicode.com";

        Post requestBody = new Post(
                "Hello API",
                "This is body",
                5
        );
        Post responseObj =
                RestAssured
                        .given()
                        .header("Content-Type", "application/json")
                        .body(requestBody)
                        .when()
                        .post("/posts")
                        .then()
                        .statusCode(201)
                        .extract()
                        .as(Post.class);
        assertEquals(responseObj.title, requestBody.title);

    }
}
