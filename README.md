[![GitHub Release](https://img.shields.io/github/v/release/kotlua-project/kotlua-idea-plugin)](https://github.com/kotlua-project/kotlua-idea-plugin/releases)
[![IntelliJ IDEA](https://img.shields.io/badge/IntelliJ%20IDEA-2026.2%2B-000000?style=flat&logo=intellij-idea&logoColor=white)](https://www.jetbrains.com/idea/)
[![GitHub license](https://img.shields.io/badge/license-Apache%20License%202.0-blue.svg?style=flat)](https://www.apache.org/licenses/LICENSE-2.0)

# Kotlua Plugin

An IntelliJ IDEA plugin that connects [kotlua](https://github.com/kotlua-project/kotlua)
with the Kotlin IDE plugin to bring Lua target support to the K2 Analysis API.

## Installation

1. Download the latest `.zip` archive from [GitHub Releases](https://github.com/kotlua-project/kotlua-idea-plugin/releases).
2. Open **Settings... → Plugins** in IntelliJ IDEA.
3. Click the gear icon (**⚙️**) → **Install Plugin from Disk...** and select the downloaded `.zip`.
4. Restart the IDE.

## Building from Source

```bash
git clone https://github.com/kotlua-project/kotlua-idea-plugin.git
cd kotlua-idea-plugin

# Launch a sandbox IntelliJ IDEA instance with the plugin installed
./gradlew runIde

# Build the distributable plugin archive (build/distributions/*.zip)
./gradlew buildPlugin
```

To use an existing local IntelliJ IDEA installation instead of downloading one, set `local.ide.path` in `local.properties`:

```properties
local.ide.path=/path/to/IntelliJ IDEA
```

## License

Licensed under the [Apache License, Version 2.0](https://www.apache.org/licenses/LICENSE-2.0).
