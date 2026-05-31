package com.hapifyme.api.tests;

import com.hapifyme.api.models.RegisterRequest;
import com.hapifyme.api.models.UpdateProfileRequest;
import com.hapifyme.api.utils.ApiPoller;
import com.hapifyme.api.utils.DataGenerator;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

/**
 * Test End-to-End (E2E) pentru ciclul de viata al unui utilizator pe hapifyMe.
 *
 * Ordinea testelor este importanta! TestNG le ruleaza in ordinea in care sunt declarate
 * datorita atributului priority si a dependentelor (dependsOnMethods).
 *
 * Fluxul complet:
 *  1. Register       -> cream un user nou cu email unic
 *  2. Awaitility     -> asteptam generarea confirmation_token
 *  3. Confirm Email  -> activam contul
 *  4. Login          -> obtinem Bearer Token
 *  5. Read Profile   -> verificam datele
 *  6. Update Profile -> modificam numele
 *  7. Delete         -> stergem userul
 *  8. Negative Check -> verificam ca userul nu mai exista
 */
public class UserLifecycleTest {

    // Constante - URL-ul de baza al API-ului
    private static final String BASE_URL = "https://test.hapifyme.com/api";

    // -----------------------------------------------------------------------
    // Variabile de stare - se populeaza pe parcursul testelor
    // Sunt necesare deoarece testele depind unele de altele:
    // Login are nevoie de email-ul si parola create la Register.
    // -----------------------------------------------------------------------
    private String email;
    private String username;
    private String apiKey;       // Obtinut la Register, folosit la retrieve_token
    private String userId;       // Obtinut la Register
    private String confirmToken; // Obtinut cu Awaitility
    private String bearerToken;  // Obtinut la Login, folosit la Update/Delete

    /**
     * BeforeClass ruleaza O SINGURA DATA inainte de toate testele din aceasta clasa.
     * Configuram REST Assured sa stie URL-ul de baza, astfel nu trebuie sa-l repetam.
     */
    @BeforeClass
    public void setUp() {
        baseURI = BASE_URL;
        System.out.println("=== Incepem testul E2E UserLifecycle ===");
    }

    // =========================================================================
    // TEST 1: REGISTER - Cream un utilizator nou
    // =========================================================================
    @Test(priority = 1)
    public void test01_Register() {
        System.out.println("\n--- PASUL 1: Register ---");

        // Generam date unice pentru a evita conflicte cu rulari anterioare
        email    = DataGenerator.generateUniqueEmail();
        username = DataGenerator.generateUniqueUsername();

        System.out.println("Email generat: " + email);
        System.out.println("Username generat: " + username);

        // Cream obiectul POJO cu datele utilizatorului
        // Jackson il va converti automat in JSON cand trimitem requestul
        RegisterRequest registerBody = new RegisterRequest(
                DataGenerator.FIRST_NAME,
                DataGenerator.LAST_NAME,
                username,
                email,
                DataGenerator.PASSWORD
        );

        // Trimitem cererea POST /user/register.php
        Response response = given()
                .contentType(ContentType.JSON)   // Ii spunem API-ului ca trimitem JSON
                .body(registerBody)              // Corpul requestului (Jackson il serializeaza)
                .when()
                .post("/user/register.php")
                .then()
                .statusCode(201)                 // Asteptam "201 Created"
                .body("status", equalTo("success"))
                .extract().response();           // Extragem raspunsul complet

        // Extragem api_key si user_id din raspuns - ne vor trebui mai tarziu
        apiKey = response.path("api_key");
        userId = response.path("user_id").toString();

        System.out.println("Register OK! api_key: " + apiKey + ", user_id: " + userId);

        // Verificam ca am extras datele corect
        assert apiKey  != null && !apiKey.isEmpty()  : "api_key nu a fost returnat!";
        assert userId  != null && !userId.isEmpty()  : "user_id nu a fost returnat!";
    }

    // =========================================================================
    // TEST 2: AWAITILITY - Asteptam generarea token-ului de confirmare
    // =========================================================================
    @Test(priority = 2, dependsOnMethods = "test01_Register")
    public void test02_WaitForConfirmationToken() {
        System.out.println("\n--- PASUL 2: Awaitility - Astept token-ul de confirmare ---");
        System.out.println("Aceasta este partea ASINCROANA: API-ul genereaza token-ul in fundal.");
        System.out.println("Fara Awaitility, ar trebui sa facem Thread.sleep(10000) si speram...");

        // ApiPoller foloseste Awaitility pentru a verifica periodic endpoint-ul
        // pana cand confirmation_token nu mai este null
        confirmToken = ApiPoller.waitForConfirmationToken(apiKey, email);

        System.out.println("Token de confirmare primit: " + confirmToken);
        assert confirmToken != null && !confirmToken.isEmpty() : "Token-ul de confirmare este null!";
    }

