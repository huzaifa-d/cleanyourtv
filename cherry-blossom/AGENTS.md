# Cherry Launcher guidance

Read the root [AGENTS.md](../AGENTS.md) and this module's [README.md](README.md).
This file describes the existing standalone Cherry fork; it does not relax the
upstream launcher's restrictions or the shared TV safety rules.

## Scope and implementation

- Cherry uses Java and Android Views, not Flutter. Its application ID is
  `com.huzaifa.cherry.launcher`; its Java namespace remains `com.gathin.tvhome`,
  with `AuroraActivity` as the entry point. Do not rename these during unrelated work.
- Modify this module for Cherry requests, not `launcher`, upstream themes or
  device-cleanup scripts. The upstream 576 KB APK gate applies to `launcher`.
- Cherry has its own GPLv3 licence and bundled notices. Do not relabel it as MIT
  or remove third-party notices when changing assets or packaging.
- Existing permissions cover network state, approved weather requests, exact
  standby alarms, reboot recovery and startup media volume. Existing custom MP4
  support is intentional. These are not blanket permission for new networking,
  permissions, dependencies, background work or telemetry; discuss additions first.
- Re-read current files before editing and preserve unrelated edits and user
  deletions. Follow the existing helpers, strings and Android Views styling.

## Custom theme and effects

Cherry Blossom is a layered custom Java scene, not a `themes` JSON configuration.
Read the README's [custom theme](README.md#custom-cherry-theme),
[petal behaviour](README.md#falling-petals) and
[code/test map](README.md#code-and-regression-test-map) before changing visuals.

- Preserve the supplied 4K day/night art, unmodified-resolution foreground and
  six petal textures, blossom shortcuts, upright logos and wine-red drawer.
  Do not substitute archived Aurora/Blue Bokeh assets or flatten the layers.
- The default scene changes at offline-calculated Redmond sunrise/sunset in
  America/Los_Angeles, with a two-second crossfade. Preserve the night Moon's
  three-second hold, two-second phase transition and Southern orientation.
- Sixteen independent petals fall over 14-36 seconds with drift, sway, rotation
  and invisible wrap fades. They draw above rain/snow/Moon but below near foliage
  and the UI, and are not enabled/disabled by the weather.
- Petal motion pauses when Home is inactive; custom video retains petals as a
  sibling overlay. Petal elapsed time is not saved across Activity recreation.
  Do not confuse it with the separately saved Moon/rain/snow timelines.
- Snow uses small cached six-arm crystals and takes priority over rain/ripples.
  Keep the blossom petals during snow; do not add accumulation or weather-driven
  intensity changes. Both precipitation effects follow the existing weather cache.

## Behaviour to preserve

- Keep remote directional navigation deterministic, with visible focus, no edge
  traps and Back returning to the originating control before closing the drawer.
  Check text wrapping and larger system font sizes when changing compact controls.
- The lower Home row is Apple TV, JioHotstar and Surfshark. Surfshark occupies the
  rightmost blossom at navigation index 6 and opens `com.surfshark.vpnclient.android`.
  Preserve its output-resolution brand mark, white at rest and teal on focus.
  Keep Tailscale installed, without a Home blossom shortcut. The Surfshark shortcut
  does not install either app or change VPN connection settings.
- All Apps occupies drawer row 3, column 1, replacing HDMI / Inputs. Keep the
  drawer open beneath the app library; Back restores its All Apps tile and scroll
  position before another Back closes the drawer. Preserve panel ownership so
  Home animation and music do not resume behind either panel.
- Reuse the drawer's compact switch styling: a 24x14 logical-pixel track, a
  10-pixel circular thumb and two-pixel horizontal insets at both endpoints.
  Track drawable padding controls thumb inset; switch padding controls the gap
  from the label. Check both states and layout directions. Skip standby today is a direct
  toggle at row 2, column 1; changing its placement or meaning needs an explicit request.
- Standby uses the TV's local calendar date. Skipping today suppresses both
  cutoffs for today only, then each resumes on its next eligible date. Preserve
  independent alarm identities, reboot/timezone recovery and no late catch-up.
  The cutoffs are 8:03 PM Monday-Friday and 8:30 PM every day, including while
  another app is open. Android 9+, exact-alarm access and the enabled Home helper
  are required. The old standby/status subpage is no longer in the drawer.
- Pause decorative animation when Home is hidden or the screen is off; preserve
  recreation state and system-disabled-animation behaviour. Avoid per-frame
  allocations and full-screen software effects.
- Keep weather requests bounded to the existing foreground refresh policy and
  preserve stale/unavailable-data fallback. Do not add location collection or polling
  while Home is hidden.
- Home-button interception, default Home selection and power-on/wake launch are
  separate behaviours. Do not enable services or change system settings implicitly.
  Force-stopping Cherry can stop its accessibility helper.

## Build and verification

Use the module's Gradle wrapper, JDK 17+ and Android SDK platform/build-tools 34.
Discover actual installed paths and existing `JAVA_HOME`, `ANDROID_HOME` and
Gradle configuration; do not copy workstation-specific paths from earlier sessions.
See the README for the PowerShell build command and APK location.

For code changes, run the smallest relevant unit tests, release lint, the release
build, and compile Android UI tests when affected. Lint must have zero errors.
Add focused regression tests for changed behaviour. Do not change upstream CI or
its size gate to accommodate Cherry.

UI changes also need a real-TV screenshot inspection and directional/Back checks
when device interaction is authorized. Home-button interception requires a physical
remote press; an injected key is not proof. Report unit tests passed, UI tests
compiled, UI tests executed, APK installed and on-TV verification separately.
If the TV is unavailable or playback must not be disturbed, state what remains unverified.

## TV updates and private files

- Obtain permission to install; select and verify the exact target with
  `adb devices -l` and use `adb -s` for device commands. Do not hard-code a TV
  address or reuse an earlier address without checking the target.
- Confirm which app is requested when "install it" could mean Cherry or a
  shortcut's target app. Verify the target package after installation rather than
  treating a launcher shortcut as proof the app is installed. Third-party apps
  must come from supported official sources; do not silently use outdated APKs.
  Installing a VPN app does not authorize opening it, signing in or connecting it.
- Preserve the application ID, signing key, preferences and app-owned files.
  Use `adb install -r`; never uninstall, clear data or bypass signature/version
  protection to make an update succeed. Stop and explain installation failures.
- Check foreground playback before deployment. An install request is not
  permission to open Cherry, send remote keys, reboot, change default Home or
  toggle accessibility. Ask before interrupting playback for visual verification.
- Respect active coordination/transfer locks; never restart shared ADB or overwrite
  another session's staged files. Follow root backup and debugging-closeout rules.
- After installation, verify the installed APK checksum against the intended local
  build. This proves deployment identity, not visual correctness.
- Keep private photos, sounds, videos, backups, device identifiers, ADB keys and
  unredacted screenshots out of commits. Preserve `profile.jpg`, `Login.mp3`,
  `Nav.mp3`, `Menu.mp3` and backgrounds during updates. Use placeholders in shared
  instructions and redact screenshots before publication.
