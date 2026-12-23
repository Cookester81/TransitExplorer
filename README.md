## v0.70.59 test
Responsive transit data popup, provider-specific imports and optional raw realtime snapshot storage. Provider links are not verified; snapshots are not used in routing or included in backups.

# Transit Explorer GTA

<p align="center"><img src="docs/transit_explorer_icon.png" width="112" alt="Transit Explorer icon"></p>

**Explore public transport. Understand your connections. Chart your own journey.**

**v0.71.22 | Android 13+ | Experimental release**

[Download the illustrated PDF user guide](docs/TransitExplorer_User_Guide.pdf) · [Development history](CHANGELOG.md)

## Overview and feature inventory

**Purpose.** Transit Explorer GTA is a free, independent Android tool for exploring public transit schedules and manually charting multi-operator journeys. It was inspired by the need for dependable, independent travel across the Greater Toronto Area. No Google Maps API key or paid routing service is required.

**Map tools.** Soft Material street map; experimental satellite imagery; adjustable Explore Area rectangle; major station and GO Bus filters; movable local bus finder; persistent green start and red destination markers; draggable pointed information bubbles with marker tethers.

**Journey tools.** Compass-based discovery, proximity-ranked stops, shared online address and stop search, direct departure boards, automatic candidate bookmarking, manual leg charting, direct-destination highlighting, saved journeys, map and stop timeline, waypoint navigation and location-assisted progress.

**Data and accessibility.** Local GTFS database, multi-network downloads and manual imports, progress reporting, diagnostics, backup and restore, date/time and direction filters, expandable departure rows, future and expired estimates, responsive checkbox layouts, pinch-to-resize board text and reset control.

Transit Explorer GTA is independent and is not affiliated with, endorsed by, or sponsored by any transit agency.

## Install and prepare transit data

**Install.** Use a trusted APK from Releases if available, or open the source project in Android Studio. Android 13+ is required. Build with SDK 35, Java 17, Android Gradle Plugin 8.7.3 and a compatible Gradle installation (8.9 is a suitable starting point). Sync dependencies and run on a connected device. The source ZIP is not an APK.

**Command line.** Run gradle assembleDebug, then adb install -r app/build/outputs/apk/debug/app-debug.apk with USB debugging enabled. The included Gradle wrapper can be used with ./gradlew assembleDebug. Updates retain data only when signing keys match.

**First launch.** Grant location permission if desired. Open Settings > Transit Data & Backup. Download or update public feeds, or select Import GTFS from File and choose an operator ZIP. Accept applicable licence notices. Wait for import results and enable the networks you need.

**Coverage.** GO Transit (bus and rail), TTC (bus, subway, streetcar), York Region Transit, Durham Region Transit and UP Express. Coverage depends on installed feeds. Refresh individual providers manually; download failures can be addressed by importing an official ZIP manually.

**Transit data setup (v0.70.58).** On startup, if any supported scheduled feed is missing, a dismissible status dialog lists installed and missing providers and links directly to Transit Data & Backup. No bulk or unattended downloads. Individual downloads, manual imports and backup restoration remain available.

**YRT access.** Select YRT in Transit Data & Backup. Open the official registration website, accept its licence there, download the scheduled GTFS ZIP, return to the app and select Import YRT ZIP. No registration details are stored by the app.

## Explore the map

**Main map.** Pan and pinch to zoom. Refresh stations updates the station display. Tap Explore area to reveal the adjustable gold rectangle; drag its corners to resize or move the area. Exit explore returns to the ordinary map.

**Filters and finder.** Use Filters to choose major stations only or major stations plus GO Bus stops, or centre on location. Toggle the bulb to reveal local bus stops within approximately 1 km of the movable bulb. Drag it inside or outside the rectangle; the limited search radius helps manage resources. It has no glow effect. Orange finder dots identify candidate local stops.

**Open a board.** Tap a discovered stop or station to inspect its departures. Map information bubbles can be dragged aside while retaining their pointed appearance and tether to the marker; their position is retained during zoom while open.

**Map appearance.** Settings > Map Appearance switches between Soft Material and experimental Satellite. Satellite availability depends on the imagery service and connectivity; the app can fall back to the street map.

## Choose a journey

**Open Journey.** Tap Journey > New Journey. Select North, South, West or East for directional discovery. Nearby stop suggestions are ordered by distance from device location when available. Direction indicators are approximate.

**Set endpoints.** Use the shared search field and Search Start or Search Stop to look up a transit stop or online address. Results appear in the same list. Select the intended result; the active search button stays highlighted until selection or mode change. Selected endpoint names appear on their buttons.

