# InfiniteDamage — Infinite sword for Paper

**English** | [Deutsch](README.de.md)

**InfiniteDamage** is a server-side plugin for Paper servers. It adds the **infinite sword**: a single hit deals the maximum possible damage and kills normal targets in one blow.

> Important: on a Paper server this is technically a **plugin**, not a client-side mod. It therefore works with browser clients such as Eaglercraft as well, because the change happens on the server.

## Features

- `/infinitedamage give [player]` gives you a **netherite sword** with maximum damage.
- Damage defaults to **`Float.MAX_VALUE`** — the largest value Minecraft can handle.
- `/infinitedamage selftest` verifies the installation without a second player (using test animals).
- The sword is **unbreakable**.
- The sword is recognised via a persistent data tag, so renaming it or moving it around the inventory stays safe.
- Configurable: damage, PvP, creative handling, mob damage dealers, display name and lore.
- No client installation required.

## Installation

1. Download `InfiniteDamage.jar` from the [latest release](../../releases/latest).
2. Stop the server.
3. Put the JAR file into the server's `plugins/` folder.
4. Start the server.
5. Run in game:

```mcfunction
/infinitedamage give
```

Or, as an administrator, for a specific player:

```mcfunction
/infinitedamage give PlayerName
```

### Verifying the installation

Without a second player in the game:

```mcfunction
/infinitedamage selftest
```

The plugin briefly spawns a wolf and two sheep, deliberately damages them and
removes them again right away. Expected output (the plugin's messages are German):

```text
Erzeugtes Schwert: NETHERITE_SWORD PDC-Keys: [infinitedamage:infinite_sword]
PASS Schwert mit Marker tötet in einem Treffer
PASS normales Schwert (Kontrolle) tötet nicht
Selftest erfolgreich.
```

## Commands

| Command | Description |
|---|---|
| `/infinitedamage` | Gives the sword to the sender. |
| `/infinitedamage give [player]` | Gives the sword to a player. |
| `/infinitedamage reload` | Reloads `config.yml`. |
| `/infinitedamage info` | Shows the current configuration. |
| `/infinitedamage selftest` | Verifies the installation using briefly spawned test animals. |

Aliases: `/isword`, `/unendschwert`

## Permissions

| Permission | Default | Description |
|---|---|---|
| `infinitedamage.use` | all players | May use `/infinitedamage info`. |
| `infinitedamage.give` | op | May give the sword. |
| `infinitedamage.reload` | op | May reload the plugin configuration. |
| `infinitedamage.selftest` | op | May run `/infinitedamage selftest`. |

## Configuration

After the first start, `plugins/InfiniteDamage/config.yml` is created.

```yaml
damage: 3.4028234663852886E38
pvp: true
ignore-creative: true
mob-damagers: true
debug: false
display-name: "§6Unendliches Schwert"
lore:
  - "§7Unendlicher Schaden"
  - "§8Ein Treffer genügt"
```

### damage

Default: `3.4028234663852886E38` (= `Float.MAX_VALUE`).

**Important:** Minecraft computes damage as a `float`. Values above
`Float.MAX_VALUE` overflow to `Infinity`, and **Minecraft ignores non-finite
damage values entirely** — a sword with `damage: 1.0E300` then deals no damage at
all. The plugin therefore clamps the configured value to `Float.MAX_VALUE`
automatically. For a regular "one-hit-kill" sword, `1000000` is plenty.

### pvp

- `true`: the sword may hurt players.
- `false`: the sword only affects mobs and other non-players.

### ignore-creative

- `true`: players in creative mode are not hit.
- `false`: creative players are killed by a hit as well.

### mob-damagers

- `true`: the sword also works when a **mob** holds it in its main hand (for example a zombie that picked it up).
- `false`: only players trigger the infinite damage.

### debug

- `true`: every hit is written to the server log with base damage, item and detected marker (`logs/latest.log`). Useful when the sword does not seem to work.
- `false`: no extra logging.

## Building from source

Requirements:

- Java 21 or newer
- the Paper API (easiest: the server's `libraries` folder)

The Paper API references further libraries (`adventure-key`, Guava, JetBrains
annotations). It is easiest to pass the server's entire library folder — the build
script collects every JAR from it automatically.

Linux/macOS:

```bash
./build.sh /path/to/server/libraries
```

Windows PowerShell:

```powershell
.\build.ps1 -Jars C:\path\to\libraries
```

`libraries` is the folder of that name sitting next to `paper.jar` in the server directory.

Individual JARs work as an alternative too:

```bash
./build.sh /path/to/paper-api.jar /path/to/adventure-key.jar
```

The finished file is then located at:

```text
dist/InfiniteDamage.jar
```

## Project structure

```text
InfiniteDamage/
├── README.md
├── README.de.md
├── LICENSE
├── build.sh
├── build.ps1
└── src/main/
    ├── java/dev/timoholm/infinitedamage/
    │   └── InfiniteDamagePlugin.java
    └── resources/
        ├── plugin.yml
        └── config.yml
```

The built `dist/InfiniteDamage.jar` is not part of the repository — it is published as a release asset.

## Publishing to GitHub

The folder can be used as a repository directly:

```bash
git init
git add .
git commit -m "Initial commit: InfiniteDamage"
git branch -M main
git remote add origin https://github.com/YOUR-NAME/InfiniteDamage.git
git push -u origin main
```

Then upload `dist/InfiniteDamage.jar` as a GitHub release so users can download the JAR directly.

## Troubleshooting

### Plugin does not load

- Check that the JAR really is in `plugins/`.
- Read the server log: `logs/latest.log`.
- Check that the server supports Paper/Spigot/Bukkit.
- Check that Java 21 or newer is installed.

### The sword deals no damage

- Run `/infinitedamage selftest` — it shows whether the marker and the damage override work.
- **`damage` in `config.yml` must not exceed `Float.MAX_VALUE`.** Larger values overflow to `Infinity` and Minecraft ignores them; the sword then deals no damage at all.
- Make sure the sword is held in the **main hand**.
- Check that the sword was created with `/infinitedamage give` (a sword you `give` yourself does not carry the marker).
- For PvP, check that `pvp: true` is set.
- Against creative players, check that `ignore-creative: false` is set.
- With `debug: true` in `config.yml`, every hit lands in the server log with details.

### Eaglercraft clients do not show the sword

The plugin is server-side. The client only has to display a normal netherite sword with a name and lore. If the client is very old, showing lore may be limited — the damage still works.

## License

MIT — see [LICENSE](LICENSE).
