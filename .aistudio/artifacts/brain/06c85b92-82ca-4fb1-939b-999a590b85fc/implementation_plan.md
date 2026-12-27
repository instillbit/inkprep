# PaperPrep — UPSC & State PCS Practice App

**PaperPrep** is a flat, ink-on-paper Android practice app for UPSC Civil Services and State PCS aspirants. It combines cursor-paginated MCQ sets, Previous Year Question (PYQ) filtering, local scorecard evaluation with optional negative marking, bookmarks/mistake tracking, and three live-switchable paper themes — powered by Firebase Firestore and Google Sign-In.

## User Review & Critical Decisions

> [!IMPORTANT]
> **Confirmed Phase 1 Choices**
> - **Flat Paper UI (Zero Shading)**: All panels, buttons, badges, and tiles use crisp `1.5.dp` solid ink borders and flat fills with **zero drop shadows, zero offset shadows, and zero gradients**, overriding the spec's `3.dp` offset shadow.
> - **Firebase & Google Sign-In**: Provision a live Firebase backend (Firestore + Firebase Auth) using **Google Sign-In via Jetpack Credential Manager**. Anonymous sign-in is not supported in this environment and will not be used.
> - **App Name**: **PaperPrep** across the launcher icon label, top bar wordmark, and project metadata.
> - **Gen AI Tab**: Remains visible in slot 3 of the bottom bar in an **inactive state with a `SOON` badge**, showing a short notice when tapped until Phase 2.

> [!NOTE]
> **Fresh Database & Question Upload**
> Your 109 MB question bank is ingested externally via your `upload_questions.js` script. Until you upload questions into the provisioned Firestore database (`questions`, `taxonomy_subjects`, and `metadata/app_stats`), **PaperPrep** displays clean, flat paper empty states with a refresh button rather than fake sample questions. Remember to configure your upload script to target the provisioned named Firestore database ID shown after setup.

> [!WARNING]
> **Catalog Read Access Choice**
> Because **PaperPrep** gates access behind Google Sign-In, the Firestore security rules will require authentication (`request.auth != null`) to read `questions`, `taxonomy_subjects`, and `metadata`, while keeping all writes to those catalog collections blocked from clients. User data (`users/{uid}`, `attempts`, `bookmarks`) stays strictly isolated to the signed-in owner.

## 1. Overview & Core Concept

- **What It Does**: Aspirants browse Subjects and Topics, filter PYQs by Exam Section and Year, solve chunked practice sets (10 or 15 questions at a time), evaluate results locally with UPSC `+2.0 / -0.66` marking and full explanations, and review bookmarked or missed questions.
- **Target Audience**: UPSC CSE and State PCS candidates who want a calm, distraction-free, high-readability study tool resembling printed test booklets.
- **Key Value**: Fast cursor-paginated Firestore reads (~15 taxonomy reads on start + strictly 10 or 15 questions per chunk), zero-read client-side scoring, offline disk caching, and three comfortable reading surfaces (Light paper, Beige newsprint, Dark matte ink).

## 2. User Experience & Visual Design

