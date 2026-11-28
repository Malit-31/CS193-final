package mealplanner;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class NutritionHistoryTest {
    @TempDir
    Path tempDirectory;

    // checks csv header and daily entries get appended
    @Test
    void createsCsvWithHeaderAndAppendsDailyIntake() throws Exception {
        Path historyFile = tempDirectory.resolve("nutrition-history.csv");

        MenuPreferences.saveDailyIntake(
                historyFile, LocalDate.of(2026, 11, 28), 2200, 80);
        MenuPreferences.saveDailyIntake(
                historyFile, LocalDate.of(2026, 11, 29), 1900, 105);

        List<String> expectedRows = new ArrayList<>();
        expectedRows.add("date,calories_eaten_kcal,protein_eaten_g");
        expectedRows.add("2026-11-28,2200.0,80.0");
        expectedRows.add("2026-11-29,1900.0,105.0");

        List<String> actualRows = Files.readAllLines(historyFile);
        assertEquals(expectedRows, actualRows);
    }
}
