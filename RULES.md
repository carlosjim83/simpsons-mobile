# Project Rules - BigSchoolExample

This document defines **strict, non-negotiable rules** that ALL code and AI agents MUST follow.

---

## 🚨 CRITICAL RULES (NEVER VIOLATE)

### 1. Architecture Rules

**MUST:**
- ✅ Follow lightweight MVVM: `ui` + `data` (+ optional `domain`)
- ✅ UI **ALWAYS** calls Repository, **NEVER** calls API directly
- ✅ Use simple UI states: `Loading`, `Success`, `Error`
- ✅ Keep it simple - this is a 1-hour project

**MUST NOT:**
- ❌ Create Clean Architecture with separate Gradle modules
- ❌ Add heavy DI frameworks (Dagger/Hilt) unless already set up
- ❌ Create interfaces for single implementations without justification
- ❌ Add `domain` layer unless there's complex business logic
- ❌ Over-engineer solutions

### 2. Package Structure Rules

**MUST:**
```
✅ ui/           - Screens, Composables, ViewModels, UI state
✅ data/         - Repository, API services, DTOs, mappers
✅ model/        - Shared data models
✅ components/   - Reusable UI components
```

**MUST NOT:**
```
❌ ui/ calling API services directly
❌ data/ containing UI logic
❌ Creating unnecessary sub-packages without reason
```

### 3. UI Layer Rules

**MUST:**
- ✅ Use Composables for UI
- ✅ Use ViewModels for state and orchestration
- ✅ Always accept `modifier: Modifier = Modifier` as first parameter
- ✅ Use `@Preview` for visual components
- ✅ Handle Loading, Success, Error states

**MUST NOT:**
- ❌ Make HTTP calls directly from Composables/Activities
- ❌ Put business logic in Composables
- ❌ Access API services directly from UI

### 4. Data Layer Rules

**MUST:**
- ✅ Create Repository as single source of truth
- ✅ Map API models (DTOs) to app models
- ✅ Handle errors and return simple results
- ✅ Use coroutines for async operations

**MUST NOT:**
- ❌ Expose API DTOs directly to UI
- ❌ Put UI logic in Repository
- ❌ Create repository interfaces without multiple implementations

### 5. Dependency Rules

**MUST:**
- ✅ Add dependencies to `libs.versions.toml` version catalog
- ✅ Use libraries already in the project (Coil, Compose, etc.)
- ✅ Keep dependencies minimal

**MUST NOT:**
- ❌ Add dependencies directly to `build.gradle.kts` without version catalog
- ❌ Add heavy frameworks without strong justification
- ❌ Duplicate functionality that existing libraries provide

### 6. Code Style Rules

**MUST:**
- ✅ Follow Kotlin official code style
- ✅ Use `PascalCase` for classes/Composables
- ✅ Use `camelCase` for functions/variables
- ✅ Use trailing commas in multi-line declarations
- ✅ Add proper imports organization (android, androidx, compose, third-party, local)

**MUST NOT:**
- ❌ Use wildcard imports (except Compose)
- ❌ Use `!!` force unwrap without very good reason
- ❌ Leave unused imports
- ❌ Mix tabs and spaces (use 4 spaces)

### 7. State Management Rules

**MUST:**
- ✅ Use sealed classes for UI state
- ✅ Use `remember` for state in Composables
- ✅ Use `StateFlow` or `LiveData` in ViewModels
- ✅ Follow unidirectional data flow

**MUST NOT:**
- ❌ Create complex state management without reason
- ❌ Mix different state mechanisms unnecessarily
- ❌ Put mutable state in Repository

### 8. Error Handling Rules

**MUST:**
- ✅ Use try-catch in Repository/ViewModel
- ✅ Return simple error states to UI
- ✅ Show user-friendly error messages
- ✅ Provide retry mechanisms when appropriate

**MUST NOT:**
- ❌ Let exceptions crash the app
- ❌ Show technical error messages to users
- ❌ Ignore errors silently

### 9. Testing Rules

**MUST:**
- ✅ Write tests for complex logic
- ✅ Use JUnit 4 framework
- ✅ Name tests: `methodName_scenario_expectedResult`
- ✅ Use given-when-then structure

**MUST NOT:**
- ❌ Skip tests for critical business logic
- ❌ Write tests that depend on external services without mocking

### 10. Git & Commits Rules

**MUST:**
- ✅ Write clear, descriptive commit messages
- ✅ Keep commits atomic (one logical change per commit)
- ✅ Run tests before committing

**MUST NOT:**
- ❌ Commit generated files (build/, .gradle/, .idea/)
- ❌ Commit secrets or API keys
- ❌ Make huge commits with unrelated changes

