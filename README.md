# MedInfo

An Android app for looking up medicines in the [openFDA adverse event database](https://open.fda.gov/apis/drug/event/).
Search a brand or generic name and see what reactions have been reported against it, ranked by how
serious the reported outcome was.

Kotlin · Jetpack Compose · Material 3 · Hilt · Retrofit · Navigation Compose

## Running it

Open the project in Android Studio and let Gradle sync (it will download Hilt, KSP and Navigation
on first run), then run the `app` configuration on an emulator or device. The app needs internet
access; openFDA requires no API key at low request volumes.

Unit tests:

```bash
./gradlew test
```

## Architecture

Layered, unidirectional. Dependencies point inwards — `ui` knows about `domain`, `data` knows
about `domain`, and `domain` knows about nothing.

```
com.example.medinfo
├── MedInfoApplication.kt      @HiltAndroidApp — dependency graph root
├── MainActivity.kt            @AndroidEntryPoint — hosts the NavHost
│
├── domain/                    Pure Kotlin. No Android, no Retrofit.
│   ├── model/                 DrugCard, ReportedReaction, ReactionOutcome,
│   │                          DrugResult, DrugError
│   └── repository/            DrugRepository interface
│
├── data/
│   ├── remote/                Retrofit service + DTOs mirroring the openFDA wire format
│   ├── mapper/                DrugCardMapper — folds FAERS reports into domain models
│   └── repository/            OpenFdaDrugRepository implements DrugRepository
│
├── di/                        Hilt modules: OkHttp, Retrofit, dispatcher, repository binding
│
└── ui/
    ├── navigation/            NavHost + route definitions
    ├── search/                Search screen, ViewModel, UiState
    ├── detail/                Detail screen, ViewModel
    ├── components/            Shared composables
    └── theme/                 Material 3 light + dark colour schemes
```

### State

Each screen exposes a single `StateFlow<UiState>`. Screens collect it with
`collectAsStateWithLifecycle()` and render exactly one branch of a sealed `SearchState` —
`Idle`, `Loading`, `Success`, `Empty` or `Error`. Making these mutually exclusive at the type
level means the UI cannot get into contradictory states like "loading with a stale error banner".

Each composable is split into a stateful wrapper that injects the ViewModel and a stateless
`…Content` body that takes plain data and lambdas, so the body can be previewed and tested
without Hilt.

### Errors

The repository returns `DrugResult.Success` or `DrugResult.Failure(DrugError)`, where `DrugError`
is a sealed type (`Network`, `NotFound`, `RateLimited`, `Server(code)`, `Unexpected`). The UI maps
that onto `strings.xml`, so user-facing copy stays out of the ViewModel and can be localised.

### Reaction severity

openFDA reports carry a `reactionoutcome` code (1–6). `ReactionOutcome` maps those to a severity
rank, and `DrugCardMapper` aggregates every report for a drug to produce, per reaction term, the
worst outcome seen and how many reports mentioned it. Reactions are then ordered by severity and
then frequency, so the warnings surfaced first are the ones that matter rather than whichever
reports happened to come back first.

## A note on the data

FAERS is a database of *voluntary reports*. A reaction appearing against a drug means somebody
reported experiencing it while taking that drug — not that the drug caused it. Reports are
unverified and duplicates are common. The app shows openFDA's own disclaimer on every detail
screen. This is an informational tool, not medical advice.
