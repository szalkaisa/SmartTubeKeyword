# SmartTube – Parental Keyword Filter fork

![The app screenshot](./images/browse_home.png)

This is a personal fork of SmartTube, a free and open-source media client for Android TVs and TV boxes. It adds a **parental keyword filter** so kids can't search for or watch videos on topics you've blocked (for example ASMR or mukbang videos).

Apart from the changes listed below, the app works the same as the original.

## Download

Latest build:

- [**Download for most TVs (arm64)**](https://github.com/szalkaisa/SmartTubeKeyword/releases/download/latest/smarttube_keyword_arm64-v8a.apk)
- [Download universal APK (works on all devices, larger)](https://github.com/szalkaisa/SmartTubeKeyword/releases/download/latest/smarttube_keyword_universal.apk)
- [Older 32-bit devices (armeabi-v7a)](https://github.com/szalkaisa/SmartTubeKeyword/releases/download/latest/smarttube_keyword_armeabi-v7a.apk)
- [x86 devices](https://github.com/szalkaisa/SmartTubeKeyword/releases/download/latest/smarttube_keyword_x86.apk)

If unsure, take the universal one. All builds: [Releases](https://github.com/szalkaisa/SmartTubeKeyword/releases).

## What's changed in this fork

### Blocked keywords (parental filter)

A new option under **Settings → Search → Blocked keywords (parental filter)**. Enter a list of words separated by commas, for example:

```
asmr, mukbang, eating show
```

Once set, the app:

- **Blocks searches** that contain a blocked keyword (typed or spoken) and shows "This search is blocked". Search suggestions containing a blocked keyword are hidden too.
- **Hides matching videos** from every list: Home, search results, channels, recommendations and the suggestions under the player.
- **Closes the player** if a matching video starts anyway, e.g. through autoplay, a link or casting from a phone.

How matching works:

- It checks the **video title and channel name**. Descriptions are not checked because they are full of unrelated tags.
- It **ignores capital letters, spaces and punctuation**: `asmr` also catches "A.S.M.R." and "#ASMR", and `mukbang` catches "Muk-Bang" and "muk bang".
- The list applies to **all profiles**, so switching profiles doesn't bypass it.

> [!IMPORTANT]
> Turn on **Settings → General → Protect settings with password**. Otherwise anyone can open Settings and remove the keywords.

Limitations: only the words you list are blocked, so add variants (e.g. "eating sounds"). A very short keyword may occasionally hide an unrelated video whose title happens to contain those letters.

### Installable builds from GitHub Actions

Release builds are signed with the standard debug key when no release signing key is configured. Without this, APKs built on a fork by GitHub Actions are unsigned and Android refuses to install them.

### Files changed

| File | Change |
| --- | --- |
| `common/.../prefs/BlockedKeywordData.java` | New: stores the keyword list and does the matching |
| `common/.../app/models/data/VideoGroup.java` | Hides matching videos from all lists |
| `common/.../app/presenters/SearchPresenter.java` | Blocks matching searches |
| `common/.../app/models/search/MediaServiceSearchTagProvider.java` | Hides matching search suggestions |
| `common/.../app/models/playback/controllers/VideoLoaderController.java` | Closes the player for matching videos |
| `common/.../app/presenters/settings/SearchSettingsPresenter.java` | Adds the settings option |
| `common/src/main/res/values/strings.xml` | New English texts |
| `smarttubetv/build.gradle` | Debug-key signing fallback |
| `.github/workflows/CI.yml` | Publishes the APKs to the "latest" release for the download links |

## Building and installing

1. Every commit to `master` builds the app automatically (or run **Build Debug APK** manually from the **Actions** tab). When the build finishes, the [download links](#download) above point to the new version.
2. Download the APK, copy it to a USB stick, open it on the TV with a file manager app and allow installing from that app when asked.

The app installs as **SmartTube Beta** next to any official SmartTube install. Uninstall the official one if the filter should be the only option.

**Updates:** this build doesn't get updates from the original project; decline any update it offers. To update, click **Sync fork** on GitHub and let the build run again.

## Device support

Android TVs and TV boxes (Android 4.3 or newer), including Google TV, Chromecast with Google TV, NVIDIA Shield and Fire TV devices released before October 2025. Not for phones, tablets, Samsung Tizen, LG webOS or Apple TV.

## Credits and license

Based on [SmartTube](https://github.com/yuliskov/SmartTube), released under the MIT License. See [LICENSE](./LICENSE) for the original copyright notice, which must be kept.

This software is provided as-is, without warranty of any kind. Use it in line with the rules that apply in your country and the terms of the services it connects to.
