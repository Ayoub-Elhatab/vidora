<h1 align="center">
  <img src="src/main/resources/images/app-icon.png" width="96" alt="Vidora"><br>
  Vidora
</h1>

<p align="center">
  A clean desktop video downloader for Windows, Linux and macOS.<br>
  YouTube, TikTok, Instagram, X and a thousand more sites.<br>
  Built with JavaFX and FXML, powered by yt-dlp and FFmpeg.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-17%2B-007396" alt="Java 17+">
  <img src="https://img.shields.io/badge/JavaFX-21-0098c7" alt="JavaFX 21">
  <img src="https://img.shields.io/badge/Maven-3.8%2B-C71A36" alt="Maven">
  <img src="https://img.shields.io/badge/version-1.0.0-2563EB" alt="Version 1.0.0">
  <img src="https://img.shields.io/badge/license-MIT-green" alt="MIT License">
</p>

---


## Features

- Paste a link from YouTube, TikTok, Instagram, X or any other site yt-dlp
  supports, and read the metadata with yt-dlp
- Preview with thumbnail, title, channel and duration
- Quality list built from the resolutions the video actually offers
- Output formats: MP4, MKV, WebM, and audio only MP3 or M4A
- Separate video and audio streams merged automatically with FFmpeg
- Download manager: live percentage, transferred size, speed, ETA, cancellation,
  several concurrent downloads, per download status
- Download history with open file and open containing folder
- The last download directory and the last output format are remembered
- Custom dialogs, icon empty states, and a warning bar when the external tools
  are missing

---

## Requirements

- JDK 17 or newer
- Maven 3.8 or newer
- yt-dlp and FFmpeg (see below)
- [Node.js](https://nodejs.org) or [Deno](https://deno.com) — required for YouTube,
  which serves a JavaScript challenge that yt-dlp has to solve

### Getting the tools

Vidora does not ship yt-dlp or FFmpeg — you install them yourself, which means
you always run the version you choose and can update yt-dlp the moment a site
changes.

| Tool | Where |
|------|-------|
| yt-dlp | https://github.com/yt-dlp/yt-dlp/releases/latest |
| FFmpeg (Windows) | https://www.gyan.dev/ffmpeg/builds/ — `ffmpeg-release-essentials.zip`, keep `bin\ffmpeg.exe` |

The simplest setup is to drop both somewhere permanent and point Vidora at them
in `~/.vidora/settings.json` (`%USERPROFILE%\.vidora\settings.json` on Windows):

```json
{
  "ytDlpPath" : "C:/tools/yt-dlp.exe",
  "ffmpegPath" : "C:/tools/ffmpeg.exe"
}
```

Forward slashes avoid JSON escaping; `Paths.get` accepts them on Windows.

**Keep yt-dlp current.** TikTok and Instagram extractors break far more often
than YouTube's. If a download suddenly fails, replace `yt-dlp.exe` with the
latest release before investigating anything else.

---

## Running

```bash
mvn clean javafx:run
```

For development, drop the executables in a `bin` folder at the project root:

```
vidora/
├── pom.xml
├── bin/
│   ├── yt-dlp.exe
│   └── ffmpeg.exe
└── src/
```

`bin/` is already in `.gitignore`.

---

## Troubleshooting

**YouTube downloads fail with `HTTP Error 403: Forbidden`.** YouTube serves a
JavaScript challenge that yt-dlp must solve to sign the media URLs. Install
[Node.js](https://nodejs.org) or [Deno](https://deno.com) and make sure it is on
your PATH, then restart Vidora. Check it is detected with:

```bash
yt-dlp -v <any youtube url> 2>&1 | findstr "JS runtimes"
```

**Downloads time out, especially TikTok.** Some ISPs use NAT64, which the
backend yt-dlp uses for TikTok cannot fall back from. Disable IPv6 on your
network adapter: **Win+R** → `ncpa.cpl` → right-click your adapter →
**Properties** → untick **Internet Protocol Version 6 (TCP/IPv6)** → OK, then
reconnect.

**A site stopped working.** Replace `yt-dlp` with the latest release — extractors
break whenever a site changes, and TikTok and Instagram break often.

---

## Packaging

Build the shaded jar:

```bash
mvn clean package
```

Then produce a native installer with `jpackage`. Everything placed in the
`--input` folder is copied into `<install>/app/`, which is exactly where Vidora
looks for bundled tools:

```
dist/
├── vidora-1.0.0.jar
├── yt-dlp.exe
└── ffmpeg.exe
```

```bash
jpackage --type msi --name Vidora --app-version 1.0.0 \
  --input dist --main-jar vidora-1.0.0.jar \
  --main-class com.ayoub.vidora.Launcher \
  --icon app-icon.ico --win-shortcut --win-menu
```

`com.ayoub.vidora.Launcher` is the entry point to use for packaged builds; it
avoids the JavaFX runtime check that applies when the main class extends
`Application`.

> yt-dlp breaks whenever YouTube changes something, and a copy frozen inside an
> installer under `Program Files` cannot update itself. Consider bundling only
> FFmpeg and fetching yt-dlp into `~/.vidora/bin` on first run.

---

## Architecture

```
com.ayoub.vidora
├── VidoraApplication      JavaFX entry point
├── Launcher               entry point for packaged builds
├── AppContext             creates and wires the services
├── controllers            FXML controllers and list cells
├── dtos                   download request
├── enums                  download status, output format, alert type
├── models                 domain objects and observable download state
├── repositories           JSON persistence of history and settings
├── services               video info, downloads, history, settings
└── utils                  process execution, binary lookup, formatting, dialogs
```

```
src/main/resources
├── fxml      MainView, DownloadView, HistoryView, AboutView, AlertView, cells
├── css       styles.css
├── fonts     brand font
└── images    logo and application icon
```

Controllers hold no downloading logic. Every long running operation runs on a
background thread or on the download executor, and the user interface is only
touched through `Platform.runLater`. Settings and history are stored as JSON in
`~/.vidora/`.

### Built with

- [JavaFX](https://openjfx.io) — UI, views declared in FXML
- [Jackson](https://github.com/FasterXML/jackson) — settings and history persistence
- [Ikonli](https://kordamp.org/ikonli/) — FontAwesome 5 icon pack
- [Lombok](https://projectlombok.org) — accessor and constructor generation
- [yt-dlp](https://github.com/yt-dlp/yt-dlp) — extraction and downloading
- [FFmpeg](https://ffmpeg.org) — stream merging and audio conversion


---

## Legal

Vidora is a front end for yt-dlp. Only download content you own or are
authorized to download, and respect the terms of service of the sites you use it
with.

If you redistribute builds that bundle the executables, ship their licences too:
yt-dlp is released under the Unlicense, though some release files contain code
under other licences, and the gyan.dev FFmpeg essentials build is GPL-3.0.
Vidora runs FFmpeg as a separate process rather than linking it, so its own code
is unaffected, but distributing the binary carries the GPL obligations.

---

## License

MIT — see [LICENSE](LICENSE).

This covers Vidora's own code only. The bundled yt-dlp and FFmpeg binaries keep
their own licences, as noted above.

---

## Author

**Ayoub Elhatab**

- GitHub: [@Ayoub-Elhatab](https://github.com/Ayoub-Elhatab)
- LinkedIn: [ayoub-elhatab](https://www.linkedin.com/in/ayoub-elhatab/)