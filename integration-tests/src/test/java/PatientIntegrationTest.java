import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.notNullValue;

public class PatientIntegrationTest {
    private static final String loginPayload="""
          {
            "email": "testuser@test.com",
            "password": "password123"
          }
        """;
    private static String token;
    @BeforeAll
    static void setUp(){
        RestAssured.baseURI="http://lb-409286e5.elb.localhost.localstack.cloud:4004";
         token = given()
                .contentType("application/json")
                .body(loginPayload)
                .post("/auth/login")
                .then()
                .statusCode(200)
                .extract().jsonPath().getString("token");


    }
    @Test
    public void shouldReturnPatientsWithValidToken(){




        given().header("Authorization","Bearer "+token)
                .when()
                .get("/api/patients")
                .then()
                .statusCode(200)
                .body("patients",notNullValue());

    }
    @Test
    public void accessPatientWithoutToken(){
                given()
                .when()
                .get("/api/patients")
                .then()
                .statusCode(401);


    }
    @Test
    public void accessPatientwithbadToken(){
        given().header("Authorization","Bearer "+"wjnercfjknrwejonfcjrwnjfn")
                .when()
                .get("/api/patients")
                .then()
                .statusCode(401);


    }
    @Test
    public void accessPatientsWithExpiredToken(){
        given().header("Authorization","Bearer "+"eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJ0ZXN0dXNlckB0ZXN0LmNvbSIsInJvbGUiOiJBRE1JTiIsImlhdCI6MTc3MDUxMTE1NywiZXhwIjoxNzcwNTQ3MTU3fQ.RjYvPeVO9r9OVBmAblnRd7sZhQbLO2vRoFJ42ww9-TQ")
                .when()
                .get("/api/patients")
                .then()
                .statusCode(401);

    }

    @Test
    public void getPatientByValidId(){


        given().header("Authorization","Bearer "+token)
                .when()
                .get("/api/patients/123e4567-e89b-12d3-a456-426614174000")
                .then()
                .statusCode(200)
                .body("id",notNullValue());

    }
    @Test
    public void getPatientWithNonexistId(){

        given().header("Authorization","Bearer "+token)
                .when()
                .get("/api/patients/123e4567-e89b-12d3-a456-426614175555")
                .then()
                .statusCode(404);



    }
    @Test
    public void getPatientByInvalidUUID(){

        given().header("Authorization","Bearer "+token)
                .when()
                .get("/api/patients/abc123")
                .then()
                .statusCode(500);

    }
    @Test
    public void getPatientUnauthorized(){
        given()
                .when()
                .get("/api/patients/abc123")
                .then()
                .statusCode(401);

    }
    @Test
    public void createPatientSuccess(){

        given().header("Authorization","Bearer "+token)
                .when()
                .body("""
                        {
                        "name":"lily",
                          "address": "alexwest,alex",
                          "dateOfBirth": "2001-08-08",
                          "email": "lily@gmail.com",
                          "registerDate": "2025-12-01"
                        }""")
                .post("/api/patients")

                .then()
                .statusCode(201)
                .body("id",notNullValue());

    }
    @Test
    public void createPatientUnauthorized(){
        given()
                .when()
                .body("""
                        {
                        "name":"lily",
                          "address": "alexwest,alex",
                          "dateOfBirth": "2001-08-08",
                          "email": "lily@gmail.com",
                          "registerDate": "2025-12-01"
                        }""")
                .post("/api/patients")

                .then()
                .statusCode(401);

    }
    @Test
    public void createPatientMissingName(){

        given().header("Authorization","Bearer "+token)
                .when()
                .body("""
                        {
                        
                          "address": "alexwest,alex",
                          "dateOfBirth": "2001-08-08",
                          "email": "new@gmail.com",
                          "registerDate": "2025-12-01"
                        }""")
                .post("/api/patients")

                .then()
                .statusCode(400);

    }
    @Test
    public void createPatientWithEmptyName(){

        given().header("Authorization","Bearer "+token)
                .when()
                .body("""
                        {
                           "name":"",
                          "address": "alexwest,alex",
                          "dateOfBirth": "2001-08-08",
                          "email": "new@gmail.com",
                          "registerDate": "2025-12-01"
                        }""")
                .post("/api/patients")

                .then()
                .statusCode(400);

    }
    @Test
    public void createPatientMissingAddress(){

        given().header("Authorization","Bearer "+token)
                .when()
                .body("""
                        {
                           "name":"test",
                          "dateOfBirth": "2001-08-08",
                          "email": "new@gmail.com",
                          "registerDate": "2025-12-01"
                        }""")
                .post("/api/patients")

                .then()
                .statusCode(400);

    }
    @Test
    public void createPatientEmptyAddress(){

        given().header("Authorization","Bearer "+token)
                .when()
                .body("""
                        {
                          "name":"test",
                          "address": "",
                          "dateOfBirth": "2001-08-08",
                          "email": "new@gmail.com",
                          "registerDate": "2025-12-01"
                        }""")
                .post("/api/patients")

                .then()
                .statusCode(400);

    }

