# Transit Explorer

<p align="center"><img src="docs/transit_explorer_icon.png" width="112" alt="Transit Explorer icon"></p>

**Explore public transport. Understand your connections. Chart your own journey.**

Transit Explorer is an independent Android application for exploring public transit networks, browsing scheduled departures and building personalised, multi-operator journeys using publicly available General Transit Feed Specification (GTFS) data.

**Current development release:** v0.69.53 · Android 13+ · Experimental/test release

## Application screenshots

Screenshots from v0.69.46 on Android. Select any image to view the full-resolution original. Timetable estimates are not confirmed services.

<table>
  <tr>
    <td width="50%" align="center"><a href="docs/screenshots/01_main_map.png"><img src="docs/screenshots/01_main_map.png" width="360" alt="Main map — satellite imagery"></a><br><b>Main map — satellite imagery</b></td>
    <td width="50%" align="center"><a href="docs/screenshots/02_explore_area.png"><img src="docs/screenshots/02_explore_area.png" width="360" alt="Explore Area — station discovery"></a><br><b>Explore Area — station discovery</b></td>
  </tr>
  <tr>
    <td width="50%" align="center"><a href="docs/screenshots/03_departure_board.png"><img src="docs/screenshots/03_departure_board.png" width="360" alt="Departure board — direct connections"></a><br><b>Departure board — direct connections</b></td>
    <td width="50%" align="center"><a href="docs/screenshots/04_expanded_service.png"><img src="docs/screenshots/04_expanded_service.png" width="360" alt="Expanded service — subsequent stops"></a><br><b>Expanded service — subsequent stops</b></td>
  </tr>
  <tr>
    <td width="50%" align="center"><a href="docs/screenshots/05_journey_map.png"><img src="docs/screenshots/05_journey_map.png" width="360" alt="Journey map — waypoint navigation"></a><br><b>Journey map — waypoint navigation</b></td>
    <td width="50%" align="center"><a href="docs/screenshots/06_transfer_board.png"><img src="docs/screenshots/06_transfer_board.png" width="360" alt="Transfer board — timetable estimates"></a><br><b>Transfer board — timetable estimates</b></td>
  </tr>
  <tr>
    <td width="50%" align="center"><a href="docs/screenshots/07_network_manager.png"><img src="docs/screenshots/07_network_manager.png" width="360" alt="Transit network manager"></a><br><b>Transit network manager</b></td>
    <td width="50%" align="center"><a href="docs/screenshots/08_settings.png"><img src="docs/screenshots/08_settings.png" width="360" alt="Application settings"></a><br><b>Application settings</b></td>
  </tr>
  <tr>
    <td width="50%" align="center"><a href="docs/screenshots/09_support_development.png"><img src="docs/screenshots/09_support_development.png" width="360" alt="Buy me a coffee"></a><br><b>Buy me a coffee</b></td>
    <td width="50%"></td>
  </tr>
</table>

## Support Transit Explorer

If you find Transit Explorer useful and would like to support its independent development, voluntary donations are welcome. All existing functionality remains available without donating.

**PayPal recipient:** `stevecooke.c@gmail.com`

