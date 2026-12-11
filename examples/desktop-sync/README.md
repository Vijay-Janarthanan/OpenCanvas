# OpenCanvas desktop sync example

This Kotlin/JVM console example measures the bundled M4A and MP4 sample with OpenCanvas. It then runs the playback policy over a second, fixed timing map to show a seek, an editorial cut, and what the host does when a section has no matching picture. The example prints the actions a desktop player would apply to its muted video.

With JDK 17 or later, run from the OpenCanvas repository root:

```sh
./gradlew -p examples/desktop-sync run
```

In Windows PowerShell:

```powershell
.\gradlew.bat -p examples/desktop-sync run
```

The bundled pair lives in [docs/demo/sample](../../docs/demo/sample). You can also measure your own MP4 or M4A files with AAC audio:

```sh
./gradlew -p examples/desktop-sync run --args='song.m4a video.mp4'
```

The fixed map seeks to 5,200 ms at song position 3,000 ms, switches to artwork at 6,500 ms, then seeks to 14,300 ms at song position 10,000 ms. The sample measurement prints its detected spans separately.

[Play the sample in the browser lab](https://opencanvas.shutterisland.in/lab.html#try) or [read the integration guide](https://opencanvas.shutterisland.in/integration.html).
