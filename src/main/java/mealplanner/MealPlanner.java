package mealplanner;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class MealPlanner {
    // a tiny value used to allow for rounding differences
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
        String output = "";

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

            String mealPlan = getMealPlan(
                    meal, proteinPerMeal, caloriesPerMeal);
            output = output + mealPlan;
        }
        return output;
    }

    // chooses one high-protein-per-calorie item and repeats servings within the calorie limit
    private static String getMealPlan(
            JsonObject meal,
            double proteinTarget,
            double calorieTarget) {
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
        // puts the highest protein-per-calorie foods first
        for (int i = 0; i < foods.size() - 1; i++) {
            for (int j = 0; j < foods.size() - 1 - i; j++) {
                double currentRatio = foods.get(j).getProteinPerCalorie();
                double nextRatio = foods.get(j + 1).getProteinPerCalorie();
                if (currentRatio < nextRatio) {
                    MenuFood temporaryFood = foods.get(j);
                    foods.set(j, foods.get(j + 1));
                    foods.set(j + 1, temporaryFood);
                }
            }
        }

        for (MenuFood food : foods) {
            double servingsNeededNumber =
                    Math.ceil(proteinTarget / food.getProteinPerServing());
            int servingsNeeded;
            if (servingsNeededNumber > Integer.MAX_VALUE) {
                servingsNeeded = Integer.MAX_VALUE;
            } else {
                servingsNeeded = (int) servingsNeededNumber;
            }

            int servingsAffordable;
            if (food.getCaloriesPerServing() == 0) {
                servingsAffordable = Integer.MAX_VALUE;
            } else {
                double servingsAffordableNumber = Math.floor(
                        (calorieTarget + EPSILON) / food.getCaloriesPerServing());
                if (servingsAffordableNumber > Integer.MAX_VALUE) {
                    servingsAffordable = Integer.MAX_VALUE;
                } else {
                    servingsAffordable = (int) servingsAffordableNumber;
                }
            }

            int servings = servingsNeeded;
            if (servingsAffordable < servingsNeeded) {
                servings = servingsAffordable;
            }
            if (servings <= 0) {
                continue;
            }

            String mealPlan = "  " + servings + " serving(s) of ";
            mealPlan = mealPlan + food.getName();
            mealPlan = mealPlan + " [" + food.getStationName() + "] - ";
            mealPlan = mealPlan + formatAmount(food.getCaloriesPerServing());
            mealPlan = mealPlan + " kcal and ";
            mealPlan = mealPlan + formatAmount(food.getProteinPerServing());
            mealPlan = mealPlan + " g protein per serving";
            mealPlan = mealPlan + System.lineSeparator();
            return mealPlan;
        }

        return "";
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
        if (nutrition == null || nutrition.getProtein() <= 0) {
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

        return new MenuFood(
                name, stationName, nutrition.getCalories(), nutrition.getProtein());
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
            if (Double.isNaN(amount) || Double.isInfinite(amount) || amount < 0) {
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

    private static class Nutrition {
        private final double calories;
        private final double protein;

        // creates a nutrition object from the calories and protein amounts
        public Nutrition(double calories, double protein) {
            this.calories = calories;
            this.protein = protein;
        }

        // gets the calories
        public double getCalories() {
            return calories;
        }

        // gets the protein
        public double getProtein() {
            return protein;
        }
    }

    private static class MenuFood {
        private final String name;
        private final String stationName;
        private final double caloriesPerServing;
        private final double proteinPerServing;

        // creates a food item with its station and nutrition information
        public MenuFood(
                String name,
                String stationName,
                double caloriesPerServing,
                double proteinPerServing) {
            this.name = name;
            this.stationName = stationName;
            this.caloriesPerServing = caloriesPerServing;
            this.proteinPerServing = proteinPerServing;
        }

        // gets the food name
        public String getName() {
            return name;
        }

        // gets the station name
        public String getStationName() {
            return stationName;
        }

        // gets the calories in one serving
        public double getCaloriesPerServing() {
            return caloriesPerServing;
        }

        // gets the protein in one serving
        public double getProteinPerServing() {
            return proteinPerServing;
        }

        // calculates the protein per calorie for ranking items
        public double getProteinPerCalorie() {
            if (caloriesPerServing == 0) {
                return Double.POSITIVE_INFINITY;
            }
            return proteinPerServing / caloriesPerServing;
        }
    }
}
