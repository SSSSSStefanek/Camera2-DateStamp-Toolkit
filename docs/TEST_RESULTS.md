# Validation status — 2027-01-01

| Layer | Result |
|---|---|
| Pure Java core | PASS — 3090 assertions |
| Date options, capture snapshot, midnight UTC/Warsaw | PASS |
| Ink position, proportional fit, bounds across four corners | PASS — 128 deterministic random geometries per corner |
| Host invalid input cases | PASS |
| Android build / SDK / Gradle | NOT RUN — unavailable in preparation environment |
| Android instrumentation | NOT RUN — sources included |
| Preview app on phone | NOT RUN |
| Integration into a real camera save pipeline | NOT RUN |
| Device-specific PHAB Plus Camera DATE TEST12 | Owner confirmed appearance/functionality in earlier separate device-specific work; not evidence for the new code |

Host compilation used JDK compiler module 21 with Java 8 source/target options
(no full JDK ct.sym in the preparation environment). The ordinary JDK invocation
uses --release 8. This does not verify Android ABI, device graphics, font rasterization,
JPEG/EXIF behavior or full Android compatibility. CI is provided but has not run on GitHub.

Publication should clearly label this as a source alpha. Before advertising an Android
binary or any integrated host camera, run all applicable tests in the build guides.
