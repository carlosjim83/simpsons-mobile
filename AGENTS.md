# Agent Guidelines for BigSchoolExample

This document provides essential information for AI coding agents working in this Android Jetpack Compose codebase.

## Project Overview

- **Type:** Native Android Application
- **Language:** Kotlin 2.0.21
- **UI Framework:** Jetpack Compose with Material 3
- **Build System:** Gradle with Kotlin DSL
- **Package:** `com.carlosjimenez.bigschoolexample`
- **Min SDK:** 26 (Android 8.0) | **Target/Compile SDK:** 36
- **JVM Target:** Java 11

## Build Commands

All commands use the Gradle wrapper (`./gradlew`):

```bash
# Build
./gradlew build                    # Full build
./gradlew assembleDebug           # Build debug APK
./gradlew assembleRelease         # Build release APK
./gradlew clean                   # Clean build artifacts

# Install
./gradlew installDebug            # Install debug build on connected device
```

## Test Commands

```bash
# Unit Tests
./gradlew test                                              # Run all unit tests
./gradlew testDebugUnitTest                                # Run debug unit tests
./gradlew test --tests ExampleUnitTest                     # Run single test class
./gradlew test --tests ExampleUnitTest.addition_isCorrect  # Run single test method
./gradlew test --tests com.carlosjimenez.bigschoolexample.ExampleUnitTest  # Full package name

# Instrumented Tests (requires device/emulator)
./gradlew connectedAndroidTest                             # Run all instrumented tests
./gradlew connectedDebugAndroidTest                        # Run debug instrumented tests
./gradlew connectedAndroidTest --tests ExampleInstrumentedTest  # Single test class

# Test Reports
# Unit tests: app/build/reports/tests/testDebugUnitTest/index.html
# Instrumented: app/build/reports/androidTests/connected/index.html
```

## Lint Commands

```bash
./gradlew lint                    # Run lint checks on all variants
./gradlew lintDebug              # Run lint on debug build only
# Reports: app/build/reports/lint-results-debug.html
```

## Code Style Guidelines

### General Kotlin Style

- Follow **Kotlin official code style** (configured in gradle.properties)
- Use **Kotlin conventions** over Java conventions
- Prefer Kotlin standard library functions over Java equivalents
- Use **property access syntax** instead of getters/setters
- Prefer **expression bodies** for single-expression functions
- Use **trailing commas** in multi-line declarations

### Naming Conventions

**Files:**
- Activities: `MainActivity.kt` (PascalCase + "Activity" suffix)
- Composables: `HomeScreen.kt` (PascalCase, descriptive)
- Tests: `ExampleUnitTest.kt` (PascalCase + "Test" suffix)
- Theme: `Theme.kt`, `Color.kt`, `Type.kt` (PascalCase)

**Classes & Functions:**
- Classes/Objects: `PascalCase`
- Functions: `camelCase`
- Composable functions: `PascalCase` (e.g., `HomeScreen`, `Greeting`)
- Private functions: `camelCase` with leading lowercase

**Variables:**
- Variables/parameters: `camelCase`
- Constants (top-level/companion object): `PascalCase` for theme values (e.g., `Purple80`) or `SCREAMING_SNAKE_CASE` for true constants
- Composable parameters: Always include `modifier: Modifier = Modifier`

### Import Organization

Order imports as follows:
1. Android framework (`android.*`)
2. AndroidX libraries (`androidx.*`)
3. Compose libraries (`androidx.compose.*`)
4. Third-party libraries
5. Local/project imports (e.g., `com.carlosjimenez.bigschoolexample.*`)

Remove unused imports. Use explicit imports, not wildcards, except for Compose.

### Formatting

- **Indentation:** 4 spaces (no tabs)
- **Line length:** Aim for 100-120 characters max
- **Blank lines:** One blank line between functions, two between major sections
- **Braces:** Opening brace on same line, closing brace on new line
- **Multi-line parameters:** One parameter per line when wrapping

Example:
```kotlin
fun myFunction(
    parameter1: String,
    parameter2: Int,
    parameter3: Boolean,
) {
    // function body
}
```

### Type Usage