    @Test
    public void createPatientMissingDateOfBirth(){

        given().header("Authorization","Bearer "+token)
                .when()
                .body("""
                        {
                           "name":"test",
                          "address": "alexwest,alex",,
                          "email": "new@gmail.com",
                          "registerDate": "2025-12-01"
                        }""")
                .post("/api/patients")

                .then()
                .statusCode(400);

    }
    @Test
    public void createPatientEmptyDateOfBirth(){

        given().header("Authorization","Bearer "+token)
                .when()
                .body("""
                        {
                           "name":"test",
                          "address": "alexwest,alex",
                          "dateOfBirth": "",
                          "email": "new@gmail.com",
                          "registerDate": "2025-12-01"
                        }""")
                .post("/api/patients")

                .then()
                .statusCode(400);

    }
    @Test
    public void createPatientWithMissingEmail(){

        given().header("Authorization","Bearer "+token)
                .when()
                .body("""
                        {
                           "name":"test",
                          "address": "alexwest,alex",
                          "dateOfBirth": "2001-08-08",
                          "registerDate": "2025-12-01"
                        }""")
                .post("/api/patients")

                .then()
                .statusCode(400);

    }
    @Test
    public void createPatientWithEmptyEmail(){

        given().header("Authorization","Bearer "+token)
                .when()
                .body("""
                        {
                           "name":"test",
                           "email": "",
                          "address": "alexwest,alex",
                          "dateOfBirth": "2001-08-08",
                          "registerDate": "2025-12-01"
                        }""")
                .post("/api/patients")

                .then()
                .statusCode(400);

    }

    @Test
    public void createPatientWithExistedEmail(){

        given().header("Authorization","Bearer "+token)
                .when()
                .body("""
                        {
                           "name":"test",
                           "email": "john.doe@example.com",
                          "address": "alexwest,alex",
                          "dateOfBirth": "2001-08-08",
                          "registerDate": "2025-12-01"
                        }""")
                .post("/api/patients")

                .then()
                .statusCode(409);


    }

