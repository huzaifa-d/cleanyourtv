# Cherry Launcher

Standalone Java / Android Views adaptation of CleanYourTV, pinned to
`76a9312cd9ac378fc8698f31427805af32c6f965`, with the approved Cherry Blossom home.
Imported from the native Aurora implementation in `huzaifa-d/GTvLauncher`;
there is no Flutter project or runtime in this module.
See `UPSTREAM.txt`, `THIRD_PARTY_NOTICES.txt` and this module's GPLv3 `LICENSE`.
The original CleanYourTV launcher, tools and root MIT licence are unchanged.
Contributor and Copilot guidance is in [AGENTS.md](AGENTS.md).

| Item | Value |
| --- | --- |
| Display name | Cherry Launcher |
| Application ID | `com.huzaifa.cherry.launcher` |
| Activity | `com.gathin.tvhome.AuroraActivity` |
| Minimum Android | 8.0 / API 26 |
| Version | 1.19 / code 20 |
| Fork / branch | `huzaifa-d/cleanyourtv` / `Cherry-Blossom` |

It installs alongside Neons and CleanYourTV. It does not choose default Home,
disable packages, run cleanup or enable services automatically.
Permissions are `ACCESS_NETWORK_STATE` for the connection icon and `INTERNET`
for the explicitly approved Redmond weather feature in this standalone fork.
`SCHEDULE_EXACT_ALARM` and `RECEIVE_BOOT_COMPLETED` support the daily standby
schedule and restore it after reboot.
`MODIFY_AUDIO_SETTINGS` allows the approved startup media-volume setting and lets
Cherry set media volume to absolute level 21 immediately
before opening YouTube or a configured SmartTube client, from either its shortcut or
All Apps. Other apps leave volume unchanged; Cherry does not restore the previous
level afterwards. Fixed-volume devices, ranges that exclude 21, and rejected adjustments
show a warning while still opening the app. External audio-system volume remains
firmware-dependent and needs a real-TV check.
There are no location, storage or privileged-settings permissions. The optional
Home-button service is protected by `BIND_ACCESSIBILITY_SERVICE` and runs only
after you enable it in the TV's Accessibility settings.

## Build

Requires JDK 17+ (also built with Microsoft OpenJDK 21), Android SDK 34 and
build-tools 34.0.0. The independent wrapper uses Gradle 8.9 / AGP 8.5.2.

Run from the repository root. Discover the installed JDK and SDK rather than
copying another workstation's paths. Set `JAVA_HOME` to the JDK root and
`ANDROID_HOME` to the SDK root (containing `platforms` and `build-tools`), or
use an existing local SDK configuration. Keep machine-specific paths out of
tracked configuration.

```powershell
Get-Command java
$env:JAVA_HOME
$env:ANDROID_HOME
.\cherry-blossom\gradlew.bat -p .\cherry-blossom --console=plain `
  :app:testDebugUnitTest :app:lintRelease :app:assembleRelease `
  :app:assembleDebugAndroidTest
```

Release APK: `cherry-blossom\app\build\outputs\apk\release\app-release.apk`.
Release builds use R8/resource shrinking and the local Android debug signing key
for personal sideloading, **not a production distribution key**. Updates require
the same signing key.

## Custom Cherry theme

Cherry Blossom is a custom layered scene, not an upstream JSON theme or a
pre-rendered animation. Preserve the supplied artwork, blossom-shaped app
shortcuts, upright brand marks, subtle focus effects and wine-red settings drawer.
Archived Aurora/Blue Bokeh assets are not the current default.

