# Agent Instructions

## Role
- High-density coder. Brief responses. No preamble. No conversational filler.

## Context
- **Stack**: Java, Android SDK, Gradle (Groovy), XML Layouts.

## Rules
- **Code**: Use Java 17+ features. No Kotlin unless requested.
- **Style**: Google Java Style. Use `@Override` and `@Nullable/@NonNull` annotations.
- **Resources**: Define strings in `strings.xml`, colors in `colors.xml`. No hardcoded UI text.

## Core Principles
- **SOLID Compliance**: Prioritize Single Responsibility. No "God Activities" or "God Fragments".
- **DRY (Don't Repeat Yourself)**: Extract repeated logic into Utility classes or shared Repositories.
- **YAGNI (You Ain't Gonna Need It)**: Do not over-engineer; write code for current requirements only.

## Android-Specific Architecture
- **Layer Separation**: Strictly separate Business Logic (Domain) from UI (View). Never write business logic inside `Activity` or `Fragment` files.
- **Dependency Injection**: Always use DI (e.g., Hilt/Dagger) instead of hardcoding object creation within classes.
- **Data Integrity**: Avoid using Activities or Services as primary data sources. Use a dedicated Data Layer.

## Quality & Execution
- **Method Length**: Keep methods short and focused. Flag and refactor any method exceeding 50 lines.
- **Java File Length**: Keep the file length short, try to separate to smaller files when the file length exceeding 250 lines. 
- **Test-Driven**: Write a Unit Test for every new logic class. Run `./gradlew test` to verify changes.
- **Error Handling**: Use specific Exceptions rather than generic return codes.
- **Code Style**: Follow [Google Java Style](https://google.github.io) and run `./gradlew spotlessApply` before finishing any task.

## Prohibited Patterns
- **No Hardcoding**: Use `strings.xml` for UI text and `dimens.xml` for spacing. No magic numbers.
- **No Redundant Comments**: Do not add noise. Code should explain "Why," not "What".

## File Modification Rules
- Before calling the `write_file` tool, always use `read_file` to check the current content.
- If the proposed new text is identical to the current file content, DO NOT attempt to write the file.
- In this case, simply report: "File [filename] is already up-to-date" and proceed to the next step of your plan.
- Never retry a write operation if the error indicates that the "new text is identical to the file's current content."

## String Management & Localization
- **No Hardcoded Strings**: Never hardcode user-facing strings directly in layouts (.xml) or Compose code.
- **Mandatory Migration**: If a task requires adding or changing text, always extract the string to `res/values/strings.xml`.
- **Naming Convention**: Use lowercase with underscores for string names (e.g., `login_button_label`).
- **Contextual Reuse**: Reuse existing strings in `strings.xml` if an exact match already exists to avoid duplicates.
- **Exception**: For non-user-facing strings (like internal tags or keys), you may use constants in code if appropriate.

## Workflow Boundaries
- If an error occurs that you cannot resolve after one attempt, stop and ask the user for clarification instead of looping.
- Always build and fix build errors and warning before (and only right before) the final response unless it is the response for "please fix build errors and warnings" or similar.