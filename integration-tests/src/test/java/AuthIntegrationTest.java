import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.notNullValue;
public class AuthIntegrationTest {
    @BeforeAll
    static void setUp(){
        RestAssured.baseURI="http://lb-409286e5.elb.localhost.localstack.cloud:4004";
    }
    @Test
    public void shouldReturnOkWithValidToken(){
        String loginPayload="""
          {
            "email": "testuser@test.com",
            "password": "password123"
          }
        """;
        Response response = given()
                .contentType("application/json")
                .body(loginPayload)
                .post("/auth/login")
                .then()
                .statusCode(200)
                .body("token",notNullValue())
                .extract().response();
        System.out.println("Generated Token "+response.jsonPath().getString("token"));
    }
    @Test
    public void loginWithWrongEmail(){
        String loginPayload="""
          {
            "email": "wrongEmail@test.com",
            "password": "password123"
          }
        """;
        given()
                .contentType("application/json")
                .body(loginPayload)
                .post("/auth/login")
                .then()
                .statusCode(401);

    }
    @Test
    public void loginMissingPassword(){
        String loginPayload="""
          {
            "email": "testuser@test.com"
          }
        """;
        given()
                .contentType("application/json")
                .body(loginPayload)
                .post("/auth/login")
                .then()
                .statusCode(400);

    }
    @Test
    public void loginMissingEmail(){
        String loginPayload="""
          {
            "password": "password123"
          }
        """;
        given()
                .contentType("application/json")
                .body(loginPayload)
                .post("/auth/login")
                .then()
                .statusCode(500);

    }
    @Test
    public void loginEmptyBody(){
        String loginPayload="""
          {
           
          }
        """;
        given()
                .contentType("application/json")
                .body(loginPayload)
                .post("/auth/login")
                .then()
                .statusCode(500);

    }

    @Test
    public void shouldReturnUnauthorizedWithInvalidToken(){
        String loginPayload="""
          {
            "email": "invaild@test.com",
            "password": "invaild"
          }
        """;
        given()
                .contentType("application/json")
                .body(loginPayload)
                .post("/auth/login")
                .then()
                .statusCode(401);
    }

}
