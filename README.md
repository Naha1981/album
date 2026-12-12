# Album

An Android app that reads the phone's gallery and makes an album out of it. You pick nothing. Nine photos, one template that belongs to the occasion, one tap to share.

This is the source of Album, the app published as a release on this repository. The release named **Album v1** (version 1.0, 439,012 bytes) is the build to install. The source here is ahead of that build; the differences are listed at the bottom under **Not in this release yet**.

## What it does

This describes version 1.0, the build on the release page.

- Reads the phone's gallery through the media store. There is no file picker anywhere in the app.
- Throws out what nobody wants in an album: thumbnails under 480 pixels, screenshots and extreme crops.
- Picks nine photos, one from each different day first, so the album spans time instead of one afternoon.
- Applies one of sixteen templates, each with its own palette: birthday, 21st, matric dance, white wedding, umembeso, lobola, graduation, baby shower, club night, amapiano groove, Sunday lunch, braai, church, couples, memorial, stokvel.
- Chooses the template from the person's words ("something for my mom's birthday", "lobola") or from **Surprise me**, which picks both the moment and the template on its own.
- Shows the album on a dark stage: nine prints on paper, each with the template's colour strip under it, the count it kept and the total it read.
- Shares the album as an image through the phone's own share sheet, to WhatsApp, to Facebook, to family.

It asks for one permission, read photos. It has no internet permission, so no photo can leave the phone through the app. No accounts, no server, no analytics.

Version 1.0 has no app icon of its own: it shows the Android default launcher icon. The icon exists in this source and is not in that build.

## How to build the APK from scratch

You need a JDK 17 and the Android SDK command line tools. Nothing else: no Gradle, no Android Studio, no third-party libraries.

The build fetches the three bundled fonts on its first run, from the Google Fonts repository, because the fonts are open licence and there is no reason to commit binaries. Everything else is in this repository.

```bash
# 1. JDK 17 (any distribution). Check:
java -version    # must be 17 or newer

# 2. Android SDK: platform 34, build-tools 34.0.0
export ANDROID_SDK_ROOT=$HOME/android-sdk
sdkmanager --sdk_root=$ANDROID_SDK_ROOT --licenses
sdkmanager --sdk_root=$ANDROID_SDK_ROOT "platforms;android-34" "build-tools;34.0.0"
```

Then, from the root of this repository:

```bash
./build.sh
```

`build.sh` does the whole build, in about six seconds:

1. `aapt2 compile` compiles the resources into `build/flat/res.zip`.
2. `aapt2 link` links the manifest, resources and the `assets/` folder (the bundled fonts) into `build/base.apk` and generates `R.java`.
3. `javac` compiles the Java sources against `android.jar` into `build/classes`.
4. `d8` turns the class files into `build/dex/classes.dex`.
5. The dex is added to the APK, `zipalign` aligns it, and `apksigner` signs it with `album.jks`.

The signed APK is `build/album-v1.apk`. The keystore is created on the first build if it is missing; keep it, because Android only accepts an update signed with the same key.

If your SDK or JDK live somewhere else, set `ANDROID_SDK_ROOT` and `JAVA_HOME` before running it, or change the two paths at the top of `build.sh`.

## What is in here

```
AndroidManifest.xml          package, permissions, activity, the share provider
build.sh                     the whole build, SDK tools only
res/values/                  strings, colours, the dark theme
res/drawable/                the adaptive icon as vector drawables: the serif A, in the amber gradient, plus a monochrome layer for themed icons
res/mipmap-anydpi-v26/       the adaptive icon, square and round
assets/fonts/                where the build puts Instrument Serif and JetBrains Mono (fetched, not committed)
src/za/album/app/
    MainActivity.java        the screen: the album, the ask field, Surprise me, Share
    StageView.java           everything is drawn here: the wordmark, the number, the prints
    AlbumBuilder.java        pure logic, no Android: filter, choose nine, choose the template
    Gallery.java             reads the media store
    Template.java            the sixteen templates and their palettes
    ShareProvider.java       serves the shared image to the share sheet without exposing a file path
test/za/album/app/           JVM tests that run the real Activity and capture what it draws
```

`AlbumBuilder` and `Template` have no Android imports, so the choosing logic can be tested on a plain JVM as well as on a phone.

## Design

- Instrument Serif for the person's words and the numbers, JetBrains Mono for the small labels.
- A dark stage with warm light behind the prints, real shadows, prints that sit on a surface.
- Colour belongs to the occasion and is carried by the template strip under each print.
- One permission, one screen of work, no chrome: the album is the whole screen, and the ask field and the two buttons sit under it.

## Not in this release yet

These are in this source but not in the Album v1 build on the release page:

- The app icon. v1.0 shows the Android default icon; the adaptive icon, its monochrome layer and the legacy icons are in `res/`.
- The arrival: in this source the prints come in one by one with overshoot and the count runs up as they land. v1.0 draws the album at once.
- The A mark beside the wordmark on screen. v1.0 shows the wordmark only.
- The prompt line above the ask field, and the bordered field with the hint "type what you want". v1.0 has a quieter field with the hint "in your words".
- The download link in the share caption and in a footer strip on the shared image. v1.0 shares the image with no link.
- Layout that fits the ask block to the screen on short phones, and buttons that size to the screen width instead of fixed widths.
- Android 8 as the minimum. v1.0 runs on Android 7 and up.

## Licence

The app code is NahaLabs'. The bundled fonts are under the SIL Open Font Licence and are fetched from the Google Fonts repository at build time.
