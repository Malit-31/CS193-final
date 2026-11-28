package mealplanner;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class NutritionComparisonTest {
    @Test
    void reportsCaloriesOverAndProteinUnderTargets() {
        NutritionComparison result = NutritionComparison.compare(100, 2000, 80, 2200);

        assertEquals(200, result.caloriesOver());
        assertEquals(20, result.proteinUnder());
    }

    @Test
    void reportsZeroWhenCaloriesAndProteinMeetOrBeatTargets() {
        NutritionComparison result = NutritionComparison.compare(100, 2000, 120, 1800);

        assertEquals(0, result.caloriesOver());
        assertEquals(0, result.proteinUnder());
    }
}
