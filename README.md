# Wattpad J2ME

Standalone Wattpad client for J2ME phones (CLDC 1.1 / MIDP 2.0), extracted from [MIDPlay](https://github.com/mrlima4095/MIDPlay).

## Features
- Interface in English and Portuguese (switchable in Settings)
- Search stories and users
- Browse story details, chapters, author profiles and reading lists
- Read chapters on-device
- Continue reading / local progress
- Save stories locally
- Configurable HTTP proxy (Wattpad API), language and download folder

## Build

Requires JDK 8.

```bash
./build.sh
```

Output:
- `dist/Wattpad.jar`
- `dist/Wattpad.jad`

## Proxy

Old phones cannot open HTTPS, so Wattpad API and image requests are routed through a plain-HTTP
proxy. The default is `http://opentty.fun/proxy.php?url=`; change it in **Settings → Wattpad proxy
URL**. Leave the field empty only on devices that support HTTPS natively.

To self-host, use the included Docker image:

```bash
docker compose up -d
```

Then set **Settings → Wattpad proxy URL** to `http://<host>:8080/proxy.php?url=`. The bundled
`proxy.php` forwards both images and JSON/text responses and only allows the hosts listed in
`PROXY_ALLOWED_HOSTS`.

## Notes
- Network access goes through the configured HTTP proxy endpoint for device compatibility.
- This is an unofficial client and depends on Wattpad web endpoints that may change.
