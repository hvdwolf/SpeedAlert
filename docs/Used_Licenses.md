# Licenses used by SpeedAlert

This is a short inventory of the app's own license, resolved Android runtime
dependencies, and the external map-data/API terms relevant to the app. The
dependency inventory is based on `:app:releaseRuntimeClasspath` resolved on
2026-12-05. Transitive dependencies can change when dependency versions change.
This document is informational and is not legal advice.

## App and runtime software

| Software | License | Short description |
| ---- | ---- | ---- |
| SpeedAlert source code | [MIT License](../LICENSE) | Permissive license allowing use, modification, and redistribution. Preserve the copyright and license notice. The software is provided without warranty. |
| AndroidX runtime libraries and AndroidX transitive libraries | [Apache License 2.0](https://www.apache.org/licenses/LICENSE-2.0) | Permissive license with copyright and patent grants. Include the license and notices when redistributing applicable components, and document significant changes. |
| Material Components for Android (`com.google.android.material:material`) | [Apache License 2.0](https://www.apache.org/licenses/LICENSE-2.0) | Permissive license with copyright and patent grants; retain required notices. |
| Kotlin standard library, Kotlin Coroutines, and JetBrains annotations | [Apache License 2.0](https://www.apache.org/licenses/LICENSE-2.0) | Permissive license with copyright and patent grants; retain required notices. |
| Apache Commons Compress and its resolved Commons Codec, Commons IO, and Commons Lang dependencies | [Apache License 2.0](https://www.apache.org/licenses/LICENSE-2.0) | Permissive license with copyright and patent grants; retain required notices. |
| Google Error Prone annotations and Guava ListenableFuture | [Apache License 2.0](https://www.apache.org/licenses/LICENSE-2.0) | Permissive license with copyright and patent grants; retain required notices. |
| Google Play Services Location and its Play Services base, basement, and tasks dependencies | [Android Software Development Kit License](https://developer.android.com/studio/terms.html) | Google's SDK license governs use of these Play Services artifacts; it is not an Apache-licensed component. |
| JSON-java (`org.json:json:20231013`) | [Public Domain](https://raw.githubusercontent.com/stleary/JSON-java/20231013/LICENSE) | The upstream license file declares the library public domain. |
| XZ for Java (`org.tukaani:xz:1.9`) | [Public Domain](https://repo.maven.apache.org/maven2/org/tukaani/xz/1.9/xz-1.9.pom) | The artifact metadata declares the package public domain. |
| Markwon is a markdown library for Android (`https://github.com/noties/Markwon`) | [Apache License 2.0](https://www.apache.org/licenses/LICENSE-2.0) | Permissive license with copyright and patent grants; retain required notices. |

The Apache-2.0 AndroidX artifacts resolved by the app include Activity,
Annotation, AppCompat, Architecture Components, CardView, Collection,
Concurrent Futures, ConstraintLayout, CoordinatorLayout, Core, CursorAdapter,
CustomView, ViewBinding, DocumentFile, DrawerLayout, DynamicAnimation, Emoji2,
Fragment, Interpolator, Legacy Support Core Utils, Lifecycle, Loader,
LocalBroadcastManager, Media, Print, ProfileInstaller, RecyclerView,
ResourceInspection Annotation, SavedState, Startup, Tracing, Transition,
VectorDrawable, VersionedParcelable, and ViewPager.

Android platform APIs and build-time tools/plugins are not listed as packaged
runtime libraries here.

## Map data and online services

These are data licenses or service terms, not licenses for SpeedAlert's source
code or Android libraries.

| Data or service | Terms | Short description |
| ---- | ---- | ---- |
| OpenStreetMap data used through Overpass/Nominatim and in applicable speed-limit data | [Open Database License 1.0 (ODbL)](https://opendatacommons.org/licenses/odbl/1-0/) | Open database license allowing use and adaptation subject to conditions, including attribution and share-alike requirements for certain uses or distributions of derivative databases. See the [OpenStreetMap attribution guidance](https://www.openstreetmap.org/copyright). |
| Public Nominatim service | [Nominatim Usage Policy](https://operations.osmfoundation.org/policies/nominatim/) | Service policy, separate from the ODbL data license. It sets identification and request-rate requirements and discourages periodic requests. Check the current policy before operating a client against the public service. |
| TomTom speed-limit and camera APIs/data | [TomTom Terms and Conditions](https://docs.tomtom.com/legal/terms-and-conditions/) | Proprietary service and data terms apply. A free personal API key does not make TomTom data open or ODbL-licensed; check the current plan limits and permitted uses. |
| Downloadable local speed-limit and camera databases | [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/) | The databases are licensed under CC BY 4.0. You may use, modify, and distribute them, provided you give appropriate credit. See the short version in [SpeedAlert_Databases License](https://github.com/hvdwolf/SpeedAlert_Databases/blob/main/LICENSE). |

