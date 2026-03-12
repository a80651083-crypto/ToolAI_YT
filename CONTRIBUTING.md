# Contributing to YouTube AI Assistant

Thank you for your interest in contributing! Here's how you can help.

## 🐛 Reporting Bugs

1. Check existing [Issues](../../issues) to avoid duplicates
2. Open a new issue with:
   - A clear, descriptive title
   - Steps to reproduce the bug
   - Expected vs. actual behavior
   - Device info (Android version, manufacturer, YouTube app version)

## 💡 Suggesting Features

Open an issue with the **feature request** label and describe:
- The problem you're trying to solve
- Your proposed solution
- Any alternatives you've considered

## 🔧 Pull Requests

### Setup

1. Fork the repo and clone your fork
2. Create a branch: `git checkout -b feature/your-feature`
3. Add your Gemini API key to `local.properties`
4. Build and test: `./gradlew assembleDebug`

### Guidelines

- Follow existing Kotlin code style and conventions
- Use Jetpack Compose for any new UI
- Keep the AccessibilityService scope minimal (YouTube only)
- Write meaningful commit messages
- Update documentation if needed

### Submitting

1. Push your branch to your fork
2. Open a Pull Request against `main`
3. Describe what your changes do and why

## 📝 Code of Conduct

Be respectful and constructive. We're all here to build something great.
