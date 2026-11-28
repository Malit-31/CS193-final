package mealplanner;

public record NutritionComparison(double caloriesOver, double proteinUnder) {
    // compares actual intake with planned daily amounts
    public static NutritionComparison compare(
            double plannedProtein,
            double plannedCalories,
            double actualProtein,
            double actualCalories) {
        return new NutritionComparison(
                Math.max(actualCalories - plannedCalories, 0),
                Math.max(plannedProtein - actualProtein, 0));
    }
}
