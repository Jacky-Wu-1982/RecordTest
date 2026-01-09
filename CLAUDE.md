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
Repository Layer (SummaryRepository, AudioRepository)
        ↓
Data Layer: Local (Room DB) + Remote (Retrofit/OpenAI API)
```

### Feature 1: Document Summarization Flow

1. User selects file via `CreateFragment`
2. `FileParserFactory` routes to appropriate parser (TxtParser/WordParser/PdfParser)
3. `SummaryRepository` saves record with status "PARSING"
4. `OpenAiService` sends text to AI API for summarization
5. Result saved to Room database with status "COMPLETED"
6. `SummaryListFragment` displays summary records

### Feature 2: Audio Recording Flow

1. User starts recording via `RecordingActivity`
2. `RecordingService` (foreground service) manages recording lifecycle
3. `AudioRecorder` captures PCM audio data at 16kHz/16bit/mono
4. `WaveformView` displays real-time audio visualization
5. On stop, PCM data saved as WAV file via `AudioRepository`
6. `AudioListFragment` displays recording records with playback via `AudioPlayer`

### Key Components

| Component | Location | Purpose |
|-----------|----------|---------|
| `SummaryRecord` | `data/local/entity/` | Room entity for summaries |
| `AudioRecord` | `data/local/entity/` | Room entity for audio recordings |
| `SummaryRepository` | `repository/` | Summary business logic |
| `AudioRepository` | `repository/` | Audio recording business logic |
| `OpenAiService` | `data/remote/` | AI API client |
| `AudioRecorder` | `audio/` | PCM audio capture using AudioRecord API |
| `AudioPlayer` | `audio/` | Audio playback using MediaPlayer |
| `RecordingService` | `service/` | Foreground service for background recording |
| `FileParser` | `parser/` | Interface for file parsing |
| `FileParserFactory` | `parser/` | Parser selection factory |

### Configuration

All constants in `util/Constants.java`:
- API settings: Base URL, model, max tokens, summary prompt
- Record status: PARSING, SUMMARIZING, COMPLETED, FAILED
- Audio specs: 16kHz sample rate, 16-bit depth, mono channel
- Recording status: RECORDING, ENCODING
- Max recording duration: 10 minutes

User preferences stored via `PreferenceManager` (SharedPreferences).

### Supported File Types

- TXT: `TxtParser` (direct text read)
- Word (.docx): `WordParser` (Apache POI)
- PDF: `PdfParser` (PDFBox-Android)

### UI Structure

- `MainActivity` hosts bottom navigation with tabs
- `RecordsFragment` contains ViewPager with `SummaryListFragment` and `AudioListFragment`
- `CreateFragment` handles file import
- `RecordingActivity` handles audio recording with waveform visualization

## Project Constraints

- Min SDK 26 (Android 8.0)
- Target SDK 34 (Android 14)
- Java 8 compatibility required
- MultiDex enabled due to method count
- Apache POI dependency conflicts handled via exclusions in build.gradle
