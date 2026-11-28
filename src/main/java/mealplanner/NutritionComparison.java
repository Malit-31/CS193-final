package mealplanner;

public final class NutritionComparison {
    private final double caloriesOver;
    private final double proteinUnder;

    // creates a result with the calorie overage and protein shortfall
    public NutritionComparison(double caloriesOver, double proteinUnder) {
        this.caloriesOver = caloriesOver;
        this.proteinUnder = proteinUnder;
    }

    // compares actual intake with planned daily amounts
    public static NutritionComparison compare(
            double plannedProtein,
            double plannedCalories,
            double actualProtein,
            double actualCalories) {
        double caloriesOver = Math.max(actualCalories - plannedCalories, 0);
        double proteinUnder = Math.max(plannedProtein - actualProtein, 0);

        return new NutritionComparison(caloriesOver, proteinUnder);
    }

    // gets the calories above the planned amount
    public double caloriesOver() {
        return caloriesOver;
    }

    // gets the protein below the planned amount
    public double proteinUnder() {
        return proteinUnder;
    }
}
