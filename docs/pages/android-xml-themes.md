---
title: Use your Android XML themes in Jetpack Compose
description: A step-by-step guide on using your Android XML themes in Jetpack Compose, using Compose Unstyled.
social_image: /og_xml_themes.png
---

Use this guide when you migrate an Android app that keeps its design values in XML themes. Your Compose UI reads the
same values, so you do not maintain them in two places during the migration.

## Installation

```kotlin
implementation("com.composables:composeunstyled-theming:{{compose_unstyled_version}}")
```

## Example XML theme

This guide sets up a Compose Unstyled theme that reads its values from your XML theme. It uses the following XML theme
as an example:

```xml expandable
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <style name="AppTheme" parent="@style/Theme.NoActionBar">
        <item name="color_background">#FFFFFF</item>
        <item name="color_onBackground">#262626</item>
        <item name="color_primary">#3F51B5</item>
        <item name="color_onPrimary">#FFFFFF</item>

        <item name="textStyle_body">@style/Sans</item>

        <item name="spacing_small">4dp</item>
        <item name="spacing_medium">8dp</item>
        <item name="spacing_large">12dp</item>
    </style>

    <style name="Sans">
        <item name="android:textSize">18sp</item>
        <item name="android:fontFamily">@font/inter</item>
    </style>

    <attr name="color_background" format="color"/>
    <attr name="color_onBackground" format="color"/>
    <attr name="color_primary" format="color"/>
    <attr name="color_onPrimary" format="color"/>

    <attr name="textStyle_body" format="reference"/>

    <attr name="spacing_small" format="dimension"/>
    <attr name="spacing_medium" format="dimension"/>
    <attr name="spacing_large" format="dimension"/>

    <!-- Base theme that removes the action bar and makes the activity full screen-->
    <style name="Theme.NoActionBar" parent="">
        <item name="android:windowFullscreen">true</item>
        <item name="android:windowActionBar">false</item>
        <item name="android:windowNoTitle">true</item>
    </style>
</resources>
```

## Create your Compose theme

Create a theme with `buildThemeV2 {}` and wrap your app content with it. It works like Material's
[`MaterialTheme {}`](/docs/androidx.compose.material3/material3/components/MaterialTheme), except that it contains only
the values you give it.

```kotlin expandable
val AppTheme = buildThemeV2 {
    name = "AppTheme"
}

@Composable
fun App() {
    AppTheme {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("Hello Styled World!")

            UnstyledButton(
                onClick = { },
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier.clip(RoundedCornerShape(100)),
            ) {
                Text("Click Me")
            }
        }
    }
}
```

![Android XML themed app before connecting colors](/composeunstyled-v2-assets/xml-theme-guide/step_0.png)

The theme does not contain any XML values yet. The next sections add them.

## Use your XML colors

Describe your colors with a class:

```kotlin
data class AppColors(
    val background: Color,
    val onBackground: Color,
    val primary: Color,
    val onPrimary: Color,
)
```

Read each color from the XML theme with `resolveThemeColor()` and provide them to the theme:

```kotlin expandable
val AppTheme = buildThemeV2 {
    name = "AppTheme"
    val context = LocalContext.current

    provide(
        AppColors(
            background = resolveThemeColor(context, R.attr.color_background),
            onBackground = resolveThemeColor(context, R.attr.color_onBackground),
            primary = resolveThemeColor(context, R.attr.color_primary),
            onPrimary = resolveThemeColor(context, R.attr.color_onPrimary),
        ),
    )
}
```

> [!NOTE]
> Compose Unstyled does not inflate XML themes. The `resolveTheme*()` functions read attributes from the theme of the
> context you pass. `LocalContext` is the context that calls `AppTheme`. When you call it from your Activity's
> `setContent {}`, that is the Activity's `android:theme` from your _AndroidManifest.xml_.

Read the colors with `Theme.get<AppColors>()`:

```kotlin expandable
@Composable
fun App() {
    AppTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Theme.get<AppColors>().background),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ProvideContentColor(Theme.get<AppColors>().onBackground) {
                Text("Hello Styled World!")

                UnstyledButton(
                    onClick = { },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(100))
                        .background(Theme.get<AppColors>().primary),
                ) {
                    Text("Click Me", color = Theme.get<AppColors>().onPrimary)
                }
            }
        }
    }
}
```

![Android XML themed app with colors connected](/composeunstyled-v2-assets/xml-theme-guide/step_1.png)

`ProvideContentColor()` sets the color that `Text()` uses inside it, so the first text uses `onBackground`. Changes to
your XML colors now show up in your composables.

## Use your XML dimensions

Describe your spacing with a class:

```kotlin
data class AppSpacing(
    val small: Dp,
    val medium: Dp,
    val large: Dp,
)
```

Read each dimension with `resolveThemeDp()` and provide it next to your colors:

```kotlin
provide(
    AppSpacing(
        small = resolveThemeDp(context, R.attr.spacing_small),
        medium = resolveThemeDp(context, R.attr.spacing_medium),
        large = resolveThemeDp(context, R.attr.spacing_large),
    ),
)
```

