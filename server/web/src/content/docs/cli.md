---
title: Command line
description: The keyvault command-line tool, with its commands, flags, endpoints, exit codes, error messages and MCP tools.
section: developer
type: reference
order: 90
platforms: [linux, macos, windows]
related: [environments, coding-agents, agent-approvals]
---

`keyvault` is the command-line tool bundled with KeyVault on desktop. This page
lists its commands, flags, exit codes and errors, and the tools of its MCP
server. To set it up, see
[Run a command with an environment](/docs/environments/#run-a-command-with-an-environment).

The Microsoft Store and MSIX builds register a `keyvault.exe` app execution
alias. If the command is missing, enable `keyvault.exe` for KeyVault in Windows
**App execution aliases**. To select a specific install, use the full path
under **Location of the command-line tool** in KeyVault's settings.

## Commands

| Command | What it does |
| --- | --- |
| `keyvault help [<COMMAND>]` | Prints the help of a command, the same as `--help` |
| `keyvault mcp` | Runs the environment management MCP server over stdio |
| `keyvault run` | Runs a command with the variables of an environment |
| `keyvault agents setup` | Reviews SSH or GPG client configuration and asks before applying |
| `keyvault agents plan` | Prints a read-only JSON configuration plan |
| `keyvault agents apply` | Reads a reviewed JSON plan from stdin and applies it if files are unchanged |
| `keyvault agents undo <ssh\|gpg>` | Previews removal; `--review` asks before applying, `--apply` applies immediately |
| `keyvault agents verify` | Queries the specified agent through an installed client |
| `keyvault browsers status` | Shows which browsers can start the browser extension's connector |
| `keyvault browsers install` | Lets browsers start the connector, or repairs it |
| `keyvault browsers uninstall` | Removes the connector from browsers |

- `-h`, `--help` prints help for any command.
- `-V`, `--version` works on `keyvault` alone.
- `keyvault` without a command prints help and exits with `2`.

## Run flags

```sh
keyvault run --environment <ENVIRONMENT_ID> [--account <ACCOUNT>] [--socket <PATH>] -- <COMMAND> [<ARG>...]
```

| Flag | Value | Description |
| --- | --- | --- |
| `-e`, `--environment` | Environment ID | Required. The ID that **Copy ID** copies. KeyVault matches the remote ID first, then the local one. |
| `-a`, `--account` | Account ID or exact name | Limits the search to one account. Use it when an ID matches environments in several accounts. |
| `--socket` | Path | Connects to KeyVault at this endpoint instead of the default |

The `--` is required. Flags go before it, and everything after it is the
command and its arguments.

## Run behavior

- The variables override inherited ones. An empty value is set, not removed.
- On Linux and macOS, `keyvault` replaces itself with the command. Signals,
  input, output and the exit code are the command's own.
- On Windows, Ctrl+C reaches the command. Closing `keyvault.exe` ends the
  command and the processes it started.
- On Windows, a bare command name is found through `PATHEXT`, so `.cmd` and
  `.bat` files work. If the environment sets `PATH`, the search uses it.
- On Windows, names that differ only in case are rejected. A variable,
  including its name, holds at most 32,767 characters.
- While KeyVault asks for approval, `keyvault` prints "waiting for approval in
  KeyVault…". It waits until the prompt is answered or times out. Ctrl+C
  cancels the request.

## MCP server

```sh
keyvault mcp [--socket <PATH>]
```

The server supports MCP over standard input and output. It exits with `0` when
the client closes the connection, and with `1` after printing "KeyVault MCP
stopped. Open KeyVault and check the MCP configuration."

## MCP tools

| Tool | Arguments | Returns |
| --- | --- | --- |
| `authenticate` | None | The accounts you allow, with ID and name |
| `list_environments` | `account_id`, optional | Each environment's ID, account ID, name, variable count, and whether it's editable |
| `create_environment` | `account_id`, `name` | The new environment's ID and account ID |
| `rename_environment` | `environment_id`, `name`; optional `account_id` | The environment's ID and account ID |
| `list_variables` | `environment_id`; optional `account_id` | Each variable's name, source (`value`, `reference`, `unset` or `unsupported`) and whether it's set |
| `append_variables` | `environment_id`, `variables`: a list of `name` and an optional `value`; optional `account_id` | The environment's ID and account ID. Updates existing names in place and appends new ones. Without `value`, an existing value stays and a new variable is unset. |
| `create_local_env_file` | `environment_id`, `path`; optional `account_id` | The file's ID, environment ID, account ID, path, and status. Linux and macOS only. |
| `list_local_env_files` | Optional `environment_id` and `account_id` | Each file's ID, environment ID, account ID, path, status, and whether it's enabled |

- IDs are the ones **Copy ID** copies. `account_id` also accepts an exact
  unique account name.
- Keep each environment's `account_id` with its ID and pass both when selecting it.
  Without `account_id`, an ID shared by multiple accounts returns `ambiguous_environment`.
  A supplied account restricts lookup to that account.
- `list_local_env_files` lists all files without filters, one account's files with
  `account_id`, or one environment's files with `environment_id` and optional `account_id`.
  Files whose environment is unavailable appear only without filters, with `account_id: null`.
- No tool returns values, referenced items or file contents.
- `append_variables` can't create or overwrite a reference.
- There are no tools to delete, export or run commands.

## Browser connectors

`keyvault browsers` installs, repairs, reports and removes the connectors that
let browsers start the [Browser extension](/docs/browser-extension/). It works
for the current user only.

```sh
keyvault browsers status [--json] [--dev]
keyvault browsers install [--json] [--dev] [--browser <BROWSER>]...
keyvault browsers uninstall [--json] [--dev] [--browser <BROWSER>]...
```

| Flag | Value | Description |
| --- | --- | --- |
| `--browser` | Browser ID | `install` and `uninstall` only. Limits the command to this browser. Repeat it for more. Without it, `install` covers the browsers it finds, or all of them on Windows, and `uninstall` covers all of them. |
| `--dev` | None | Manages the connector of the extension's development build, `com.mahdiwafy.keyvault.keyvault.mahdiwafy.my.id`, instead of `com.mahdiwafy.keyvault`. Development builds of KeyVault always use it. |
| `--json` | None | Prints the report, or the error, as JSON on standard output |

`install` rewrites the list of extensions each connector allows: KeyVault's
extension, or its development build with `--dev`. A connector that allows any
other extension needs repair.

| Browser ID | Browser |
| --- | --- |
| `chrome` | Google Chrome |
| `chromium` | Chromium |
| `edge` | Microsoft Edge |
| `brave` | Brave |
| `vivaldi` | Vivaldi |
| `chrome-beta` | Google Chrome Beta |
| `chrome-dev` | Google Chrome Dev |
| `chrome-canary` | Google Chrome Canary |
| `edge-beta` | Microsoft Edge Beta |
| `edge-dev` | Microsoft Edge Dev |
| `edge-canary` | Microsoft Edge Canary, macOS and Windows only |
| `brave-beta` | Brave Beta |
| `brave-nightly` | Brave Nightly |
| `brave-origin` | Brave Origin |
| `brave-origin-beta` | Brave Origin Beta |
| `brave-origin-nightly` | Brave Origin Nightly |
| `firefox` | Firefox |
| `librewolf` | LibreWolf |
| `waterfox` | Waterfox |
| `zen` | Zen Browser |
| `floorp` | Floorp |

Some browsers share a manifest, so a command for one also changes the others:

- LibreWolf, Waterfox, Zen Browser and Floorp read Firefox's manifest:
  `firefox`, `librewolf`, `waterfox`, `zen` and `floorp` share it on every OS.
- On macOS, Brave and Brave Origin read Chrome's folder in every channel:
  `chrome` and the IDs that start with `brave` share a manifest.
- On Windows, each channel reads its stable channel's registry key, and Brave,
  Brave Origin and Vivaldi read Chrome's: `vivaldi` and the IDs that start
  with `chrome` or `brave` share a manifest and key, as do those that start
  with `edge`.

In Flatpak, KeyVault sees only the browsers' manifest folders that exist on
the host, listed in [Set up the extension](/docs/browser-extension/#set-up-the-extension). Only those
browsers can be set up. To add a browser, create its folder, then restart
KeyVault. KeyVault doesn't find Firefox's forks there: set up `firefox`, whose
manifest they read.

Each command prints one line per browser: its ID, its status and the path of
its manifest. `not found` lines show no path.

| Status | JSON `status` | Meaning |
| --- | --- | --- |
| `installed` | `installed` | The browser starts this copy's connector. |
| `not installed` | `missing` | The browser can be set up, but has no manifest. On Windows, every browser can. |
| `needs repair` | `stale` | The manifest, its registry key, the Flatpak wrapper or a copy of the connector differs from what `install` writes, or is a file `install` refuses to edit. |
| `not found` | `browser_absent` | Linux and macOS only. Neither the browser nor a manifest was found. |

With `--json`, the report holds `version`, `packaging` (`native`, `flatpak`,
`appimage` or `msix`) and a `browsers` list. Each entry has `browser`, `status`,
`detected`, `installable`, `manifest` and `host`, plus `registry_key` on
Windows. `installable` is whether `install` sets the browser up: always on
Windows, elsewhere when `detected`.

On failure, the command exits with `1`. It prints the message to standard
error, or, with `--json`, an object with `code` and `detail` to standard
output. The object also has `path` or `browser` when the message names one,
and `alias` when `path` is the connector's MSIX alias.

| Code | Message | Fix |
| --- | --- | --- |
| `browser_absent` | "`<BROWSER>` was not found; open it once, then try again" | Open the browser once, then run the command again. On Windows, only for a browser ID of another OS. |
| `foreign_file` | "`<PATH>` was not written by KeyVault; remove it manually" | Remove the file, then run the command again. |
| `host_missing` | "the connector is missing or can't run: `<PATH>`" | Run the `keyvault` bundled with the app. If it is, reinstall KeyVault. See [Bundled executable](#bundled-executable). If `<PATH>` is in `%LOCALAPPDATA%\Microsoft\WindowsApps`, turn on the connector's alias for this KeyVault in Windows' **App execution aliases** settings. |
| `unsafe_file` | "cannot safely edit `<PATH>`: …" | The file or a folder above it is a link, belongs to another user, or others can write to it. Or the file isn't UTF-8 text. Fix or remove it. |
| `unsupported` | "this build of KeyVault can't install browser connectors" | The Mac App Store build can't reach the browsers' files. Use the DMG build. |
| `failed` | Any other message | The message names the cause. |

## Request log

KeyVault logs each request with its caller, environment and result, such as
**Success**, **Denied** or **Vault locked**.

| Requests | Log |
| --- | --- |
| `keyvault run`, with the command and its folder | **Settings > Developer > Command line > Request log** |
| MCP tools, with the client's name | **Settings > Developer > Environments > MCP > Request log** |
| Reads of local .env files, with the path | **Settings > Developer > Environments > Request log** |

- To see the requests for one environment, open it and select
  **View request log**.
- Requests made while the vault is locked appear after you unlock.

## Environment variables

| Variable | Description |
| --- | --- |
| `KEYVAULT_CLI_SOCKET` | The endpoint to connect to, the same as `--socket`. The flag wins, and an empty value is ignored. |

## Endpoints

`keyvault` finds the running app at the default endpoint for your platform.

| Platform | Endpoint |
| --- | --- |
| Linux | `$XDG_RUNTIME_DIR/keyvault/cli.sock`, or `/tmp/keyvault-<UID>/cli.sock` without `XDG_RUNTIME_DIR` |
| Linux, Flatpak | `$XDG_RUNTIME_DIR/app/com.mahdiwafy.keyvault/cli.sock` |
| macOS | `$HOME/.keyvault/cli.sock` |
| Windows | `\\.\pipe\keyvault-cli-<HASH>`, unique to your Windows account |

## Bundled executable

- `keyvault run` works only from the `keyvault` file bundled with the app, or
  an identical copy. A copy stops working when an update replaces the bundled
  file.
- `keyvault mcp` works from any copy.
- `keyvault browsers install` needs the connector next to it. Run the bundled
  file, or a link to it on Linux and macOS. A copy in a folder without the
  connector fails with `host_missing`.
- The check is best effort on every platform. The approval in KeyVault is
  what protects the values.

## Exit codes

| Code | Meaning |
| --- | --- |
| The command's code | `keyvault run` started the command, and it exited with this code |
| `0` | Help or version printed, the MCP client closed the connection, or a `keyvault browsers` command succeeded |
| `1` | KeyVault refused or failed the request, or a `keyvault browsers` command failed. `keyvault` prints the reason. |
| `2` | Usage error, such as a missing flag or `--` |
| `126` | The command was found but can't start |
| `127` | The command wasn't found |

## Error messages

`keyvault` prints errors to standard error, after `keyvault:`.

| Message | Fix |
| --- | --- |
| "A change in KeyVault revoked the approval. Try again." | Run the command again. Changes to settings, permissions or the environment in KeyVault revoke pending approvals. |
| "A variable is too large for Windows." | Shorten the value. Windows limits a variable to 32,767 characters. |
| "Account not found." | Check the ID or name passed to `--account`. |
| "cannot run `<COMMAND>`: …" | The command exists but can't start. Check its permissions. |
| "command not found: `<COMMAND>`" | Check the name, or pass the full path. |
| "Command-line access is turned off. Turn it on in KeyVault's Developer settings." | Turn on **Enable command-line access** in **Settings > Developer > Command line**. |
| "Confirm your identity in KeyVault and try again." | Confirm your identity in KeyVault, then run the command again. |
| "Environment not found. Use Copy ID in KeyVault to get its ID." | Copy the ID again. Environments in the trash aren't found. |
| "Environments in several accounts have this ID. Choose one with --account." | Add `--account`. |
| "Invalid environment or command." | Pass a non-empty ID, and a command after `--`. |
| "KeyVault could not provide the environment (`<CODE>`)." | Update `keyvault` to match the app. The code names the cause. |
| "KeyVault has too many open connections. Close unused MCP clients and try again." | Close MCP clients you don't use. |
| "KeyVault is not running, or its CLI agent is stopped." | See [Troubleshooting](/docs/environments/#troubleshooting). |
| "KeyVault only accepts this request from its own keyvault executable." | Use the bundled tool, or copy it again after an update. |
| "run is not supported inside a Flatpak sandbox." | Run `keyvault` on the host. The Flatpak build doesn't support `keyvault run`. |
| "Several accounts have this name. Use the account ID." | Pass the account ID to `--account`. |
| "Some variables are unset or reference an item that is missing or hidden." | Set each unset variable, and fix broken references. |
| "The environment is too large." | Remove variables. An environment holds at most 64 KiB. |
| "The request was denied in KeyVault." | Run the command again and approve it. |
| "The request was not approved in time." | Run the command again and approve it before the prompt expires. |
| "This environment contains unsupported data." | Update KeyVault. A newer version saved data this one can't read. |
| "This environment exceeds the variable count or name length limit. Edit it in KeyVault." | Remove variables or shorten names. |
| "This KeyVault build does not support keyvault run." | Use another build. See [Limitations](/docs/environments/#limitations). |
| "This version of KeyVault does not support this command. Update KeyVault and try again." | Update KeyVault to match the tool. |
| "Two variable names differ only in case, which Windows treats as one." | Rename one of the variables. |
| "Unlock KeyVault and try again." | Unlock the vault, then run the command again. |
| "You don't have permission to read this environment." | The environment is in a collection that hides passwords. Ask an organization admin to change the collection's permissions. |
