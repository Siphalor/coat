# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.2.1] - 2026-12-12
### Fixed

- Fixed issue with narrations getting stuck on the first expanded config entry.

## [1.2.0] - 2026-12-12
### Added
- Added support for narrations starting from Minecraft 1.17.
- Added proper support for focus navigation with arrow keys.
- Horizontally auto-scrolling text on Minecraft 1.21.8 and above now also display a tooltip with the full text.

### Fixed
- In newer versions the color and styling (e.g. italic) of horizontally auto-scrolling text were not showing.
- Background textures of "link" entries were anchored to the window root instead of the entry itself, notable when scrolling.

## [1.1.3] - 2026-06-13
### Added
- Added support for Minecraft 26.2.

## [1.1.1] - 2025-11-21
### Added
- Implemented proper cursors for checkboxes for Minecraft 1.21.10.
- Added translations for Portuguese (Brazil), Finnish and Italian languages, thanks to Pho573, Max and RiginDev.

## [1.1.0] - 2025-11-21
### Added
- Added a custom "help" cursor for Minecraft 1.21.10.

### Fixed
- Fixed the hover background of category entries triggering one pixel too high.
- Category entries now really can only be expanded when they have a description or hidden messages.