Use it in your layout, for example to space the text and the button apart:

```kotlin
Text("Hello Styled World!")

Spacer(Modifier.height(Theme.get<AppSpacing>().large))

UnstyledButton(/* ... */)
```

![Android XML themed app with spacing connected](/composeunstyled-v2-assets/xml-theme-guide/step_2.png)

## Use your XML typography

Describe your text styles with a class:

```kotlin
data class AppTypography(
    val body: TextStyle,
)
```

Read each text appearance with `resolveThemeTextAppearance()` and provide it:

```kotlin
provide(
    AppTypography(
        body = resolveThemeTextAppearance(context, R.attr.textStyle_body),
    ),
)
```

Apply it to your content with `ProvideTextStyle()`:

```kotlin
ProvideTextStyle(Theme.get<AppTypography>().body) {
    ProvideContentColor(Theme.get<AppColors>().onBackground) {
        // ...
    }
}
```

![Android XML themed app with typography connected](/composeunstyled-v2-assets/xml-theme-guide/step_3.png)

`resolveThemeTextAppearance()` reads:

- Font size (`android:textSize`)
- Font family (`android:fontFamily`), including custom fonts
- Font weight and style (`android:textStyle`)
- Text color (`android:textColor`)
- Text shadow (`android:shadowColor`, `android:shadowDx`, `android:shadowDy`, `android:shadowRadius`)

## Add the Material ripple

To give your buttons the Material ripple of your XML app, add the
[Compose Ripple Indication](https://github.com/composablehorizons/compose-ripple-indication) library:

```kotlin title="app/build.gradle.kts"
implementation("com.composables:ripple-indication:1.1.1")
```

Set it as the theme's `defaultIndication`:

```kotlin
defaultIndication = rememberRippleIndication(color = resolveThemeColor(context, R.attr.color_primary))
```

<div class="w-full !h-[600px] not-prose bg-neutral-200 p-4 shape-medium mt-4 unstyled-xml-preview">
    <video autoplay muted loop class="h-full mx-auto !bg-transparent shape-medium unstyled-xml-preview-media unstyled-xml-preview-video">
        <source src="/composeunstyled-v2-assets/xml-theme-guide/ripple_effect.mp4" type="video/mp4">
    </video>
</div>

## The complete theme

```kotlin expandable
data class AppColors(
    val background: Color,
    val onBackground: Color,
    val primary: Color,
    val onPrimary: Color,
)

data class AppSpacing(
    val small: Dp,
    val medium: Dp,
    val large: Dp,
)

data class AppTypography(
    val body: TextStyle,
)

val AppTheme = buildThemeV2 {
    name = "AppTheme"
    val context = LocalContext.current

    defaultIndication = rememberRippleIndication(color = resolveThemeColor(context, R.attr.color_primary))

    provide(
        AppColors(
            background = resolveThemeColor(context, R.attr.color_background),
            onBackground = resolveThemeColor(context, R.attr.color_onBackground),
            primary = resolveThemeColor(context, R.attr.color_primary),
            onPrimary = resolveThemeColor(context, R.attr.color_onPrimary),
        ),
    )
    provide(
        AppSpacing(
            small = resolveThemeDp(context, R.attr.spacing_small),
            medium = resolveThemeDp(context, R.attr.spacing_medium),
            large = resolveThemeDp(context, R.attr.spacing_large),
        ),
    )
    provide(
        AppTypography(
            body = resolveThemeTextAppearance(context, R.attr.textStyle_body),
        ),
    )
}

@Composable
fun App() {
    AppTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Theme.get<AppColors>().background),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ProvideTextStyle(Theme.get<AppTypography>().body) {
                ProvideContentColor(Theme.get<AppColors>().onBackground) {
                    Text("Hello Styled World!")

                    Spacer(Modifier.height(Theme.get<AppSpacing>().large))

                    UnstyledButton(
                        onClick = { },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(100))
                            .background(Theme.get<AppColors>().primary),
                    ) {
                        Text("Click Me", color = Theme.get<AppColors>().onPrimary)
                    }
                }
            }
        }
    }
}
```

## API Reference

<ApiReference declaration="com.composeunstyled.theme.resolveThemeColor" />
<ApiReference declaration="com.composeunstyled.theme.resolveThemeDp" />
<ApiReference declaration="com.composeunstyled.theme.resolveThemeSp" />
<ApiReference declaration="com.composeunstyled.theme.resolveThemePx" />
<ApiReference declaration="com.composeunstyled.theme.resolveThemeInt" />
<ApiReference declaration="com.composeunstyled.theme.resolveThemeFloat" />
<ApiReference declaration="com.composeunstyled.theme.resolveThemeString" />
<ApiReference declaration="com.composeunstyled.theme.resolveThemeBoolean" />
<ApiReference declaration="com.composeunstyled.theme.resolveThemeTextAppearance" />
