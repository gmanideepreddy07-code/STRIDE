# Performance report

M0: no runtime measurements. Do not infer startup, frame pacing, memory, battery or crash-free performance from successful compilation.

Measure cold/warm startup and frame timing using Macrobenchmark on representative Android 10 and current physical devices. Record device model, OS, refresh rate, battery state, build type, dataset size, sample count and percentile results. Measure background battery use against an idle control under the same conditions. Measure realtime latency only after a real backend exists.

Debug APK size is recorded in PROJECT_STATUS.md. The 50 MB target refers to a future optimized release; debug size is informational.
