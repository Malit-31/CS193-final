package mealplanner;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Scanner;

public final class MenuClient {
    private static final URI ENDPOINT =
            URI.create("https://api.hfs.purdue.edu/menus/v3/GraphQL");
    private static final String MENU_QUERY = """
            query getLocationMenu($name: String!, $date: Date!) {
              diningCourtByName(name: $name) {
                name
                dailyMenu(date: $date) {
                  notes
                  meals {
                    endTime
                    startTime
                    notes
                    name
                    status
                    stations {
                      iconUrl
                      id
                      name
                      notes
                      items {
                        specialName
                        itemMenuId
                        hasComponents
                        item {
                          isNutritionReady
                          itemId
                          name
                          nutritionFacts {
                            name
                            label
                            value
                          }
                          traits {
                            name
                            svgIcon
                            svgIconWithoutBackground
                          }
                        }
                      }
                    }
                  }
                }
              }
            }
            """;

    // stop instances of this static utility class
    private MenuClient() {
    }

    // gets the raw menu JSON for wtv court and date.
    public static String fetchMenuRawJson(String diningCourt, String date)
            throws IOException, InterruptedException {
        JsonObject variables = new JsonObject();
        variables.addProperty("name", diningCourt);
        variables.addProperty("date", date);

        JsonObject payload = new JsonObject();
        payload.addProperty("operationName", "getLocationMenu");
        payload.add("variables", variables);
        payload.addProperty("query", MENU_QUERY);

        Gson gson = new Gson();
        String requestBody = gson.toJson(payload);

        HttpRequest.Builder requestBuilder = HttpRequest.newBuilder(ENDPOINT);
        requestBuilder.header("Content-Type", "application/json");
        requestBuilder.header("Accept", "application/json");
        requestBuilder.POST(HttpRequest.BodyPublishers.ofString(requestBody));
        HttpRequest request = requestBuilder.build();

        HttpClient client = HttpClient.newHttpClient();
        HttpResponse<String> response = client.send(
                request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IOException("Purdue API returned HTTP " + response.statusCode()
                    + ": " + response.body());
        }
        return response.body();
    }

    // gets the menu + prints the raw json
    public static void main(String[] args) throws IOException, InterruptedException {
        if (args.length != 2 || args[0].isBlank() || args[1].isBlank()) {
            System.err.println("Usage: MenuClient <dining-court> <yyyy-MM-dd>");
            System.exit(2);
            return;
        }
        Scanner scanner = new Scanner(System.in);
        System.out.print("Are you vegetarian? (yes/no): ");
        System.out.flush();
        String vegetarianAnswer = scanner.nextLine();
        boolean vegetarianOnly = false;
        if (vegetarianAnswer.equalsIgnoreCase("yes")) {
            vegetarianOnly = true;
        }

        String menuJson = fetchMenuRawJson(args[0], args[1]);
        System.out.print(VegetarianMenuFilter.filter(menuJson, vegetarianOnly));
    }
}