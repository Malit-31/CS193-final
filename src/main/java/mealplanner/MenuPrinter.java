package mealplanner;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.Locale;

public final class MenuPrinter {
    // stops this class from being made into an object
    private MenuPrinter() {
    }

    // formats lunch and dinner items into text
    public static String formatFoodItems(String menuJson) {
        JsonObject response = JsonParser.parseString(menuJson).getAsJsonObject();
        JsonObject data = response.getAsJsonObject("data");
        JsonObject court = data.getAsJsonObject("diningCourtByName");
        JsonObject dailyMenu = court.getAsJsonObject("dailyMenu");
        JsonArray meals = dailyMenu.getAsJsonArray("meals");
        String output = "";

        for (JsonElement mealValue : meals) {
            JsonObject meal = mealValue.getAsJsonObject();
            String mealName = meal.get("name").getAsString();
            if (!mealName.equalsIgnoreCase("Lunch") && !mealName.equalsIgnoreCase("Dinner")) {
                continue;
            }
            JsonArray stations = meal.getAsJsonArray("stations");
            for (JsonElement stationValue : stations) {
                JsonObject station = stationValue.getAsJsonObject();
                String stationName = station.get("name").getAsString();
                JsonArray items = station.getAsJsonArray("items");
                for (JsonElement itemValue : items) {
                    JsonObject entry = itemValue.getAsJsonObject();
                    JsonObject item = entry.getAsJsonObject("item");
                    JsonElement specialName = entry.get("specialName");
                    String itemName;
                    if (specialName != null && !specialName.isJsonNull()
                            && !specialName.getAsString().isBlank()) {
                        itemName = specialName.getAsString();
                    } else {
                        itemName = item.get("name").getAsString();
                    }
                    output = output + mealName;
                    output = output + " - ";
                    output = output + stationName;
                    output = output + ": ";
                    output = output + itemName;
                    output = output + " (";
                    output = output + formatNutrition(item);
                    output = output + ")";
                    output = output + System.lineSeparator();
                }
            }
        }

        if (output.isEmpty()) {
            return "No menu items found." + System.lineSeparator();
        }
        return output;
    }

    // gets calories, protein and serving size
    private static String formatNutrition(JsonObject item) {
        JsonElement factsValue = item.get("nutritionFacts");
        if (factsValue == null || !factsValue.isJsonArray()) {
            return "Calories: unavailable, Protein: unavailable";
        }

        String calories = "unavailable";
        String protein = "unavailable";
        String servingSize = null;
        for (JsonElement factValue : factsValue.getAsJsonArray()) {
            JsonObject fact = factValue.getAsJsonObject();
            String name = fact.get("name").getAsString();
            JsonElement value = fact.get("value");
            if (name.equalsIgnoreCase("Calories") && value != null && value.isJsonPrimitive()) {
                calories = formatAmount(value.getAsDouble()) + " kcal";
            } else if (name.equalsIgnoreCase("Protein")
                    && value != null && value.isJsonPrimitive()) {
                protein = formatAmount(value.getAsDouble()) + " g";
            } else if (name.equalsIgnoreCase("Serving Size")) {
                JsonElement label = fact.get("label");
                if (label != null && label.isJsonPrimitive() && !label.getAsString().isBlank()) {
                    servingSize = label.getAsString();
                }
            }
        }

        String nutrition = "Calories: " + calories + ", Protein: " + protein;
        if (servingSize == null) {
            return nutrition;
        }
        return nutrition + " per " + servingSize;
    }

    // rounds nutrition numbers to one decimal
    private static String formatAmount(double amount) {
        return String.format(Locale.ROOT, "%.1f", amount);
    }
}
