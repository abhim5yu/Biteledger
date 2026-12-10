# BiteLedger

Native Android (Kotlin, Jetpack Compose, Material 3, Room). No WebView.

Open the `BiteLedger` folder in Android Studio, let Gradle sync, then Run.
Build check: `./gradlew :app:compileDebugKotlin`

## AI handover

Read this section first when starting a new AI chat on this repo.

### Current state
- Theme tokens live in `ui/theme/Color.kt` and `ui/theme/Theme.kt`. Light: white canvas, `#F2F2F2` cards, `#E4E4E4` chips. Dark: `#101010` canvas, `#1C1C1C` cards, `#2A2A2A` chips.
- Status colors (`positiveColor()`, `destructiveColor()`) are in `ui/theme/Components.kt` and switch by theme for contrast.
- `HomeScreen.kt` uses theme tokens only. No hardcoded grays.
- Not yet audited for hardcoded colors: `FriendScreen.kt`, `PeopleScreen.kt`, `HistoryScreen.kt`, `SettingsScreen.kt`, `AppNavigation.kt`. Check these for `Color(0x...)`, `Color.White`, or `Color.Black` before assuming dark mode is fixed everywhere.

### Rules to keep
- No gradients, no shadows (`shadowElevation = 0.dp`), no glow.
- Separate layers with tonal contrast. Use a 1px `outline` only for dividers.
- Use `MaterialTheme.colorScheme` tokens. Do not hardcode colors in screens.
- Keep `dark` and light readable: each text color must sit on its own surface token.

### Next steps
1. Audit the un-checked screens listed above for hardcoded colors.
2. Run `./gradlew :app:compileDebugKotlin` and visually check both themes.
