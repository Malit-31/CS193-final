# Purdue Dining Menu Viewer

A Java command-line app that fetches a Purdue dining court's menu and plans lunch and dinner servings around calorie and protein targets.

## The Problem

Students currently have to check dining menus and nutrition details item by item. This project aims to make it easier to find a lunch and dinner that meet protein goals without exceeding calorie goals, while also taking into consideration dietary restrictions.

## How It Works

The app asks whether you are vegetarian and for daily protein and calorie targets. It splits both targets evenly between lunch and dinner, ranks menu items by protein per calorie, then greedily selects whole servings without exceeding each meal's calorie budget. Then, it prints each selected item and running totals against that meal's targets. The menu comes from Purdue's public GraphQL API and can be filtered to items with the Vegetarian tag. After showing the plans, the app asks how much protein and calories you actually ate, compares that with your targets, and asks you if you want to add the intake to a local CSV history file.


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


```powershell
mvn compile
$gson = "$env:USERPROFILE\.m2\repository\com\google\code\gson\gson\2.11.0\gson-2.11.0.jar"
$today = Get-Date -Format "yyyy-MM-dd"
java -cp "target\classes;$gson" mealplanner.MenuPreferences Earhart $today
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
- [x] Split daily targets between lunch and dinner and greedily plan servings
- [x] Show meal items with running calorie and protein totals

## Demo

Video walkthrough: https://www.youtube.com/watch?v=xIZHtGS8vcY