---

## 🔒 Agent-Specific Rules

### Before Making ANY Code Changes:

1. **READ** `ARCHITECTURE.md` completely
2. **READ** this `RULES.md` completely
3. **SUMMARIZE** key architectural rules (5-8 bullet points)
4. **DECLARE** which package you will modify (`ui`, `data`, `domain`, `model`, `components`)
5. **JUSTIFY** how your solution:
   - Maintains lightweight MVVM
   - Avoids over-engineering
   - Follows the rules in this document

### When Proposing Solutions:

**MUST:**
- ✅ Propose the **simplest** solution that works
- ✅ Explain trade-offs if complexity is needed
- ✅ Warn user if their request violates project scope
- ✅ Suggest simpler alternatives when appropriate

**MUST NOT:**
- ❌ Implement complex patterns for simple problems
- ❌ Add unnecessary abstractions "for future flexibility"
- ❌ Introduce new architectural patterns without discussion
- ❌ Blindly agree with user if request is over-engineered

### When User Requests Violate Rules:

**MUST:**
- ✅ Explain which rule would be violated
- ✅ Explain WHY the rule exists
- ✅ Propose a simpler alternative that follows rules
- ✅ Ask for explicit confirmation if user insists

**EXAMPLE:**
> "That would require creating a full Clean Architecture with separate modules, which violates our 'simplicity first' rule for this 1-hour project. Instead, I suggest [simpler alternative]. Would you like me to proceed with the simpler approach?"

---

## 📋 Pre-Commit Validation Checklist

Before finalizing any code change, verify:

- [ ] Did you read `ARCHITECTURE.md`?
- [ ] Did you read `RULES.md`?
- [ ] Does UI call Repository (not API directly)?
- [ ] Are you using simple UI states (`Loading`, `Success`, `Error`)?
- [ ] Did you avoid unnecessary abstractions?
- [ ] Did you avoid adding new modules/heavy frameworks?
- [ ] Is the solution simple enough for a 1-hour project?
- [ ] Did you follow Kotlin code style?
- [ ] Did you add dependencies to version catalog?
- [ ] Did you test your changes?

---

## 🚫 Common Violations to AVOID

### ❌ DON'T DO THIS:
```kotlin
// UI calling API directly - WRONG!
@Composable
fun CharactersList() {
    val apiService = SimpsonsApiService()
    val characters = apiService.getCharacters() // ❌ NO!
}
```

### ✅ DO THIS INSTEAD:
```kotlin
// UI calls ViewModel, ViewModel calls Repository - CORRECT!
@Composable
fun CharactersList(viewModel: CharactersViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    // Render based on uiState
}
```

---

### ❌ DON'T DO THIS:
```kotlin
// Creating interface for single implementation - WRONG!
interface ICharactersRepository { }
class CharactersRepository : ICharactersRepository { } // ❌ Unnecessary
```

### ✅ DO THIS INSTEAD:
```kotlin
// Simple class without interface - CORRECT!
class CharactersRepository { } // ✅ Simple
```

---

### ❌ DON'T DO THIS:
```kotlin
// Complex state management - WRONG!
sealed class UiState<out T> {
    object Idle : UiState<Nothing>()
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val error: Throwable) : UiState<Nothing>()
    object Empty : UiState<Nothing>()
    // ... more states ❌ Too complex
}
```

### ✅ DO THIS INSTEAD:
```kotlin
// Simple state management - CORRECT!
sealed class CharactersUiState {
    object Loading : CharactersUiState()
    data class Success(val characters: List<Character>) : CharactersUiState()
    data class Error(val message: String) : CharactersUiState()
}
```

---

## 🎯 Key Principles (Remember Always)

1. **Simplicity over flexibility** - Don't build for imaginary future requirements
2. **Convention over configuration** - Follow Kotlin/Android standards
3. **Explicit over implicit** - Code should be clear and readable
4. **Working over perfect** - This is a 1-hour project, not production code
5. **Pragmatic over dogmatic** - Rules serve the project, not vice versa

---

## ⚡ TL;DR (Too Long; Didn't Read)

If you only remember 5 things:

1. **UI → ViewModel → Repository → API** (never skip layers)
2. **Keep it simple** (no over-engineering)
3. **Use lightweight MVVM** (ui + data packages)
4. **Simple states** (Loading, Success, Error)
5. **Read ARCHITECTURE.md first** (always)

---

**Last Updated:** 2026-01-18  
**Version:** 1.0  
**Enforcement:** MANDATORY for all code and agents
