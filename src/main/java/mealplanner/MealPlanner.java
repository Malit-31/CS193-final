package mealplanner;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public final class MealPlanner {
    private static final double EPSILON = 1e-9;

    // stops this class from being made into an object
    private MealPlanner() {
    }

    // splits daily targets and plans lunch and dinner
    public static String createPlan(
            String menuJson, String diningCourt, double dailyProtein, double dailyCalories) {
        JsonObject response = requireObject(JsonParser.parseString(menuJson), "response");
        JsonObject data = requireObject(response.get("data"), "data");
        JsonElement courtValue = data.get("diningCourtByName");
        if (courtValue == null || courtValue.isJsonNull()) {
            return "No menu found for dining court: " + diningCourt + System.lineSeparator();
        }

        JsonObject court = requireObject(courtValue, "data.diningCourtByName");
        JsonElement dailyMenuValue = court.get("dailyMenu");
        if (dailyMenuValue == null || dailyMenuValue.isJsonNull()) {
            return "No menu posted for " + diningCourt + "." + System.lineSeparator();
        }

        double proteinPerMeal = dailyProtein / 2;
        double caloriesPerMeal = dailyCalories / 2;
        StringBuilder output = new StringBuilder();

        JsonObject dailyMenu = requireObject(dailyMenuValue, "dailyMenu");
        JsonArray meals = requireArray(dailyMenu.get("meals"), "dailyMenu.meals");
        for (JsonElement mealValue : meals) {
            JsonObject meal = requireObject(mealValue, "meal");
            JsonElement nameValue = meal.get("name");
            if (nameValue == null || !nameValue.isJsonPrimitive()) {
                continue;
            }
            String mealName = nameValue.getAsString();
            if (!mealName.equalsIgnoreCase("Lunch") && !mealName.equalsIgnoreCase("Dinner")) {
                continue;
            }

            appendMealPlan(meal, proteinPerMeal, caloriesPerMeal, output);
        }
        return output.toString();
    }

    // chooses one high-protein-per-calorie item and repeats servings within the calorie limit
    private static void appendMealPlan(
            JsonObject meal,
            double proteinTarget,
            double calorieTarget,
            StringBuilder output) {
        List<MenuFood> foods = new ArrayList<>();
        JsonElement stationsValue = meal.get("stations");
        if (stationsValue != null && stationsValue.isJsonArray()) {
            for (JsonElement stationValue : stationsValue.getAsJsonArray()) {
                if (!stationValue.isJsonObject()) {
                    continue;
                }
                JsonObject station = stationValue.getAsJsonObject();
                String stationName = "Station";
                if (station.has("name") && station.get("name").isJsonPrimitive()) {
                    stationName = station.get("name").getAsString();
                }
                JsonElement itemsValue = station.get("items");
                if (itemsValue == null || !itemsValue.isJsonArray()) {
                    continue;
                }
                for (JsonElement entryValue : itemsValue.getAsJsonArray()) {
                    MenuFood food = readFood(entryValue, stationName);
                    if (food != null) {
                        foods.add(food);
                    }
                }
            }
        }
        foods.sort(Comparator.comparingDouble(MenuFood::proteinPerCalorie).reversed());

        for (MenuFood food : foods) {
            int servingsNeeded = (int) Math.min(
                    Integer.MAX_VALUE, Math.ceil(proteinTarget / food.proteinPerServing()));
            int servingsAffordable;
            if (food.caloriesPerServing() == 0) {
                servingsAffordable = Integer.MAX_VALUE;
            } else {
                servingsAffordable = (int) Math.min(
                        Integer.MAX_VALUE,
                        Math.floor((calorieTarget + EPSILON) / food.caloriesPerServing()));
            }
            int servings = Math.min(servingsNeeded, servingsAffordable);
            if (servings <= 0) {
                continue;
            }

            output.append("  ")
                    .append(servings)
                    .append(" serving(s) of ")
                    .append(food.name())
                    .append(" [")
                    .append(food.stationName())
                    .append("] - ")
                    .append(formatAmount(food.caloriesPerServing()))
                    .append(" kcal and ")
                    .append(formatAmount(food.proteinPerServing()))
                    .append(" g protein per serving")
                    .append(System.lineSeparator());
            break;
        }
    }

    // reads an item name and its usable nutrition
    private static MenuFood readFood(JsonElement entryValue, String stationName) {
        if (entryValue == null || !entryValue.isJsonObject()) {
            return null;
        }
        JsonObject entry = entryValue.getAsJsonObject();
        JsonElement itemValue = entry.get("item");
        if (itemValue == null || !itemValue.isJsonObject()) {
            return null;
        }

        JsonObject item = itemValue.getAsJsonObject();
        Nutrition nutrition = readNutrition(item.get("nutritionFacts"));
        if (nutrition == null || nutrition.protein() <= 0) {
            return null;
        }

        JsonElement specialName = entry.get("specialName");
        String name = null;
        if (specialName != null && specialName.isJsonPrimitive()
                && !specialName.getAsString().isBlank()) {
            name = specialName.getAsString();
        } else if (item.has("name") && item.get("name").isJsonPrimitive()) {
            name = item.get("name").getAsString();
        }
        if (name == null) {
            return null;
        }

        return new MenuFood(name, stationName, nutrition.calories(), nutrition.protein());
    }

    // gets numeric calories and protein from item facts
    private static Nutrition readNutrition(JsonElement factsValue) {
        if (factsValue == null || !factsValue.isJsonArray()) {
            return null;
        }

        Double calories = null;
        Double protein = null;
        for (JsonElement factValue : factsValue.getAsJsonArray()) {
            if (factValue == null || !factValue.isJsonObject()) {
                continue;
            }
            JsonObject fact = factValue.getAsJsonObject();
            JsonElement nameValue = fact.get("name");
            JsonElement amountValue = fact.get("value");
            if (nameValue == null || !nameValue.isJsonPrimitive()
                    || amountValue == null || !amountValue.isJsonPrimitive()
                    || !amountValue.getAsJsonPrimitive().isNumber()) {
                continue;
            }

            double amount = amountValue.getAsDouble();
            if (!Double.isFinite(amount) || amount < 0) {
                continue;
            }
            String name = nameValue.getAsString();
            if (name.equalsIgnoreCase("Calories")) {
                calories = amount;
            } else if (name.equalsIgnoreCase("Protein")) {
                protein = amount;
            }
        }

        if (calories == null || protein == null) {
            return null;
        }
        return new Nutrition(calories, protein);
    }

    // makes sure the json value is an object
    private static JsonObject requireObject(JsonElement element, String path) {
        if (element == null || !element.isJsonObject()) {
            throw new IllegalArgumentException("Expected an object at " + path);
        }
        return element.getAsJsonObject();
    }

    // makes sure the json value is an array
    private static JsonArray requireArray(JsonElement element, String path) {
        if (element == null || !element.isJsonArray()) {
            throw new IllegalArgumentException("Expected an array at " + path);
        }
        return element.getAsJsonArray();
    }

    // formats a nutrition amount to one decimal
    private static String formatAmount(double amount) {
        return String.format(Locale.ROOT, "%.1f", amount);
    }

    private record Nutrition(double calories, double protein) {
    }

    private record MenuFood(
            String name, String stationName, double caloriesPerServing, double proteinPerServing) {
        // ranks items by protein per calorie
        double proteinPerCalorie() {
            if (caloriesPerServing == 0) {
                return Double.POSITIVE_INFINITY;
            }
            return proteinPerServing / caloriesPerServing;
        }
    }
}