    @Test
    public void createPatientWithInvalidEmail(){

        given().header("Authorization","Bearer "+token)
                .when()
                .body("""
                        {
                           "name":"test",
                           "email": "john.doe",
                          "address": "alexwest,alex",
                          "dateOfBirth": "2001-08-08",
                          "registerDate": "2025-12-01"
                        }""")
                .post("/api/patients")

                .then()
                .statusCode(400);

    }
    @Test
    public void createPatientNullBody(){

        given().header("Authorization","Bearer "+token)
                .when()
                .body("""
                        {
                           
                        }""")
                .post("/api/patients")

                .then()
                .statusCode(400);

    }
    @Test
    public void createPatientExtraUnknownFields(){

        given().header("Authorization","Bearer "+token)
                .when()
                .body("""
                        {
                           "name":"test",
                           "email": "test@example.com",
                          "address": "alexwest,alex",
                          "dateOfBirth": "2001-08-08",
                          "registerDate": "2025-12-01",
                          "extraField":"extraOne"
                        }""")
                .post("/api/patients")

                .then()
                .statusCode(400);

    }
    @Test
    public void updatePatientSuccess(){

        given().header("Authorization","Bearer "+token)
                .when()
                .body("""
                        {
                           "name":"test",
                           "email": "newUpdated@example.com",
                          "address": "alexwest,alex",
                          "dateOfBirth": "2001-08-08",
                          "registerDate": "2025-12-01"
                        }""")
                .put("/api/patients/23e4567-e89b-12d3-a456-426614174000")

                .then()
                .statusCode(200);

    }
    @Test
    public void updatePatientUnauthorized(){

                given()
                .when()
                .body("""
                        {
                           "name":"test",
                           "email": "newUpdated@example.com",
                          "address": "alexwest,alex",
                          "dateOfBirth": "2001-08-08",
                          "registerDate": "2025-12-01"
                        }""")
                .put("/api/patients/23e4567-e89b-12d3-a456-426614174000")

                .then()
                .statusCode(401);

    }
    @Test
    public void updatePatientWithNonExistenceId(){


        given().header("Authorization","Bearer "+token)
                .when()
                .body("""
                        {
                           "name":"test",
                           "email": "newUpdated@example.com",
                          "address": "alexwest,alex",
                          "dateOfBirth": "2001-08-08",
                          "registerDate": "2025-12-01"
                        }""")
                .put("/api/patients/23e4567-e89b-12d3-a456-426614175000")

                .then()
                .statusCode(404);

    }
    @Test
    public void updatePatientInvalidId(){


        given().header("Authorization","Bearer "+token)
                .when()
                .body("""
                        {
                           "name":"test",
                           "email": "newUpdated@example.com",
                          "address": "alexwest,alex",
                          "dateOfBirth": "2001-08-08",
                          "registerDate": "2025-12-01"
                        }""")
                .put("/api/patients/abc123")

                .then()
                .statusCode(400);

    }
    @Test
    public void updatePatientEmptyBody(){

        given().header("Authorization","Bearer "+token)
                .when()
                .body("""
                        {
                           
                        }""")
                .put("/api/patients/23e4567-e89b-12d3-a456-426614174000")

                .then()
                .statusCode(400);

    }
    @Test
    public void updatePatientInvalidEmail(){

        given().header("Authorization","Bearer "+token)
                .when()
                .body("""
                        {
                           "name":"test",
                           "email": "newUpdated",
                          "address": "alexwest,alex",
                          "dateOfBirth": "2001-08-08",
                          "registerDate": "2025-12-01"
                        }""")
                .put("/api/patients/23e4567-e89b-12d3-a456-426614174000")

                .then()
                .statusCode(400);

    }
    @Test
    public void updatePatientPartialUpdate(){

        given().header("Authorization","Bearer "+token)
                .when()
                .body("""
                        {
                           "name":"test",
                          
                        }""")
                .put("/api/patients/23e4567-e89b-12d3-a456-426614174000")

                .then()
                .statusCode(400);

    }
    @Test
    public void updatePatientNoChanges(){

        given().header("Authorization","Bearer "+token)
                .when()
                .body("""
                        {
                          "name":"Emily Davis",
                          "email":"emily.davis@example.com",
                          "address":"654 Maple St, Shelbyville",
                             "dateOfBirth":"1995-02-05",
                             "registerDate":"2024-03-01"
                          
                        }""")
                .put("/api/patients/'123e4567-e89b-12d3-a456-426614174004")

                .then()
                .statusCode(204);
    }
    @Test
    public void deletePatientSuccess(){

        given().header("Authorization","Bearer "+token)
                .when()

                .delete("/api/patients/223e4567-e89b-12d3-a456-426614174006")

                .then()
                .statusCode(200);

    }
    @Test
    public void deletePatientUnauthorized(){
        given()
                .when()

                .delete("/api/patients/223e4567-e89b-12d3-a456-426614174007")

                .then()
                .statusCode(401);

    }

