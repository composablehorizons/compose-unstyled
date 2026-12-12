---
title: Typography
description: Set default text styles in your theme and override them where your Compose UI needs them.
---

## Installation

```kotlin
implementation("com.composables:composeunstyled-theming:{{compose_unstyled_version}}")
```

## Set a default text style

Set `defaultTextStyle` in your theme. Every `Text()` inside the theme uses it when you do not pass a `style`.

<UnstyledDemo id="typography-default-text-style" />

## Define a type scale

Give each role in your type scale a name by providing your own typography type:

```kotlin
data class AppTypography(
    val title: TextStyle,
    val body: TextStyle,
)

val AppTheme = buildThemeV2 {
    provide(
        AppTypography(
            title = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold),
            body = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
        ),
    )
}

@Composable
fun Article() {
    Column {
        Text("Page title", style = Theme.get<AppTypography>().title)
        Text("The body text uses its own style.", style = Theme.get<AppTypography>().body)
    }
}
```

> [!TIP]
> To use Google Fonts in your type scale, use [Compose Google Fonts](https://github.com/composablehorizons/google-fonts). It bundles the fonts you list at build time, or downloads any Google Font while your app runs, on every Compose target.

## Override styles locally

Pass styling parameters to `Text()` when a single element differs:

```kotlin
Text("A bold status message", fontWeight = FontWeight.Bold)
```

Use `ProvideTextStyle` to change the inherited style for a subtree. Text outside it keeps its current style:

```kotlin
Column {
    Text("Standard content")

    ProvideTextStyle(LocalTextStyle.current.copy(fontWeight = FontWeight.Bold)) {
        Text("Important content")
        Text("This also uses the bold style")
    }
}
```

## API Reference

<ApiReference declaration="com.composeunstyled.Text" />
<ApiReference declaration="com.composeunstyled.ProvideTextStyle" />
