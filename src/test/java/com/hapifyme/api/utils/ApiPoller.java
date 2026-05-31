package com.hapifyme.api.utils;

import static org.awaitility.Awaitility.await;
import static java.util.concurrent.TimeUnit.SECONDS;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

/**
 * Clasa utilitara pentru polling asincron cu Awaitility.
 *
 * Ce este polling-ul?
 * -> In loc sa asteptam fix X secunde (Thread.sleep - metoda proasta),
 *    verificam periodic daca conditia s-a indeplinit.
 * -> Economisim timp si evitam teste instabile (flaky tests).
 *
 * Aceasta clasa este "inima" temei tale - demonstreaza ca stii Awaitility.
 */
public class ApiPoller {

    private static final String BASE_URL = "https://test.hapifyme.com/api";

    /**
     * Asteapta ca endpoint-ul /user/retrieve_token.php sa returneze
     * un confirmation_token care NU este null.
     *
     * Cum functioneaza pas cu pas:
     * 1. Awaitility apeleaza lambada din untilAsserted() la fiecare 2 secunde.
     * 2. Daca aserțiunea (.body notNullValue) esueaza, Awaitility prinde eroarea
     *    si mai asteapta 2 secunde, apoi incearca din nou.
     * 3. Daca in 20 de secunde conditia nu se indeplineste -> ConditionTimeoutException.
     * 4. Daca conditia se indeplineste -> metoda returneaza token-ul.
     *
     * @param apiKey   Cheia API obtinuta la Register
     * @param email    Email-ul utilizatorului pentru care asteptam token-ul
     * @return         Token-ul de confirmare ca String
     */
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