### Key User Flows
1. **First Launch & Sign-In**: A flat paper welcome sheet introduces **PaperPrep** with a tactile **Sign in with Google** button (with silent startup auto sign-in when previously linked). Once signed in, the user lands on **Explore** with their profile icon in the top-right corner.
2. **Explore & Topic Drilldown**: Filter chips (`ALL`, `UPSC`, State PCS slugs) and an in-memory search bar filter subjects and nested topics with zero extra Firestore reads. Tapping a subject opens its topic list with a quick `10 Qs / 15 Qs` chunk toggle.
3. **PYQ Mode**: Dedicated tab with Section and Exam Year chips populated from `metadata/app_stats`, launching a cursor-paginated PYQ set.
4. **Chunked Practice Solver**: Full-screen reading layout (bottom bar hidden) with a top progress bar, `Test Mode` / `Instant` toggle, horizontal question palette strip (`1..15`), UPSC multi-statement `\n` formatter, optional Coil image frame, Bookmark & Flag for Review toggles, and `Prev` / `Next` / `Evaluate Set` navigation.
5. **Evaluation Scorecard & Continuation**: Instant in-memory score readout (`+2.0 / -0.66` or `+1.0 / 0.0`), comic stamp (`SOLID!`, `KEEP GOING`, `REVIEW TIME`), inline Correct/Wrong/Skipped counts, filterable question-by-question review with explanations, automatic logging of wrong answers as mistakes, and a `Load Next 10/15 Questions` cursor button when more exist.
6. **Saved Bank**: Segmented `Bookmarks` | `Mistakes` tabs with expandable answer/explanation inspection, removal actions, and a `Practice Mistakes` button that launches up to 15 missed questions right back into the Practice Solver.
7. **Profile & Preferences**: Accessible from the top-right button on root tabs — displays account details & Sign Out, a **3-theme visual mini-card switcher** (`Light`, `Beige`, `Dark`), chunk size selector (`10` | `15`), UPSC Negative Marking toggle, and recent attempt history with accuracy metrics.

### Visual Identity & Theme
- **Aesthetic Direction**: Minimal flat editorial paper — printed exam booklet precision, crisp `1.5.dp` ink borders, `10.dp` rounded panel corners, and **strictly flat rendering** (no drop shadows, no offset shadows, no blur, no gradients).
- **Color Palette (90% Ink-on-Paper + 10% Semantic Splashes)**:
  - *Light (Crisp Paper)*: `#FAFAFA` canvas, `#FFFFFF` card surface, `#F0F0F0` muted fill, `#111111` ink & border.
  - *Beige (Newsprint)*: `#F4EDE0` canvas, `#FBF7EE` card surface, `#E8DEC8` muted fill, `#1C1915` ink & `#231F1A` border.
  - *Dark (Matte Ink)*: `#121212` canvas, `#1C1C1E` card surface, `#26262A` muted fill, `#F4F4F2` ink & `#E5E5E0` border.
  - *Semantic Splashes*: **Blue** (selected option, active tab pill, progress fill, `SOON` stamp, primary CTA), **Green** (correct answer, `SOLID!`, positive marks), **Red** (wrong answer, `PYQ` stamp, negative marks, mistakes).
- **Typography & Hierarchy**: Locally bundled Google Fonts (via `font-util`, no downloadable fonts) pairing **Plus Jakarta Sans** for crisp, readable long-form UPSC statements and bold titles with **JetBrains Mono** for uppercase badges, counters (`Q.04 / 15`), and metadata stamps.
- **Component Styling & Layout**: Custom flat-bordered components (`PaperCard`, `PaperButton`, `PaperBadge`, `PaperOptionTile`) adhering to `48.dp` minimum touch targets, edge-to-edge system bar insets, and responsive `600.dp` max content width for tablets/foldables.
- **Custom App Icon**: Flat ink-and-paper adaptive launcher icon for **PaperPrep**.

### Interactive Feedback & Motion
- **Flat Tactile Press**: Instead of translating toward a shadow, pressed cards and buttons shift subtly to a muted surface tint and slightly thicker ink border (`2.dp`) with crisp Material ripple feedback.
- **Dynamic Theme Transitions**: Switching between Light, Beige, and Dark updates the entire app and system status bar icon contrast immediately without restarting the activity.
- **Loading, Empty & Error States**: Clean monochrome bordered skeletons/spinners during chunk fetches, actionable empty states when collections have no uploaded documents yet, confirmation dialog before discarding an unsubmitted practice set, and snackbars for the inactive `Gen AI` tab and Firestore errors.

## 3. Key Product Decisions & Trade-Offs

- **True Flat Borders Over Offset Shadows**
  - *Chosen Approach*: `1.5.dp` solid ink borders with tonal press feedback and zero shadows.
  - *Why*: Matches your explicit request for a flat, shade-free paper UI while retaining strong editorial separation and accessibility.
  - *Alternatives Considered*: Keeping the spec's `3.dp` offset shadows (rejected per your answer) or borderless tonal blocks (lower crispness under bright glare).
