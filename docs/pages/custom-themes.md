---
title: Design Tokens Themes
seoTitle: Create custom Jetpack Compose Themes
description: Create a Jetpack Compose theme, apply it to your app, and set the defaults its content inherits.
---

> [!TIP]
> Want to use your own Kotlin types instead of tokens? Try the new experimental [Strongly Typed Themes](strongly-typed-themes.md).

## Installation

```kotlin
implementation("com.composables:composeunstyled-theming:{{compose_unstyled_version}}")
```

## Create a theme

Create a theme with `buildThemeV2 {}`:

```kotlin
val AppTheme = buildThemeV2 {
    name = "AppTheme"
}
```

Error messages include the theme's `name`, so name your themes to make errors easier to trace.

## Apply the theme

`buildThemeV2 {}` returns a composable. Wrap your app with it:

```kotlin
@Composable
fun App() {
    AppTheme {
        AppContent()
    }
}
```

## Add your own values

Compose Unstyled has no built-in colors, typography, or shapes. Your theme contains only the values you add. There are two ways to add them:

- [Strongly Typed Themes](strongly-typed-themes.md): describe your values with your own Kotlin classes.
- [Theme Properties](theme-properties.md): describe your values with named properties and tokens. Use this when your values are not known at compile time, or when you want the theme to animate colors.

## Set content defaults

A theme also sets the defaults that its content inherits:

```kotlin
val AppTheme = buildThemeV2 {
    defaultContentColor = Color(0xFF0C0A09)
    defaultTextStyle = TextStyle(fontSize = 16.sp)
    defaultIndication = rememberColoredIndication(color = Color.Black)
    defaultTextSelectionColors = TextSelectionColors(
        handleColor = Color(0xFF155DFC),
        backgroundColor = Color(0xFF155DFC).copy(alpha = 0.4f),
    )
}
```

| Default | Used by |
| --- | --- |
| `defaultContentColor` | `LocalContentColor`, which [Text](typography.md) uses when no color is set |
| `defaultTextStyle` | `LocalTextStyle`, which [Text](typography.md) uses when no style is set |
| `defaultIndication` | `LocalIndication`, which clickable components use for hover, press, and focus effects |
| `defaultTextSelectionColors` | `LocalTextSelectionColors`, which text fields and selectable text use |

> [!TIP]
> For the Material ripple, set `defaultIndication` to a ripple from [Compose Ripple Indication](https://github.com/composablehorizons/compose-ripple-indication). It works with any design system, without depending on Material.

To change a default for part of your UI, wrap it in `ProvideContentColor` or `ProvideTextStyle`:

```kotlin
Column {
    Text("Standard content")

    ProvideContentColor(Color(0xFFDC2626)) {
        Text("Error content")
    }
}
```

## Load values while the theme runs

The `buildThemeV2 {}` block is composable. You can call `remember`, read composition locals, and run effects in it. The theme recomposes when the values it provides change.

For example, a theme can start with a default font and switch to a custom one once it loads:

```kotlin
data class AppFonts(val body: FontFamily)

val AppTheme = buildThemeV2 {
    var body by remember { mutableStateOf<FontFamily>(FontFamily.Default) }

    LaunchedEffect(Unit) {
        body = withContext(Dispatchers.IO) { loadCustomFont() }
    }

    provide(AppFonts(body = body))
}
```

> [!TIP]
> To use Google Fonts, use [Compose Google Fonts](https://github.com/composablehorizons/google-fonts). It downloads any Google Font while your app runs, or bundles the fonts you list at build time, on every Compose target.

## Next steps

- Define light and dark versions of your values in [Color Schemes](color-schemes.md).
- Build a type scale in [Typography](typography.md).
- Bring an existing Android XML theme to Compose with [Android XML Themes](android-xml-themes.md).

## API Reference

<ApiReference declaration="com.composeunstyled.theme.buildThemeV2" />
<ApiReference declaration="com.composeunstyled.ProvideContentColor" />
<ApiReference declaration="com.composeunstyled.ProvideTextStyle" />