**Clear or dismiss.** Use the individual broom to clear one endpoint or Clear Start and Stop to clear both. The top-right X dismisses without clearing selected data and fits the map to endpoints and charted stops when needed.

**Direct discovery.** Selecting a nearby start stop can open its departure board directly and automatically bookmark the earliest eligible non-estimated departure if available. A bookmark is not a completed journey leg; inspect the service before relying on it.

## Read departure boards

**Date and time.** Choose a date and time interval, or use -2h / +2h to move the two-hour window. Refresh reloads the board. Web Schedules opens official information for verification.

**Find a service.** Search by route, destination or stop; filter with All, W, E, N or S. Compass arrows describe overall service direction, not every turn. Route labels identify operators and transport icons distinguish modes. Expand a row with + to inspect subsequent stops and arrival/departure times.

**Display controls.** Nearby subway (500 m) includes nearby subway services where supported. Future estimates and Expired estimates independently control timetable fallback. All three options adapt to screen width and retain plain text whether checked or unchecked. Pinch board text to resize; use Reset board text size to restore it.

**Timetable estimates.** Valid schedules take priority. Future estimates can preview comparable service days beyond feed coverage; expired estimates use a recent matching weekday within coverage. Orange times prefixed with ~ are estimates, not confirmed services. A warning identifies expired feeds. Update the feed and verify with the operator, especially on holidays.

## Chart, save and follow a journey

**Chart legs.** Open a starting board, expand a suitable departure, bookmark it, then tap the intended alighting or transfer stop to chart a leg. Open the onward board and repeat. Orange highlights indicate potential direct destination services; yellow identifies selected or charted elements. Allow sufficient transfer time.

**Save and load.** Journey > Save journey stores a local snapshot. Load Journey opens saved snapshots; tap a name to load it, or its yellow pencil to rename. Clear Current clears the active journey; save first if you want to retain it.

**Show on map.** Use Show on map to review charted legs, stop timeline and waypoints. Yellow lines represent charted routes; orange lines represent potential routes. Red waypoint pins indicate recognised hubs, orange ordinary stops. Step through waypoints using the arrows; tap a waypoint to inspect it.

**Location monitoring.** The floating crosshair centres on the device. GPS, fused and network (Wi-Fi/mobile) location can be used when available. The blue dot and accuracy circle show device position; manual map movement pauses following. Journey discovery and expanded boards can display a red nearest-stop indicator, updated as location changes. Retained matches may be stale; this is not live vehicle tracking.

## Manage data and troubleshoot

**Backup and restore.** Open Settings > Transit Data & Backup > Backup & Restore. Create a complete backup ZIP and save it somewhere safe. Restore from Backup replaces applicable local data and preferences; keep a separate backup first. Progress is stage-specific. Allow sufficient storage and do not interrupt final commit. Backups are not encrypted and may contain private locations.

**No departures.** Check network enablement, imported feed coverage, selected date/time, direction and search filters. Enable expired estimates if a feed has ended; then download a fresh feed. Use Diagnostics and official Web Schedules to cross-check. A stop may genuinely have no scheduled service.

**Location or map problems.** Check Android location permission and location services; Wi-Fi/mobile positioning may be less accurate than GPS. Move outdoors if needed. Uncached tiles and online address searches need internet. If satellite imagery fails, use Soft Material.

**Limitations and privacy.** Imported schedules and saved journeys are local. Online maps, address lookup, downloads and web links require connectivity and may expose ordinary request information. Schedules are not real-time guarantees; overnight services, holidays, transfers, approximate route lines and location estimates require independent verification. This is an experimental release; no background tracking or arrival alerts are promised.

## Project, support and attribution

**Technology.** Java 17, Android SDK, SQLite, GTFS, MapLibre Android SDK 11.8.0, OpenFreeMap / OpenStreetMap, Gradle. Package: org.transitexplorer.veilocity. Release lint is temporarily disabled in the existing build configuration.

**Attribution.** Transit data belongs to the respective operators and is subject to their terms, including YRT Open Data Licence. Map data copyright OpenStreetMap contributors; map service OpenFreeMap; rendering MapLibre. Independent project, not endorsed by transit operators. Consult repository licence if provided.

**Voluntary support.** The coffee icon opens the support panel with PayPal, Bitcoin, GoFundMe and Arkhive links. All features remain free; verify recipients and networks before contributing. Feedback: https://github.com/Cookester81/TransitExplorer/issues . Remove private locations from screenshots and logs before sharing.

## Application screenshots

Ten screenshots supplied December 22, 2026. Select an image to view the full-resolution original.

