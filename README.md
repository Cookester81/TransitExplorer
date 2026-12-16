# Transit Explorer — Toronto & Greater Toronto Area (GTA), Ontario, Canada

<p align="center"><img src="docs/transit_explorer_icon.png" width="112" alt="Transit Explorer icon"></p>

**Explore public transport. Understand your connections. Chart your own journey.**

Transit Explorer is an independent Android application for exploring public transit networks, browsing scheduled departures and building personalised, multi-operator journeys using publicly available General Transit Feed Specification (GTFS) data.

The application is currently configured for **Toronto and the Greater Toronto Area (GTA), Ontario, Canada**, including regional connections supported by GO Transit.

**Current development release:** v0.69.24 · Android 13+ · Experimental/test release

**Geographic coverage:** Toronto, York Region, Durham Region and surrounding communities served by the supported transit networks.

## Application screenshots

Screenshot gallery coming soon. See [screenshot setup](docs/screenshots/README.md) for the planned gallery and filenames.

<!-- Remove this comment wrapper after adding all seven screenshots.

<p align="center">
  <img src="docs/screenshots/01_station_map.png" width="30%" alt="Station map">
  <img src="docs/screenshots/02_departure_board.png" width="30%" alt="Departure board">
  <img src="docs/screenshots/03_journey_map.png" width="30%" alt="Journey map">
</p>

<p align="center">
  <img src="docs/screenshots/04_gps_navigation.png" width="30%" alt="GPS navigation">
  <img src="docs/screenshots/05_stop_search.png" width="30%" alt="Stop search">
  <img src="docs/screenshots/06_settings.png" width="30%" alt="Settings">
</p>

<p align="center">
  <img src="docs/screenshots/07_support_development.png" width="30%" alt="Buy me a coffee">
</p>

-->

## Support Transit Explorer

If you find Transit Explorer useful and would like to support its independent development, voluntary donations are welcome. All existing functionality remains available without donating.

**PayPal recipient:** `stevecooke.c@gmail.com`

