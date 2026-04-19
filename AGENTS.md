# AGENTS.md - Android Development Guidelines

## Project Overview
- **Project Type**: Native Android Application (Java)
- **Build System**: Gradle with Kotlin DSL (AGP 9.1.0)
- **Min SDK**: 24 | **Target SDK**: 36 | **Compile SDK**: 36
- **Package**: `com.example.myapplication2`

## Build Commands

### Gradle Wrapper (Windows)
```bash
# Build debug APK
.\gradlew assembleDebug

# Build release APK
.\gradlew assembleRelease

# Clean build
.\gradlew clean

# Build with dependencies
.\gradlew build

# Install debug APK to connected device/emulator
.\gradlew installDebug
```

### Running Tests

```bash
# Run all unit tests
.\gradlew test

# Run a single unit test class
.\gradlew test --tests "com.example.myapplication2.ExampleUnitTest"

# Run a single unit test method
.\gradlew test --tests "com.example.myapplication2.ExampleUnitTest.addition_isCorrect"

# Run all instrumented tests (requires device/emulator)
.\gradlew connectedAndroidTest

# Run a single instrumented test
.\gradlew connectedAndroidTest --tests "com.example.myapplication2.ExampleInstrumentedTest.useAppContext"
```

### Lint and Analysis

```bash
# Run Android lint
.\gradlew lint

# Run lint for a specific build variant
.\gradlew lintDebug

# Run check (lint + tests)
.\gradlew check
```

## Code Style Guidelines

### General Principles
- Follow standard Android/Java conventions
- Use AndroidX libraries exclusively (no legacy support library)
- Keep classes focused; single responsibility principle

### Naming Conventions

| Element | Convention | Example |
|---------|------------|---------|
| Classes | PascalCase | `MainActivity`, `MyDeviceAdminReceiver` |
| Methods | camelCase | `onCreate()`, `lockScreen()` |
| Variables | camelCase | `devicePolicyManager`, `componentName` |
| Constants | SCREAMING_SNAKE | `REQUEST_CODE_ADMIN = 101` |
| Package | lowercase dot-separated | `com.example.myapplication2` |
| XML resources | snake_case | `activity_main.xml`, `device_admin.xml` |

### Import Organization
1. `android.*` imports
2. `java.*` / `javax.*` imports
3. Third-party (`junit`, `espresso`)
4. `androidx.*` imports
5. Project imports

### Java Language Rules
- Use `@Override` annotation consistently for overridden methods
- Mark class fields as `private` with accessor methods
- Use `final` for variables that don't change
- Prefer enhanced for-loops and lambdas where appropriate
- Always check for null before use

### Android-Specific Guidelines
- Use `Context` properly; avoid memory leaks (don't store Activity context)
- Use AndroidX components (`AppCompatActivity`, `ConstraintLayout`)
- Use `Log` class with appropriate log levels (d, i, w, e)
- Handle lifecycle methods properly; call `super.*` methods
- Use `startActivityForResult` or `ActivityResultLauncher` for activity communication

### Resource Conventions
- Store all strings in `res/values/strings.xml`
- Use proper resource qualifiers for different screen sizes/densities
- Use `ConstraintLayout` for complex layouts
- Follow Android naming: `type_name` (e.g., `btn_submit`, `tv_welcome`)

### XML Layout Guidelines
- Use meaningful IDs following pattern: `{viewType}_{description}`
- Use tools namespace for preview content
- Prefer `ConstraintLayout` over nested layouts
- Use proper content descriptions for accessibility

### Testing Guidelines
- Unit tests: Use JUnit 4 with `@Test` annotation
- Instrumented tests: Use AndroidJUnit4 runner with `@RunWith`
- Test naming: `methodName_expectedBehavior`
- Keep tests independent; don't rely on test execution order
- Use assertions with descriptive messages

### Error Handling
- Use try-catch for operations that may throw exceptions
- Log errors with `Log.e()` and include context
- Show user-friendly messages via `Toast` or `Snackbar`
- Handle null cases explicitly; avoid `NullPointerException`

### Commit Message Format
```
<type>(<scope>): <subject>

<body>
```
Types: `feat`, `fix`, `docs`, `style`, `refactor`, `test`, `chore`

Example:
```
feat(device-admin): add screen lock functionality

Implemented device admin receiver for timed screen locking feature.
Added permission declarations in AndroidManifest.xml.
```

## Project Structure
```
app/src/main/java/com/example/myapplication2/
├── MainActivity.java          # Main screen with lock functionality
└── MyDeviceAdminReceiver.java # Device admin broadcast receiver

app/src/main/res/
├── layout/                    # XML layouts
├── values/                    # Strings, colors, themes
├── xml/                       # Device admin policy XML
└── drawable/                  # Vector drawables

app/src/test/java/             # Unit tests (JVM)
app/src/androidTest/java/      # Instrumented tests (device/emulator)
```

## Dependencies
- AndroidX AppCompat 1.6.1
- Material Design 1.10.0
- AndroidX Activity 1.8.0
- ConstraintLayout 2.1.4
- JUnit 4.13.2 (test)
- AndroidX Test JUnit 1.1.5 (instrumented)
- Espresso 3.5.1 (instrumented)
