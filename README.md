[jitpack]: https://jitpack.io/v/GlideClient/discord-ipc.svg
[jitpack-link]: https://jitpack.io/#GlideClient/discord-ipc
[license]: https://img.shields.io/badge/License-Apache%202.0-lightgrey.svg

[ ![jitpack][] ][jitpack-link]
[ ![license][] ](https://github.com/GlideClient/discord-ipc/blob/master/LICENSE)

# DiscordIPC (GlideClient Fork)

Maintained Java 8 fork of [jagrosh/DiscordIPC](https://github.com/jagrosh/DiscordIPC) maintained by [GlideClient](https://glideclient.com).

Connect locally to the Discord desktop client using IPC for Rich Presence and Activity Join/Spectate features.

## Features

- Setting Rich Presence (including custom buttons, `ActivityType`, `StatusDisplayType`, `PartyPrivacy`, clickable `details_url` / `state_url` / `large_url` / `small_url`, external image URLs, and `invite_cover_image`)
- Coalescing 5-per-20s Rich Presence rate-limiting & duplicate-update skipping
- Listen for Join, Spectate, and Join-Request events (plus `respondToJoinRequest`)
- Exponential-backoff reconnect handling (with `forceConnect()` to retry immediately)
- Detect and specify priority for client build (Stable, PTB, Canary) across Windows (`\\.\pipe\`), macOS, and Linux (including Flatpak & Snap)
- Current connected `User` lookup (`getCurrentUser()`, `globalName`, Pomelo avatar support)
- Java 8 compatible

## Getting Started (JitPack)

### Gradle
```groovy
repositories {
    maven { url 'https://jitpack.io' }
}

dependencies {
    implementation 'com.github.GlideClient:discord-ipc:TAG'
}
```

### Maven
```xml
<repositories>
    <repository>
        <id>jitpack.io</id>
        <url>https://jitpack.io</url>
    </repository>
</repositories>

<dependency>
    <groupId>com.github.GlideClient</groupId>
    <artifactId>discord-ipc</artifactId>
    <version>TAG</version>
</dependency>
```

> **Note for shaded/fat JARs:** Do not relocate `org.newsclub.net.unix` (`junixsocket`), as JNI native symbol resolution depends on the original package name.

## Example

```java
IPCClient client = new IPCClient(345229890980937739L);
client.setListener(new IPCListener() {
    @Override
    public void onReady(IPCClient client) {
        RichPresence presence = new RichPresence.Builder()
            .setActivityType(ActivityType.PLAYING)
            .setStatusDisplayType(StatusDisplayType.NAME)
            .setDetails("In Lobby")
            .setState("Playing Solo")
            .setStartTimestamp(OffsetDateTime.now())
            .setLargeImage("logo", "GlideClient", "https://glideclient.com")
            .setButton1("Website", "https://glideclient.com")
            .build();
        client.sendRichPresence(presence);
    }
});
client.connect();
```

## License & Attribution

Originally created by John Grosh ([jagrosh/DiscordIPC](https://github.com/jagrosh/DiscordIPC)) and licensed under the [Apache License 2.0](LICENSE).
