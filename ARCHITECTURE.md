# Architecture

M0 dependency direction: app -> core:domain and core:design-system. Domain has no Android dependency. DemoViewModel owns synthetic UI state. Compose renders state and invokes commands. The demo package is app.stride.demo; no production flavor exists yet.

The small SharedPreferences repository is temporary and contains only synthetic completion IDs and UI choices. M2 replaces it with Room, repositories, StateFlow, explicit loading/error state, and dependency injection. Never store real health records or OAuth tokens in this preview store.

Planned boundaries: health adapters -> normalized private local records -> analytics; social repositories -> single network abstraction -> Supabase. Production rewards are awarded on the server, not by the demo domain. Health authorization is distinct from account authentication. No cloud raw health history by default.

Introduce feature modules when they contain real implementations. Avoid dozens of empty Gradle modules. Separate production and demo databases, identifiers, providers and build flavors before network code is introduced.