- Use **explicit types** for public APIs and properties
- **Type inference** is acceptable for local variables when type is obvious
- Prefer **non-nullable types** over nullable types when possible
- Use **safe calls** (`?.`) and **elvis operator** (`?:`) for null handling
- Avoid `!!` (force unwrap) unless you have a very good reason

Example:
```kotlin
val explicitType: String = "value"
val inferred = "value"  // OK for locals
val nullable: String? = getNullableValue()
val result = nullable ?: "default"
```

### Jetpack Compose Patterns

**Composable Structure:**
```kotlin
@Composable
fun MyComposable(
    modifier: Modifier = Modifier,
    viewModel: MyViewModel = viewModel(),
) {
    // Composable body
}
```

**Key Principles:**
- Always accept `modifier: Modifier = Modifier` as the first parameter
- Use `@Preview` annotations for previewing composables
- Wrap content in theme: `BigSchoolExampleTheme { ... }`
- Follow unidirectional data flow
- Hoist state when needed
- Use `remember` for state that survives recomposition
- Use `rememberSaveable` for state that survives configuration changes

**Scaffold Pattern:**
```kotlin
Scaffold(
    topBar = { /* TopAppBar */ },
    bottomBar = { /* BottomBar */ },
    floatingActionButton = { /* FAB */ },
) { innerPadding ->
    // Content with padding
}
```

### Error Handling

- Use **sealed classes** for result types
- Prefer **try-catch** for recoverable errors
- Use **require()** for preconditions
- Use **check()** for state checks
- Log errors appropriately (use Android logging: `Log.d/e/w`)
- Provide user-friendly error messages in UI

Example:
```kotlin
sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val exception: Exception) : Result<Nothing>()
}
```

### Comments & Documentation

- Use **KDoc** (`/** */`) for public APIs
- Use single-line comments (`//`) for inline explanations
- Write self-documenting code (clear names > comments)
- Document **why**, not **what** (code shows what)
- Add TODOs with format: `// TODO: Description`

## Testing Guidelines

### Unit Tests

- Location: `app/src/test/java/com/carlosjimenez/bigschoolexample/`
- Use **JUnit 4** framework
- Name tests descriptively: `methodName_scenario_expectedResult`
- Use **given-when-then** structure
- Mock dependencies with appropriate mocking frameworks

Example:
```kotlin
@Test
fun calculateTotal_withValidItems_returnsCorrectSum() {
    // Given
    val items = listOf(1, 2, 3)
    
    // When
    val result = calculateTotal(items)
    
    // Then
    assertEquals(6, result)
}
```

### Instrumented Tests

- Location: `app/src/androidTest/java/com/carlosjimenez/bigschoolexample/`
- Use **AndroidJUnit4** with `@RunWith(AndroidJUnit4::class)`
- Use **Espresso** for UI testing
- Use **Compose testing** library for Compose UI tests
- Require device/emulator to run

## File Organization

```
app/src/main/java/com/carlosjimenez/bigschoolexample/
├── MainActivity.kt                  # Main entry point
└── ui/theme/                        # Theme configuration
    ├── Color.kt
    ├── Theme.kt
    └── Type.kt

# Recommended structure for future expansion:
# ├── ui/screens/                    # Screen composables
# ├── ui/components/                 # Reusable components
# ├── data/                          # Data layer (repositories, data sources)
# ├── domain/                        # Domain layer (use cases, models)
# └── di/                            # Dependency injection
```

## Important Notes for Agents

1. **Always run tests** after making changes: `./gradlew test`
2. **Check lint** before committing: `./gradlew lintDebug`
3. **Follow Material 3 guidelines** for UI components
4. **Use version catalog** (`libs.versions.toml`) for dependencies
5. **Don't commit** generated files (build/, .gradle/, etc.)
6. **Preserve** existing code style and patterns
7. **Test on multiple SDK levels** when possible (min SDK 26, target 36)
8. **Use Compose preview** annotations liberally for UI development
9. **Follow single activity architecture** with Compose navigation
10. **Keep composables small and focused** (single responsibility)

## Resources

- Kotlin Style Guide: https://kotlinlang.org/docs/coding-conventions.html
- Compose Guidelines: https://developer.android.com/jetpack/compose/guidelines
- Material 3: https://m3.material.io/
- Android Best Practices: https://developer.android.com/topic/architecture
