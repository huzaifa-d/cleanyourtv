# Repository guidance

Read [AGENTS.md](../AGENTS.md) for shared repository and TV safety rules.
For Cherry Launcher requests, also read
[cherry-blossom/AGENTS.md](../cherry-blossom/AGENTS.md) and
[cherry-blossom/README.md](../cherry-blossom/README.md) before making changes.

Cherry Launcher is the standalone `cherry-blossom` module, not the upstream
`launcher` module. Keep changes in the requested module and preserve existing
uncommitted edits. Do not copy upstream build commands or size limits onto Cherry.

Preserve Cherry's current Home and drawer layout: Surfshark occupies the
rightmost lower blossom; Tailscale stays installed without a Home blossom.
All Apps replaces HDMI / Inputs in the options drawer.
See the module guidance for navigation, Back behaviour and compact switch geometry.

Treat editing, installing on a TV, launching an app, changing Home/accessibility
settings, and publishing to GitHub as separate scopes of authorization.
Require fresh explicit permission before each GitHub push or posting/resolving
review comments. A request to install on the TV does not authorize a GitHub push.
If an installation request could mean Cherry or a shortcut's target app, confirm
which app before installing. Adding a shortcut does not install its target app.
Installing a VPN app does not authorize signing in or starting a VPN connection.
