# Transit Explorer

<p align="center"><img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher.png" width="112" alt="Transit Explorer icon"></p>

**Explore public transport. Understand your connections. Chart your own journey.**

Transit Explorer is an independent Android application for exploring public transit networks, browsing scheduled departures and building personalised, multi-operator journeys using publicly available General Transit Feed Specification (GTFS) data.

**Current development release:** v0.69.4 · Android 13+ · Experimental/test release

## Purpose and vision

Transit Explorer aims to give passengers greater control over how they understand and navigate public transport. Rather than relying exclusively on an automated route recommendation, users can inspect actual scheduled services, explore alternative connections, prioritise dependable interchange stations and chart a journey one leg at a time.

The project originated from the practical challenge of travelling across the Greater Toronto Area using multiple transit operators, including early-morning and late-night connections. Its approach is map-first, schedule-driven and offline-first, with no requirement for a Google Maps API key or paid routing service.

The goal is not to replace official transit information, but to make published schedules easier to explore, compare and use independently.

## Inspiration Behind Transit Explorer

Transit Explorer was born out of a desire to preserve personal autonomy, independence and peace, while addressing practical shortcomings in public transportation information.

The inspiration arose from repeated attempts by an individual acting beyond the scope of their legitimate involvement to micromanage my transportation arrangements. I understood this behaviour to be driven by their own anxiety rather than any difficulty or anxiety on my part.

I was comfortable and confident managing my own transportation. However, on several occasions, particularly during late-night and early-morning hours, public transportation services failed to operate as advertised through both Google Maps and official transit authority schedules and service disclosures. Despite planning my journeys in accordance with the information made publicly available, these discrepancies occasionally left me needing to request a ride or rely on assistance from this individual.

Rather than recognising these circumstances as discrepancies between advertised and delivered transportation services, responsibility was placed upon me for failures outside my control.

Occasionally requesting assistance should not be interpreted as an inability to manage one's own affairs, nor should it constitute permission for ongoing intervention or micromanagement.

The repeated crossing of personal boundaries created avoidable arguments, introduced stress where there otherwise was none, and disturbed my peace.

Rather than continuing to engage in unnecessary conflict or assuming responsibility for managing someone else's anxiety, I chose to channel the experience into constructive innovation.

Transit Explorer was developed as a practical response to both challenges: the need for greater transparency in public transportation scheduling and the preservation of personal autonomy.

By providing direct access to published transit schedules, departure boards, geographic direction indicators, manual journey charting and GPS-assisted monitoring, the application aims to give passengers greater visibility into their transportation options without relying exclusively on third-party journey recommendations.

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

## Supported transit networks

