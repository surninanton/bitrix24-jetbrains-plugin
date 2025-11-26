# Changelog

All notable changes to the Bitrix24 Workday Tracker plugin will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.0.0] - 2025-11-26

### Added
- Start, pause, and stop workday tracking with toolbar buttons
- Real-time timer in status bar showing current work time
- Separate pause time tracking with duration display
- Click status bar widget to view detailed workday statistics
- Automatic synchronization with Bitrix24 server state
- Full REST API integration with Bitrix24 Timeman
- Settings page for webhook URL configuration
- Support for IntelliJ IDEA 2023.2+ and compatible IDEs
- Automatic time calculation based on server timestamps
- Error handling and user-friendly notifications

### Technical
- Kotlin-based implementation
- Asynchronous HTTP requests with OkHttp
- JSON parsing with Gson
- IntelliJ Platform SDK integration
- Service-based architecture for state management