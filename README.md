# Bitrix24 Workday Tracker

[![JetBrains Plugin](https://img.shields.io/badge/JetBrains-Plugin-orange.svg)](https://plugins.jetbrains.com/)
[![Version](https://img.shields.io/badge/version-1.0.0-blue.svg)](https://github.com/surninanton/bitrix24-jetbrains-plugin)
[![License](https://img.shields.io/badge/license-MIT-green.svg)](LICENSE)

Track your work time directly from your IDE with seamless Bitrix24 integration.

## Features

- **One-click time tracking** - Start, pause, and stop your workday with toolbar buttons
- **Real-time timer** - Live work time display in the IDE status bar
- **Pause tracking** - Track break time separately from work time
- **Statistics view** - Click the status bar to see detailed workday statistics
- **Auto-sync** - Automatically synchronizes with Bitrix24 server state
- **REST API integration** - Fully integrated with Bitrix24 Timeman API

## Installation

### From JetBrains Marketplace (Recommended)

1. Open your IDE (IntelliJ IDEA, PyCharm, WebStorm, etc.)
2. Go to **Settings/Preferences → Plugins**
3. Search for "Bitrix24 Workday Tracker"
4. Click **Install**
5. Restart the IDE

### Manual Installation

1. Download the latest release from [Releases](https://github.com/surninanton/bitrix24-jetbrains-plugin/releases)
2. Open your IDE
3. Go to **Settings/Preferences → Plugins → ⚙️ → Install Plugin from Disk...**
4. Select the downloaded `.zip` file
5. Restart the IDE

## Setup

### 1. Get Bitrix24 Webhook URL

1. Log in to your Bitrix24 portal
2. Go to **Settings → Integrations → Incoming webhooks**
3. Create a new webhook with the following permissions:
   - `timeman` - required for time tracking functionality
4. Copy the webhook URL (format: `https://your-portal.bitrix24.com/rest/USER_ID/WEBHOOK_CODE/`)

### 2. Configure Plugin

1. Open **Settings/Preferences → Tools → Bitrix24**
2. Paste your webhook URL
3. Click **Apply** or **OK**

## Usage

### Starting Your Workday

1. Click the **"Начать рабочий день"** (Start Workday) button in the toolbar
2. The plugin will sync with Bitrix24 and start the timer
3. Watch the timer in the status bar showing your work time

### Taking a Break

1. Click the **"Пауза"** (Pause) button in the toolbar
2. The timer will switch to pause mode showing pause duration
3. Click **"Продолжить"** (Resume) to continue working

### Ending Your Workday

1. Click the **"Завершить рабочий день"** (Stop Workday) button
2. The plugin will show total work time and stop tracking

### Viewing Statistics

- Click on the timer in the status bar at any time
- A dialog will show:
  - Current status (Working/Paused/Closed)
  - Total work time
  - Total pause time
  - Total elapsed time

## Status Bar Widget

The status bar widget shows:

- **⏱ HH:MM:SS** - Current work time (when working)
- **⏸ Пауза: HH:MM:SS** - Current pause duration (when paused)
- **⏱ --:--:--** - Idle state (when not tracking)

## Compatibility

- **IntelliJ IDEA** - 2023.2 and later
- **PyCharm** - 2023.2 and later
- **WebStorm** - 2023.2 and later
- **PhpStorm** - 2023.2 and later
- **GoLand** - 2023.2 and later
- **RubyMine** - 2023.2 and later
- **CLion** - 2023.2 and later
- **Rider** - 2023.2 and later
- **Android Studio** - 2023.2 and later

## Technical Details

### Architecture

- **Language**: Kotlin
- **Build System**: Gradle with `gradle-intellij-plugin`
- **HTTP Client**: OkHttp 4.12.0
- **JSON Parser**: Gson 2.10.1
- **Platform**: IntelliJ Platform SDK

### API Integration

The plugin uses Bitrix24 REST API methods:

- `timeman.open` - Start workday
- `timeman.pause` - Pause workday
- `timeman.close` - Stop workday
- `timeman.status` - Get current status

All operations automatically sync with the Bitrix24 server to ensure data consistency.

## Building from Source

```bash
# Clone the repository
git clone https://github.com/surninanton/bitrix24-jetbrains-plugin.git
cd bitrix24-jetbrains-plugin

# Build the plugin
./gradlew clean build

# The plugin ZIP will be in build/distributions/
```

## Development

```bash
# Run the plugin in a sandbox IDE
./gradlew runIde

# Run tests
./gradlew test

# Verify plugin
./gradlew verifyPlugin
```

## Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add some amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## Support

- **Issues**: [GitHub Issues](https://github.com/surninanton/bitrix24-jetbrains-plugin/issues)
- **Email**: surninanton@gmail.com

## Changelog

See [CHANGELOG.md](CHANGELOG.md) for a list of changes.

---

Made with ❤️ for Bitrix24 users