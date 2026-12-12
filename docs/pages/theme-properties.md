---
title: Theme Properties
description: Define theme values as named properties and tokens instead of your own types.
---

## Installation

```kotlin
implementation("com.composables:composeunstyled-theming:{{compose_unstyled_version}}")
```

## Overview

Theme properties are an alternative to [providing your own types](strongly-typed-themes.md). Instead of a class, you describe each group of values as a `ThemeProperty` and each value in it as a `ThemeToken`.

Use them when your values are not known at compile time, such as a theme loaded from a design tool, or when you want the theme to [animate colors](color-schemes.md#animate-scheme-changes) between color schemes.

## Define properties and tokens

> [!NOTE]
> There is a new experimental API for defining theme values with your own Kotlin types. See [Strongly Typed Themes](strongly-typed-themes.md).

```kotlin
val colors = ThemeProperty<Color>("colors")
val background = ThemeToken<Color>("background")
val onBackground = ThemeToken<Color>("on_background")

val AppTheme = buildThemeV2 {
    properties[colors] = mapOf(
        background to Color(0xFFFAFAFA),
        onBackground to Color(0xFF0C0A09),
    )
}
```

A color scheme can replace individual tokens. Tokens it does not set keep their values from outside the `colorScheme {}` block:

```kotlin
val AppTheme = buildThemeV2 {
    properties[colors] = mapOf(
        background to Color(0xFFFAFAFA),
        onBackground to Color(0xFF0C0A09),
    )

    colorScheme(ColorScheme.Dark) {
        properties[colors] = mapOf(
            background to Color(0xFF020617),
        )
    }
}
```

## Read tokens

Read a token with `Theme[property][token]`:

```kotlin
Box(Modifier.background(Theme[colors][background])) {
    Text("Hello", color = Theme[colors][onBackground])
}
```

`Theme[property][token]` throws when the current theme does not define that property or token.
