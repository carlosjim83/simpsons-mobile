# Project architecture (Android + Kotlin, simple)

This is a **small** Android project written in **Kotlin**, meant to be built in about **1 hour**.  
The goal of this document is to define a few **practical and minimal rules** so the code stays organized, without over‑engineering.

---

## 1. Overview

We use a **very simple** architecture based on a **lightweight MVVM** pattern:

- `ui`: Screens (Activity/Fragment/Compose) + ViewModels.
- `data`: Data access (API, network models, repository).
- (Optional) `domain`: Only if we really need to encapsulate more complex business logic; otherwise we can skip it.

Priorities:

- **Simplicity**
- **Clarity**
- **Minimal number of layers and files**

---

## 2. Package structure

Recommended structure:

```text
app/
  src/
    main/
      java/...
        ui/           # Screens, ViewModels, UI state
        data/         # Repository, network services, DTOs
        domain/       # (Optional) Use cases / more complex business logic
```

### 2.1. `ui` package

Responsibilities:

- Display data on screen.
- Handle user actions (clicks, scroll, etc.).
- Use a `ViewModel` to:
    - Request data from the repository.
    - Hold the screen state (loading, success, error).

Restrictions:

- `Activity`/`Fragment`/`Composable` **must not perform HTTP calls directly**.
- Do not put complex business logic here (only orchestration and light formatting).

### 2.2. `data` package

Responsibilities:

- Provide data to the UI through a **repository**.
- Implement API calls, parse JSON, etc.
- Map network models (DTOs) to simple app models.

Typical structure:

- `CharactersRepository` (or similar).
- `CharactersApiService` (Retrofit interface or any other client).
- `CharacterDto` and other API models.

Restrictions:

- The UI always uses the **repository** to get data, never calls `ApiService` directly.
- Mapping between network models and internal models is handled here.

### 2.3. `domain` package (optional)

Only create this package if it is **really needed**:

- For this small project, we can skip a full `domain` layer.
- If a more complex business rule appears (e.g., combining several repositories, non‑trivial filtering logic, etc.), you can create:
    - A `use case` (for example, `GetCharactersUseCase`) as a simple class that:
        - Receives the `Repository` in its constructor.
        - Exposes an `invoke()` function (or similar) that encapsulates the logic.

If there is no clear need, **do not create this layer**.

---

## 3. Basic pattern and flow (lightweight MVVM)

Typical flow in this project:

1. **UI (Activity/Fragment/Composable)**:
    - Observes the `ViewModel` state (`LiveData`, `StateFlow`, etc.).
    - Calls something like `viewModel.loadCharacters()` when needed.

2. **ViewModel**:
    - Exposes a UI state (for example, a `sealed class UiState` with `Loading`, `Success`, `Error`).
    - Calls `CharactersRepository` (directly, or through a small use case if it exists).
    - Handles coroutines and basic error handling.

3. **Repository (`data`)**:
    - Calls the `ApiService`.
    - Maps the API response to a list of simple models (`Character` or `CharacterUiModel`, depending on design).
    - Returns the result to the ViewModel (success or error).

---

## 4. State and error handling

We want something **very simple**:

- Minimal UI states:
    - `loading`: show a progress indicator or placeholders.
    - `success`: show the list of data.
    - `error`: show a simple error message and optionally a retry button.

Recommended pattern:

```kotlin
sealed class CharactersUiState {
    object Loading : CharactersUiState()
    data class Success(val characters: List<CharacterUiModel>) : CharactersUiState()
    data class Error(val message: String) : CharactersUiState()
}
```

- No need to introduce very complex result types.
- `try/catch` in the repository or ViewModel is fine; just update the UI state accordingly.

---

## 5. Simplicity first (no over‑engineering)

Explicit rules to avoid unnecessary complexity:

- **Do not** implement full Clean Architecture (separate Gradle modules for domain/data/ui, etc.) for this project.
- **Do not** add heavy DI frameworks (like Dagger/Hilt) unless they are already set up and clearly helpful.
    - If needed, you can inject dependencies manually (passing the repository into the ViewModel).
- **Do not** create interfaces or abstractions if there is only one implementation and no clear reason (e.g., no need for `ICharactersRepository` if we only have `CharactersRepository`).
- **Do not** create multiple Gradle modules to separate layers; a single `app` module is enough.

---

## 6. Code style and naming

- Follow standard Kotlin conventions:
    - Classes and objects in `UpperCamelCase`.
    - Methods and variables in `lowerCamelCase`.
- Recommended naming:
    - ViewModels: `XxxViewModel` (e.g., `CharactersViewModel`).
    - Repositories: `XxxRepository` (e.g., `CharactersRepository`).
    - Network services: `XxxApiService` (e.g., `SimpsonsApiService`).
    - UI models: `XxxUiModel` (e.g., `CharacterUiModel`).
    - DTOs: `XxxDto` (e.g., `CharacterDto`).

---

## 7. Testing (optional but recommended)

Because this is a small project, tests are **optional**, but recommended when:

- You introduce a function with non‑trivial logic (filters, transformations, etc.).
- You want to ensure the ViewModel correctly handles `Loading`, `Success`, and `Error` states.

If time is very limited (≈1 hour), having few or no tests is acceptable, but code should be clear enough to be refactorable later.

---

## 8. Rules for AI tools (Opencode, etc.)

Any AI tool that modifies the code must:

1. **Read this `ARCHITECTURE.md` file completely before making changes.**
2. Briefly summarize (5–8 bullet points) the key rules.
3. State in which package (`ui`, `data`, `domain` if used) it will create or modify code.
4. Briefly justify how its solution keeps:
    - The simple separation between `ui` and `data`.
    - The lightweight MVVM pattern.
    - The absence of over‑engineering (no extra layers/modules/patterns without a strong reason).

If a user request would require too much complexity for the scope of this project, the tool should:

- Propose a simpler alternative.
- Explain why this alternative is more suitable for a 1‑hour project.

---