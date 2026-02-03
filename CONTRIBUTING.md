# Contributing to Dextop

Thank you for considering contributing to Dextop! This document provides guidelines and instructions for contributing.

## Code of Conduct

### Our Pledge

We are committed to providing a welcoming and inspiring community for all. Please be respectful and constructive in your interactions.

### Our Standards

- Be respectful and inclusive
- Accept constructive criticism gracefully
- Focus on what is best for the community
- Show empathy towards others

## How Can I Contribute?

### Reporting Bugs

**Before submitting a bug report:**
- Check existing issues to avoid duplicates
- Collect information about the bug
- Try to reproduce on latest version

**Bug Report Should Include:**
- Clear title and description
- Steps to reproduce
- Expected vs actual behavior
- Screenshots if applicable
- Device info (model, Android version)
- App version

**Template:**
```markdown
**Device:** Samsung Galaxy S21
**Android Version:** 13
**App Version:** 1.0.0

**Steps to Reproduce:**
1. Connect external display
2. Launch app
3. ...

**Expected:** Window should appear
**Actual:** App crashes

**Logs:**
```
[paste logcat here]
```
```

### Suggesting Enhancements

**Enhancement suggestions should include:**
- Clear use case
- Why it's beneficial
- Possible implementation approach
- Mockups/wireframes if UI-related

### Pull Requests

**Before creating a PR:**
1. Fork the repository
2. Create a feature branch from `main`
3. Make your changes
4. Write/update tests
5. Update documentation
6. Ensure code passes all checks

**PR Guidelines:**
- One feature/fix per PR
- Clear commit messages
- Reference related issues
- Update CHANGELOG.md
- Add yourself to CONTRIBUTORS.md

## Development Setup

### Prerequisites

- **Android Studio**: Hedgehog (2023.1.1) or later
- **JDK**: 17 or later
- **Kotlin**: 1.9.21+
- **Git**: Latest version

### Initial Setup

1. **Clone the repository**
   ```bash
   git clone https://github.com/yourusername/dextop.git
   cd dextop
   ```

2. **Open in Android Studio**
   - File → Open → Select dextop folder
   - Wait for Gradle sync

3. **Run the app**
   - Connect Android device
   - Click Run button or Shift+F10

### Project Structure

```
dextop/
├── app/src/main/kotlin/com/dextop/
│   ├── di/              # Dependency injection
│   ├── domain/          # Business logic
│   ├── data/            # Data sources
│   └── ui/              # UI components
├── ARCHITECTURE.md      # Architecture documentation
├── EDGE_CASES.md       # Edge case handling
└── README.md           # User documentation
```

## Coding Standards

### Kotlin Style Guide

