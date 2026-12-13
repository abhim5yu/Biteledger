# BiteLedger

Native Android (Kotlin, Jetpack Compose, Material 3, Room). No WebView.

Open the `BiteLedger` folder in Android Studio, let Gradle sync, then Run.
Build check: `./gradlew :app:compileDebugKotlin`

## AI handover

Read this section first when starting a new AI chat on this repo.

### Current state
- Home screen was refactored to the Material 3 spec (TopAppBar + search IconButton, ExtendedFAB "Add person", filter chips with 8dp shape, single hero card, segmented People / Recent activity stacks, flat 80dp NavigationBar).
- Palette lives in `ui/theme/Color.kt` (scheme values + `LightSemanticColors` / `DarkSemanticColors`) and `ui/theme/Theme.kt`. Read semantic colors in screens with `biteColors()` (`ui/theme/SemanticColors.kt`).
- Dynamic (wallpaper) color is OFF (`BiteTheme(dynamicColor = false)`) so the spec palette applies. Light bg `#F8FAF6`, dark bg `#111411`.
- `M3Type` (in `Theme.kt`) is the stock Material 3 type scale. `BiteTypography` has weight/tracking-only styles with no sizes, so Home uses `M3Type.*` instead.
- `MainActivity` re-applies `enableEdgeToEdge` with a light/dark `SystemBarStyle` whenever the in-app theme changes (light theme = dark status bar icons).
- `InitialsAvatar` accepts optional `containerColor` / `contentColor`; Home passes the spec avatar colors.
- Status colors (`positiveColor()`, `destructiveColor()`) are in `ui/theme/Components.kt`.

### Known gaps
- The Home Search IconButton has an empty `onClick` (search is not implemented).
- "+ Add" on each person row calls `addDailyFood` (idempotent per day), same as the old quick-add.
- Not yet audited for hardcoded colors: `FriendScreen.kt`, `PeopleScreen.kt`, `HistoryScreen.kt`, `SettingsScreen.kt`. These now pick up the new scheme tokens but were not restyled to the segmented/M3 spec.
- Changes were not compiled locally. Verify with `./gradlew :app:compileDebugKotlin` or the preview-apk workflow.

### Rules to keep
- No gradients, no shadows (`shadowElevation = 0.dp`), no glow.
- Separate layers with tonal contrast. Use a 1px `outline` only for dividers.
- Use `MaterialTheme.colorScheme` tokens or `biteColors()`. Do not hardcode colors in screens.
- Keep dark and light readable: each text color must sit on its own surface token.

### Next steps
1. Build and visually check both themes on a device.
2. Implement Home search, or remove the button.
3. Apply the same segmented/M3 treatment to the other screens.