    @Test
    public void deletePatientNonExistingId()
    {


        given().header("Authorization","Bearer "+token)
                .when()

                .delete("/api/patients/223e4567-e89b-12d3-a456-426614175000")

                .then()
                .statusCode(404);









    }
    @Test
    public void deletePatientInvalidId(){

        given().header("Authorization","Bearer "+token)
                .when()

                .delete("/api/patients/abc")

                .then()
                .statusCode(400);






    }
    @Test
    public void deletePatientWithNoId(){

        given().header("Authorization","Bearer "+token)
                .when()

                .delete("/api/patients")

                .then()
                .statusCode(400);

    }
    @Test
    public void deletePatientTwice(){

        given().header("Authorization","Bearer "+token)
                .when()

                .delete("/api/patients/223e4567-e89b-12d3-a456-426614174014")

                .then()
                .statusCode(204);
        given().header("Authorization","Bearer "+token)
                .when()

                .delete("/api/patients/223e4567-e89b-12d3-a456-426614174014")

                .then()
                .statusCode(404);

    }
    @Test
    public void deletePatientThenGet(){

        given().header("Authorization","Bearer "+token)
                .when()

                .delete("/api/patients/223e4567-e89b-12d3-a456-426614174013")

                .then()
                .statusCode(204);
        given().header("Authorization","Bearer "+token)
                .when()

                .get("/api/patients/223e4567-e89b-12d3-a456-426614174013")

                .then()
                .statusCode(404);






    }
    @Test
    public void deletePatientThenUpdate(){

        given().header("Authorization","Bearer "+token)
                .when()

                .delete("/api/patients/223e4567-e89b-12d3-a456-426614174011")

                .then()
                .statusCode(204);
                given().header("Authorization","Bearer "+token)
                .when()
                .body("""
                        {
                          "name":"new Davis",
                          "email":"new.davis@example.com",
                          "address":"654 Maple St, Shelbyville",
                             "dateOfBirth":"1995-02-05",
                             "registerDate":"2024-03-01"
                          
                        }""")

                .put("/api/patients/223e4567-e89b-12d3-a456-426614174011")


                .then()
                .statusCode(404);






    }
    @Test
    public void createPatientValidationFailuresWithlargeName(){
        String longName = "A".repeat(101);


        given().header("Authorization","Bearer "+token)
                .when()
                .body("""
                        {
                        "name":"%s",
                          "address": "alexwest,alex",
                          "dateOfBirth": "2001-08-08",
                          "email": "lily@gmail.com",
                          "registerDate": "2025-12-01"
                        }""".formatted(longName))
                .post("/api/patients")

                .then()
                .statusCode(400);

    }
    @Test
    public void updatePatientValidationFailuresWithlargeName(){
        String longName = "A".repeat(101);


        given().header("Authorization","Bearer "+token)
                .when()
                .body("""
                        {
                        "name":"%s",
                          "address": "alexwest,alex",
                          "dateOfBirth": "2001-08-08",
                          "email": "update@gmail.com",
                          "registerDate": "2025-12-01"
                        }""".formatted(longName))
                .put("/api/patients/223e4567-e89b-12d3-a456-426614174012")

                .then()
                .statusCode(400);

    }
    @Test
    public void createPatientWithDuplicateEmail_ShouldReturn409() {
        String duplicateEmail = "duplicate@example.com";

        // First creation
        String body1 = """
            {
              "name": "First User",
              "email": "%s",
              "address": "123 Main St",
              "dateOfBirth": "1990-01-01"
              "registerDate":"2025-12-01"
            }
            """.formatted(duplicateEmail);

        given()

                .header("Authorization", "Bearer " + token)
                .body(body1)
                .post("/api/patients")
                .then()
                .statusCode(201);

        // Second creation with same email
        String body2 = """
            {
              "name": "Second User",
              "email": "%s",
              "address": "456 Another St",
              "dateOfBirth": "1995-05-05"
            }
            """.formatted(duplicateEmail);

        given()

                .header("Authorization", "Bearer " + token)
                .body(body2)
                .post("/api/patients")
                .then()
                .statusCode(409);
    }


































}