Open [PayPal](https://www.paypal.com/) and use the Send payment option with the email above. Verify the recipient before sending. No amount or currency is preset.

**Bitcoin (BTC) — mainnet:** `bc1qr5n4feh27pktff0cmu3m4n2zd70s466tsrxzk3`

Copy the address into your Bitcoin wallet. Verify the address and network before sending.

Contributions are voluntary and are not required to unlock any features.

## Purpose and vision

Transit Explorer aims to give passengers greater control over how they understand and navigate public transport. Rather than relying exclusively on an automated route recommendation, users can inspect actual scheduled services, explore alternative connections, prioritise dependable interchange stations and chart a journey one leg at a time.

The project originated from the practical challenge of travelling across Toronto and the Greater Toronto Area, Ontario, Canada, using multiple transit operators, including early-morning and late-night connections.

Its approach is map-first, schedule-driven and offline-first, with no requirement for a Google Maps API key or paid routing service.

The goal is not to replace official transit information, but to make published schedules easier to explore, compare and use independently.

Although currently configured for Toronto and its surrounding region, the underlying GTFS-based architecture provides a foundation for potential future expansion into other Canadian and international transit networks.

## Inspiration Behind Transit Explorer

Transit Explorer was born out of a desire to preserve personal autonomy, independence and peace, while addressing practical shortcomings in public transportation information.

The inspiration arose from repeated attempts by an individual acting beyond the scope of their legitimate involvement to micromanage my transportation arrangements. I understood this behaviour to be driven by their own anxiety rather than any difficulty or anxiety on my part.

I was comfortable and confident managing my own transportation. However, on several occasions, particularly during late-night and early-morning hours, public transportation services failed to operate as advertised through both Google Maps and official transit authority schedules and service disclosures. Despite planning my journeys in accordance with the information made publicly available, these discrepancies occasionally left me needing to request a ride or rely on assistance from this individual.

Rather than recognising these circumstances as discrepancies between advertised and delivered transportation services, responsibility was placed upon me for failures outside my control.

Occasionally requesting assistance should not be interpreted as an inability to manage one's own affairs, nor should it constitute permission for ongoing intervention or micromanagement.

The repeated crossing of personal boundaries created avoidable arguments, introduced stress where there otherwise was none, and disturbed my peace.

Rather than continuing to engage in unnecessary conflict or assuming responsibility for managing someone else's anxiety, I chose to channel the experience into constructive innovation.

Transit Explorer was developed as a practical response to both challenges: the need for greater transparency in public transportation scheduling and the preservation of personal autonomy.

By providing direct access to published transit schedules, departure boards, geographic direction indicators, interactive station discovery, manual journey charting and GPS-assisted monitoring, the application aims to give passengers greater visibility into their transportation options without relying exclusively on third-party journey recommendations.

The application embodies several fundamental principles:

- Personal autonomy and self-determination.
- Respect for individual boundaries.
- Transparency and accessibility of transportation information.
- Accountability through accurate and accessible information.
- Empowerment rather than dependency.
- Independence through informed decision-making.
- Freedom from unnecessary micromanagement.
- Transforming adversity into constructive innovation.

Transit Explorer is more than a transportation application. It represents the belief that technology should empower individuals to navigate their own lives with confidence, clarity and independence.

While no application can guarantee that public transportation services will operate as advertised, greater access to underlying scheduling information can help passengers independently assess their options, cross-reference published information and identify alternative arrangements.

**Support should enable autonomy, not compromise it. Requesting assistance in exceptional circumstances should never be mistaken for surrendering personal sovereignty. Concern for another person should not become a means of managing one's own anxiety at the expense of their independence.**

**Accepting assistance is not surrendering autonomy. Experiencing a service failure is not a personal failure.**

## Features

| Feature | Description |
| --- | --- |
| Interactive map | Explore stops, stations and terminals using MapLibre and OpenFreeMap. |
| Explore Area | Drag and resize a geographic selection box to discover stations and stops without planning a journey. |
| Station discovery | Identify major stations using graphical, colour-coded station icons. |
| Street-level stop discovery | Optionally reveal ordinary transit stops within the selected area. |
| Direct stop selection | Set discovered stops as your starting point or destination, or open their departure boards. |
| Local GTFS database | Import and browse published schedules without an ongoing internet connection. |
| Multi-operator support | Explore GO Transit, TTC, YRT, Durham Region Transit and UP Express. |
| Geographic boundaries | Set start and destination points and adjust the area of interest. |
| Departure boards | Browse scheduled outbound services in rolling two-hour windows; change date or time as needed. |
| Search and filtering | Search route numbers, operators, destinations and downstream stops; filter by direction or bookmarks. |
| Transport icons | Distinguish buses, subway trains, railway services and streetcars. |
| Compass indicators | Identify predominantly eastbound, westbound, northbound or southbound services. |
| Expandable stops | Inspect subsequent stops and scheduled arrival/departure times. |
| Bookmarks | Highlight useful departures and build a journey manually. |
| Destination matching | Prioritise services that reach the selected destination area. |
| Journey library | Save, load and rename locally stored journey snapshots. |
| Journey map and timeline | Display charted legs, intermediate stops, transfer points and scheduled times. |
| Waypoint navigation | Step through journey stops using fixed horizontal arrows adapted to overall journey direction. |
| GPS monitoring | View current location, accuracy, speed, heading and estimated journey progress. |
| Official schedule links | Open operator schedule pages in a browser for independent verification. |
| Backup and restore | Export complete or lightweight backups and restore locally stored application data. |
| Live progress indicators | Monitor GTFS downloads, imports, backups and restoration using measured processing progress. |
| Download integrity | Check available HTTP content lengths, reject partial HTTP responses and validate required GTFS data. |
| Independent data ownership | Store transit information, preferences and journeys locally without requiring a dedicated cloud account. |
| Black and gold interface | Consistent charcoal surfaces, gold controls and colour-coded transport categories. |

## Supported transit networks — Ontario, Canada

Transit Explorer currently supports the following public transportation networks serving Toronto, the Greater Toronto Area and surrounding regions.

| Network | Coverage | Official website |
| --- | --- | --- |
| GO Transit | Regional buses and trains across the Greater Toronto and Hamilton Area and beyond | [GO Transit](https://www.gotransit.com/) |
| TTC | City of Toronto buses, subway and streetcars | [Toronto Transit Commission](https://www.ttc.ca/) |
| YRT | York Region, including Vaughan, Markham and Richmond Hill | [York Region Transit](https://www.yrt.ca/) |
| DRT | Durham Region, including Pickering, Ajax, Whitby and Oshawa | [Durham Region Transit](https://www.durhamregiontransit.com/) |
| UP Express | Union Station to Toronto Pearson International Airport | [UP Express](https://www.upexpress.com/) |

Coverage depends on imported feeds and their validity periods. Not every transit operator serving the GTA is currently supported.

**Transit Explorer is not currently a worldwide transit database.** Its preconfigured transit networks are specific to Toronto and the surrounding region of Ontario, Canada.

## Installation

### Option A — Install a trusted APK

If a compiled APK is available on the repository's [Releases page](https://github.com/Cookester81/TransitExplorer/releases), download it to your Android device and open it.

Android may ask you to allow installation from that source. Only install APKs from sources you trust. A source ZIP is not an installable APK.

### Option B — Build from source

Requirements:

- Android 13 (API 33) or newer on the device.
- Android Studio or Android SDK command-line tools, including SDK Platform 35 and appropriate build tools.
- JDK 17 recommended.
- Android Gradle Plugin 8.7.3 and a compatible Gradle installation.
- Git and Android Platform Tools (`adb`) for USB installation.
- Internet access for initial dependency downloads.

```bash
git clone https://github.com/Cookester81/TransitExplorer.git
cd TransitExplorer
```

Open the project in Android Studio, allow Gradle sync to finish, select a connected device and run the app.

Alternatively, if a compatible Gradle wrapper is available:

```bash
./gradlew clean assembleDebug
```

If the Gradle wrapper is unavailable, use a compatible system Gradle installation:

```bash
gradle assembleDebug
```

Configure `ANDROID_HOME` or a local `local.properties` containing your SDK path if needed. Do not commit machine-specific SDK paths.

Enable Developer options and USB debugging on your Android device, connect it, approve the debugging prompt and run:

```bash
adb devices
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

The `-r` flag updates an existing installation while retaining application data when the signing key matches.

Use the built-in Backup & Restore feature before changing signing keys or uninstalling the application.

For distribution, create a signed release using Android Studio and keep signing keys private.

## Getting started

### 1. Import Toronto and GTA transit data

Open **Settings (gear icon) → Networks**.

Download or update all supported public feeds, or select individual networks.

Alternatively, use **Settings → Import GTFS** to select a compatible GTFS ZIP downloaded from an operator.

Accept applicable data licence terms, including the YRT notice, when prompted.

The application displays measured download and import progress, including:

- Current transit network.
- Downloaded bytes and total size when available.
- Archive processing progress.
- Download source.
- Imported database record counts.
- Completion or failure information.

Automatic updates may download only missing networks or networks requiring a refresh. This does not necessarily indicate an incomplete download.

Allow the import to finish and confirm the required networks are enabled.

Refresh data regularly because published timetables expire and change.

### 2. Discover stations using Explore Area

Introduced in v0.69.24, Explore Area allows passengers to discover transit infrastructure without first selecting a departure point or destination.

1. Open the main map.
2. Select **Explore Area**.
3. Drag the geographic selection rectangle over the desired location.
4. Resize the rectangle using its corner handles.
5. Discover major stations and terminals within the selected area.
6. Use the refresh options to include ordinary street-level stops or centre exploration around your GPS location.
7. Tap a station or stop to view the available actions.

Available actions include:

- View departures.
- Set as start.
- Set as destination.

Explore Area is particularly useful when visiting unfamiliar parts of Toronto or the GTA and identifying suitable starting points or interchange stations.

The feature uses locally imported transit information and background geographic queries rather than automated journey calculations.

Ordinary street-level markers are limited at closer zoom levels to protect application performance.

### 3. Explore the map and search for stops

Choose a starting point and destination if planning a journey.

Adjust the geographic boundary to include useful interchange stations.

Stop search can help locate a specific stop by name or ID. Search results include full operator names, stop IDs and indicative compass labels.

Major stations use graphical building icons with distinct front-facing transport silhouettes. Overlapping station icons may be repositioned using thin leader lines to identify their original coordinates.

Ordinary street stops use simpler markers to reduce visual clutter.

### 4. Read a departure board

Boards normally show a two-hour window from the current time or the scheduled arrival of the preceding leg.

Use the date selector, time interval and −2h/+2h controls to explore other services.

Expand a departure using **+** to see downstream stops. Tap a downstream stop to explore its onward services.

Direction indicators describe the overall displacement from the boarding stop to the trip's final stop, not every turn.

| Indicator | Meaning |
| --- | --- |
| ← W | Mostly westbound |
| → E | Mostly eastbound |
| ↑ N | Mostly northbound |
| ↓ S | Mostly southbound |
| MULTI | Multiple directions or no single predominant direction established in stop search |
| · | Direction unavailable |

Use **All**, W, E, N or S to filter the departure board.

Services that terminate at the current stop or prohibit boarding are excluded where the imported data supports that determination.

Use **Web Schedules** to check official information.

### 5. Chart a journey

1. Open the departure board for your starting stop.
2. Expand a suitable service and inspect its downstream stops.
3. Bookmark the departure and select the intended alighting or transfer stop to chart the leg.
4. Open the next stop's board and repeat for each connection.
5. Look for orange-highlighted services that directly reach your destination area; confirm the desired service and continue charting.
6. Open **My Journey** to review, save or load a journey, then choose **Show on map**.

Yellow highlights identify bookmarked or selected services and charted journey elements.

Orange highlights identify potential direct services.

Always check that transfers allow sufficient time for walking, platform changes and delays.

### 6. Navigate the journey map

The map shows the charted route and its stop sequence.

Graphical station icons distinguish recognised hubs and terminals, while simpler markers identify ordinary stops.

Hub recognition is based on stop naming and operator heuristics, not a verified count of connecting services.

Expand or collapse the journey timeline using the +/− controls. Boarding and alighting entries remain visible; intermediate stops can be expanded.

Select a waypoint to view its name and scheduled time, or use the horizontal arrows to step through the sequence.

For predominantly westbound journeys the left arrow advances; otherwise the right arrow advances.

Opening a waypoint departure board and returning should restore the journey view.

### 7. Use GPS monitoring

Tap the floating location/crosshair button in the bottom-right corner of the map and grant precise location permission if desired.

The blue marker represents your device location, with an accuracy circle when available.

Follow mode centres the map on your movement. Manually moving the map pauses following, and tapping the button resumes it.

Long-press the button to disable GPS.

GPS monitoring can show:

- Current location.
- Location accuracy.
- Speed.
- Heading.
- Approximate distance to the next stop.
- Estimated schedule progress.

These are device-derived estimates, not live vehicle positions.

Current monitoring is foreground-only. Underground reception may be poor, and stale fixes should not be relied on.

## Backup & Restore

Open **Settings → Backup & Restore**.

Transit Explorer supports two backup formats:

| Backup type | Contents |
| --- | --- |
| Complete backup | Imported transit database rows and application preferences, including locally saved journey information. |
| Lightweight backup | Application preferences without the imported transit database rows. |

Backups are exported as ZIP archives using the Android file picker.

They can be stored on your device, external storage, computer or a storage provider of your choice.

### Live backup and restore progress

The application reports measured processing progress, including:

- Actual transit rows processed during export.
- Serialized bytes processed.
- Extracted bytes during restoration.
- Row-stream bytes consumed during database insertion.
- Processing speed.
- Elapsed time.
- Estimated remaining time where a meaningful estimate is available.
- Current processing stage.

Percentages and estimated remaining times are stage-specific. Operations without a known total display indeterminate progress rather than fabricated percentages.

Cancellation is available before final commitment. Incomplete exports are deleted where the document provider permits.

Restore uses temporary row storage and a database transaction.

ZIP backup format 1 remains compatible.

### Important backup considerations

- Backups are not encrypted and may contain personal journey locations.
- Restoration replaces application preferences and, for complete backups, imported transit rows.
- Database and preference commits are not jointly atomic.
- Keep a separate backup before attempting restoration.
- Ensure sufficient free storage for extracted rows and database transactions.
- Confirm a successful backup before uninstalling or changing APK signing keys.

## Download and import integrity

Transit Explorer includes additional checks to improve the reliability and transparency of GTFS data transfers.

These include:

- Rejection of partial HTTP responses.
- Comparison of downloaded file size against advertised content length when available.
- Validation of required GTFS files.
- Verification that required timetable tables contain records.
- Detection of expired timetable data.
- Reporting of actual stored database record counts.
- Preservation of existing feeds when transactional imports fail.

Archive-read progress does not represent database commitment progress.

These checks improve download and import integrity but cannot independently guarantee that an operator's published archive contains every scheduled service.

## Offline operation and privacy

Imported timetable data and saved journey snapshots are stored locally.

Native Android location services are used for GPS monitoring, without a dedicated external tracking service or Google Maps API key.

Location permission is optional for timetable browsing.

Explore Area uses locally imported transit data to discover stations and stops.

Internet access is still needed for:

- Initial and updated GTFS feed downloads.
- Uncached map tiles.
- Online address lookup.
- Official schedule links.
- External websites.

These external services may receive ordinary network request information.

Offline-first does not mean every map or network feature works without connectivity.

## Limitations and development status

- Transit Explorer is currently configured for Toronto and the Greater Toronto Area, Ontario, Canada.
- Timetables are scheduled GTFS data, not guaranteed live departures, cancellations, delays or platform assignments.
- Overnight service-day interpretation has not been fully verified against official schedules. Check late-night and early-morning departures independently.
- Manual journey charting is the primary workflow; the app does not guarantee the fastest or most reliable connection.
- Map route lines may connect stop coordinates rather than reproduce the exact vehicle path.
- GPS progression and distance estimates are approximate.
- Background tracking and arrival notifications are not implemented in this release.
- Saved journeys retain their original scheduled times; loading one does not guarantee that those services still operate.
- Older imported feeds may need reimporting to populate arrival, transport-type and pickup/drop-off fields.
- Station classification and compass indicators use heuristics and may not represent every available service.
- Dense station and street-stop markers may be limited to maintain performance.
- Backup and restore functionality remains experimental.
- v0.69.24 is a development release. Explore Area has been successfully tested on Android, but comprehensive device compatibility and feature testing remain ongoing.

## Technology

Java · Android SDK · SQLite · GTFS · MapLibre Android SDK 11.8.0 · OpenFreeMap / OpenStreetMap · Gradle / Android Gradle Plugin 8.7.3.

The project uses Java 17 source compatibility, compile/target SDK 35 and package ID `org.transitexplorer.demo`.

Release lint checking is temporarily disabled in the existing build configuration. Restore and run lint before production distribution.

## Data attribution and licensing

Transit schedules are supplied by their respective transit agencies and remain subject to applicable data licences and terms.

Contains public transit information made available under YRT's Open Data Licence.

Map data © [OpenStreetMap contributors](https://www.openstreetmap.org/copyright).

Map service provided by [OpenFreeMap](https://openfreemap.org/).

Rendering uses [MapLibre](https://maplibre.org/).

Transit Explorer is independent and is not an official application of any listed transit operator or government authority.

Operator names and marks identify their services and do not imply endorsement.

Review permissions for bundled data, artwork and redistribution before publishing.

No project source-code licence is asserted by this README; consult the repository's licence if one is added.

## Development history

| Version | Development milestone |
| --- | --- |
| v0.69.3 | Background stop-search compass indicators. |
| v0.69.4 | Full operator names across search, departure boards and journey timelines. |
| v0.69.5 | Graphical station buildings, collision-aware placement and leader lines. |
| v0.69.8 | Distinct front-facing transport silhouettes. |
| v0.69.9 | Combined bus and subway hub artwork. |
| v0.69.10–13 | Voluntary PayPal support and redesigned support panel. |
| v0.69.14 | Unified charcoal and gold application theme. |
| v0.69.15 | Voluntary Bitcoin support. |
| v0.69.16 | Compact map header with Settings and coffee cup icons. |
| v0.69.17 | GitHub screenshot gallery structure. |
| v0.69.18–19 | Updated gold and black launcher artwork. |
| v0.69.20 | Complete and lightweight Backup & Restore functionality. |
| v0.69.21 | Measured backup and restore progress indicators. |
| v0.69.22 | Backup restoration compilation fix. |
| v0.69.23 | GTFS download and import progress, integrity checks and record-count reporting. |
| v0.69.24 | Interactive Explore Area, geographic station discovery, GPS-assisted exploration and direct stop selection. |

## Feedback and contributions

Report reproducible issues through the repository's [Issues](https://github.com/Cookester81/TransitExplorer/issues) page, if enabled.

Include:

- Application version.
- Android version.
- Transit operator.
- Stop or station.
- Date and time.
- Expected versus observed behaviour.

Remove personal locations and other private information from screenshots and diagnostic logs before sharing.

## Future vision

Transit Explorer currently focuses on public transportation across Toronto and the Greater Toronto Area, Ontario, Canada.

Future development may include additional Canadian and international transit networks, subject to compatible GTFS availability, applicable data licences and further development.

The project's guiding principle is simple:

**Make public transport information more accessible, understandable and useful, while leaving the passenger in control of the journey.**

**Independent transit discovery. Informed decision-making. Personal autonomy.**