| Network | Coverage | Official website |
| --- | --- | --- |
| GO Transit | Regional buses and trains | [GO Transit](https://www.gotransit.com/) |
| TTC | Toronto buses, subway and streetcars | [TTC](https://www.ttc.ca/) |
| YRT | York Region buses | [YRT](https://www.yrt.ca/) |
| DRT | Durham Region buses | [Durham Region Transit](https://www.durhamregiontransit.com/) |
| UP Express | Union–Pearson airport rail | [UP Express](https://www.upexpress.com/) |

Coverage depends on imported feeds and their validity periods. This is not a worldwide transit database.

## Installation

### Option A — Install a trusted APK

If a compiled APK is available on the repository's Releases page, download it to your Android device and open it. Android may ask you to allow installation from that source. Only install APKs from sources you trust. A source ZIP is not an installable APK.

### Option B — Build from source

Requirements:

- Android 13 (API 33) or newer on the device.
- Android Studio or Android SDK command-line tools, including SDK Platform 35 and appropriate build tools.
- JDK 17 recommended; Android Gradle Plugin 8.7.3 and Gradle 8.9 are a compatible starting point.
- Git, and Android Platform Tools (`adb`) for USB installation.
- Internet access for initial dependency downloads.

```bash
git clone https://github.com/Cookester81/TransitExplorer.git
cd TransitExplorer
```

Open the project in Android Studio, allow Gradle sync to finish, select a connected device and run the app. Alternatively, from a terminal with the Android SDK and Gradle configured:

```bash
gradle assembleDebug
```

The v0.69.1 source ZIP does not bundle a Gradle wrapper. If your local checkout already has a compatible wrapper, use `./gradlew assembleDebug` instead. Configure `ANDROID_HOME` or a local `local.properties` containing your SDK path if needed; do not commit machine-specific SDK paths.

Enable Developer options and USB debugging on your Android device, connect it, approve the debugging prompt and run:

```bash
adb devices
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

The `-r` flag updates an existing installation while retaining app data when the signing key matches. Back up important journeys before changing signing keys or uninstalling. For distribution, create a signed release using Android Studio and keep signing keys private.

## Getting started

### 1. Import transit data

Open **Networks** (the transit network manager). Download/update all public feeds or select individual networks. Alternatively, use **Import GTFS** to select a compatible GTFS ZIP downloaded from an operator. Accept applicable data licence terms, including the YRT notice, when prompted.

Allow the import to finish and confirm the required networks are enabled. If an automatic download fails, try a fresh official feed manually. Refresh data regularly because published timetables expire and change.

### 2. Explore the map

Choose a starting point and destination if planning a journey. Adjust the geographic boundary to include useful interchange stations. Tap a stop or terminal to open its departure board. Stop search can help locate a specific stop by name or ID. Stop-search compass indicators are temporarily disabled to restore responsive searches and map loading. Departure-board compass indicators remain available.

### 3. Read a departure board

Boards normally show a two-hour window from the current time or the scheduled arrival of the preceding leg. Use the date selector, time interval and −2h/+2h controls to explore other services. Expand a departure using **+** to see downstream stops. Tap a downstream stop to explore its onward services.

Direction indicators describe the overall displacement from the boarding stop to the trip's final stop, not every turn:

| Indicator | Meaning |
| --- | --- |
| ← W | Mostly westbound |
| → E | Mostly eastbound |
| ↑ N | Mostly northbound |
| ↓ S | Mostly southbound |
| · | Direction unavailable |

Use **All**, W, E, N or S to filter the board. Services that terminate at the current stop or prohibit boarding are excluded where the imported data supports that determination. Use **Web Schedules** to check official information.

### 4. Chart a journey

1. Open the departure board for your starting stop.
2. Expand a suitable service and inspect its downstream stops.
3. Bookmark the departure and select the intended alighting or transfer stop to chart the leg.
4. Open the next stop's board and repeat for each connection.
5. Look for orange-highlighted services that directly reach your destination area; confirm the desired service and continue charting.
6. Open **My Journey** to review, save or load a journey, then choose **Show on map**.

Yellow highlights identify bookmarked/selected services and charted journey elements. Orange highlights identify potential direct services. Always check that transfers allow sufficient time for walking, platform changes and delays.

### 5. Navigate the journey map

The map shows the charted route and its stop sequence. Orange pins indicate ordinary stops; red pins indicate recognised hubs or terminals. Hub recognition is based on stop naming heuristics, not a verified count of connecting services.

Expand or collapse the journey timeline using the +/− controls. Boarding and alighting entries remain visible; intermediate stops can be expanded. Select a waypoint to view its name and scheduled time, or use the horizontal arrows to step through the sequence. For predominantly westbound journeys the left arrow advances; otherwise the right arrow advances. Opening a waypoint departure board and returning should restore the journey view.

### 6. Use GPS monitoring

Tap the floating location/crosshair button in the bottom-right corner of the map and grant precise location permission if desired. The blue marker represents your device location, with an accuracy circle when available. Follow mode centres the map on your movement; manually moving the map pauses following, and tapping the button resumes it. Long-press the button to disable GPS.

GPS monitoring can show speed, heading, approximate distance to the next stop and estimated schedule progress. These are device-derived estimates, not live vehicle positions. Current monitoring is foreground-only; underground reception may be poor and stale fixes should not be relied on.

## Offline operation and privacy

Imported timetable data and saved journey snapshots are stored locally. Native Android location services are used for GPS monitoring, without a dedicated external tracking service or Google Maps API key. Location permission is optional for timetable browsing.

Internet access is still needed for feed downloads, uncached map tiles, online address lookup and official schedule links. These external services may receive ordinary network request information. Offline-first does not mean every map or network feature works without connectivity.

## Limitations and development status

- Timetables are scheduled GTFS data, not guaranteed live departures, cancellations, delays or platform assignments.
- Overnight service-day interpretation has not been fully verified against official schedules. Check late-night and early-morning departures independently.
- Manual journey charting is the primary workflow; the app does not guarantee the fastest or most reliable connection.
- Map route lines may connect stop coordinates rather than reproduce the exact vehicle path.
- GPS progression and distance estimates are approximate; background tracking and arrival notifications are not implemented in this release.
- Saved journeys retain their original scheduled times; loading one does not guarantee that those services still operate.
- Older imported feeds may need reimporting to populate arrival, transport-type and pickup/drop-off fields.
- v0.69.1 is a development release. Device compatibility and all features require further testing.

## Technology

Java · Android SDK · SQLite · GTFS · MapLibre Android SDK 11.8.0 · OpenFreeMap / OpenStreetMap · Gradle / Android Gradle Plugin 8.7.3.

The project uses Java 17 source compatibility, compile/target SDK 35 and package ID `org.transitexplorer.demo`. Release lint checking is temporarily disabled in the existing build configuration; restore and run lint before production distribution.

## Data attribution and licensing

Transit schedules are supplied by their respective transit agencies and remain subject to the applicable data licences and terms. Contains public transit information made available under YRT's Open Data Licence. Map data © [OpenStreetMap contributors](https://www.openstreetmap.org/copyright); map service provided by [OpenFreeMap](https://openfreemap.org/). Rendering uses [MapLibre](https://maplibre.org/).

Transit Explorer is independent and is not an official application of any listed transit operator. Operator names and marks identify their services and do not imply endorsement. Review permissions for bundled data, artwork and redistribution before publishing. No project source-code licence is asserted by this README; consult the repository's licence if one is added.

## Feedback and contributions

Report reproducible issues through the repository's [Issues](https://github.com/Cookester81/TransitExplorer/issues) page, if enabled. Include the app version, Android version, operator, stop, date/time and expected versus observed behaviour. Remove personal locations and other private information from screenshots and diagnostic logs before sharing.

The project's guiding principle is simple: **make public transport information more accessible, understandable and useful, while leaving the passenger in control of the journey.**


### v0.69.3 test build
Stop search displays results first, then adds gold compass labels using a separate cancellable worker. Directions use explicit directional stop names or a bounded sample of scheduled next stops; they are indicative, not exhaustive. No schema change or reimport required.


### Stop search direction indicators (v0.69.3)
Gold compass labels indicate approximate outbound direction. MULTI means multiple directions or no single direction established, including while background calculation is pending. Search remains independent of direction enrichment.

### v0.69.4 — Operator display names

Stop search results show the full operator name and stop ID on a second line, alongside the existing compass indicator. Departure board route labels and journey timeline labels also use full operator names. Internal GTFS identifiers and direction calculations are unchanged.
