# hftchan/Amethyst-iOS fork: changes (branch `ios27-fixes`)

Target: iPhone 15 Pro (A17 Pro), iOS 27.2.1, free Apple ID (no extended-virtual-addressing), JIT via StikDebug.

| Commit | Change | Why |
|---|---|---|
| d2309129 | `.github/workflows/fork-build.yml` | Upstream workflows need their private self-hosted Macs (`J316sAP`, `MacStadium`); this builds on GitHub-hosted macOS and uploads `amethyst-ios-ipa` |
| 23857d91 | Boot JDK = Zulu 8 | Temurin has no arm64 JDK 8 for Apple-silicon runners |
| 181e73cc | `#include <mach/mach.h>` in `Natives/JavaLauncher.m` | `task_set_exception_ports` / `mach_task_self` undeclared on stricter SDKs |
| e09aa362 | Runner `macos-26` | Code uses `UIBarButtonItem.sharesBackground` (iOS 26 SDK); Xcode 16.4 cannot build it |
| (Java 25 fix) | `getJavaMajorVersion()` + compressed class space logic in `JavaLauncher.m` | `-XX:-UseCompressedClassPointers` is deprecated/broken on JDK 25. Java 25+ without ext-VA now uses `-XX:CompressedClassSpaceSize=128m` instead; Java 8-21 keep the old flag |
| (login crash fix) | `selectAccount:` in `Natives/LauncherMenuViewController.m` only calls `sendActionsForControlEvents:` on a real `UIControl`; otherwise walks the responder chain to `launchMinecraft:` | On iOS 26+ the Play button is a `UIBarButtonItem` whose sender is a `UIPlatformGlassInteractionView`; pressing Play with no account, then logging in, crashed with *unrecognized selector sendActionsForControlEvents:* (seen on device 2026-12-08) |
| (Java 25 selection fix) | `PLPreferences.m` default `java_homes` now lists `25`; `getSelectedJavaHome()` registers any bundled `java-N-openjdk` missing from saved prefs and no longer falls back to a too-old runtime | Device log 2026-12-08: Minecraft 26.3 asked for Java 25 but launched Java 17 (`UnsupportedClassVersionError` class file 69 vs 61). Java 25 was bundled but never registered in prefs, and the lookup kept the old version when nothing matched |
| (LWJGL 3.4.1 merge, PR #293) | Merged upstream PR #293 (`lwjgl-341-upstream`) onto `fix/lwjgl-341`: split `libs/lwjgl-3.3.3` & `libs/lwjgl-3.4.1` (incl. `lwjgl-spvc.jar` + `libspirv-cross.dylib`), deferred GLFW bridge init, per-thread JNIEnv, MobileGlues 1.3.4 (`fix-depth32` + glslang swizzle guard), `cloudfix.zip` | Device log 2026-12-08: Minecraft 26.3 booted on Java 25 and crashed with `NoClassDefFoundError: org/lwjgl/util/spvc/Spvc` because bundled LWJGL 3.3.3 lacked `spvc` |
| (control toggle crash fix) | Guarded all `self.ctrlView.subviews` loops in `SurfaceViewController.m`, `CustomControlsViewController.m`, and `JavaGUIViewController.m` with `isKindOfClass:ControlButton.class` | Device crash 2026-12-08: on iOS 26/27 UIKit inserts `UIKit._UIReparentingView` into `ctrlView.subviews`, so tapping the hide-controls button (or rotating) threw `-[UIKit._UIReparentingView canBeHidden]: unrecognized selector` |

## Java 25 flag behaviour
- Java <= 24, no ext-VA: `-XX:-UseCompressedClassPointers` (unchanged).
- Java 25+, no ext-VA: `-XX:CompressedClassSpaceSize=128m` (keeps compressed class pointers on).
- Ext-VA present: JVM defaults for Java 25+; Java <= 24 still gets the off flag unless `JVM_KEEP_UseCompressedClassPointers` is set (unchanged).
- Override with env var `AME_CCP_MODE=off|small|default` (Profile > environment variables), or add the flag to the profile's custom JVM args (they are appended last and win).
- Log line to look for: `[JavaLauncher] Java 25, extended VA=0, compressed class pointers mode=small`.

## Status
- CI builds green on `macos-26`.
- Java 25 fix + login crash fix + Java 25 selection: verified on device (`a7c5ecc`).
- LWJGL 3.4.1 (PR #293): merged on `fix/lwjgl-341`, building & testing on device for Minecraft 26.x.