<table>
  <tr>
    <td width="50%" align="center"><a href="docs/screenshots/01_explore_area.png"><img src="docs/screenshots/01_explore_area.png" width="360" alt="Explore area and bus stop finder"></a><br><b>Explore area and bus stop finder</b></td>
    <td width="50%" align="center"><a href="docs/screenshots/02_journey_direction.png"><img src="docs/screenshots/02_journey_direction.png" width="360" alt="Journey direction and endpoint search"></a><br><b>Journey direction and endpoint search</b></td>
  </tr>
  <tr>
    <td width="50%" align="center"><a href="docs/screenshots/03_departure_board.png"><img src="docs/screenshots/03_departure_board.png" width="360" alt="Digital departure board and filters"></a><br><b>Digital departure board and filters</b></td>
    <td width="50%" align="center"><a href="docs/screenshots/04_expanded_departure.png"><img src="docs/screenshots/04_expanded_departure.png" width="360" alt="Expanded departure and subsequent stops"></a><br><b>Expanded departure and subsequent stops</b></td>
  </tr>
  <tr>
    <td width="50%" align="center"><a href="docs/screenshots/05_bookmarked_departure.png"><img src="docs/screenshots/05_bookmarked_departure.png" width="360" alt="Bookmarked departure and GPS stop estimate"></a><br><b>Bookmarked departure and GPS stop estimate</b></td>
    <td width="50%" align="center"><a href="docs/screenshots/06_journey_overview.png"><img src="docs/screenshots/06_journey_overview.png" width="360" alt="Journey map and saved legs"></a><br><b>Journey map and saved legs</b></td>
  </tr>
  <tr>
    <td width="50%" align="center"><a href="docs/screenshots/07_journey_waypoint.png"><img src="docs/screenshots/07_journey_waypoint.png" width="360" alt="Journey waypoint navigation"></a><br><b>Journey waypoint navigation</b></td>
    <td width="50%" align="center"><a href="docs/screenshots/08_settings.png"><img src="docs/screenshots/08_settings.png" width="360" alt="Settings menu"></a><br><b>Settings menu</b></td>
  </tr>
  <tr>
    <td width="50%" align="center"><a href="docs/screenshots/09_transit_data.png"><img src="docs/screenshots/09_transit_data.png" width="360" alt="Transit data, validity dates and backup"></a><br><b>Transit data, validity dates and backup</b></td>
    <td width="50%" align="center"><a href="docs/screenshots/10_support.png"><img src="docs/screenshots/10_support.png" width="360" alt="Support independent development"></a><br><b>Support independent development</b></td>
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


## Project background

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

## License

Copyright (C) 2026 Stephen Christopher Cooke

TransitExplorer is licensed under the GNU General Public
License version 3 (GPL-3.0-only).

See [LICENSE](LICENSE) for the full licensing terms.

## v0.70.60
Added persistent 2dp golden-yellow outlines to all transit provider cards in compact and expanded states.

## v0.70.61
Extended the shared 2dp golden-yellow panel outline to settings, support panels, journey leg headers, legacy board cards and rounded dialogs. Preserved button styling, map overlays and transit data behavior.

## v0.70.62
Extended golden-yellow borders to departure board controls and results, direction selection popup and compass tiles, and Journey popup and content area.

## v0.70.63
Moved the journey direction outline to the outer dialog window, including header and footer; restored neutral compass tile borders.

## v0.70.64
Outer-only gold borders for journey and departure screens, main map perimeter, and journey-inspired departure board contrast. Provider cards retain gold outlines.

## v0.70.65
Added a fixed top-right departure board close button returning to direction selection. Existing Back behavior retained.

## v0.70.66
Integrated permanent, independently tappable endpoint broom icons into shared search button outlines.

## v0.70.70
Added departure board exit confirmation for the X, Back button and Android back navigation. Existing return paths and journey selections are retained.

## v0.70.72

- Simplified departure board exit confirmation to a single question with Cancel and Exit actions.

## v0.70.71

Show last successful download/import date, scheduled service date range and validity status on each transit provider card. Unknown dates are explicitly labelled.

## v0.70.73

Confirm board exit only when returning to direction selection. Intermediate boards close directly.

## v0.70.74
The board X always confirms exit and returns directly to direction selection; Back retains scoped confirmation.


### v0.70.75
Fit journey maps to resolved bookmarked and charted stops after layout; use a local camera fallback when coordinates are unavailable.

### v0.70.81

- Hide the Transit Data & Backup scrollbar while retaining touch scrolling.

### v0.70.80

- Digital dot-matrix board headings and compass lettering.

### v0.70.79
- Digital dot-matrix journey map chevrons.

### v0.70.78
- Direction-relative journey map arrows based on initial and remaining waypoint bearings.

### v0.70.77
- Confirmed departure board exits return to Journey.