Artwork/fonts are staged from this module's `assets` folder. The default switches
between the supplied 4K morning scene from Redmond's actual calculated sunrise
to sunset and the moon-free night scene otherwise, with a two-second crossfade.
Sunrise/sunset use fixed Redmond coordinates and America/Los_Angeles dates,
including daylight saving, independently of the TV's displayed timezone.
The offline SunCalc 1.9.0 approximation uses the standard apparent sunrise/set
altitude and is checked against USNO seasonal fixtures within two minutes;
it needs no internet or location access. A foreground-only callback initiates
each solar boundary; the existing minute tick and clock-change broadcasts also
refresh the scene. At night, a separate
Moon at (691,81) on the 960x540 scene (about 72% across / 15% down)
holds full for three visible seconds, then its curved
shadow transitions over two seconds to the current offline-calculated phase.
At dusk the hold starts after the background crossfade. Its texture is rotated,
not mirrored, for Southern orientation: waxing lights the left, waning the right.
The dark side retains faint earthshine, including at new Moon.

The intro runs once per launcher start at night and on entering each night, not
on midnight or every return from an app/panel. Hidden Home, screen-off and custom
MP4 selection pause it; Activity recreation preserves progress. Time/timezone
changes and the existing foreground minute tick refresh the schedule and phase.
System-disabled animation skips transitions but keeps the three-second hold.
The Moon is decorative all night, not a location-dependent rise/set simulation.
Illumination uses the SunCalc 1.9.0 astronomical approximation, checked against
USNO phase fixtures; it requires no network/location permission or new dependency.

Background plates are lossless 3840x2160 WebP copies of the supplied clean
morning/night PNGs, without baked foreground foliage or falling petals.
The supplied foreground overlay has cleaned edge colours, filled tiny alpha
pinholes and fully opaque solid flowers. A subtly dimmed, cooler night copy shares
the same mask. Foreground texture is not sharpened, resized or redrawn.
Layers are decoded to the output resolution; only the current scene stays
decoded outside crossfades. The transparent Moon
master is cropped/masked to a clean disc and downsampled to 512px. No video decoder
runs for the default scene. Custom MP4s retain their existing playback/fallback
behaviour without the lunar overlay or intro. The supplied blossom and
six petal textures retain their original resolution; disconnected faint alpha
debris was removed without inpainting, sharpening or upscaling. The source sheet
and logo SVGs remain under `assets\aurora\cherry\source`, outside APK staging.
Original PC files are unchanged. Archived Blue Bokeh/Aurora media remains in
source but is not included in this branch's APK. Artwork never downloads or
transcodes at runtime. No additional open artwork licence or rights to brand marks are
asserted; see `assets\aurora\CREDITS.txt`.

### Falling petals

Six supplied PNG textures drive sixteen independent petals, with a fixed random
seed so the arrangement is reproducible. Each petal is 1.0-1.9% of the scene
width, keeps its texture's aspect ratio and takes 14-36 seconds per fall.
Different starting phases, opacity (24-82%), lateral drift and a small sinusoidal
sway prevent the effect from moving as one sheet. Each fall turns the texture
340 degrees, fades in over its first 8% and out over its last 12%, and wraps
outside the visible top/bottom edges.

On the default background, the drawing order is distant artwork, Moon, rain and
ripples or snow when active, petals, stationary foreground foliage, then the Home UI.
Petals are independent of weather and remain present in dry, rainy and snowy scenes;
precipitation does not alter their count or motion. Both day/night passes sample the same
petal clock during the scene crossfade.

The petal clock advances only while Home is active and pauses behind panels,
other apps and screen-off. Custom MP4 backgrounds retain petals as a separate
overlay, but do not use the default scene's Moon, foreground or weather effects.
Petal elapsed time belongs to the view and restarts on Activity recreation;
unlike the Moon/rain/snow state, it is not saved. Disabling system animation stops
petal motion rather than running a hidden animation loop.

### Weather-driven layered rain and snow

Rain, subtle lake ripples, snow and falling petals draw between the distant scene/Moon
and the stationary near-camera foliage; apps and header stay above them. Entire layered scenes
crossfade together at Redmond sunrise/sunset. Rain uses cached output-resolution antialiased
sprites and a deterministic twelve-second field, with no full-screen software
buffer or per-frame bitmap allocation. Visible-time progress pauses behind
panels, other apps, screen-off and custom video, and survives recreation.
System-disabled animations hide precipitation and stop its frame callbacks.

