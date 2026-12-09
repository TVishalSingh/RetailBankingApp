# RetailBankingApp

Simple Android retail banking demo app made for the coding assessment.

It includes a splash screen, mock login, account summary screen, bottom navigation, API integration with JSONPlaceholder, and a few unit tests.

## What the app does

- **Splash screen**
  - Uses AndroidX SplashScreen (`core-splashscreen`) and then shows a small in-app splash screen before moving to login.

- **Login**
  - Username/password login with basic validation (required fields).
  - Mock login only (no real authentication).
  - Demo credentials:
    - Username: `testuser`
    - Password: `Password123`

- **Home (Account Summary)**
  - Calls `GET https://jsonplaceholder.typicode.com/users`
  - Uses the first user from the response as the logged-in customer.
  - Shows welcome message, name, username, email.
  - Shows 3 mock bank accounts (local data, not from API):
    - Current Account `**** 1234` `£5,250.00`
    - Savings Account `**** 5678` `£12,750.00`
    - Credit Card `**** 9012` `£1,200.00`
  - Shows loading while API call is running.
  - Shows error message + retry if API fails.
  - Pull to refresh reloads customer data.
  - Tap an account to open account details.

- **Bottom navigation (after login)**
  - Tabs: Home, Payments, Cards, Profile
  - Selected tab is highlighted
  - Tab state is kept when switching tabs
  - Customer API is not called again on every tab switch

- **Profile**
  - Shows basic customer info
  - Logout button clears mock session and goes back to login

- **Payments / Cards**
  - Placeholder screens

- **Other bonus items included**
  - Mock session is kept locally (SharedPreferences, only login flag + username, no password)
  - Supports system dark mode
  - Basic accessibility labels/content descriptions added
  - One Compose UI test added

## Tech stack / libraries

- Kotlin
- Jetpack Compose (Material 3)
- MVVM
- Retrofit + OkHttp + Gson
- Kotlin Coroutines
- StateFlow
- Navigation Compose
- JUnit4, MockK, kotlinx-coroutines-test
- Gradle (Kotlin DSL) + version catalog

## Project structure (main parts)

```text
app/src/main/java/com/my/retailbankingapp/
├── MainActivity.kt
├── AppContainer.kt                  # simple manual DI
├── domain/model/                    # Customer, BankAccount
├── data/
│   ├── auth/                        # mock login check
│   ├── remote/                      # Retrofit API + DTO
│   ├── repository/                  # customer repo + mock accounts
│   └── session/                     # mock session (SharedPreferences)
└── ui/
    ├── navigation/                  # nav graph + bottom nav
    ├── splash/
    ├── login/
    ├── home/
    ├── payments/
    ├── cards/
    ├── profile/
    └── theme/
```

## Architecture / decisions

- I used **MVVM** because it is simple for this size and easy to test.
- `CustomerRepository` is an interface so the API layer can be mocked/faked in tests.
- `HomeViewModel` loads customer data once and keeps it in UI state, so switching tabs does not trigger repeated API calls.
- Account data is mocked locally because JSONPlaceholder users API does not return bank account/balance details.
- Login is mock only (`testuser` / `Password123`) and passwords are not stored.
- Session is stored as a small local mock session (username + logged-in flag). No token/password storage.
- I used manual DI (`AppContainer`) instead of Hilt to keep setup light for this small project.
- Navigation is split into:
  - root flow: Splash -> Login -> Main
  - bottom nav flow inside Main: Home/Payments/Cards/Profile

## Build / run

### Requirements
- Android Studio (recent)
- Android SDK installed
- JDK 11+ (JDK 17 is fine)

### Steps
1. Open this project in Android Studio.
2. Let Gradle sync finish.
3. Run on emulator/device (minSdk 24).

Command line (Windows):

```powershell
.\gradlew.bat assembleDebug
```

APK output:

`app/build/outputs/apk/debug/`

## Tests

Run unit tests:

```powershell
.\gradlew.bat testDebugUnitTest
```

Tests included:

- `FakeAuthRepositoryTest` - checks mock login success/failure cases
- `LoginViewModelTest` - checks validation and login state updates
- `DefaultCustomerRepositoryTest` - checks API mapping (first user) and failure/empty cases
- `HomeViewModelTest` - checks home screen state for success/failure
- `LoginScreenTest` (androidTest) - simple Compose UI test for login validation

## Limitations / notes

- No real banking backend/auth.
- No password or sensitive credential storage.
- Session is only a mock local session (SharedPreferences).
- Payments and Cards are placeholders.
- Customer comes from JSONPlaceholder; account/balance data is static mock data.
- Error handling is basic (good enough for demo).
- Only a small test set is included.
