# InfiniteDamage — Unendliches Schwert für Paper

**Deutsch** | [English](README.en.md)

**InfiniteDamage** ist ein serverseitiges Plugin für Paper-Server. Es fügt ein **Unendliches Schwert** hinzu: Ein Treffer verursacht maximalen Schaden und tötet normale Ziele in einem Schlag.
> Wichtig: Für einen Paper-Server ist das technisch ein **Plugin**, kein clientseitiger Mod. Es funktioniert daher auch mit Browser-Clients wie Eaglercraft, weil die Änderung auf dem Server passiert.

## Features

- `/infinitedamage give [Spieler]` gibt ein **Netherit-Schwert** mit maximalem Schaden.
- Der Schaden ist standardmäßig **`Float.MAX_VALUE`** — der größtmögliche Wert, den Minecraft verträgt.
- `/infinitedamage selftest` prüft die Installation ohne zweiten Spieler (mit Testtieren).
- Das Schwert ist **unzerbrechlich**.
- Das Schwert wird über einen Persistent-Data-Tag erkannt; Umbenennen oder Verschieben im Inventar ist trotzdem sicher.
- Konfigurierbar: Schaden, PvP, Creative-Verhalten, Kreaturen als Schädiger, Name und Beschreibung.
- Keine Client-Installation nötig.

## Installation

1. `InfiniteDamage.jar` aus dem [aktuellen Release](../../releases/latest) herunterladen.
2. Den Server stoppen.
3. Die JAR-Datei in den Ordner `plugins/` des Servers legen.
4. Den Server starten.
5. Im Spiel ausführen:

```mcfunction
/infinitedamage give
```

Alternativ als Administrator für einen Spieler:

```mcfunction
/infinitedamage give Spielername
```

### Installation prüfen

Ohne zweiten Spieler im Spiel:

```mcfunction
/infinitedamage selftest
```

Das Plugin setzt dafür kurzzeitig einen Wolf und zwei Schafe, verletzt sie gezielt
und entfernt sie sofort wieder. Erwartete Ausgabe:

```text
Erzeugtes Schwert: NETHERITE_SWORD PDC-Keys: [infinitedamage:infinite_sword]
PASS Schwert mit Marker tötet in einem Treffer
PASS normales Schwert (Kontrolle) tötet nicht
Selftest erfolgreich.
```

## Befehle

| Befehl | Beschreibung |
|---|---|
| `/infinitedamage` | Gibt das Schwert an den Absender. |
| `/infinitedamage give [Spieler]` | Gibt das Schwert an einen Spieler. |
| `/infinitedamage reload` | Lädt `config.yml` neu. |
| `/infinitedamage info` | Zeigt die aktuelle Konfiguration an. |
| `/infinitedamage selftest` | Prüft die Installation mit kurzzeitig gesetzten Testtieren. |

Aliases: `/isword`, `/unendschwert`

## Berechtigungen

| Berechtigung | Standard | Beschreibung |
|---|---|---|
| `infinitedamage.use` | alle Spieler | Darf `/infinitedamage info` verwenden. |
| `infinitedamage.give` | OP | Darf das Schwert geben. |
| `infinitedamage.reload` | OP | Darf die Konfiguration neu laden. |
| `infinitedamage.selftest` | OP | Darf `/infinitedamage selftest` ausführen. |

## Konfiguration

Nach dem ersten Start wird `plugins/InfiniteDamage/config.yml` erstellt.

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

Standard: `3.4028234663852886E38` (= `Float.MAX_VALUE`).

**Wichtig:** Minecraft berechnet Schaden als `float`. Werte über `Float.MAX_VALUE`
werden zu `Infinity`, und **nicht endliche Schadenswerte ignoriert Minecraft
komplett** — ein Schwert mit `damage: 1.0E300` macht dann gar keinen Schaden.
Das Plugin begrenzt die Konfiguration deshalb automatisch auf `Float.MAX_VALUE`.
Für ein normales „One-Hit-Kill“-Schwert reicht `1000000` völlig aus.

### pvp

