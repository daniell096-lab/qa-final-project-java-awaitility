package com.hapifyme.api.utils;

import static org.awaitility.Awaitility.await;
import static java.util.concurrent.TimeUnit.SECONDS;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class ApiPoller {

    private static final String BASE_URL = "https://apps.qualiadept.eu/hapifyme/api";

    public static String waitForConfirmationToken(String apiKey, String email) {
        System.out.println("[ApiPoller] Astept generarea token-ului pentru: " + email);

        // Referinta in care vom stoca token-ul cand il gasim
        final String[] tokenHolder = {null};

        await()
                .alias("Asteptare confirmation_token pentru " + email) // Mesaj clar la eroare
                .atMost(20, SECONDS)      // Renuntam dupa 20 secunde
                .pollDelay(2, SECONDS)    // Asteptam 2s inainte de prima verificare
                .pollInterval(2, SECONDS) // Verificam la fiecare 2 secunde
                .ignoreExceptions()       // Ignoram exceptiile temporare (ex: 404 inainte ca tokenul sa existe)
                .untilAsserted(() -> {
                    // Aceasta bucata de cod ruleaza la fiecare "tick" al polling-ului
                    String token = given()
                            .baseUri(BASE_URL)
                            .header("Authorization", apiKey)
                            .queryParam("username_or_email", email)
                            .when()
                            .get("/user/retrieve_token.php")
                            .then()
                            .statusCode(200)
                            .body("status", equalTo("success"))
                            .body("confirmation_token", notNullValue()) // Conditia critica!
                            .extract()
                            .path("confirmation_token"); // Extragem token-ul

                    tokenHolder[0] = token;
                    System.out.println("[ApiPoller] Token gasit: " + token);
                });

        return tokenHolder[0];
    }
}
