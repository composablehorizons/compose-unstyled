---
title: Strongly Typed Themes
seoTitle: Create strongly typed Jetpack Compose themes
description: Build custom strongly typed Jetpack Compose themes.
---

> [!NOTE]
> This is an experimental API. Share your feedback in [GitHub Issues](https://github.com/composablehorizons/compose-unstyled/issues).

## Installation

```kotlin
implementation("com.composables:composeunstyled-theming:{{compose_unstyled_version}}")
```

## Define your types

Describe your design system with your own classes:

```kotlin
data class AppColors(
    val background: Color,
    val onBackground: Color,
    val primary: Color,
)

data class AppShapes(
    val small: Shape,
    val large: Shape,
)
```

Use data classes. The theme compares values with `equals()`, so your UI does not recompose when the theme provides an equal object again.

## Provide the values

Pass an instance of each type to `provide()` in `buildThemeV2 {}`:

```kotlin
val AppTheme = buildThemeV2 {
    name = "AppTheme"

    provide(
        AppColors(
            background = Color(0xFFFAFAFA),
            onBackground = Color(0xFF0C0A09),
            primary = Color(0xFF155DFC),
        ),
    )
    provide(
        AppShapes(
            small = RoundedCornerShape(4.dp),
            large = RoundedCornerShape(16.dp),
        ),
    )
}
```

Values are keyed by their class. Providing another value of the same class replaces the previous one.

## Read the values

Read a value by its type with `Theme.get<T>()`:

```kotlin
AppTheme {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Theme.get<AppColors>().background),
    ) {
        Text("Hello", color = Theme.get<AppColors>().onBackground)
    }
}
```

`Theme.get<T>()` throws when the current theme does not provide a `T`. The error message includes the theme's `name`, so name your themes to make these errors easier to trace.

## Read optional values

Use `Theme.getOrNull<T>()` when a theme might not provide a value. It returns `null` instead of throwing:

```kotlin
val shape = Theme.getOrNull<AppShapes>()?.small ?: RectangleShape
```

## Change values per color scheme

Provide the same type inside a `colorScheme {}` block to replace it while that scheme is selected:

```kotlin
val AppTheme = buildThemeV2 {
    provide(
        AppColors(
            background = Color(0xFFFAFAFA),
            onBackground = Color(0xFF0C0A09),
            primary = Color(0xFF155DFC),
        ),
    )

    colorScheme(ColorScheme.Dark) {
        provide(
            AppColors(
                background = Color(0xFF020617),
                onBackground = Color(0xFFF1F5F9),
                primary = Color(0xFF155DFC),
            ),
        )
    }
}
```

The whole object is replaced, so set every value. To select a scheme yourself or create custom ones, see [Color Schemes](color-schemes.md).

## API Reference

<ApiReference declaration="com.composeunstyled.theme.buildThemeV2" />
