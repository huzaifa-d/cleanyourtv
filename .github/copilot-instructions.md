# Repository guidance

Read [AGENTS.md](../AGENTS.md) for shared repository and TV safety rules.
For Cherry Launcher requests, also read
[native-aurora/AGENTS.md](../native-aurora/AGENTS.md) and
[native-aurora/README.md](../native-aurora/README.md) before making changes.

Cherry Launcher is the standalone `native-aurora` module, not the upstream
`launcher` module. Keep changes in the requested module and preserve existing
uncommitted edits. Do not copy upstream build commands or size limits onto Cherry.

Treat editing, installing on a TV, launching an app, changing Home/accessibility
settings, and publishing to GitHub as separate scopes of authorization.
Require fresh explicit permission before each GitHub push or posting/resolving
review comments. A request to install on the TV does not authorize a GitHub push.
