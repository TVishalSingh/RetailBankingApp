# RetailBankingApp

A simplified Retail Banking Android application built for a coding assessment. The app demonstrates a splash screen, mock login, account summary backed by a public REST API, bottom navigation, and unit tests.

## Features

- **Splash screen**: AndroidX SplashScreen API (`core-splashscreen`) plus an in-app branded splash screen with a smooth transition to login.
- **Login**: Username/password form with required-field validation and mock credential authentication.
  - Demo credentials: `testuser` / `Password123`
- **Home (Account Summary)**:
  - Fetches customer data from `GET https://jsonplaceholder.typicode.com/users` and uses the first returned user as the logged-in customer.
  - Displays welcome message and customer name, username, and email.
  - Displays three locally mocked accounts (Current Account, Savings Account, Credit Card) with masked numbers and balances.
  - Shows a loading indicator during the API request.
  - Shows a meaningful error message with a retry action when the request fails.
  - Supports **pull-to-refresh** to reload customer information.
  - Supports **account details** (tap an account to view details).
- **Bottom navigation**: Home, Payments, Cards, and Profile tabs (post-login). Selected tab is highlighted, tab state is preserved on switch, and the customer API is fetched once (no repeated requests on tab switches).
- **Profile**: Displays basic customer information and a logout action that clears the mock session.
- **Placeholder tabs**: Payments and Cards screens.
- **Session management**: Mock login session is persisted locally (username/login flag only; no password) so the session is maintained across app restarts until logout.
- **Dark mode**: Supports system light/dark theme (Material 3 dynamic color on supported devices).
- **Accessibility**: Labeled inputs/actions, content descriptions for key controls/icons, and merged semantics for account cards.
- **UI test**: Compose UI test for login validation.

## Tech stack

| Area | Choice |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM with a small repository layer (UI / ViewModel / Repository / Data source) |
| Networking | Retrofit + OkHttp + Gson converter |
| Async | Kotlin Coroutines |
| State | `StateFlow` collected with `collectAsStateWithLifecycle` |
| Navigation | Jetpack Navigation Compose (root graph + nested bottom-nav graph) |
| Dependency injection | Manual DI via a small `AppContainer` (constructor injection) |
| Testing | JUnit4, MockK, `kotlinx-coroutines-test` |
| Build | Gradle Kotlin DSL + version catalog |

## Architecture

The project is organized by responsibility:

```
app/src/main/java/com/my/retailbankingapp/
├── MainActivity.kt
├── AppContainer.kt                  # Manual DI / composition root
├── domain/model/                    # Domain models (Customer, BankAccount)
├── data/
│   ├── auth/                        # AuthRepository + FakeAuthRepository (mock credentials)
│   ├── remote/                      # Retrofit API + DTOs
│   ├── repository/                  # CustomerRepository + DefaultCustomerRepository, AccountsRepository
│   └── session/                     # In-memory SessionManager (StateFlow)
└── ui/
    ├── navigation/                  # Root nav graph + MainScreen bottom navigation
    ├── splash/                      # Splash screen
    ├── login/                       # Login screen + LoginViewModel + UiState
    ├── home/                        # Home screen + HomeViewModel + UiState
    ├── payments/                    # Payments placeholder
    ├── cards/                       # Cards placeholder
    ├── profile/                     # Profile screen
    └── theme/                       # Compose theme
```

### Key decisions

- **MVVM + repository boundary**: ViewModels own UI state and business/UI logic; repositories abstract data sources. `CustomerRepository` is an interface so data fetching can be tested with fakes/mocks. This keeps screens simple and components independently testable.
- **Manual DI (`AppContainer`)**: For an app of this size, a lightweight container keeps construction explicit and avoids annotation-processing/build complexity. The same constructor-injection style scales to Hilt if the project grows.
- **StateFlow for UI state**: ViewModels expose immutable `UiState` via `StateFlow`; Compose collects it lifecycle-aware. This gives predictable state rendering and easy unit testing.
- **Navigation structure**: A root `NavHost` handles `Splash -> Login -> Main` flow. `MainScreen` owns a nested `NavHost` for bottom tabs. Tab navigation uses `saveState`/`restoreState` and `launchSingleTop` to preserve tab state and avoid unnecessary recreation.
- **No repeated API calls on tab switch**: `HomeViewModel` is scoped to `MainScreen` and fetches customer data once in `init` (with a guard against in-flight duplicates). Profile reads the same loaded state.
- **Mocked banking data**: JSONPlaceholder provides user data only; account numbers/balances are locally mocked in `AccountsRepository` as required.
- **Mock auth/session only**: Credentials are validated against a local fake (`testuser` / `Password123`). No real authentication, no password persistence. Session state is persisted locally as a mock session flag/username only (no password) and cleared on logout.
- **Splash best practice**: Uses the AndroidX SplashScreen API for launch, then an in-app branded splash for a smooth transition to login.

## Build & run

### Prerequisites
- Android Studio (recent version recommended)
- Android SDK 36 installed
- JDK 11+

### Run the app
1. Open the project in Android Studio.
2. Let Gradle sync complete.
3. Select an emulator or device (min SDK 24).
4. Run the `app` configuration.

Or from the command line (Windows):

```powershell
.\gradlew.bat assembleDebug
```

Install the generated APK from `app/build/outputs/apk/debug/`.

## Run unit tests

```powershell
.\gradlew.bat testDebugUnitTest
```

### Included tests

- `FakeAuthRepositoryTest` — verifies mock login succeeds for valid credentials and fails for invalid/unknown credentials.
- `LoginViewModelTest` — verifies required-field validation, successful login updates session/state, and invalid credentials produce an error state.
- `DefaultCustomerRepositoryTest` — verifies successful customer fetch maps the first API user to the domain model, and API/empty-response failures are handled.
- `HomeViewModelTest` — verifies account-summary state is populated on success and exposes an error on failure (uses `MainDispatcherRule` for coroutine dispatcher control).
- `LoginScreenTest` (androidTest, Compose UI) — verifies login validation errors are shown when fields are blank.

## Known limitations

- No real authentication or secure credential storage (mock only, by design).
- Mock session persistence stores only a local logged-in flag/username (no tokens/passwords) in SharedPreferences.
- JSONPlaceholder user data is used as demo customer data; account details are static mocks.
- No offline caching, pagination, or advanced error taxonomy.
- Payments/Cards are placeholder screens.
- Only a small set of automated tests is included (unit tests + one Compose UI test).
- Dependency versions are aligned to AGP 8.11.2 / compileSdk 36; use the included Gradle wrapper for consistent builds.
