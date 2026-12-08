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

## SDL3 bridge for Minecraft 26.3+ (`JavaApp/src/lwjgl/org/lwjgl/sdl/`)
Minecraft 26.3 replaced GLFW with SDL3 (`org.lwjgl.sdl.*`); LWJGL ships no iOS SDL natives and Amethyst's whole display/input layer is a GLFW bridge.
Instead of porting SDL3 to iOS, this is a **pure-Java replacement of the LWJGL SDL binding** (no natives) that translates SDL calls onto the existing GLFW shim:
- Exactly the 147 members of 37 classes that 26.3 references (extracted from the client jar's constant pool; every descriptor verified present).
- `SDLBridge`: GLFW callbacks (key/char/mouse/scroll/size/focus/close) -> SDL3 event queue; SDL_PollEvent drains it.
- `SDLKeymap`: GLFW key -> SDL scancode/keycode (US layout), key names, modifier mapping.
- `SDLVideo`: one real GLFW window; hidden utility/test windows RenderPearl creates are aliased to it; `SDL_GL_*` map to glfwMakeContextCurrent/SwapBuffers/SwapInterval, `SDL_GL_GetProcAddress` uses LWJGL's GL function provider.
- Vulkan reports "not available" so Minecraft stays on OpenGL. Message boxes print to the log.
- Compiled into the LWJGL jars by the existing JavaApp Makefile (no build changes).
Status: compiles; **untested on device**. Expect follow-up fixes (GL feature probing by RenderPearl, text input/IME, relative mouse).

## Progress report (2026-12-08)

### Working on device (iPhone 15 Pro, iOS 27.2.1, free Apple ID, JIT via StikDebug)
- Build pipeline on GitHub-hosted macOS 26 runners; IPA artifacts downloaded and pushed to LiveContainer over USB.
- Microsoft login, account picker and Play button flow (crash fixed in `485d65e8`).
- Java 25 selected and launched; compressed class pointers handled (`79db2093`, `a7c5ecc4`).
- **Minecraft 1.21.11 runs** (confirmed by user). 26.1.2 expected to work (not tested).
- Hide-controls / screen rotation crash on iOS 26/27 fixed (`3e95ae57`).

### Minecraft 26.3 (SDL3) progress
- Java 25 + LWJGL 3.4.1 spvc crash resolved (`b3670d0e`).
- SDL3 bridge added as pure Java over the GLFW shim (`763484fa`). SDL calls resolve; monitor setup runs.
- `MemoryUtil.memFree(PointerBuffer)` NoSuchMethodError fixed (`cf654402`).
- Window creation crash: `MacosUtil` loads JNA macOS natives, which iOS refuses. No-op `MacosUtil` shim added (`ca2f60d`). **Not yet verified on device**: the last build did not complete.

### CI status
- Builds `f0616d3` succeeded (about 4 min).
- Builds `cf65440`, `ca2f60d` and rerun `48056654352` were cancelled by GitHub at exactly 15 minutes with no logs. Cause not confirmed; likely runner-side.
- Duplicate queued runs from pushes were cancelled manually.

### Currently on phone
- `Amethyst-sdlfix2.ipa` (commit `f0616d3`): fails at `Window.<init>` (MacosUtil / JNA).

## TODO
1. Get a complete build of `ca2f60d` or later. Options:
   - Add a progress artifact upload (every few minutes) so a cancelled job still leaves logs.
   - Or use a different macOS runner label.
2. Push the IPA to LiveContainer and test 26.3 past window creation.
3. Expect next failures in graphics: RenderPearl checks for GL extensions (ARB_clip_control, multi-draw indirect, base instance) that MobileGlues may not expose.
4. Verify 26.1.2 boots (GLFW path).
5. Review SDL bridge gaps: text input/IME, relative mouse, key repeat.
6. Consider merging `fix/lwjgl-341` into `ios27-fixes` once stable.
7. Consider deleting `sdl-bridge` / `sdl-fix1` / `sdl-fix2` build folders to save disk space.
