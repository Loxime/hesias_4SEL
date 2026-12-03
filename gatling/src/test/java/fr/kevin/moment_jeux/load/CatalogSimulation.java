package fr.kevin.moment_jeux.load;

import io.gatling.javaapi.core.Simulation;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

public class CatalogSimulation extends Simulation {
    private static final String BASE_URL = System.getenv().getOrDefault("BASE_URL", "http://localhost:8081");
    private static final int USERS = positiveInteger("GATLING_USERS", 5);
    private static final int RAMP_SECONDS = positiveInteger("GATLING_RAMP_SECONDS", 10);
    private static final int MAX_P95_MS = positiveInteger("GATLING_MAX_P95_MS", 5000);

    private static int positiveInteger(String name, int defaultValue) {
        int value = Integer.parseInt(System.getenv().getOrDefault(name, Integer.toString(defaultValue)));
        if (value <= 0) {
            throw new IllegalArgumentException(name + " must be a positive integer");
        }
        return value;
    }

    {
        var protocol = http.baseUrl(BASE_URL).acceptHeader("text/html,application/json");
        var browsing = scenario("Authenticated catalog browsing")
            .exec(http("Registration form").get("/inscription")
                .check(status().is(200), substring("Créer son compte").exists()))
            .exec(http("Protected catalog redirects to login").get("/jeu").disableFollowRedirect()
                .check(status().is(302), headerRegex("Location", ".*/login$").exists()))
            .exec(http("Login form").get("/login")
                .check(status().is(200), css("input[name='_csrf']", "value").saveAs("csrf")))
            .exitHereIfFailed()
            .exec(http("Invalid login").post("/login")
                .formParam("username", "jacklynhyde")
                .formParam("password", "wrong-password")
                .formParam("_csrf", "#{csrf}")
                .check(status().is(200), currentLocationRegex(".*/login\\?error.*").exists()))
            .exitHereIfFailed()
            .exec(http("Login form after error").get("/login")
                .check(status().is(200), css("input[name='_csrf']", "value").saveAs("csrf")))
            .exitHereIfFailed()
            .exec(http("Login").post("/login")
                .formParam("username", "jacklynhyde")
                .formParam("password", "123")
                .formParam("_csrf", "#{csrf}")
                .check(status().is(200), currentLocationRegex(".*/$").exists(), substring("Les jeux").exists()))
            .exitHereIfFailed()
            .pause(1)
            .exec(http("Catalog").get("/jeu")
                .check(status().is(200), currentLocationRegex(".*/jeu$").exists()))
            .exitHereIfFailed()
            .pause(1)
            .exec(http("Game search").get("/jeu/recherche").queryParam("q", "pokemon")
                .check(status().is(200), headerRegex("Content-Type", "application/json.*").exists(),
                    jsonPath("$[0].slug").exists()))
            .exitHereIfFailed()
            .pause(1)
            .exec(http("Filtered catalog").get("/jeu").queryParam("genre", "rpg")
                .check(status().is(200), currentLocationRegex(".*/jeu.*").exists()))
            .exec(http("Sorted catalog").get("/jeu").queryParam("sort", "name,asc")
                .check(status().is(200), substring("Les jeux").exists()))
            .exec(http("Catalog page 2").get("/jeu").queryParam("page", "2")
                .check(status().is(200), substring("Les jeux").exists()))
            .exec(http("Empty search").get("/jeu/recherche").queryParam("q", "no-such-game-9081726")
                .check(status().is(200), bodyString().is("[]")))
            .pause(1)
            .exec(http("Game details").get("/jeu/pokemon--violet")
                .check(status().is(200), currentLocationRegex(".*/jeu/pokemon--violet$").exists(),
                    substring("Pokémon").exists()));

        setUp(browsing.injectOpen(rampUsers(USERS).during(RAMP_SECONDS)))
            .protocols(protocol)
            .assertions(global().failedRequests().count().is(0L),
                global().responseTime().percentile(95.0).lte(MAX_P95_MS));
    }
}