- **Google Sign-In Gate via Credential Manager**
  - *Chosen Approach*: Mandatory Google Sign-In using `GetSignInWithGoogleOption` for interactive sign-in and `GetGoogleIdOption` for silent startup restore, with user-scoped data under `users/{uid}`.
  - *Why*: Anonymous authentication is unprovisioned in this environment, and Google Sign-In ensures persistent cross-device sync for bookmarks, mistakes, and attempt history with the future web app.
  - *Alternatives Considered*: Anonymous auth (prohibited/unprovisioned here) or local-only Room storage (would break shared Firebase backend requirement).
- **Named Firestore Database + Cursor Pagination**
  - *Chosen Approach*: Connect exclusively to the provisioned named Firestore database (`firestore_database_id`), enable offline disk persistence, cache `taxonomy_subjects` in memory, and fetch `chunkSize + 1` documents with `startAfter` cursors.
  - *Why*: Minimizes read costs against a 45k–55k question bank and detects whether a next page exists without an extra count query.
- **Local DataStore for UI Preferences**
  - *Chosen Approach*: Store theme mode, chunk size (`10`/`15`), and negative marking toggle in Jetpack DataStore, while syncing attempts and bookmarks to Firestore.
  - *Why*: Instant startup theme restoration before network calls finish and zero unnecessary Firestore reads for preference toggles.
- **Keep Gen AI Inactive Behind Feature Flag**
  - *Chosen Approach*: Render the 3rd bottom bar tab (`Gen AI`) at muted opacity with a blue `SOON` stamp and snackbar message, controlled by `FeatureFlags.GEN_AI_ENABLED = false`.
  - *Why*: Preserves 1:1 bottom-bar parity with the future web app and enables zero-refactor Phase 2 activation.

## 4. Technical Architecture & Data Strategy

### Architecture & Component Diagram
```text
┌──────────────────────────────────────────────────────────────────────┐
│                         PaperPrep Android App                        │
│  ┌───────────────────────┐   ┌────────────────────────────────────┐  │
│  │   Auth Gate Layer     │   │      Persistent Flat Paper Shell   │  │
│  │ Credential Manager    │──▶│ Top Bar: PAPERPREP + Profile Btn   │  │
│  │ (Google Sign-In Only) │   │ Bottom Bar: Explore|PYQs|GenAI|Saved│  │
│  └───────────────────────┘   └────────────────────────────────────┘  │
│                 │                              │                     │
│                 ▼                              ▼                     │
│  ┌────────────────────────────────────────────────────────────────┐  │
│  │              Screens & StateFlow ViewModels                    │  │
│  │  Explore & Topics  │  PYQs  │  Practice & Scorecard  │  Saved  │  │
│  │  Profile (Theme Switcher, Preferences, Recent Attempts)        │  │
│  └────────────────────────────────────────────────────────────────┘  │
│                 │                              │                     │
│                 ▼                              ▼                     │
│  ┌─────────────────────────────┐   ┌──────────────────────────────┐  │
│  │    Repositories Layer       │   │     Local Preferences        │  │
│  │ AuthRepo  │  QuestionRepo   │   │ DataStore (Theme, ChunkSize, │  │
│  │ (Safe Error + Result<T>)    │   │ Negative Marking Toggle)     │  │
│  └─────────────────────────────┘   └──────────────────────────────┘  │
└─────────────────┬────────────────────────────────────────────────────┘
                  │  Offline Persistent Cache
                  ▼
┌──────────────────────────────────────────────────────────────────────┐
│          Firebase Backend (Named Firestore DB + Auth)                │
│  ┌──────────────────────────────┐  ┌──────────────────────────────┐  │
│  │   Read-Only Catalog Data     │  │   Owner-Isolated User Data   │  │
│  │ • questions/{id}             │  │ • users/{uid}                │  │
│  │ • taxonomy_subjects/{slug}   │  │ • users/{uid}/attempts/{id}  │  │
│  │ • metadata/app_stats         │  │ • users/{uid}/bookmarks/{id} │  │
│  └──────────────────────────────┘  └──────────────────────────────┘  │
└──────────────────────────────────────────────────────────────────────┘
```