### v0.70.76
Added a persistent Start Journey button to departure boards, opening Journey directly without exit confirmation.

### v0.70.83
- Uppercase golden dot-matrix destination names on departure rows; stop numbers and times retain regular text.

### v0.70.82
- Added a digital dot-matrix @ glyph to board headings.

### v0.70.84
- Added display-only spacing at numeric and letter boundaries in departure destinations.

### v0.70.85
- Extend dot-matrix lettering to digits 0–9 and departure stop labels; preserve timetable and journey data.

### v0.70.86
- Use the original launcher icon and a responsive single-line italic gold wordmark with speed-line cutouts on the main map.


## v0.70.87 — Horizontal journey arrows
Journey map navigation uses left and right only; north/south and tied horizontal votes retain the previous orientation. Initial ambiguous direction defaults to right advancing.

## v0.70.88 — Simplified branding
Remove the Main Map suffix from the speedline wordmark.

## v0.70.89 — Header spacing
Add 6 dp of space beneath the main header toolbar.

## v0.70.90 — Return to Journey
Rename the departure board Start Journey button to Return to Journey. Existing navigation behavior is unchanged.


### v0.70.91
- Rename My Journey to Journey throughout the app interface.


### v0.70.94 — Hidden scroll indicators

- Hide native scrollbars across application panels while retaining scrolling.

### v0.70.93 — Fixed journey order

Removed manual leg reordering controls from Journey. Existing leg order, bookmarks and navigation remain unchanged.

### v0.70.92 — Screenshot refresh
- Replace all repository screenshots with ten current captures and refresh six Fastlane store screenshots. No runtime changes.

### v0.70.95 — GTA branding
- Rename app and header to Transit Explorer GTA; refresh launcher and listing artwork. Existing package ID and themed monochrome icon retained.

### v0.70.99
White and near-white icon pixels are transparent across header, launcher and published icon assets.

### v0.71.00
- Replace launcher, themed monochrome, header and listing icons with flat gold GTA artwork on transparent backgrounds.

### v0.71.05
- Standardize departure board header spacing and vertically center the close button; recover missing stop names or display the stop ID.

### v0.71.04
- Preserve departure board history for Back navigation; confirm session exit from the original board or any X button. Remove the gold perimeter in full-screen Journey maps and restore it on close.

### v0.71.03

Add maximum Journey timeline expansion by hiding header details while retaining the title, map controls and footer. Preserve departure board return confirmation.

### v0.71.02
- Preserve the open Journey when visiting departure boards and confirm return through X, Back or Return to Journey.

### v0.71.06
- Simplified map arrows: westbound advances left, eastbound advances right; north/south inherit the preceding horizontal direction, defaulting right.

### v0.71.07
- Fixed Journey map controls: left up arrow retreats, right down arrow advances in waypoint order, independent of travel direction.

### v0.71.08
- Match departure board exit confirmations to the gold and charcoal application theme.

### v0.71.09
- Move the full-screen Journey map close button below the compass to avoid overlap.

### v0.71.10
- Place the transparent gold full-screen Journey close control beside the compass, retaining a 48dp touch target.

### v0.71.11
- Replace bulb with articulated bus finder; keep toolbar control visible and default finder off. Tapping finder from main map enters Explore Area.

### v0.71.13
- Unified transport discovery icons and direct departure mode filters; automatic exploration rectangle visibility.

### v0.71.12
- Consolidate departure board filters in a themed dialog with transport type checkboxes, direction selection and timetable options.

### v0.71.14
- Replace the ferry discovery wave symbol with a gold side-profile passenger boat icon, retaining existing filter behavior.

### v0.71.15
- Temporarily remove ferry discovery and departure filter controls; retain GTFS route classification and the remaining transport options.

### v0.71.16
- Consolidate discovery into Stations, GO Bus / Rail, Subway and Bus / Streetcar; enable all four on startup and group departure filters consistently.


## v0.71.17
- Bottom-align the gold Transit Explorer GTA title with the branding icon while retaining the existing header height and styling.

## v0.71.18
- Resolve station transport modes from GTFS child platforms and prevent general station discovery from overriding subway and rail filters.

## v0.71.20
- Group Explore and the independent local bus finder in a single gold-bordered control with a wide inset plus button; preserve existing discovery logic.

## v0.71.19
- Restore original Explore Area station and GO bus discovery and movable local bus finder; remove per-stop transport classification queries from map exploration. Retain articulated bus icon for local bus discovery and existing departure board filters.


## v0.71.21
- Equalize map toolbar controls and separate departure-map return into a conditional header close button; retain nested Explore plus and discovery logic.


## v0.71.22
- Enforce equal-width Filters/Refresh and Explore toolbar controls, including the nested plus button.