Open [PayPal](https://www.paypal.com/) and use the Send payment option with the email above. Verify the recipient before sending. No amount or currency is preset.

**Bitcoin (BTC) — mainnet:** `bc1qr5n4feh27pktff0cmu3m4n2zd70s466tsrxzk3`

Copy the address into your Bitcoin wallet. Verify the address and network before sending. Contributions are voluntary and are not required to unlock any features.

**GoFundMe — personal fundraiser:** [Support My Path Forward](https://gofund.me/5f748fc23)

Empowering Ideas Through Independent Development

**My other projects:** [Arkhive](https://realityonairplanemode.github.io/Veilocity/index.html)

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

Open **Settings (gear icon) → Networks** (the transit network manager). Download/update all public feeds or select individual networks. Alternatively, use **Settings → Import GTFS** to select a compatible GTFS ZIP downloaded from an operator. Accept applicable data licence terms, including the YRT notice, when prompted.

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

## v0.69.5 map experiment
Major stations use locally drawn building icons. The station map offsets overlapping icons and draws thin leader lines to their original coordinates; layout refreshes when the camera settles. Dense or offscreen icons may be omitted until zooming in. Journey maps use building icons at actual waypoint coordinates to preserve GPS navigation. Classification uses stop names and operator heuristics.

## v0.69.8
Restores v0.69.5 map layout and station roofs with distinct front-facing rail, subway, airport rail and bus silhouettes. Existing station classification and leader lines unchanged.


## v0.69.9
- Blue hub markers now show a front-facing bus and silver/red subway train under a shared roof. Existing marker size, classification and leader-line placement are unchanged. The hub symbol is generic and does not verify the modes served at each station.

## v0.69.10 — Voluntary support
- Added a Donate button to the station map header and a PayPal donation link to this README. No transit functionality or GTFS schema changes.

## v0.69.11 — Personal PayPal support
- Replaced the donation checkout URL with a copyable recipient email and optional PayPal homepage link.

## v0.69.13 — Redesigned support panel
- Custom charcoal and gold support dialog with selectable PayPal email, dedicated copy button, optional PayPal homepage and close button. No Bitcoin option or donation checkout URL.

## v0.69.14 — Charcoal and gold theme

Unified dark surfaces, gold Android control accents, cream button labels, gold Donate button and recoloured launcher artwork. Transport category colours and GPS indicators are retained.

## v0.69.15 — Bitcoin support

Added a selectable Bitcoin mainnet address and independent copy button to the existing black and gold support panel, alongside PayPal. Updated the README support section.

## v0.69.16 — Compact map header

The gold gear opens Settings (Import GTFS, Networks and Diagnostics). The gold coffee cup opens the voluntary PayPal and Bitcoin support panel. Both icons have accessible labels and long-press tooltips.

## v0.69.17 — GitHub screenshot gallery

Added a documentation-only screenshot directory and ready-to-enable README gallery. No runtime functionality changed.

## Backup & Restore (experimental)
Open Settings → Backup & Restore. Complete ZIP backups contain imported transit rows and preferences; lightweight backups contain preferences only. Restore replaces preferences and, for complete backups, transit rows. Keep a separate backup before restoring. Backups are not encrypted and may contain personal journey locations.

### Live backup progress (v0.69.21)
Export reports actual transit rows processed and serialized bytes; restore reports extracted bytes and actual row-stream bytes consumed during database insertion. Percentages and ETA are stage-specific, with indeterminate progress for stages without a known total. Cancellation is available before final commit; incomplete exports are deleted where the document provider permits. Restore uses a temporary row file and a database transaction. Preferences and database commits are not jointly atomic. Keep a separate backup and enough free storage for the extracted rows and database transaction. ZIP format 1 remains compatible.

## v0.69.23 — GTFS transfer progress
Automatic, manual and local GTFS imports display per-network transfer bytes and archive-read progress. Known HTTP content lengths are checked; partial HTTP responses are rejected. Import results report archive size, source and stored row counts. Unknown totals remain indeterminate. Archive-read progress is not database commit progress. Existing feeds are retained on failed transactional imports.

## v0.69.25 — Address lookup resilience
Online address lookup uses a dedicated worker, bounded asynchronous Android geocoding and a Photon/OpenStreetMap fallback for explicit address searches. Search terms are sent to the external geocoding provider when needed. Results are geographically restricted to southern Ontario and require confirmation. Internet access and provider availability remain necessary; manual coordinates remain available. Photon public service is best-effort and intended for modest testing use.

## v0.69.26 — Explore all street stops
Explore Area defaults to all enabled-network street stops and stations, without the previous zoom gate or 600-stop limit. Street stops use a batched GeoJSON circle layer with tap selection; station icons remain unchanged. The main map remains station-focused. Counts reflect retrieved records and grouped station names, not necessarily unique physical locations. Large selections may still affect performance.

## v0.69.27 — Explore Area stop filters
Explore Area defaults to major stations plus GO Bus stops. Refresh stations offers stations only, GO Bus stops, all stops and GPS centring. The selected filter is remembered. GO Bus membership is derived from imported GO routes, trips and stop times, using numeric route names as a fallback for missing route types. Major station icons and other network searches remain unchanged.

## v0.69.28 — Explore and endpoint fixes
GO Bus classification uses a geographically bounded stop lookup on a separate worker. Clear start and destination removes endpoint preferences and markers immediately; saved journeys and bookmarks remain intact. A remaining endpoint is shown independently.

## v0.69.29 — Explore recovery
Stations render before GO bus classification. Indexed stop-time lookup and revision-scoped cache replace the correlated query. A 20-second cancellation deadline reports a timeout; stations already displayed remain visible.

## v0.69.30 — GO Bus discovery recovery
Explore Area offers stations only or stations plus GO Bus stops. A persistent derived stop-ID index is built on first use and invalidated transactionally on GO import or full backup restoration. The first lookup can take longer; subsequent lookups reuse the index. The derived index is not included in backups. Existing GTFS data can be used without reimporting. Android runtime stability requires testing.

## v0.69.31 — GO Bus map interaction
GO Bus pickup points use compact green circular bus symbols in a batched MapLibre symbol layer. Tap a symbol to open the existing departure board directly; dismiss the board to return to the existing exploration map. Enlarged touch radius selects the nearest rendered stop. GO classification is unchanged.


## v0.69.32 - Context-sensitive map controls
The existing Refresh stations button becomes Filters while Explore Area is active, and returns to Refresh stations when exiting. Filter selection and rectangle changes retain the existing automatic refresh behavior. No new button or database changes.

## v0.69.33 - Interchange matching and board diagnostics

Normalizes station and terminal names for exact shared hub matching within the existing 900 m limit. Keeps existing 400 m hub and 150 m roadside grouping. Departure boards show grouped platform and unfiltered scheduled departure counts by network, plus TTC disabled/not imported notices. Enable diagnostic logging for individual platform IDs. No database migration or GTFS reimport required for the code change. Walking transfer times are not calculated.


### v0.69.34 test
Default-enabled nearby subway checkbox (500 m), persisted preference and dimmed disabled label. Adds nearby TTC stop candidates and limits added departures to subway services. Existing native station services remain available. Timetable diagnostics retained; missing TTC departures may still require calendar/import investigation.

### v0.69.35 — Future timetable preview
Departure boards offer an opt-in, off-by-default future timetable estimate when the requested service date precedes the imported feed's first service date. Estimates use the first matching weekday, respect service exceptions, and are marked with ~. They are not confirmed departures and cannot be bookmarked or followed as journey legs. This does not yet retain multiple feed versions or recover archived feeds automatically.

### v0.69.36 — Default-enabled future timetable preview
Future timetable estimates are enabled by default and the checkbox preference persists across boards and sessions. Valid schedules still take priority; estimates retain their warnings and journey restrictions. No GTFS reimport required.

### v0.69.37 - Compact departure board options

Nearby subway and future timetable estimate checkboxes share one horizontal row with shorter labels. Existing preferences and timetable safeguards are unchanged.

### v0.69.38 - Interactive estimated services

Estimated departures can be bookmarked and used to open subsequent boards and chart journeys. Estimated legs retain their status in saved journeys and map timelines. Verify estimated times against official schedules before travel.


### v0.69.40 — Departure board spacing

- Move the two timetable checkboxes below Show on Map and Web Schedules.
- Add 12dp horizontal board padding and 8dp additional vertical padding.
- Refine main map outer spacing and journey map vertical spacing.
- Preserve timetable logic and Material Design icon.

### v0.69.39 — Material Design launcher icon

Gold transit-network artwork on charcoal, updated launcher densities, adaptive and monochrome themed icon support. Application logic unchanged from v0.69.38.

### v0.69.41 — Soft Material map

- Soft Material map palette by default; Settings → Map appearance restores the original palette.
- Rounded map frames and dialogs, increased screen padding and Android 15 system bar clearance.
- Existing transit data and routing unchanged.

### v0.69.42 — Experimental satellite map

- Soft Material remains the default; Settings → Map appearance now offers experimental satellite imagery instead of the original palette.
- Uses Esri World Imagery raster tiles with existing vector labels and transit overlays. Internet access is required; an initial availability check falls back to Soft Material on failure. Later individual tile failures may still occur. Provider terms and attribution requirements must be verified before public distribution.

### v0.69.43 — Context-sensitive map navigation

- Main Map replaces Station Map in the startup heading.
- Journey maps distinguish entry from a departure board versus the main map or active Explore Area.
- Departure board return labels identify the underlying screen. Existing dialog dismissal preserves the underlying view.


### v0.69.44
Fix departure board horizontal row sizing: wrap-content time navigation and clear-highlights buttons so weighted controls remain visible.


### v0.69.45
- Resizable departure board controls with gold drag handle, single/double tap collapse and restore, and persistent position.
- Independent departure list scrolling; title, back and refresh remain visible.

### v0.69.46

- Include the return and refresh buttons in the collapsible departure-board controls. Station title, handle and departure list remain visible. Existing drag and restore preferences are retained.


### v0.69.46 — Screenshot documentation update

Added nine original screenshots and a clickable GitHub gallery. Application code and version remain unchanged. Preserve `docs/screenshots/` in future project archives.

### v0.69.47 — Other projects

Added an Arkhive link to the voluntary support panel and README.

### v0.69.52 — Independent Development

- Updated the GoFundMe supporting message to Empowering Ideas Through Independent Development.

### v0.69.51 — Updated GoFundMe link

- Updated the personal fundraiser URL.

### v0.69.50 — Meaningful Innovation

- Refined the personal fundraiser message in the donation panel and README.

### v0.69.49 — Support My Path Forward

Refined the personal fundraiser caption and supporting message.

### v0.69.48 — GoFundMe support

Added an optional personal fundraiser link to the support panel and README.

### v0.69.53 — Automatic location

- Request foreground location permission on startup; use GPS, network and native fused providers when available.
- Restore location marker after station/exploration refreshes; reduce accuracy shading.
- Floating location control replaces journey GPS row; long press opens Wi-Fi or location settings.

### v0.69.54 — Independent location overlay

Location rendering is independent of transit annotations. Explore Area pauses automatic camera following while continuing foreground location acquisition.

### v0.69.55 — Independent Explore Area boards

Tap a displayed station or GO bus stop to open its departure board without a journey. Browse directions and downstream stops, and return through the board stack to the unchanged exploration map. Explore boards do not modify journey legs or bookmarks.

### v0.69.56 — Responsive departure boards

Departure rows adapt to measured available width. Compact screens show the destination on a separate full-width line; wide screens retain the existing columns. Expanded stops, direction filters, bookmarks and direct-service highlighting are preserved.


### v0.69.58 — Pinch-to-resize departure boards

- Pinch the departure list to adjust text size (75–160%); preference persists.
- Reset board text size from the expanded board controls. Larger text uses the compact destination layout.

### v0.69.57 — Inline departure expansion

Tap a departure row, destination or plus/minus control to expand or collapse its subsequent stops inline. The separate preview dialog is removed. Downstream stop navigation and independent bookmark controls are retained on compact and wide boards.

### v0.69.59
Strict Explore Area marker bounds, clear inactive transit overlays, current-location start selection, and optional local bus stops with interactive boards.

### v0.69.60 — Bus Stop Finder (test)
Explorer-only transit overlays; drag the translucent Finder target to reveal local bus stops within 50 metres and inside the Explorer rectangle. Local bus classification is queried per nearby stop, not across the entire network. Exit Explorer to clear all discovery overlays.

### v0.69.61 — Crosshair Bus Stop Finder
Four translucent triangular arms form a larger draggable X. Dragging preserves the finger offset from the target centre. Local bus stops are revealed within 500 metres of the centre and inside the Explorer rectangle. Queries remain asynchronous and cancellable, with refresh on release.

### v0.69.62
Finder crosshair software drawing, contrasting outline and redraw after marker updates.

### v0.69.64 - Filled chevron Finder
Restores the v0.69.62 filled-path rendering approach with two opposing chevrons. Detection radius and touch handling unchanged.

### v0.69.65 - Translucent chevron Finder
Halves the alpha of the chevron fill and outlines and increases the local bus stop search radius to 1,000 metres. Existing Explorer boundary filtering and cancellation are retained.

### v0.69.66
Curved inward-facing Finder brackets, with transparency halved relative to v0.69.65. The 1 km detection radius is unchanged.

### v0.69.67 - Subtle tapered Finder

Tapered crescent ends, faint gold fill (16%) and thin outline (25%). Existing touch area and 1 km detection radius unchanged.

### v0.69.68 - Centred Finder

Each activation resets the Finder to the centre of the visible map. Deactivation clears Finder results. The map camera, Explorer rectangle, tapered design and 1 km radius are unchanged. Results remain restricted to the Explorer boundary.

### v0.69.69 — Current Journey (experimental)
My Journey now offers a GPS-assisted charted stop board, nearest-leg selection, a red nearest-stop indicator and optional automatic scrolling. Uses saved stop coordinates and scheduled times as a tie-breaker; not live vehicle tracking. Requires a fresh accurate foreground location.

### v0.69.70 — Current Journey discovery
Current Journey is always available. Without charted stop paths it waits for GPS, ranks up to 12 nearby enabled stops using scheduled departures, bookmarks and direct destination relevance, and opens the existing interactive departure board. Charted journeys retain live follow mode. Discovery does not chart a journey or identify a vehicle.

### v0.69.71
GPS nearest-stop indicators in expanded Current Journey discovery boards, refreshed every two seconds with accuracy and freshness checks. Charted boards retain hollow stop indicators.

### v0.69.72 — Persistent GPS stop indicators
Retains the last reliable nearest-stop match during stale, inaccurate or unmatched GPS readings. Discovery boards cache matches per scheduled departure across redraws; charted follow mode retains its displayed stop while open. New reliable measurements update the marker. GPS status distinguishes retained estimates from fresh matches. Cache is in memory only.

### v0.69.73 — Named GPS stop estimates
Expanded discovery boards display the actual GTFS boarding stop name instead of the generic Boarding stop label. GPS status includes the nearest or retained stop name. Existing GPS persistence and accuracy checks remain unchanged.

### v0.69.74 — Current Journey automatic bookmark

Automatically expands a candidate scheduled departure and bookmarks it when GPS matches a stop, only without a loaded or charted journey.


### v0.69.75 — Current Journey direction selection
When no journey is loaded, choose East, West, North or South before GPS discovery. Nearby scheduled departures and the initial board are filtered by the existing compass classification. Automatic bookmarking requires a directional filter.

### v0.69.76 — Compass direction dialog
Replaces the direction list with a two-column grid of rounded buttons and large gold arrows. Direction selection and cancellation behaviour are unchanged.