    // =========================================================================
    // TEST 3: CONFIRM EMAIL - Activam contul cu token-ul
    // =========================================================================
    @Test(priority = 3, dependsOnMethods = "test02_WaitForConfirmationToken")
    public void test03_ConfirmEmail() {
        System.out.println("\n--- PASUL 3: Confirmare Email ---");

        given()
                .queryParam("token", confirmToken)
                .when()
                .get("/user/confirm_email.php")
                .then()
                .statusCode(200)
                .body("status", equalTo("success"));

        System.out.println("Cont confirmat cu succes!");
    }

    // =========================================================================
    // TEST 4: LOGIN - Ne autentificam si obtinem Bearer Token
    // =========================================================================
    @Test(priority = 4, dependsOnMethods = "test03_ConfirmEmail")
    public void test04_Login() {
        System.out.println("\n--- PASUL 4: Login ---");

        // Trimitem credentialele ca form parameters (nu JSON, conform documentatiei)
        Response response = given()
                .contentType(ContentType.URLENC) // application/x-www-form-urlencoded
                .formParam("username_or_email", email)
                .formParam("password", DataGenerator.PASSWORD)
                .when()
                .post("/user/login.php")
                .then()
                .statusCode(200)
                .body("status", equalTo("success"))
                .extract().response();

        bearerToken = response.path("token");

        System.out.println("Login OK! Bearer Token: " + bearerToken);
        assert bearerToken != null && !bearerToken.isEmpty() : "Bearer Token nu a fost returnat!";
    }

    // =========================================================================
    // TEST 5: READ PROFILE - Verificam ca datele sunt corecte
    // =========================================================================
    @Test(priority = 5, dependsOnMethods = "test04_Login")
    public void test05_ReadProfile() {
        System.out.println("\n--- PASUL 5: Read Profile ---");

        given()
                .header("Authorization", apiKey) // Folosim api_key pentru autentificare
                .when()
                .get("/user/get_profile.php")
                .then()
                .statusCode(200)
                .body("status", equalTo("success"))
                // Verificam ca datele returnate sunt cele pe care le-am trimis la Register
                .body("email",      equalTo(email))
                .body("first_name", equalTo(DataGenerator.FIRST_NAME))
                .body("last_name",  equalTo(DataGenerator.LAST_NAME));

        System.out.println("Profilul verificat! Email, first_name si last_name sunt corecte.");
    }

    // =========================================================================
    // TEST 6: UPDATE PROFILE - Modificam numele
    // =========================================================================
    @Test(priority = 6, dependsOnMethods = "test05_ReadProfile")
    public void test06_UpdateProfile() {
        System.out.println("\n--- PASUL 6: Update Profile ---");

        UpdateProfileRequest updateBody = new UpdateProfileRequest(
                DataGenerator.UPDATED_FIRST_NAME,
                DataGenerator.UPDATED_LAST_NAME
        );

        given()
                .header("Authorization", "Bearer " + bearerToken)
                .contentType(ContentType.JSON)
                .body(updateBody)
                .when()
                .put("/user/update_profile.php")
                .then()
                .statusCode(200)
                .body("status", equalTo("success"));

        System.out.println("Profil actualizat! Noul nume: "
                + DataGenerator.UPDATED_FIRST_NAME + " " + DataGenerator.UPDATED_LAST_NAME);
    }

    // =========================================================================
    // TEST 7: DELETE - Stergem utilizatorul (curatenie la final de test)
    // =========================================================================
    @Test(priority = 7, dependsOnMethods = "test06_UpdateProfile")
    public void test07_DeleteProfile() {
        System.out.println("\n--- PASUL 7: Delete Profile ---");

        given()
                .header("Authorization", "Bearer " + bearerToken)
                .when()
                .delete("/user/delete_profile.php")
                .then()
                .statusCode(200)
                .body("status", equalTo("success"));

        System.out.println("Utilizatorul a fost sters cu succes!");
    }

    // =========================================================================
    // TEST 8: NEGATIVE CHECK - Verificam ca userul nu mai exista (401 sau 404)
    // =========================================================================
    @Test(priority = 8, dependsOnMethods = "test07_DeleteProfile")
    public void test08_NegativeCheck_ProfileShouldNotExist() {
        System.out.println("\n--- PASUL 8: Negative Check ---");
        System.out.println("Ne asteptam la 401 sau 404 - userul nu mai trebuie sa existe.");

        int statusCode = given()
                .header("Authorization", apiKey)
                .when()
                .get("/user/get_profile.php")
                .then()
                .extract().statusCode();

        // Acceptam 401 (Unauthorized) sau 404 (Not Found) - ambele confirma stergerea
        assert statusCode == 401 || statusCode == 404
                : "Userul inca exista! Status code primit: " + statusCode;

        System.out.println("Negative check trecut! Status code primit: " + statusCode
                + " -> Userul a fost sters corect.");
        System.out.println("\n=== TEST E2E COMPLET CU SUCCES! ===");
    }
}
