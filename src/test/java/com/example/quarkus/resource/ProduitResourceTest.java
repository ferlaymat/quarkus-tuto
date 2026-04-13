package com.example.quarkus.resource;

import com.example.quarkus.entity.Product;
import com.example.quarkus.enums.Category;
import com.example.quarkus.repository.ProductRepository;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.*;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
class ProductResourceTest {

    static final String base_url = "/api/product";
    @Inject //equivalent to autowire
    ProductRepository repository;
    Product p1;
    Product p2;

    @BeforeEach
    @Transactional //use because it s a writable action
    public void setup() {
        // clean db
        repository.deleteAll();

        // add products
        p1 = new Product();
        p1.name = "Product 1";
        p1.price = 10.0;
        p1.stock = 5;
        p1.category = Category.ELECTRONICS;
        repository.persist(p1);

        p2 = new Product();
        p2.name = "Product 2";
        p2.price = 20.0;
        p2.stock = 10;
        p2.category = Category.MEDIA;
        repository.persist(p2);
    }


    @Test
    void getAllProducts() {
        given()
            .when().get(base_url)
            .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(2))
                .body("[0].name", notNullValue())
                .body("[0].price", notNullValue());
    }

    @Test
    void getByCategory() {
        given()
            .queryParam("category", "MEDIA")
            .when().get(base_url)
            .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(1))
                .body("category", everyItem(equalTo("MEDIA")));
    }

    @Test
    void search() {
        given()
            .queryParam("q", "2")
            .when().get(base_url)
            .then()
                .statusCode(200)
                .body("size()", greaterThan(0))
                .body("[0].name", containsStringIgnoringCase("Product 2"));
    }


    @Test
    void createProduct() {
        String body = """
                {
                  "name": "Product 3",
                  "description": "Third product",
                  "price": 74.99,
                  "stock": 20,
                  "category": "OTHER"
                }
                """;

        given()
            .auth().basic("admin", "pwd_admin")
            .contentType(ContentType.JSON)
            .body(body)
            .when().post(base_url)
            .then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("name", equalTo("Product 3"))
                .body("price", equalTo(74.99f))
                .extract().jsonPath().getLong("id");
    }

    @Test
    void createInvalidProduct() {
        String body = """
                {
                  "name": "",
                  "price": -10,
                  "category": "FOO"
                }
                """;

        given()
            .auth().basic("admin", "pwd_admin")
            .contentType(ContentType.JSON)
            .body(body)
            .when().post(base_url)
                .then()
                .statusCode(400)
                .body("value", notNullValue())
                .body("value", comparesEqualTo("FOO"));
    }


    @Test
    void findById() {
        given()
            .when().get(base_url +"/"+p1.id)
            .then()
                .statusCode(200)
                .body("name", comparesEqualTo("Product 1"));
    }

    @Test
    void findByIdNotFound() {
        given()
            .when().get(base_url + "/99999")
            .then()
                .statusCode(404);
    }


    @Test
    void updateProduct() {
        given()
            .auth().basic("admin", "pwd_admin")
            .contentType(ContentType.JSON)
            .body("""
                  { "price": 69.99, "stock": 10 }
                  """)
            .when().patch(base_url + "/"+p1.id)
            .then()
                .statusCode(200)
                .body("price", equalTo(69.99f))
                .body("stock", equalTo(10));
    }


    @Test
    void deleteProduct() {
        given()
            .auth().basic("admin", "pwd_admin")
            .when().delete(base_url + "/"+p1.id)
            .then()
                .statusCode(204);
    }

    @Test
    void deleteProductNotFound() {
        given()
            .auth().basic("admin", "pwd_admin")
            .when().delete(base_url+ "/99999")
            .then()
                .statusCode(404);
    }

    @Test
    void deleteAdminOnly() {
        given()
                .auth().basic("user", "pwd_user")
                .when().delete(base_url + "/"+p2.id)
                .then()
                .statusCode(403);  // ← Forbidden
    }

    @Test
    void unauthorizedDelete() {
        given()
                .when().delete(base_url + "/"+p2.id)
                .then()
                .statusCode(401);  // ← Unauthorized
    }
}