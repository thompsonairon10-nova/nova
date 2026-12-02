# IoTBench — SmartThings test suite (FIU)

- **Link:** https://github.com/IoTBench/ (project page: https://csl.fiu.edu/iotbench/)
- **What it holds (verified):** A micro-benchmark for evaluating information-leak detection in IoT apps: **19 hand-crafted malicious SmartThings apps** (Groovy) containing **27 data leaks** in total — 16 apps with a single leak, 3 with multiple — via Internet and messaging sinks. The apps were crafted from official and third-party apps to exercise hard analysis problems (multiple entry points, state variables, reflection, field sensitivity).
- **Pass evidence:** Ground truth only: each app's leaks are documented as comment blocks in its source, so a taint-analysis tool can be scored against them. There is no buggy/fixed pair and no test that fails before and passes after — the apps are deliberately leaky and stay that way.
- **WHY:** The leak is the lesson: source-to-sink paths are annotated in the ground-truth comments. Cause detail exists at the level of "this flow leaks", per app.
- **HOW:** Absent. No app ships a corrected version; removing the leak is the tool-evaluation exercise, not a record in the set.
- **Record shape / indexability:** 19 app records with in-source ground truth — indexable by app and leak count, but each pointer lands on a test case for analysers, not on a failure with a fix.
- **Size / format:** Small Groovy source suite under the IoTBench GitHub organisation.
- **Licence / maintenance:** Not stated on the project page as fetched. A static academic suite from the SmartThings era; not a living dataset.
- **Verdict: REJECT** — a well-made ground-truth suite for grading leak detectors, but it ships nothing about fixes and no pass-after evidence, so it fails the bar's HOW clause entirely.