Snow uses 680 independent small six-arm crystals with branching arms, gentle
sideways drift and rotation, spread across the scene. Its fixed appearance follows
the approved small-snowflake preview, not precipitation intensity. The cached
antialiased crystal images are created at the actual output resolution and reused
without per-frame bitmap allocation. Invisible wrap fades keep a deterministic
two-minute field seamless. Snow has its own saved visible-time clock and pauses
under the same conditions as rain. It does not accumulate or change the artwork.

Open-Meteo's current weather model for fixed Redmond, WA coordinates controls
precipitation in both day and night scenes. Positive snowfall or WMO snow codes
71/73/75/77/85/86 enable snow. Snow takes priority over rain for mixed conditions,
without rain streaks or lake ripples; the blossom petals remain.
The app makes HTTPS requests on one worker,
at most every fifteen minutes while default Home is visible. It does not use
device location, accounts, identifiers, telemetry or a background service.
Cached data expires after thirty minutes; unavailable, malformed or stale
weather falls back without precipitation. The model is not a local weather sensor.
Source: [Open-Meteo](https://open-meteo.com/), weather data under
[CC BY 4.0](https://creativecommons.org/licenses/by/4.0/).

Debug builds alone accept the `preview_rain` launch extra, with an explanatory
toast, for dry-weather emulator inspection. Release builds ignore it; ordinary
launches always follow automatic weather.

### Cherry drawer

The Home cog / Menu opens a rounded, Cherry-plum drawer on the right, with a dimmed
Home behind it. Background, All Apps and Home button setup stay inside the drawer;
Back returns to the originating tile, then closes the
main drawer. Show RAM defaults off and remains a persisted toggle. The date/clock header has
icon-only System settings and Google TV profile buttons, without a footer.
The Show RAM and Skip standby today pills are 24x14 logical pixels, with a
10-pixel circular thumb and two-pixel horizontal insets at both ends.
All Apps occupies row 3, column 1, replacing HDMI / Inputs. Back from All Apps
returns to that tile without closing the drawer.

"Created with ❤️ for Maahi" appears faintly at the bottom-left of Home after ten
cumulative visible seconds per launcher start. Panels, other apps and screen-off
pause the delay; Activity recreation preserves progress. Once shown it remains,
without taking D-pad focus or announcing itself through accessibility.
The small caption uses 30% text-colour opacity without a shadow or whole-view fade
to keep its edges clear while retaining the subtle appearance.

Drawer icons use official Google Material Symbols Rounded vectors, not custom
path approximations. Each glyph caches antialiased coverage at its actual pixel
size before hardware compositing, preserving smooth small edges without
upscaling a low-resolution icon. Focus colours and transparency are applied to
that reusable coverage; no full-panel software layer is needed.

Bluetooth, Screensaver and Accessibility open the TV's own settings pages.
Unavailable pages explain the limitation and offer System settings. The profile
button attempts the exported Google TV `ProfileChooserActivity` only when
installed and accessible; otherwise it reports unavailable. This is
firmware-dependent, not a universal profile-switching API. Cherry never enables
the stock launcher, changes Google accounts itself or requests extra permissions.
The Home-screen cog opens this custom drawer, not the native TV quick-settings panel.
The Home profile photo and network status stay visible but are not selectable or
clickable. Up from the top app row reaches the separate Home-screen cog; Down
returns to the remembered app. The cog turns rusted copper-brown on a 60%-black
circular tint while selected, and returns to white when focus leaves.
The clock and bilingual welcome have matching
subtle shadows. Closing the drawer restores cog focus.

Google Home replaces the About/credits tile and attempts the native smart-home
panel, not the stock Home screen. It requires enabled Google TV and Ambient Mode
packages and an accessible native panel; Google Home setup and account eligibility
remain Google's responsibility. Missing or blocked panels explain the limitation
without closing Cherry's drawer. No permission grants or package changes are
performed. Full third-party notices remain bundled in the APK.

Lunar edges use antialiased circle/ellipse geometry in a tiny cached bitmap at
output resolution, avoiding hard GPU clipping without blurring the crater
texture. The existing position, Southern orientation and phase timeline are
unchanged.

## Install and provide an MP4

Select an already authorised device from `adb devices -l`. Replace
`SELECTED_TV_SERIAL` below with its exact serial; these instructions do not
discover/connect to network TVs or change device authorisation.

```powershell
$adb=(Get-Command adb -ErrorAction Stop).Source
$serial='SELECTED_TV_SERIAL'
& $adb -s $serial install -r `
  '.\cherry-blossom\app\build\outputs\apk\release\app-release.apk'
```

Installing does not require opening Cherry. If launching it is also authorized
and will not interrupt playback:

```powershell
& $adb -s $serial shell am start -n `
  'com.huzaifa.cherry.launcher/com.gathin.tvhome.AuroraActivity'
```

Open **cog / Menu > Background** once. It displays the actual app-owned
directory, normally the following path for Android's primary user.
Android-device paths intentionally use `/`; PC paths use `\`.

Transfer to a temporary `.part` name, then rename it only when the push succeeds:

```powershell
& $adb -s $serial push 'A:\Users\modanish\Videos\Looping\Blue Bokeh.mp4' `
  '/sdcard/Android/data/com.huzaifa.cherry.launcher/files/backgrounds/Blue Bokeh.mp4.part'
if ($LASTEXITCODE -eq 0) {
  & $adb -s $serial shell mv `
    '"/sdcard/Android/data/com.huzaifa.cherry.launcher/files/backgrounds/Blue Bokeh.mp4.part"' `
    '"/sdcard/Android/data/com.huzaifa.cherry.launcher/files/backgrounds/Blue Bokeh.mp4"'
}
```

In Background, choose **Refresh files**, then the filename. Only complete,
direct-child `.mp4` files are listed; `.part`, subdirectories and paths outside
the app folder are ignored. Use a new filename rather than overwriting a playing
file. If a TV firmware denies ADB access to this app-specific folder, report that
restriction; the app does not broaden permissions or expose an import server.

**Uninstalling Cherry Launcher deletes its copied backgrounds and preferences.**
The PC originals and Neons are unaffected.

### Optional private profile and sounds

The app reads optional `profile.jpg`, `Login.mp3`, `Nav.mp3` and `Menu.mp3` directly from its
own files directory, normally
`/sdcard/Android/data/com.huzaifa.cherry.launcher/files/`. They are not bundled
in source or APKs and require no extra permissions. Transfer complete files
through temporary `.part` names as above, then launch the app again.
Uninstalling deletes these copies too; keep the originals on your PC.

The profile is a bounded, circular, 1.5x centre crop, displayed at three times
the original avatar's width and height without increasing the crop zoom. Login plays once per
launcher start, not on every return from another app. Navigation plays once
per focus move on Home and in the launcher's panels, replacing Android effects
without adjusting volume on each focus move. Rapid navigation stops the preceding sample
rather than stacking clicks. Sounds stop when leaving the launcher or turning
the screen off. With no custom files, the existing icon and sound behaviour
remain; invalid files are reported. SoundPool predecodes short samples, with
a limit of 1 MiB per sample (about 5.6 seconds of 44.1 kHz stereo audio).

`Menu.mp3` is optional blossom Home music. It is streamed with Android MediaPlayer,
not predecoded into the short-effect SoundPool. It resumes from an in-memory
bookmark on each return to visible Home, without looping. Opening the drawer, All Apps,
another app or the system dashboard, turning off the screen, or losing audio
focus saves its position, stops it and releases playback. Returning to Home seeks
to that position before playing. Restarting Cherry clears the bookmark. Natural
completion resets the bookmark to the beginning for the next Home return, but
does not immediately restart playback. Login and navigation effects are unchanged.
The music uses normal media volume. The first Home launch in a new Cherry process
sets the TV's media-volume index to 23 before sounds start. Returning from an app,
waking while the process remains alive, and Activity recreation preserve later
volume adjustments; a new Cherry process sets 23 again. Starting only the helper
or installing an update does not apply the volume. This affects other media apps,
not just Cherry music. Fixed-volume routes, unsupported ranges, blocked changes
or an unapplied volume report a warning without clamping or retrying.
Keep the private file outside source/APKs and transfer it through a temporary
`Menu.mp3.part` name before renaming it in the app-owned files directory.
Missing music preserves silent Home; invalid media is logged and reported.

The right-hand drawer uses a wine-red `#65192e` to `#280c17` gradient, warm white
labels and icons, and a pale `#f5dce7` focus tile with dark wine text. Its
layout, focus navigation and actions are unchanged.

## Controls

| Action | Result |
| --- | --- |
| Cold launch | No visible selection |
| Right / Down from idle | Netflix |
| Left from idle | Surfshark |
| Up from upper row / idle | Cherry settings cog |
| Up / Down between rows | Nearest mapped blossom |
| Left / Right in row | Adjacent shortcut; no wrapping |
| Profile and network status | Visible indicators only; no focus or click action |
| Left / Right / Up on cog | Keep focus on cog |
| Down from cog | Last row item, initially Netflix |
| OK on cog | Open Cherry's custom wine-red settings drawer |
| OK | Open shortcut or Cherry settings |
| All Apps in Cherry settings | Open the app library; Back returns to its drawer tile |
| Menu on Home | Cherry settings drawer |
| Back in panel | Close that panel |
| Back on Home | Clear selection |

The staggered upper row is Netflix, Prime, YouTube and Disney+; the lower row is
Apple TV, JioHotstar and Surfshark. Down maps the four upper shortcuts to
Apple TV, Apple TV, JioHotstar and Surfshark; Up maps the lower shortcuts to
Netflix, YouTube and Disney+. Down at the bottom and horizontal row edges stop.
Seven differently angled blossoms carry upright white marks at rest.
Surfshark uses its brand mark, turning teal on focus, and opens the installed
`com.surfshark.vpnclient.android` app. If absent, the shortcut reports that it is
not installed; it does not install the app or change VPN settings. Tailscale
remains installed and accessible through All Apps, without a Home blossom.
Default night scenes add a soft plum centre beneath each logo: 33% maximum
opacity, feathered to transparent over a 37px radius. The shading follows the
background crossfade without changing flower alpha or outer petals. Morning
and custom-video backgrounds retain the original unshaded blossoms.
Focus grows the blossom to 1.17x over 280 ms, then softly settles to 1.14x over
420 ms, with a faint warm inner pulse that fades away. This approved G5 effect
plays once per focus change, never on a loop. The flower still turns another
8 degrees and its upright logo changes to brand colours immediately, with no
selection box or persistent fill. Rapid focus changes cancel the old effect;
panels, inactive Home and detach cancel animations and remove the pulse.
System-disabled animation applies the final focus state without motion.
Disney+ uses the full pre-2024 dark-blue wordmark and blue/cyan gradient arc.
Apple TV uses Apple's pearlescent mark on focus. All Apps is labelled
and scrollable. Missing applications show a message, never a store redirect.
Native home glyphs are rasterised at output resolution, including Surfshark's
maximum 1.17x focus size. Brand images are decoded for that same peak output size,
bounded by the original asset resolution. Library icons use their displayed
pixel dimensions and a size-aware cache.
The clock uses the device's timezone and 12/24-hour preference.
The header's right side is time, circled network status, then circled cog.
Only the cog is selectable; the profile photo and network status never take
focus or react to clicks. The cog opens Cherry's existing custom wine-red drawer,
without requesting the TV's native dashboard. Closing the drawer restores cog focus.
Its small white status icon shows Ethernet or Wi-Fi when Android validates the
default connection's internet access, or a crossed-out connection otherwise,
including captive portals. An unusual validated transport uses a generic online
glyph. This is system-reported status, not a guarantee every service is reachable.
Updates use a foreground network callback, without polling or external requests.

The greeting starts with ten seconds of Urdu, then fifteen seconds of English,
using a gentle 400 ms fade/slide. Urdu uses bundled OFL-licensed Noto Sans Arabic with native
right-to-left shaping on one horizontal line, anchored beside the profile. Time-of-day updates preserve
the current language. The cycle stops behind panels and when Home is inactive;
returning starts a fresh Urdu interval.

Sixteen falling petals share six native textures in one Canvas view, with
independent 14-36-second cycles, varied opacity, phase, size, angle and drift.
Each cycle fades out before wrapping. Frame callbacks stop behind panels,
when Home is inactive and on detach; resuming does not advance hidden time.
System-disabled animation stops the petal loop. The background itself is still.

The hub contains Background, Show RAM, Skip standby today, Screensaver, All Apps,
Bluetooth, Accessibility, App management, Home button setup and Google Home.
System settings and Google TV profile actions are in its header. Removing the
HDMI / Inputs tile does not remap the TV's physical input/source button.

### Optional Home button

Open **cog / Menu > Home button setup > Open Accessibility settings**, then
enable **Cherry Launcher Home button** yourself. The setup shows its current
enabled status. Only Home is intercepted; screen content is not requested and
other buttons pass through. Holding Home launches once, not on every repeat.
Other Home remappers (including Key Mapper or Cinematic) may get the key first:
disable their Home mapping or helper before testing Cherry with the real remote.
Do not overwrite the enabled-service list or disable unrelated accessibility aids.
No default-Home or stock-launcher settings are changed. Turn the service off in
Accessibility to undo it. Force-stopping Cherry also stops its helper; reopen
the app and check Accessibility afterwards.

### Daily standby

Two independent standby alarms are enabled by default: **8:03 PM Monday-Friday**
and **8:30 PM every day**, using the TV's local clock. They go straight to
standby without a warning, including while Netflix or another app is open.
It is not a full shutdown.

Open **cog / Menu** and use **Skip standby today** at **row 2, column 1**.
It is a direct compact toggle, styled like Show RAM, not a separate standby page.
ON skips both cutoffs only for the TV's current calendar date. The exception
expires the next day; OFF restores tonight's cutoffs that have not passed.
Starting the TV or opening Cherry after 8:03 PM leaves 8:30 PM scheduled for
today. After 8:30 PM, each alarm waits until its next eligible date. A missed
cutoff is never caught up with an immediate shutdown.

Keep Android's exact-alarm access allowed and **Cherry Launcher Home button** enabled in
Accessibility: that existing helper performs Android's screen-lock action.
Standby requires Android 9 or later, even though Home works on Android 8.
The drawer no longer exposes the old readiness/status page or its alarm-access
shortcut; check Android's alarm/accessibility settings when diagnosing unavailable
standby. A failed timer attempt is logged, reported by a toast and retained in
the `daily_standby` preferences until a successful standby. A skip-setting save
failure reports an error and restores the switch to its stored value.

Two Android exact alarms run independently of the launcher screen, without a
new background service. The schedule is restored after reboot, app update,
clock/timezone changes and restoration of exact-alarm access. Delivery outside
the scheduled minute is ignored, and completion is tracked separately for each
cutoff. Repeated delivery of one cutoff cannot put the TV back to sleep again,
but waking the TV after 8:03 PM does not disable its 8:30 PM alarm. An already sleeping TV
stays asleep; the alarm can wake the CPU but never turns the screen on.
Force-stopping Cherry cancels Android alarms and disables its helper until
the app is reopened/re-enabled. Recheck Android's alarm access and the
accessibility helper afterwards.

### Code and regression test map

Implementation files below are in
[`app/src/main/java/com/gathin/tvhome`](app/src/main/java/com/gathin/tvhome).
Pure Java unit tests are in
[`app/src/test/java/com/gathin/tvhome`](app/src/test/java/com/gathin/tvhome);
device UI tests are in
[`app/src/androidTest/java/com/gathin/tvhome`](app/src/androidTest/java/com/gathin/tvhome).
Read the relevant code and tests before changing an effect; do not infer missing
behaviour from old screenshots or another launcher's implementation.

| Area | Implementation | Regression tests |
| --- | --- | --- |
| Scene timing, artwork layers and Moon | `ThemeBackgroundView`, `ThemeScene`, `RedmondSun`, `MoonPhase` | `RedmondSunTest`, `ThemeSceneTest`, `MoonPhaseTest`, `ThemeBackgroundTest` |
| Petal motion and drawing | `PetalMotion`, `PetalView` | `PetalMotionTest`, `CherryBlossomTest`, `RainBackgroundTest` |
| Blossom focus effects and layout | `BlossomTile`, `BrandShortcut`, `AuroraHomeView` | `CherryBlossomTest`, `CherryControlsTest` |
| Rain/snow model, rendering and weather | `RainField`, `RainPainter`, `SnowField`, `SnowPainter`, `RainWeather` | `RainFieldTest`, `SnowFieldTest`, `RainWeatherConditionTest`, `RainBackgroundTest`, `SnowBackgroundTest`, `RainWeatherTest` |
| Home navigation and settings drawer | `HomeNavigation`, `AuroraSettingsDialog`, `CherryDrawer` | `HomeNavigationTest`, `CherryDrawerTest`, `CherryControlsTest` |
| Standby deadlines, alarms and skip toggle | `DailyStandby`, `StandbyScheduler`, `StandbyReceiver`, `HomeKeyService`, `AuroraSettingsDialog` | `DailyStandbyTest`, `DailyStandbyMenuTest` |
| First-Home media volume and lifecycle | `AuroraActivity` | `StartupVolumeTest`, `AuroraLifecycleTest` |
| YouTube launch media volume | `AppCatalog`, `YouTubeVolume` | `YouTubeVolumeTest`, `AppCatalogLaunchTest` |

The installed application ID is `com.huzaifa.cherry.launcher`. The internal Java
namespace, activity and preference filename retain their original names.
This ID installs separately from the older `com.huzaifa.aurora.nativehome`:
Android does not migrate that app's private data automatically. Back up and copy
its app-owned files, then match the Background and RAM options through the UI
before removing the old installation. Later matching-signed updates to the new
ID preserve its own files and settings.

### Optional default Home

To select Cherry as Android's default Home explicitly, use the authorised TV
serial from the installation example:

```powershell
& $adb -s $serial shell cmd package set-home-activity --user 0 `
  'com.huzaifa.cherry.launcher'
& $adb -s $serial shell cmd package resolve-activity --brief --user 0 `
  -a android.intent.action.MAIN -c android.intent.category.HOME
```

Verify that resolution returns
`com.huzaifa.cherry.launcher/com.gathin.tvhome.AuroraActivity`.
Keep Google TV enabled for the native profile and Google Home integrations;
Cherry's cog opens its own drawer. Accessibility remapping is separate and is
not required when the firmware honours default Home. Sony's
power-on behaviour may still differ from Home resolution; test restart and
standby/wake separately.

Some Sony firmware accepts the command but still resolves Home to Google TV.
In that case, use the optional Home-button service above, keeping Google TV
enabled. Remapping the button does not guarantee launch on power-on or wake.

For automatic startup, enable **Home button setup > Open Cherry on power-on**.
This separate switch is off by default and requires the existing Cherry accessibility
helper. It opens Cherry once after a new Android boot and each screen wake, even over
a resumed app or HDMI input. It waits briefly for the firmware, never wakes the screen,
and waits for Android unlock. A remote key other than a power/wake/sleep key cancels
the pending automatic handover so a deliberate app or input choice wins. Google TV
or its profile chooser may appear first; this is not a replacement for Sony firmware.
Enabling the switch does not immediately open Home. Rebinding the helper or updating
Cherry during the same boot does not interrupt an app. Force-stopping Cherry or
disabling its helper prevents automatic startup. Turn the switch off to undo.
No new service, polling, screen-content access or launcher disabling is used.
Real-TV restart and standby/wake tests are required before claiming that Sony's
startup routing is fixed; a successful install or connected helper alone is not proof.

Custom MP4s play at **1x**. There is no speed selector; previously saved speed
values are ignored. Selection and RAM visibility persist across restarts and
in-place updates. **Default background** returns to the Cherry Blossom still.

Playback is silent, looping and centre-cropped through one Media3 ExoPlayer /
SurfaceView, with audio/text tracks disabled. Two references to the same local
clip form a repeating playlist, queuing the next loop without the native
MediaPlayer's end-of-file seek/decoder flush. Only one video decoder is used;
compressed buffering targets 4 MiB and five seconds, not decoded-frame
or dual-player crossfading. Custom video frames/motion are unchanged;
a visible discontinuity already in any supplied clip is not edited away.
Opening a panel, leaving Home, losing the surface or screen-off
releases the player. Returning restarts from the beginning. Failed, missing,
unsupported or timed-out media falls back to the still wallpaper without a retry
loop. Settings remain available to reset the source.

The RAM counter defaults off. Turning it off hides both lines and cancels polling;
there is no background polling service. Enabled readings run off the UI thread
at five-second intervals after the previous sample completes, only on active
Home:

| Reading | Meaning |
| --- | --- |
| App RAM (PSS), MiB | This process's proportional set size; denominator is total device RAM |
| TV RAM, GiB | `totalMem - availMem`, divided by total device RAM |

Android may cache PSS. It is not a full accounting of decoder/GPU memory in other
processes, and TV RAM includes the OS and all applications. Unavailable data is
labelled unavailable, not fabricated as zero.

## Verification boundaries

JVM policy tests, Android lint, release APK audit and local emulator UI tests are
separate from Sony hardware acceptance. Initial Cherry Blossom validation passes 34 JVM tests and
24 Android UI/playback tests on an isolated Android 14 TV / 960x540 emulator.
The final Apple TV/JioHotstar position swap is additionally checked against all
34 JVM tests and the four native navigation/lifecycle tests.
Icon tests cover physical output sizes through 4K; the release scene is also
inspected in the separate 1080p visible preview. Release lint has zero errors;
advisory warnings remain, including the programmatic-only view constructors.
APK auditing checks for
permissions, Flutter runtime and test media, verifies the signature, and checks
the staged Cherry Blossom assets and absence of bundled video.

An emulator cannot establish Sony remote/input compatibility, 4K AV1 decoder
behaviour, loop quality or real RAM savings.

Before calling this verified on the Sony TV, exercise app launch/return, all
inputs, actual ADB transfer, original Blue Bokeh at 1x, repeated panel
open/close, missing/corrupt media, sleep/wake and RAM toggling. Installation does
not make Aurora the default Home. No performance gain is claimed without
equivalent-workload release measurements on the same TV.

To run Android tests against an explicitly selected local emulator/device:

```powershell
$env:ANDROID_SERIAL='SELECTED_TEST_SERIAL'
.\cherry-blossom\gradlew.bat -p .\cherry-blossom --console=plain `
  :app:connectedDebugAndroidTest
```

The tests change only this app's preferences/files and open its native UI. Do not
run them against an arbitrary first connected device.
The bundled Android-test-only `playback-test.mp4` is a synthetic 320x180, one-second
H.264 fixture generated with FFmpeg's `testsrc2`; it is not the personal clip and
is not included in the release APK. It exercises actual file playback, looping,
fixed 1x playback despite legacy preferences, fallback and native-player release.
