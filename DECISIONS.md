# Decisions: eu261-rules-engine

Non-obvious calls made while building this repo, with the date. Written by the AI agents that built it.
Sections are added as the build goes on. Every figure here comes from a command run in this repo.

## Build and toolchain log

### B1. Skeleton spike: rung 1 of the fallback ladder is green (2026-11-22)

- Result: JUnit Jupiter 5.14.4 with Surefire 3.6.1 passed first time. Rungs 2, 3 and 4 were not needed and not tried.
- Command that passed, in Windows PowerShell from the repo root: `.\mvnw.cmd -B verify`
- Also green in Git Bash: `bash ./mvnw -B verify`
- Toolchain as printed by `.\mvnw.cmd -v`: Apache Maven 3.9.16, Java 26.0.1 (Oracle), Windows 11, amd64.
- The pom compiles at release level 21. No JDK 21 run was made. Only JDK 26.0.1 is installed here.
- The first run started with no `~/.m2` folder, so it also warmed the Maven cache for this machine.

### B2. Maven Wrapper written by hand, hashes checked (2026-11-22)

Maven is not installed, so the wrapper files were fetched from Maven Central and checked by hand.

- `mvnw` and `mvnw.cmd` come unchanged from
  `https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper-distribution/3.3.4/maven-wrapper-distribution-3.3.4-only-script.zip`.
  SHA-1 of the zip as downloaded: `640f7c39ee902b630ada7e77086a6ddb9fceae56`. It equals the `.sha1` file beside it.
  The two debug scripts in the zip (`mvnwDebug`, `mvnwDebug.cmd`) are not copied.
- Maven itself: `apache-maven-3.9.16-bin.zip` was downloaded once to a scratch folder outside the repo.
  Its SHA-512 equals the published `.sha512` file
  (`ed41650d42485cfc243fad22158caf9cbb5dc408ce7a09ddb94dd42a019de929ca43065bfa450612cf12bf78b5cafa3884b96c090de326ff590448c933454af3`).
  Maven Central publishes no SHA-256 for it, so the SHA-256 of that same checked file was computed here with
  `sha256sum` and written into `distributionSha256Sum`:
  `5af3b743dd8b876b5c45da33b676251e5f1687712644abb4ee519ca56e1d89ce`.
  The wrapper scripts check the download against that value on every first use.
- `.mvn/wrapper/maven-wrapper.properties` has `distributionType=only-script`, so no wrapper jar is committed.

### B3. Plugins the pom does not pin (2026-11-22)

The pom pins the two plugins the spec names: `maven-compiler-plugin` 3.16.0 and `maven-surefire-plugin` 3.6.1.
The spec allows no other plugin in the pom. The `verify` lifecycle still runs the resources and jar plugins,
at the versions Maven 3.9.16 binds by default. As printed by the build here: resources 3.4.0 and jar 3.5.0.
They are fixed for as long as the wrapper pins Maven 3.9.16.

### B4. Workflow file: action versions (2026-11-22)

- `.github/workflows/ci.yml` uses `actions/checkout@v6`, `actions/setup-java@v5` and `actions/upload-artifact@v6`.
- Each tag was confirmed to exist on 2026-11-22 with `git ls-remote --tags https://github.com/actions/<name>`.
  That is a read-only listing of public tags. No account or token was used.
- Newer major tags were also listed (checkout v7, setup-java v6, upload-artifact v7). They were not chosen,
  because their inputs were not read at source tonight. Moving to them is a job for whoever first runs the workflow.
- The workflow has not been run. Nothing in this repo may say that it has.
- The artifact name carries the matrix operating system, because two legs may not upload under one name.
- Added beyond the spec's step list: `permissions: contents: read` and `fail-fast: false`.

### B5. Demo scripts (2026-11-22)

- `demo.cmd` is the four lines in the spec. `demo.sh` is the same with a `#!/bin/sh` first line added, so it can
  be started as `./demo.sh` on Linux.
- `tools/JavaCheck.java` exits 0 on this machine (JDK 26.0.1). The message for JDK 21 and older was not run,
  because no older JDK is installed here.
- Line endings and the executable bit follow `.gitattributes` and `git update-index --chmod=+x mvnw demo.sh`.
