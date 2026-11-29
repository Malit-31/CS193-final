package mealplanner;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Scanner;

public class MenuPreferences {
    // asks preferences, plans meals, compares intake, and saves it
    public static void main(String[] args) throws IOException, InterruptedException {
        if (args.length > 2) {
            System.err.println("Usage: MenuPreferences [dining-court] [yyyy-MM-dd]");
            System.exit(2);
            return;
        }

        String diningCourt = "Earhart";
        if (args.length > 0) {
            diningCourt = args[0];
        }
        String date = LocalDate.now(
                ZoneId.of("America/Indiana/Indianapolis")).toString();
        if (args.length > 1) {
            date = args[1];
        }
        Scanner scanner = new Scanner(System.in);

        System.out.print("Are you vegetarian? (yes/no): ");
        String vegetarianInput = scanner.nextLine();
        boolean vegetarian = false;
        if (vegetarianInput.equalsIgnoreCase("yes")) {
            vegetarian = true;
        }

        System.out.print("How many grams of protein do you eat per day? ");
        double protein = scanner.nextDouble();

        System.out.print("How many calories do you eat per day? ");
        double calories = scanner.nextDouble();

        System.out.println("Fetching " + diningCourt + " menu for " + date + "...");
        String menuJson = MenuClient.fetchMenuRawJson(diningCourt, date);
        String filteredMenu = VegetarianMenuFilter.filter(menuJson, vegetarian);
        System.out.print(MealPlanner.createPlan(
                filteredMenu, diningCourt, protein, calories));

        System.out.print("How many grams of protein have you actually eaten today? ");
        double actualProtein = scanner.nextDouble();

        System.out.print("How many calories have you actually eaten today? ");
        double actualCalories = scanner.nextDouble();

        String vegetarianAnswer = "no";
        if (vegetarian) {
            vegetarianAnswer = "yes";
        }
        System.out.println("Vegetarian: " + vegetarianAnswer);
        System.out.println("Planned: " + calories + " calories, " + protein + " g protein");
        System.out.println("Actually eaten: " + actualCalories + " calories, "
                + actualProtein + " g protein");
        NutritionComparison comparison = NutritionComparison.compare(
                protein, calories, actualProtein, actualCalories);
        System.out.println("Calories over planned: " + comparison.caloriesOver() + " kcal");
        System.out.println("Protein under planned: " + comparison.proteinUnder() + " g");

        System.out.print("Save today's intake to nutrition-history.csv? (yes/no): ");
        String saveAnswer = scanner.next();
        if (saveAnswer.equalsIgnoreCase("yes")) {
            Path historyFile = Paths.get("nutrition-history.csv");
            LocalDate today = LocalDate.now(ZoneId.of("America/Indiana/Indianapolis"));
            saveDailyIntake(historyFile, today, actualCalories, actualProtein);
            System.out.println("Saved today's intake to " + historyFile);
        }
    }
    
    // adds dated calorie and protein totals to CSV.
    static void saveDailyIntake(Path historyFile, LocalDate date, double calories, double protein)
            throws IOException {
        boolean writeHeader = false;
        if (!Files.exists(historyFile)) {
            writeHeader = true;
        } else if (Files.size(historyFile) == 0) {
            writeHeader = true;
        }

        String header = "";
        if (writeHeader) {
            header = "date,calories_eaten_kcal,protein_eaten_g" + System.lineSeparator();
        }
        String entry = date + "," + calories + "," + protein + System.lineSeparator();
        Files.writeString(historyFile, header + entry, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }
}
