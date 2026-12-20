# CLAUDE.md - Max Paint

## Rules (always follow)
- Java only. No Kotlin. No third-party libraries. No AndroidX extras unless unavoidable; ask first.
- Plain Android Views + custom Canvas (extend View, override onDraw/onTouchEvent).
- NO INTERNET permission. No ads, analytics, crash reporters, or network code.
- Build from command line with Gradle (./gradlew assembleDebug). No Android Studio steps.
- Android tablet only. Landscape + portrait must work.
- Child is 2 years old: big touch targets (min 72dp), no text menus, no small buttons, icons/colors only.
- Strings in Greek + English (res/values and res/values-el). No hardcoded UI text.
- Stickers are drawn in Java (Canvas paths) behind a Sticker interface, so images can replace them later.
- Store gallery files in app-private storage only.

## Working style
- Do ONLY the current phase. Do not start the next one.
- Minimal talk. No explanations, no summaries longer than 5 lines.
- Keep code small and simple. One class per file.
- After each phase: build must pass, then list what changed in <=5 bullets and how to test.
