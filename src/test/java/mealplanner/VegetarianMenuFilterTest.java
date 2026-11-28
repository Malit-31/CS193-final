package mealplanner;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

class VegetarianMenuFilterTest {
    private static final String MENU_JSON = """
            {
              "data": {
                "diningCourtByName": {
                  "name": "Earhart",
                  "dailyMenu": {
                    "meals": [{
                      "name": "Lunch",
                      "stations": [{
                        "name": "Gallery",
                        "items": [
                          {"item": {"name": "Tofu Bowl", "traits": [{"name": "Vegetarian"}]}},
                          {"item": {"name": "Chicken", "traits": []}},
                          {"item": {"name": "Unlabeled", "traits": []}}
                        ]
                      }]
                    }]
                  }
                }
              }
            }
            """;

    // checks non vegetarian items are removed
    @Test
    void removesItemsWithoutVegetarianTag() {
        String filtered = VegetarianMenuFilter.filter(MENU_JSON, true);

        JsonObject response = JsonParser.parseString(filtered).getAsJsonObject();
        JsonObject data = response.getAsJsonObject("data");
        JsonObject diningCourt = data.getAsJsonObject("diningCourtByName");
        JsonObject dailyMenu = diningCourt.getAsJsonObject("dailyMenu");
        JsonArray meals = dailyMenu.getAsJsonArray("meals");
        JsonObject lunch = meals.get(0).getAsJsonObject();
        JsonArray stations = lunch.getAsJsonArray("stations");
        JsonObject station = stations.get(0).getAsJsonObject();
        JsonArray items = station.getAsJsonArray("items");

        assertEquals(1, items.size());
        assertEquals("Tofu Bowl", items.get(0).getAsJsonObject()
                .getAsJsonObject("item").get("name").getAsString());
    }

    // checks menu stays the same when restriction is off
    @Test
    void keepsAllItemsWhenVegetarianRestrictionIsOff() {
        assertEquals(MENU_JSON, VegetarianMenuFilter.filter(MENU_JSON, false));
    }
}