- `true`: Das Schwert darf Spieler verletzen.
- `false`: Das Schwert wirkt nur gegen Mobs und andere Nicht-Spieler.

### ignore-creative

- `true`: Spieler im Creative-Modus werden nicht getroffen.
- `false`: Auch Creative-Spieler werden durch einen Treffer getötet.

### mob-damagers

- `true`: Das Schwert wirkt auch, wenn eine **Kreatur** es in der Haupt Hand hält (z. B. ein Zombie, der es aufgehoben hat).
- `false`: Nur Spieler lösen den unendlichen Schaden aus.

### debug

- `true`: Jeder Treffer wird mit Grundschaden, Item und erkannter Markierung ins Server-Log geschrieben (`logs/latest.log`). Hilfreich, wenn das Schwert nicht wirkt.
- `false`: kein zusätzliches Log.

## Von Quellcode bauen

Voraussetzungen:

- Java 21 oder neuer
- die Paper-API (am einfachsten der `libraries`-Ordner des Servers)

Die Paper-API verweist auf weitere Bibliotheken (`adventure-key`, Guava, JetBrains-Annotations). Am einfachsten übergibt man deshalb den gesamten Bibliothek-Ordner des Servers — das Build-Skript sammelt alle JARs automatisch ein.

Linux/macOS:

```bash
./build.sh /pfad/zum/server/libraries
```

Windows PowerShell:

```powershell
.\build.ps1 -Jars C:\pfad\zum\libraries
```

`libraries` ist der gleichnamige Ordner neben `paper.jar` im Serververzeichnis.

Einzelne JARs funktionieren alternativ auch:

```bash
./build.sh /pfad/zu/paper-api.jar /pfad/zu/adventure-key.jar
```

Die fertige Datei liegt danach unter:

```text
dist/InfiniteDamage.jar
```

## Projektstruktur

```text
InfiniteDamage/
├── README.md
├── README.en.md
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

Die gebaute `dist/InfiniteDamage.jar` liegt nicht im Repository — sie wird als Release-Asset veröffentlicht.

## GitHub veröffentlichen

Der Ordner kann direkt als Repository verwendet werden:

```bash
git init
git add .
git commit -m "Initial commit: InfiniteDamage"
git branch -M main
git remote add origin https://github.com/DEIN-NAME/InfiniteDamage.git
git push -u origin main
```

Danach `dist/InfiniteDamage.jar` als GitHub-Release hochladen, damit Nutzer die JAR direkt herunterladen können.

## Troubleshooting

### Plugin wird nicht geladen

- Prüfen, ob die JAR wirklich in `plugins/` liegt.
- Server-Log lesen: `logs/latest.log`.
- Prüfen, ob der Server Paper/Spigot/Bukkit unterstützt.
- Prüfen, ob Java 21 oder neuer installiert ist.

### Das Schwert macht keinen Schaden

- `/infinitedamage selftest` ausführen — er zeigt, ob Markierung und Schadens-Override funktionieren.
- **`damage` in `config.yml` darf nicht über `Float.MAX_VALUE` liegen.** Größere Werte werden zu `Infinity` und von Minecraft ignoriert; das Schwert macht dann gar keinen Schaden.
- Sicherstellen, dass das Schwert in der **Haupt Hand** gehalten wird.
- Prüfen, ob das Schwert mit `/infinitedamage give` erstellt wurde (ein selbst `give`'tes Schwert hat die Markierung nicht).
- Bei PvP prüfen, ob `pvp: true` gesetzt ist.
- Gegen Creative-Spieler prüfen, ob `ignore-creative: false` gesetzt ist.
- Mit `debug: true` in `config.yml` landet jeder Treffer mit Details im Server-Log.

### Eaglercraft-Clients sehen das Schwert nicht

Das Plugin ist serverseitig. Der Client muss nur ein normales Netherit-Schwert mit Namen und Lore anzeigen können. Falls der Client sehr alt ist, kann die Anzeige von Lore eingeschränkt sein — der Schaden funktioniert trotzdem.

## Lizenz

MIT — siehe [LICENSE](LICENSE).
