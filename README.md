# BiteLedger

Native Android (Kotlin, Jetpack Compose, Material 3, Room). No WebView.

Open the `BiteLedger` folder in Android Studio, let Gradle sync, then Run.
Build check: `./gradlew :app:compileDebugKotlin`

## AI handover

Read this section first when starting a new AI chat on this repo.

### Current state
- Home screen was refactored to the Material 3 spec (TopAppBar + search IconButton, ExtendedFAB "Add person", filter chips with 8dp shape, single hero card, segmented People / Recent activity stacks, flat 80dp NavigationBar).
- Person details (`FriendScreen.kt`) was redesigned to the "Monochrome Dark" spec: 64dp top bar (back / title / more_vert menu with Remove friend), 8-lobed cookie avatar, balance card, Add payment + "₹25 for today" buttons, monthly calendar (food days = white end caps joined by a bridge track, today = outline ring, received-payment days = dot), and a selected-date card with edit/delete rows. The palette is private to that file (`DarkPerson` = spec hex values, `LightPerson` = monochrome light counterpart).
- Add / edit payment now happens in an AlertDialog opened from the "Add payment" button or an entry's Edit button.
- Palette lives in `ui/theme/Color.kt` (scheme values + `LightSemanticColors` / `DarkSemanticColors`) and `ui/theme/Theme.kt`. Read semantic colors in screens with `biteColors()` (`ui/theme/SemanticColors.kt`).
- Dynamic (wallpaper) color is OFF (`BiteTheme(dynamicColor = false)`) so the spec palette applies. Light bg `#F8FAF6`, dark bg `#111411`.
- `M3Type` (in `Theme.kt`) is the stock Material 3 type scale. `BiteTypography` has weight/tracking-only styles with no sizes, so new screens use `M3Type.*`.
- `MainActivity` re-applies `enableEdgeToEdge` with a light/dark `SystemBarStyle` whenever the in-app theme changes.
- `InitialsAvatar` accepts optional `containerColor` / `contentColor`.
- Status colors (`positiveColor()`, `destructiveColor()`) are in `ui/theme/Components.kt`.

### Known gaps
- The Home Search IconButton has an empty `onClick` (search is not implemented).
- "+ Add" on each Home row calls `addDailyFood` (idempotent per day).
- Person details: the "Payment due" card shows the selected date and its entry count; tapping it opens History. When food was already added today the "₹25" button is disabled and reads "Added today".
- Not yet audited / restyled: `PeopleScreen.kt`, `HistoryScreen.kt`, `SettingsScreen.kt`.
- Changes were not compiled locally. Verify with `./gradlew :app:compileDebugKotlin` or the preview-apk workflow.

### Rules to keep
- No gradients, no shadows (`shadowElevation = 0.dp`), no glow.
- Separate layers with tonal contrast. Use a 1px `outline` only for dividers.
- Use `MaterialTheme.colorScheme` tokens or `biteColors()`. Do not hardcode colors in screens (Person details is the documented exception).
- Keep dark and light readable: each text color must sit on its own surface token.

### Next steps
1. Build and visually check both themes on a device.
2. Implement Home search, or remove the button.
3. Apply the same treatment to People, History and Settings.


### Transaction insights (prototype)
- Settings -> Money insights opens a local bank-statement CSV importer.
- Users can search imported narration/counterparty text and see matching debit, credit, and net totals.
- CSV parsing supports common date, narration/description, debit, credit, amount, and Dr/Cr columns; bank export formats vary.
- Imported records currently remain in screen memory only and are not uploaded or persisted. Re-import after leaving the screen or restarting the app.
- This is not a live bank connection and does not implement Account Aggregator APIs or AI question answering. Do not request or store bank passwords, OTPs, or credentials.
- Counterparty extraction is heuristic: verify matches against the original bank statement before relying on totals.
