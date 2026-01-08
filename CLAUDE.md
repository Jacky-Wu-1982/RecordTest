# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build Commands

```bash
# Build debug APK
./gradlew assembleDebug

# Build release APK
./gradlew assembleRelease

# Clean build
./gradlew clean

# Run unit tests
./gradlew test

# Run instrumented tests (requires connected device/emulator)
./gradlew connectedAndroidTest

# Install debug APK on connected device
./gradlew installDebug
```

## Architecture

This is an Android native app (Java) using Repository pattern with layered architecture:

```
UI Layer (Activities/Fragments)
        ↓
Repository Layer (SummaryRepository)
        ↓
Data Layer: Local (Room DB) + Remote (Retrofit/OpenAI API)
```

### Core Data Flow

1. User selects file via `CreateFragment`
2. `FileParserFactory` routes to appropriate parser (TxtParser/WordParser/PdfParser)
3. `SummaryRepository` saves record with status "PARSING"
4. `OpenAiService` sends text to AI API for summarization
5. Result saved to Room database with status "COMPLETED"
6. `RecordsFragment` displays summary records

### Key Components

| Component | Location | Purpose |
|-----------|----------|---------|
| `SummaryRecord` | `data/local/entity/` | Room entity for summaries |
| `SummaryRepository` | `repository/` | Business logic coordinator |
| `OpenAiService` | `data/remote/` | AI API client |
| `FileParser` | `parser/` | Interface for file parsing |
| `FileParserFactory` | `parser/` | Parser selection factory |

### Configuration

API settings in `util/Constants.java`:
- Base URL, model, max tokens
- Summary prompt template
- Record status constants

User preferences stored via `PreferenceManager` (SharedPreferences).

### Supported File Types

- TXT: `TxtParser` (direct text read)
- Word (.docx): `WordParser` (Apache POI)
- PDF: `PdfParser` (PDFBox-Android)

## Project Constraints

- Min SDK 26 (Android 8.0)
- Target SDK 34 (Android 14)
- Java 8 compatibility required
- MultiDex enabled due to method count