### Data Model & State
- **Catalog Entities (read-only from app)**:
  - `Question`: statement text, options, answer index/letter, explanation, subject/topic slugs & names, section, `isPyq`, exam year, paper, format, optional image URL, `metaTags`, `questionIndex`, `randBucket`.
  - `SubjectTaxonomy` & `TopicSummary`: pre-aggregated question & PYQ counts per subject and topic.
  - `AppStats`: total questions, exam sections, papers, and sorted exam years.
- **User Entities (strictly owner-scoped under `users/{uid}`)**:
  - `UserProfile`: display name, email, initials, preferences metadata, server timestamps.
  - `ChunkAttempt`: topic/subject metadata, total/correct/wrong/skipped counts, computed score & max score, server timestamp.
  - `SavedEntry` (`bookmarks` subcollection): full lightweight question snapshot plus `type` (`"bookmark"` or `"mistake"`) and server timestamp so the **Saved** tab and **Practice Mistakes** work offline with zero extra question reads.
- **Preferences State (DataStore)**: `themeMode` (`LIGHT` / `BEIGE` / `DARK`), `chunkSize` (`10` / `15`), `negativeMarkingEnabled` (`true` / `false`).

### Interactive Component & State Mapping
- **Auth Gate**: Silent startup `GetGoogleIdOption` check -> if unauthenticated, renders flat `AuthScreen` with interactive `GetSignInWithGoogleOption` button -> catches cancellation separately and resets loading state -> scopes main UI in `key(uid)` after sign-in.
- **Explore / Topic List**: Loads `AppStats` and `taxonomy_subjects` once into ViewModel state -> chip selection and search input filter purely in memory -> tapping a topic routes to `PracticeScreen` with the active `chunkSize`.
- **PYQ Screen**: Reads sections & years from cached `AppStats` -> updates selected filter state -> CTA launches `PracticeScreen` in cursor-based PYQ mode.
- **Practice & Evaluation ViewModel**: Loads chunk via `QuestionRepository` (`startAfter` cursor) -> tracks selected option map, review flags, active index, and `Test Mode` vs `Instant` toggle -> toggles bookmark immediately via `Result<Unit>` mutation -> `Evaluate Set` computes score in memory, writes 1 `ChunkAttempt` doc, batch-logs wrong answers to `bookmarks` with `type = "mistake"`, and swaps view to `EvaluationSummaryView` -> `Load Next` fetches the next page with the stored cursor.
- **Saved Screen**: Observes `users/{uid}/bookmarks` scoped to authenticated `uid` -> filters by `Bookmarks` / `Mistakes` segmented tab -> supports delete and launching a mistake practice session directly into `PracticeScreen`.
- **Profile Screen**: Observes DataStore preferences + recent `attempts` ordered by timestamp descending -> theme mini-cards update `ThemeMode` instantly -> `Sign Out` runs under `NonCancellable` and clears auth state.

### Firebase Security Rules & Verification Strategy
- Create a strict blueprint and hardened zero-trust `firestore.rules` file enforcing default-deny, authenticated reads on catalog collections (`allow write: if false`), and full owner isolation + schema validation (`isValidUserProfile`, `isValidAttempt`, `isValidSavedEntry`, bounded string sizes, immutable `createdAt`, `<= request.time` server timestamps) on `/users/{uid}` and its subcollections.
- Include the required composite indexes spec (`firestore.indexes.json`) and test the security rules locally via `firestore.test.js` against the Firestore emulator (single named database) before deploying rules via the Firebase RPC action.
- Preserve full schema compatibility for the future Phase 2 Next.js web app and `/api/remix` Gen AI endpoint.
