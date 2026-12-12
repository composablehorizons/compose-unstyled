---
title: Color Schemes
description: Define light, dark, and custom versions of your Jetpack Compose theme.
---

## Installation

```kotlin
implementation("com.composables:composeunstyled-theming:{{compose_unstyled_version}}")
```

## Define light and dark values

Provide a value inside a `colorScheme {}` block to use it only while that scheme is selected:

```kotlin
data class AppColors(
    val background: Color,
    val onBackground: Color,
)

val AppTheme = buildThemeV2 {
    colorScheme(ColorScheme.Light) {
        provide(AppColors(background = Color(0xFFFAFAFA), onBackground = Color(0xFF0C0A09)))
        defaultContentColor = Color(0xFF0C0A09)
    }
    colorScheme(ColorScheme.Dark) {
        provide(AppColors(background = Color(0xFF020617), onBackground = Color(0xFFF1F5F9)))
        defaultContentColor = Color(0xFFF1F5F9)
    }
}
```

When you apply the theme without a scheme, it follows the system: `ColorScheme.Light` in light mode and `ColorScheme.Dark` in dark mode. It switches when the system setting changes.

A color scheme can also set any content default, such as `defaultContentColor` or `defaultIndication`.

## Share values across schemes

Values provided outside a `colorScheme {}` block apply to every scheme. A scheme replaces only the values it provides itself:

```kotlin
val AppTheme = buildThemeV2 {
    provide(AppShapes(small = RoundedCornerShape(4.dp), large = RoundedCornerShape(16.dp)))
    provide(AppColors(background = Color(0xFFFAFAFA), onBackground = Color(0xFF0C0A09)))

    colorScheme(ColorScheme.Dark) {
        provide(AppColors(background = Color(0xFF020617), onBackground = Color(0xFFF1F5F9)))
    }
}
```

Both schemes use the same `AppShapes`. Only the dark scheme replaces `AppColors`.

## Choose a scheme yourself

Pass a `ColorScheme` when you apply the theme, for example to let people pick one in your settings:

```kotlin
@Composable
fun App() {
    var colorScheme by remember { mutableStateOf(ColorScheme.Light) }

    AppTheme(colorScheme) {
        AppContent(onColorSchemeChange = { colorScheme = it })
    }
}
```

Schemes are not limited to light and dark. Create your own by name:

```kotlin
val Sepia = ColorScheme("sepia")

val ReaderTheme = buildThemeV2 {
    colorScheme(Sepia) {
        provide(AppColors(background = Color(0xFFF4ECD8), onBackground = Color(0xFF433422)))
    }
}
```

## Animate scheme changes

Values change immediately when the scheme changes. Set `colorSchemeTransitionSpec` to animate `defaultContentColor` and the colors of [theme properties](theme-properties.md):

```kotlin
val AppTheme = buildThemeV2 {
    colorSchemeTransitionSpec = tween(durationMillis = 200)
    // ...
}
```

Values passed to `provide()` are your own types, so the theme cannot animate them. They always change immediately.

## API Reference

<ApiReference declaration="com.composeunstyled.theme.ColorScheme" />
<ApiReference declaration="com.composeunstyled.theme.buildThemeV2" />
