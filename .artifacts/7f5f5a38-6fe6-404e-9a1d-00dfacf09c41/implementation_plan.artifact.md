# Implementation Plan - Multi-select "Assigned By" Filter

This plan details the changes required to allow users to select multiple people in the "Assigned By" filter on the filtering screen.

## Proposed Changes

### [AppViewModel.kt](file:///Users/fluffypeach/AndroidStudioProjects/internship_Project/shared/src/commonMain/kotlin/com/example/internship_project/AppViewModel.kt)

#### [MODIFY] [AppViewModel.kt](file:///Users/fluffypeach/AndroidStudioProjects/internship_Project/shared/src/commonMain/kotlin/com/example/internship_project/AppViewModel.kt)
- Update `selectedAssignedBy` to `selectedAssignedByList: List<String>`.
- Update `resetFilters()` to clear the list.
- Update `getFilteredActivities()` to match activities against any name in the `selectedAssignedByList`.

### [UIComponents.kt](file:///Users/fluffypeach/AndroidStudioProjects/internship_Project/shared/src/commonMain/kotlin/com/example/internship_project/UIComponents.kt)

#### [NEW] `FilterMultiSelectDropdownStyled`
- Create a new Composable that supports multiple selection using checkboxes within a dropdown.

#### [MODIFY] [UIComponents.kt](file:///Users/fluffypeach/AndroidStudioProjects/internship_Project/shared/src/commonMain/kotlin/com/example/internship_project/UIComponents.kt)
- Update `FilterScreen` to use `selectedAssignedByList` and the new multi-select component.
- Update `ActivityDashboard` to display chips for each selected person in the "Assigned By" filter.

### [App.kt](file:///Users/fluffypeach/AndroidStudioProjects/internship_Project/shared/src/commonMain/kotlin/com/example/internship_project/App.kt)

#### [MODIFY] [App.kt](file:///Users/fluffypeach/AndroidStudioProjects/internship_Project/shared/src/commonMain/kotlin/com/example/internship_project/App.kt)
- Update the call to `FilterScreen` to pass the list and a toggle lambda.
- Update the call to `ActivityDashboard` to pass the list and a toggle lambda.

## Verification Plan

### Automated Tests
- I will verify the logic in `AppViewModel` if there are unit tests available. (I'll check for them during execution).

### Manual Verification
1. Launch the app.
2. Go to the Filtering Screen.
3. Open the "Assigned By" dropdown.
4. Select multiple people.
5. Apply filters and verify that activities assigned by any of the selected people are shown.
6. Verify that the filter chips on the dashboard correctly reflect the multiple selections.
7. Verify that clicking a chip removes that specific person from the filter.
