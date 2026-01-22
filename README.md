# 🍩 Simpsons Characters App

<div align="center">

![Android](https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-1.8.0-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![Min SDK](https://img.shields.io/badge/Min%20SDK-26-00C853?style=for-the-badge)
![Target SDK](https://img.shields.io/badge/Target%20SDK-36-00C853?style=for-the-badge)

**A professional Android app showcasing 1,182+ Simpsons characters**  
Built with Jetpack Compose, Paging 3, and modern Android architecture

[Features](#-features) • [Tech Stack](#-tech-stack) • [Architecture](#-architecture) • [Screenshots](#-screenshots) • [Setup](#-setup)

</div>

---

## 🎯 Features

### Core Functionality
- ✨ **Infinite Scroll** - Professional pagination with Paging 3 (20 items/page)
- 🔍 **Real-time Search** - Filter characters by name instantly
- 🏷️ **Category Filtering** - Browse by Family, Neighbors, School, or All
- ❤️ **Favorites System** - Save your favorite characters (persisted locally)
- 📱 **Dual View Modes** - Switch between Grid and List layouts
- 🔄 **Pull-to-Refresh** - Swipe down to reload from page 1
- 🌓 **Dark Mode** - Full theme support with zero startup flash
- 📄 **Character Details** - Deep dive into each character's info

### UI/UX Highlights
- 💎 **Shimmer Loading** - Facebook/Instagram-style skeleton placeholders
- 🎨 **Material 3 Design** - Modern, clean, and consistent UI
- 🟨 **Brand Identity** - Simpsons yellow primary color throughout
- 🎭 **Smooth Navigation** - Bottom nav + drawer with Navigation Compose
- 📐 **Responsive Layout** - Adapts to different screen sizes
- ⚡ **Optimized Images** - Coil with proper ContentScale for best fit

---

## 🛠️ Tech Stack

### UI Layer
- **Jetpack Compose** - 100% declarative UI (Material 3)
- **Navigation Compose** - Type-safe navigation
- **Coil** - Async image loading with caching
- **Custom Composables** - Reusable components (cards, skeletons, filters)

### Data Layer
- **Retrofit + Gson** - REST API communication
- **Paging 3** - Professional infinite scroll library
- **DataStore** - Preferences (favorites, dark mode, view mode)
- **Coroutines + Flow** - Async operations and reactive streams

### Architecture
- **MVVM** - Lightweight Model-View-ViewModel
- **Repository Pattern** - Clean separation of concerns
- **Single Activity** - Modern Android architecture
- **State Management** - StateFlow for reactive UI updates

### Testing & Quality
- **JUnit 4** - Unit testing framework
- **Espresso** - UI/integration testing
- **Gradle Kotlin DSL** - Modern build configuration
- **Lint** - Code quality checks

---

## 📐 Architecture

This app follows **lightweight MVVM architecture** as per `ARCHITECTURE.md`:

```
┌─────────────────────────────────────────────────────────┐
│                      UI Layer (Compose)                  │
│  HomeScreen │ DetailScreen │ FavoritesScreen │ Components│
└──────────────────────┬──────────────────────────────────┘
                       │
┌──────────────────────▼──────────────────────────────────┐
│                   ViewModel Layer                        │
│      CharactersViewModel (StateFlow + Paging)           │
└──────────────────────┬──────────────────────────────────┘
                       │
┌──────────────────────▼──────────────────────────────────┐
│                  Repository Layer                        │
│  CharactersRepository │ FavoritesRepository │ Preferences│
└──────────────────────┬──────────────────────────────────┘
                       │
┌──────────────────────▼──────────────────────────────────┐
│                   Data Sources                           │
│    Retrofit API │ DataStore │ Paging Source              │
└─────────────────────────────────────────────────────────┘
```

### Key Principles
- ✅ **UI never calls API directly** - Always through Repository
- ✅ **Simple UI states** - Loading, Success, Error
- ✅ **No over-engineering** - Pragmatic, clean, maintainable
- ✅ **Reactive by design** - StateFlow + Compose for automatic updates

---

## 📦 Project Structure

```
app/src/main/java/com/carlosjimenez/bigschoolexample/
├── MainActivity.kt                          # Single activity entry point
├── components/                              # Reusable UI components
│   ├── CharacterCard.kt                    # Character card (grid/list)
│   ├── CharacterCardSkeleton.kt            # Shimmer loading placeholder
│   ├── CategoryFilterChips.kt              # Filter chips UI
│   ├── SimpsonsTopBar.kt                   # Top app bar with search
│   ├── SimpsonsBottomNavigationBar.kt      # Bottom navigation
│   ├── AppDrawerContent.kt                 # Navigation drawer
│   ├── AboutDialog.kt                      # About dialog
│   └── ShimmerEffect.kt                    # Shimmer animation modifier
├── ui/
│   ├── screens/
│   │   ├── HomeScreenPaging.kt             # Home with Paging 3
│   │   ├── CharacterDetailScreen.kt        # Character details
│   │   └── FavoritesScreen.kt              # Favorites list
│   ├── viewmodel/
│   │   └── CharactersViewModel.kt          # Main ViewModel
│   ├── navigation/
│   │   └── Screen.kt                       # Navigation routes
│   └── theme/
│       ├── Color.kt                        # Color palette
│       ├── Theme.kt                        # Material 3 theme
│       └── Type.kt                         # Typography
├── data/
│   ├── api/
│   │   ├── SimpsonsApi.kt                  # Retrofit API interface
│   │   ├── SimpsonsApiService.kt           # API client setup
│   │   └── SimpsonsApiModels.kt            # DTOs and responses
│   ├── paging/
│   │   └── CharactersPagingSource.kt       # Paging 3 source
│   └── repository/
│       ├── CharactersRepository.kt         # API repository
│       ├── FavoritesRepository.kt          # Favorites DataStore
│       └── PreferencesRepository.kt        # App preferences
└── model/
    └── Character.kt                        # Domain model
```

---

## 🎨 Screenshots

### Light Mode
| Home (List) | Home (Grid) | Character Detail |
|-------------|-------------|------------------|
| Infinite scroll with search | 2-column grid view | Full character info |

### Dark Mode
| Home | Favorites | Navigation Drawer |
|------|-----------|-------------------|
| Yellow topbar + dark cards | Favorites with toggle | Dark mode toggle + About |

### Loading States
| Shimmer Skeleton (List) | Shimmer Skeleton (Grid) |
|------------------------|-------------------------|
| Professional loading UX | Matches real card layout |

---

## 🚀 Setup

### Prerequisites
- **Android Studio** Ladybug or newer
- **JDK 17** (embedded in Android Studio)
- **Min SDK 26** (Android 8.0)
- **Target SDK 36** (Android 14+)

### Installation

1. **Clone the repository**
   ```bash
   git clone https://github.com/yourusername/simpsons-characters-app.git
   cd simpsons-characters-app
   ```

2. **Open in Android Studio**
   - File → Open → Select project folder
   - Wait for Gradle sync to complete

3. **Build the project**
   ```bash
   # From Android Studio (recommended)
   Build → Make Project (Cmd/Ctrl + F9)
   
   # From terminal (if using JDK 17)
   ./gradlew build
   ```

4. **Run on device/emulator**
   - Click Run (▶️) or press Shift + F10
   - Select your device/emulator

### Build Commands

```bash
# Build APK
./gradlew assembleDebug

# Run tests
./gradlew test                              # Unit tests
./gradlew connectedAndroidTest             # Instrumented tests

# Lint checks
./gradlew lintDebug

# Clean build
./gradlew clean
```

---

## 🌐 API

This app uses **[The Simpsons API](https://thesimpsonsapi.com/)**

- **Base URL**: `https://thesimpsonsapi.com/api/`
- **CDN URL**: `https://cdn.thesimpsonsapi.com/`
- **Endpoints**:
  - `GET /characters?page=X` - Paginated characters (20/page)
  - `GET /characters/:id` - Single character details
- **Total Characters**: 1,182+
- **Image Format**: WebP (500px portraits)
- **Rate Limits**: None (public API)

---

## 🎯 Key Implementations

### 1. Zero-Flash Dark Mode
Problem: App showed white flash on startup before applying dark mode.

**Solution**: Blocking DataStore read in `onCreate()` before `setContent()`
```kotlin
override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    viewModel.loadPreferencesBlocking()  // 10-30ms blocking (imperceptible)
    setContent {
        val isDarkMode by viewModel.isDarkMode.collectAsState()
        BigSchoolExampleTheme(darkTheme = isDarkMode) { ... }
    }
}
```

### 2. Paging 3 with Favorites Sync
Characters from API + local favorites state merged in real-time.

```kotlin
val characters: Flow<PagingData<Character>> = basePagingFlow
    .combine(favoriteIds) { pagingData, favIds ->
        pagingData.map { character ->
            character.copy(isFavorite = favIds.contains(character.id))
        }
    }
```

### 3. Reactive Detail Screen
Character detail updates automatically when favorite toggled.

```kotlin
LaunchedEffect(characterId, favoriteIds) {  // Re-runs when favoriteIds change
    if (characterId != null) {
        character = viewModel.getCharacterById(characterId)
    }
}
```

### 4. Professional Shimmer Loading
Custom shimmer effect matching real card layouts.

```kotlin
fun Modifier.shimmer(): Modifier = composed {
    val transition = rememberInfiniteTransition()
    val shimmerAlpha by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.7f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )
    background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = shimmerAlpha))
}
```

---

## 🎨 Design Decisions

### Color Palette
```kotlin
// Light Mode
Primary:          #FDD835 (Simpsons Yellow)
Secondary:        #2196F3 (Blue)
Background:       #FFFFFF (White)
Surface:          #FFFFFF (White)
SurfaceVariant:   #F5F5F5 (Light Gray)

// Dark Mode
Primary:          #FFEB3B (Brighter Yellow)
Secondary:        #64B5F6 (Lighter Blue)
Background:       #121212 (Almost Black)
Surface:          #1E1E1E (Dark Gray)
SurfaceVariant:   #2C2C2C (TopBar/BottomBar)
```

### Typography
- **Title**: Roboto Medium, 20sp
- **Body**: Roboto Regular, 16sp
- **Caption**: Roboto Regular, 12sp

### Spacing System
- Base unit: **4dp**
- Card padding: **16dp**
- Section spacing: **12dp**
- Badge padding: **12dp × 6dp**

---

## 📝 TODO / Future Enhancements

- [ ] Add character comparison feature
- [ ] Implement share character functionality
- [ ] Add character stats/analytics screen
- [ ] Support for landscape mode optimization
- [ ] Add haptic feedback on interactions
- [ ] Random character button (FAB)
- [ ] Shared element transitions between screens
- [ ] Offline mode with Room database
- [ ] Widget for random character of the day

---

## 🐛 Known Issues

None at the moment! 🎉

---

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

---

## 👤 Author

**Carlos Jiménez**  
Senior Android Developer | Google Developer Expert

- 💼 [LinkedIn](https://linkedin.com/in/yourprofile)
- 🐦 [Twitter](https://twitter.com/yourhandle)
- 📺 [YouTube](https://youtube.com/yourchannel)
- 💬 [Discord Community](https://discord.gg/yourcommunity)

---

## 🙏 Acknowledgments

- **The Simpsons Quote API** - For providing the awesome character data
- **Material 3** - For the design system
- **Android Dev Community** - For continuous learning and support

---

## 📊 Stats

- **Lines of Code**: ~3,500
- **Development Time**: ~6 hours (including iterations)
- **Compose Screens**: 3 main + 1 detail
- **Reusable Components**: 8
- **API Endpoints Used**: 2
- **Characters Supported**: 1,182+

---

<div align="center">

**Made with ❤️ and Kotlin**

⭐ **Star this repo if you found it helpful!** ⭐

</div>
