<div align="center">

# Zalper

**Free 4K wallpapers for Android. Browse, favorite, and set in one tap.**

[![Release](https://img.shields.io/github/v/release/zapks-cloud/zalper?display_name=tag&sort=semver)](https://github.com/zapks-cloud/zalper/releases/latest)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
![Android 8.0+](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)
![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk&logoColor=white)

</div>

<p align="center">
  <img src="docs/screenshots/home.png" width="19%" alt="Home">
  <img src="docs/screenshots/categories.png" width="19%" alt="Categories">
  <img src="docs/screenshots/detail.png" width="19%" alt="Wallpaper">
  <img src="docs/screenshots/me.png" width="19%" alt="Me">
  <img src="docs/screenshots/onboarding.png" width="19%" alt="Welcome">
</p>

## Features
- Discover wallpapers, browse categories and colors, search.
- Set a wallpaper on the home screen, lock screen, or both.
- Favorites, download to `Pictures/Zalper`, share.
- Dark and light themes.
- In-app update page: checks for a new version, downloads it and starts the install.
- No ads, no account, no tracking.

## Install
Download the APK from the [latest release](https://github.com/zapks-cloud/zalper/releases/latest) and open it. Android may ask you to allow installs from your browser or file manager.

## Build
Requires JDK 17, Android SDK 34 and Gradle 8.7.

```
gradle assembleDebug
```

Release builds read `KEYSTORE_PATH`, `KEYSTORE_PASS`, `KEY_ALIAS` and `KEY_PASS` from the environment.

## Sources
Wallpapers come from `WallSource` implementations (`PixabayApi`, `WallhavenApi`) merged by `Sources`. Add a new class and register it there to plug in another source. Wallhaven requests use purity SFW only and stay under its 45 requests per minute limit.

## Credits
- UI design: [4K Wallpapers App UI](https://www.figma.com/community/file/1330738288338602030/4k-wallpapers-app-ui) by Dipen Dobariya, CC BY 4.0. Adapted for Android.
- Images from [Pixabay](https://pixabay.com) and [Wallhaven](https://wallhaven.cc). Images belong to their authors.

See [NOTICE](NOTICE) for details.

## License
MIT. See [LICENSE](LICENSE).