Follow the [official Kotlin style guide](https://kotlinlang.org/docs/coding-conventions.html):

- **Indentation**: 4 spaces (no tabs)
- **Line length**: 120 characters max
- **Naming**:
  - Classes: `PascalCase`
  - Functions: `camelCase`
  - Constants: `UPPER_SNAKE_CASE`
  - Private properties: prefix with underscore

### Code Formatting

```bash
# Format code
./gradlew ktlintFormat

# Check formatting
./gradlew ktlintCheck
```

### Comments and Documentation

- **Public APIs**: Must have KDoc comments
- **Complex logic**: Inline comments explaining why
- **TODO comments**: Include issue number

**Example:**
```kotlin
/**
 * Launches an app in a new desktop window.
 *
 * @param packageName Package name of the app to launch.
 * @param displayId ID of the display to launch on.
 * @return LaunchResult indicating success or failure.
 */
suspend fun launchApp(
    packageName: String,
    displayId: Int
): LaunchResult {
    // TODO(#123): Add support for launch options
    // ...
}
```

## Architecture Guidelines

### Clean Architecture

Dextop follows Clean Architecture principles:

```
UI Layer (Compose)
    ↓ depends on ↓
ViewModel (UI State)
    ↓ depends on ↓
Use Cases (Business Logic)
    ↓ depends on ↓
Repositories (Interfaces)
    ↑ implemented by ↑
Data Layer (Android APIs)
```

**Rules:**
- Domain layer has NO Android dependencies
- Use cases are single-purpose
- Repositories return Flow or suspend functions
- ViewModels expose StateFlow

### Dependency Injection

Use Hilt for DI:

```kotlin
@HiltViewModel
class MyViewModel @Inject constructor(
    private val useCase: MyUseCase
) : ViewModel()

@Module
@InstallIn(SingletonComponent::class)
object MyModule {
    @Provides
    @Singleton
    fun provideMyService(): MyService = MyServiceImpl()
}
```

### State Management

Use StateFlow for reactive state:

```kotlin
private val _state = MutableStateFlow(MyState())
val state: StateFlow<MyState> = _state.asStateFlow()

fun updateState() {
    _state.update { it.copy(field = newValue) }
}
```

## Testing

### Unit Tests

```kotlin
class MyUseCaseTest {
    @Test
    fun `test use case logic`() = runTest {
        // Given
        val useCase = MyUseCase(mockRepo)
        
        // When
        val result = useCase()
        
        // Then
        assertEquals(expected, result)
    }
}
```

### Compose UI Tests

```kotlin
@Test
fun testMyComposable() {
    composeTestRule.setContent {
        MyComposable(state = testState)
    }
    
    composeTestRule
        .onNodeWithText("Expected Text")
        .assertIsDisplayed()
}
```

### Running Tests

```bash
# Unit tests
./gradlew test

# Instrumented tests
./gradlew connectedAndroidTest
```

## Git Workflow

### Branch Naming

- `feature/description` - New features
- `fix/description` - Bug fixes
- `refactor/description` - Code refactoring
- `docs/description` - Documentation updates

### Commit Messages

Follow [Conventional Commits](https://www.conventionalcommits.org/):

```
type(scope): subject

body (optional)

footer (optional)
```

**Types:**
- `feat`: New feature
- `fix`: Bug fix
- `docs`: Documentation
- `style`: Formatting
- `refactor`: Code restructuring
- `test`: Adding tests
- `chore`: Maintenance

**Examples:**
```
feat(window): add snap-to-edge functionality

Implemented window snapping when dragged to screen edges.
Windows now snap to half-screen on left/right edges.

Closes #45
```

```
fix(display): handle null display on disconnect

Added null check to prevent crash when display
is disconnected during window operation.
```

### Pull Request Process

1. **Create PR** from your feature branch to `main`
2. **Fill out template** with description and checklist
3. **Wait for review** - address feedback
4. **CI must pass** - all tests, lint, build
5. **Squash and merge** after approval

## Review Process

### What Reviewers Look For

- **Functionality**: Does it work as intended?
- **Code Quality**: Is it clean and maintainable?
- **Tests**: Are there adequate tests?
- **Documentation**: Is it well-documented?
- **Performance**: Are there performance concerns?
- **Security**: Are there security issues?

### How to Review

- Be constructive and specific
- Suggest improvements with examples
- Approve if changes are minor
- Request changes if significant issues
- Ask questions if unclear

## Documentation

### When to Update Documentation

- Adding new features
- Changing existing behavior
- Adding dependencies
- Modifying architecture

### Documentation Files

- **README.md**: User-facing documentation
- **ARCHITECTURE.md**: Technical architecture
- **EDGE_CASES.md**: Edge case handling
- **KDoc**: Code documentation

## Release Process

### Versioning

We use [Semantic Versioning](https://semver.org/):

- **MAJOR**: Incompatible API changes
- **MINOR**: New functionality (backwards compatible)
- **PATCH**: Bug fixes (backwards compatible)

### Release Checklist

- [ ] Update version in `build.gradle.kts`
- [ ] Update CHANGELOG.md
- [ ] Run full test suite
- [ ] Build release APK
- [ ] Tag release in Git
- [ ] Create GitHub release
- [ ] Update documentation

## Community

### Communication Channels

- **GitHub Issues**: Bug reports and feature requests
- **GitHub Discussions**: Questions and ideas
- **Pull Requests**: Code contributions

### Getting Help

- Check existing issues and discussions
- Search documentation
- Ask in GitHub Discussions
- Be specific and provide context

## Recognition

Contributors will be:
- Listed in CONTRIBUTORS.md
- Mentioned in release notes
- Given credit in commit history

## License

By contributing, you agree that your contributions will be licensed under the MIT License.

---

**Thank you for contributing to Dextop!** 🎉
