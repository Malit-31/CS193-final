# Purdue Dining Menu Viewer

A Java command-line app that fetches a Purdue dining court's menu and prints lunch and dinner items with calories and protein, while also choosing what items to eat for user's calories/protein.

## The Problem

Students currently have to check dining menus and nutrition details item by item. This project aims to make that information easier to browse, with a vegetarian-only option and nutrition details displayed alongside each item, while also selecting the best options for the student for what they should eat.

## How It Works

The app asks whether you are vegetarian, records planned daily protein and calorie amounts, and asks how much the user actually ate after showing the menu. It reports the planned and actual amounts, calories over the calorie target, and protein short of the protein target. It then offers to append the actual intake to a local CSV history file. The menu comes from Purdue's public GraphQL API, can be filtered to items with the Vegetarian tag, and prints lunch and dinner with available nutrition facts.

The original design flowchart is in `docs/cs193 flow chart.png`; it includes profile and meal-planning steps that are not implemented in the current program.

## Tech Stack

- **Language:** Java
- **Libraries:** Gson for the GraphQL request body; JUnit 5 for tests
- **External tools:** Purdue HFS GraphQL API for menus
- **Data storage:** Optional local `nutrition-history.csv` file for dated calorie/protein intake

## Setup and Run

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
