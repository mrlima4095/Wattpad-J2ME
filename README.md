# Wattpad J2ME

Standalone Wattpad client for J2ME phones (CLDC 1.1 / MIDP 2.0), extracted from [MIDPlay](https://github.com/mrlima4095/MIDPlay).

## Features
- Search stories and users
- Browse story details, chapters, author profiles and reading lists
- Read chapters on-device
- Continue reading / local progress
- Save stories locally
- Configurable image proxy, language and download folder

## Build

Requires JDK 8.

```bash
./build.sh
```

Output:
- `dist/Wattpad.jar`
- `dist/Wattpad.jad`

## Notes
- Network access goes through configured HTTP proxy/image proxy endpoints for device compatibility.
- This is an unofficial client and depends on Wattpad web endpoints that may change.
