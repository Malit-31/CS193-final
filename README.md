# Purdue Dining Menu Viewer

A Java command-line app that fetches a Purdue dining court's menu and prints lunch and dinner items with calories and protein.

## The Problem

Students currently have to check dining menus and nutrition details item by item. This project aims to make that information easier to browse, with a vegetarian-only option and nutrition details displayed alongside each item.

## How It Works

The app asks whether you are vegetarian, records planned daily protein and calorie amounts, and asks how much the user actually ate after showing the menu. It reports the planned and actual amounts, calories over the calorie target, and protein short of the protein target. It then offers to append the actual intake to a local CSV history file. The menu comes from Purdue's public GraphQL API, can be filtered to items with the Vegetarian tag, and prints lunch and dinner with available nutrition facts.

The original design flowchart is in `docs/cs193 flow chart.png`; it includes profile and meal-planning steps that are not implemented in the current program.

## Tech Stack

- **Language:** Java 17+
- **Libraries:** Gson for the GraphQL request body; JUnit 5 for tests
- **External tools:** Maven for building/testing; Purdue HFS GraphQL API for menus
- **Data storage:** Optional local `nutrition-history.csv` file for dated calorie/protein intake; menus and preferences are not saved

## Setup and Run

### Requirements

- JDK 17 or newer
- Maven 3.9 or newer
- Internet access to download Maven dependencies and call Purdue's API

### Clone and build

From PowerShell:

```powershell
git clone https://github.com/Malit-31/CS193-final.git
cd CS193-final
mvn clean test
```

### Run the menu viewer

Build the classes and set the Gson dependency on the Java classpath:

```powershell
mvn compile
$gson = "$env:USERPROFILE\.m2\repository\com\google\code\gson\gson\2.11.0\gson-2.11.0.jar"
java -cp "target\classes;$gson" mealplanner.MenuPreferences Earhart 2026-11-12
```

The dining court argument is optional and defaults to Earhart. The menu date is currently hard-coded to `2026-11-12` in `MenuPreferences.java` for testing.

### Example

Example input (the actual-intake questions appear after the menu is displayed):

```text
Are you vegetarian? (yes/no): yes
How many grams of protein do you eat per day? 100
How many calories do you eat per day? 2000
```

After the lunch and dinner menu is printed, the app asks:

```text
How many grams of protein have you actually eaten today? 80
How many calories have you actually eaten today? 2200
Save today's intake to nutrition-history.csv? (yes/no): yes
```

Example output (excerpt from the API for this date):

```text
Fetching Earhart menu for 2026-11-12...
Lunch - Granite Grill: Peppers and Onions (Calories: 30.1 kcal, Protein: 0.7 g per 2 oz Serving)
Lunch - Granite Grill: Fried Pickles (Calories: 100.0 kcal, Protein: 2.1 g per Serving)
Vegetarian: yes
Planned: 2000.0 calories, 100.0 g protein
Actually eaten: 2200.0 calories, 80.0 g protein
Calories over planned: 200.0 kcal
Protein under planned: 20.0 g
Save today's intake to nutrition-history.csv? (yes/no): yes
Saved today's intake to nutrition-history.csv
```

### Run tests

```powershell
mvn test
```

## Roadmap

- [x] Fetch a dining court's menu from Purdue's GraphQL API
- [x] Ask whether the user wants vegetarian items only
- [x] Filter items using Purdue's Vegetarian tag
- [x] Display lunch and dinner items with per-serving calories and protein
- [x] Compare actual calories and protein with planned daily amounts
- [x] Optionally save daily calorie and protein intake to CSV
- [x] Add JUnit tests for filtering and menu display
- [ ] Use entered calorie and protein targets to suggest foods and serving amounts

## Demo

Video walkthrough: _Link to be added._
