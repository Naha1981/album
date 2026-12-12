# Album

An Android app that reads the phone's gallery and makes an album out of it. You pick nothing. Nine photos, one template that belongs to the occasion, one tap to share.

This repository is the source of the app that ships from the public `album` repository's releases.

## What it does

- Reads the phone's gallery through the media store. There is no file picker anywhere in the app.
- Throws out what nobody wants in an album: thumbnails under 480 pixels, screenshots, extreme crops.
- Picks nine photos, one from each different day first, so the album spans time instead of one afternoon.
- Applies one of sixteen templates, each with its own palette: birthday, 21st, matric dance, white wedding, umembeso, lobola, graduation, baby shower, club night, amapiano groove, Sunday lunch, braai, church, couples, memorial, stokvel.
- Chooses the template from the person's words ("something for my mom's birthday", "lobola") or from **Surprise me**, which picks both the moment and the template.
- Shares the album as an image through the phone's share sheet, with the download link in the caption and in the footer of the image.

It asks for one permission, read photos. It has no internet permission, so no photo can leave the phone through the app. No accounts, no server, no analytics.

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

If your SDK or JDK live somewhere else, change `SDK` and `JDK` at the top of `build.sh`.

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
    StageView.java           everything is drawn here: the mark, the number, the prints, the arrival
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
- Motion with weight: the prints land one by one with overshoot and the number counts up as they land.
- Colour belongs to the occasion and is carried by the template strip under each print.

## Licence

The app code is NahaLabs'. The bundled fonts are under the SIL Open Font Licence and are fetched from the Google Fonts repository at build time.
