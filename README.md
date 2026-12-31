# Transit Explorer GTA

<p align="center"><img src="docs/transit_explorer_icon.png" width="112" alt="Transit Explorer icon"></p>

**Explore public transport. Understand your connections. Chart your own journey.**

**v0.72.07 | Android 13+ | Experimental release**

[Download the illustrated PDF user guide](docs/TransitExplorer_User_Guide.pdf) · [Development history](CHANGELOG.md)

## Overview and feature inventory

**Purpose.** Transit Explorer GTA is a free, independent Android tool for exploring public transit schedules and manually or automatically charting multi-operator journeys. It was inspired by the need for dependable, independent travel across the Greater Toronto Area. No Google Maps API key or paid routing service is required.

**Map tools.** Soft Material street map; experimental satellite imagery; adjustable Explore Area rectangle; major station and GO Bus filters; movable local bus finder; persistent green start and red destination markers; draggable pointed information bubbles with marker tethers.

**Journey tools.** Compass-based discovery, proximity-ranked stops, shared online address and stop search, direct departure boards, automatic candidate bookmarking, manual leg charting, experimental on-demand journey charting, direct-destination highlighting, saved journeys, map and stop timeline, waypoint navigation and location-assisted progress.

**Data and accessibility.** Local GTFS database, multi-network downloads and manual imports, progress reporting, diagnostics, backup and restore, date/time and direction filters, expandable departure rows, future and expired estimates, responsive checkbox layouts, pinch-to-resize board text and collapsible controls.

Transit Explorer GTA is independent and is not affiliated with, endorsed by, or sponsored by any transit agency.

## Install and prepare transit data

**Install.** Use a trusted APK from Releases if available, or open the source project in Android Studio. Android 13+ is required. The source specifies SDK 35, Java 17 source compatibility, Android Gradle Plugin 8.7.3 and the included Gradle wrapper (9.6.0). Use a compatible Android Studio/Java runtime; see the build verification guide. Sync dependencies and run on a connected device. The source ZIP is not an APK.

**Command line.** Run `./gradlew assembleDebug`, then `adb install -r app/build/outputs/apk/debug/app-debug.apk` with USB debugging enabled if the installed app uses the same signing key. Updates retain data only when signing keys match.

**First launch.** Grant location permission if desired. Open Settings > Transit Data & Backup. Download or update public feeds, or select Import GTFS from File and choose an operator ZIP. Accept applicable licence notices. Wait for import results and enable the networks you need.

**Coverage.** GO Transit (bus and rail), TTC (bus, subway, streetcar), York Region Transit, Durham Region Transit and UP Express. Coverage depends on installed feeds. Refresh individual providers manually; download failures can be addressed by importing an official ZIP manually.

**Transit data setup (v0.70.58).** On startup, if any supported scheduled feed is missing, a dismissible status dialog lists installed and missing providers and links directly to Transit Data & Backup. No bulk or unattended downloads. Individual downloads, manual imports and backup restoration remain available.

**YRT access.** Select YRT in Transit Data & Backup. Open the official registration website, accept its licence there, download the scheduled GTFS ZIP, return to the app and select Import YRT ZIP. No registration details are stored by the app.

## Explore the map

**Main map.** Pan and pinch to zoom. Refresh stations updates the station display. Tap Explore area to reveal the adjustable gold rectangle; drag its corners to resize or move the area. Exit explore returns to the ordinary map.

**Filters and finder.** Use Filters to choose major stations only or major stations plus GO Bus stops, or centre on location. Toggle the bulb to reveal local bus stops within approximately 1 km of the movable bulb. Drag it inside or outside the rectangle; the limited search radius helps manage resources. It has no glow effect. Orange finder dots identify candidate local stops.

**Open a board.** Tap a discovered stop or station to inspect its departures. Map information bubbles can be dragged aside while retaining their pointed appearance and tether to the marker; their position is retained during zoom while open.

**Map appearance.** Settings > Map Appearance switches between Soft Material and experimental Satellite. Satellite availability depends on the imagery service and connectivity; the app can fall back to the street map.

## Location and stability (v0.72.06)

**Settings > Location provider** offers Automatic (one enabled fused, GPS or network provider), GPS only (satellite location without app-requested network positioning), Network only, and Off. The default retains Automatic operation. On a SIM-less device, try GPS only; outdoor satellite acquisition can take time. App location requests stop on backgrounding; a short resume delay avoids registering while switching apps. Maps and journey boards share the single latest fix. Routine continuous position updates are requested every 10 seconds, not every two seconds on each of several providers. Missing or disabled providers retry with backoff; no overlapping one-shot location requests are made. Location can be switched off while retaining Wi-Fi, maps and imported timetable browsing.

**Settings > Diagnostics > Resource status** shows current provider, map/display counts, pending work, Java heap and process PSS. This is an on-demand snapshot, not a continuous profiler. Enable diagnostic logging to record location subscribe/unsubscribe transitions. Compare readings before and after repeatedly opening and closing Journey and minimising the app. A smaller automatic-chart search boundary or fewer enabled networks may be needed on low-heap devices; an over-budget search reports the resource limit without changing saved journeys. Android framework stability must still be verified on the affected handset.

## Choose a journey

**Open the Departure Board.** Tap Departure Board on the home screen to browse nearby stops directly, or tap Journey > New to enter the same board from Journey. Closing it returns to the screen it was opened from. Select North, South, West or East for directional discovery. Nearby stop suggestions are ordered by distance from device location when available. Direction indicators are approximate.

**Favourites.** Star a stop or station in nearby/search results, or use the star in its board header, to save its whole departure board. Star a scheduled departure to save only that recurring service and exact boarding stop. Filled stars remove the corresponding favourite. Open the solid gold star beside Departure Board to view the separate Stops & Stations and Services lists. A whole-station favourite opens the usual board with all eligible services and connected platforms; a service favourite opens its selected route and headsign. Both use the current Toronto date and time, and closing the board returns to favourites. Existing service favourites are retained when upgrading. Changing journey bookmarks does not clear favourites. If a stop or service identifier changes after a GTFS update, remove the obsolete favourite and star the replacement. Favourites are included in transit backup preferences.


**Set endpoints.** Select the green Start or red Stop flag, then search for a stop, station or address in the single search field. Typing, the magnifying glass and keyboard Search query imported routes and stops; use the separately labelled Address button for online address lookup. Tap a matching bookmark, or drag a flag onto an appropriate result. Green and red identify the endpoints; gold is for individual departures. Once Start is assigned, gold becomes the default on the current and subsequent boards. Select red whenever you want to place or change Stop, or green to change Start; after placing an endpoint the board returns to its default. Clearing Start restores the green default.

**Clear or dismiss.** Tap an already assigned endpoint bookmark to toggle it off. The crossed-bookmark control clears bookmarks with confirmation; save a journey first if needed. The top-right X closes the board without clearing the journey.

**Explore connections.** Expand a nearby stop with + to reveal its departures, and expand a service to see subsequent stops. Tap an eligible alighting stop or its yellow bookmark to automatically select that leg and open onward departures. The selected stop is indicated in the onward board header. Android Back undoes that temporary choice; select the Journey icon and confirm Keep to retain the explored path in Journey. Closing the board stack without keeping it discards temporary choices. Manually saved bookmarks are independent. Use the map icon to inspect a location without charting a leg. A bookmark alone is not a verified end-to-end itinerary.

## Read departure boards

**Date and time.** Choose a date and time interval, or use -2h / +2h to move the two-hour window. Refresh reloads the board. Use the folded-map icon beside a result bookmark to inspect its specific stop on the map.

**Route search.** Type a route number (for example, 165), optionally followed by its name or headsign (165 Weston or 165 Mackenzie). Green vehicle-route results show route, operator, destination and nearest boarding platform distance and expand to real timetable rows; ordinary stops and address-only endpoints have separate result headings and cannot be confused with routes. Results search the selected board stop or bookmarked Start, otherwise GPS. A farther boarding platform is explicitly labelled with its distance. Route rows are not endpoints; bookmark individual departures and their stops. The route catalogue can list a route even when there are no departures in the selected time window; expanding it applies the timetable filters.

**Find a service.** Tap North, South, West or East to filter by approximate direction; tap the selected direction again to remove that filter. The transport icons toggle GO bus/rail, subway, and bus/streetcar services. The train and double-decker symbols appear together on the first button, which toggles both GO modes at once. Gold indicates enabled controls. GO bus departures show a side-on double-decker coach symbol; GO rail departures show a train symbol. The coach symbol identifies the service category, not the assigned vehicle. Nearby enabled agencies at major stations/terminals are grouped within 500 m (ordinary roadside stops retain 150 m grouping). Expand a stop with + to see the departures beneath it, and expand a departure to view subsequent stops. Bookmarked departures are grouped above other departures.

**Guided Exploration (experimental).** With both Start and Stop selected in the ordinary Departure Board, a compact endpoint summary stays visible. The board groups unbookmarked departures into Direct to Destination, Towards Destination and Other Departures; bookmarked services remain first. Blue accents identify a later eligible alighting stop meaningfully closer to the selected Stop, with approximate straight-line distance remaining. Expand a suggested departure to see at most three highlighted options (the closest eligible stop and up to two distinct recognised potential interchange stops). A direct service highlights its selected destination-area alighting stop instead. Tap a stop to explore its board; use the existing gold bookmarks and alighting selection to chart legs. Suggestions are geographic only, not verified transfers, fastest routes or walking directions. Departures travelling away remain available. Ordinary Explore Area browsing does not apply journey suggestions. Existing compass/time/transport filters, bookmarks, map icons and optional automatic Chart are unchanged. Guidance uses coordinates from the existing direct-stop pass and expanded stop query, reuses boarding coordinates, and groups the already time-ordered rows without additional sorting or GPS polling.

**Display controls.** The single resizable panel contains compass, date/time, transport, filters and stop/station/address search. Drag the gold handle to resize the panel or tap to collapse/restore it. Pinch board text to resize. In Filters, use Nearby subway (500 m), Future timetable estimates, Expired timetable estimates, Highlighted departures only, Follow current location and All Transport. Apply to update results. All Transport retains the former Unknown transport category (unclassified services); the transport icons still independently control the other modes. Clear highlights removes the highlighted departures after confirmation.

**Timetable estimates.** Valid schedules take priority. Future estimates can preview comparable service days beyond feed coverage; expired estimates use a recent matching weekday within coverage. Orange times prefixed with ~ are estimates, not confirmed services. A warning identifies expired feeds. Update the feed and verify with the operator, especially on holidays.

## Chart, save and follow a journey

**Automatic Chart (experimental).** In Journey, select the green Start and red Stop, then tap Chart. Choose a departure date and time (Toronto time). Chart reads enabled, locally imported GTFS schedules once on request and searches up to six hours and six vehicle legs. The existing search boundary sets corridor padding with a 10 km minimum for Chart; map exploration itself is unchanged. A route may board or alight at a nearby stop within 500 m. Transfers use straight-line distances, a five-minute minimum, and additional walking time where needed. Valid timetables take priority; future and expired estimate switches are shared with Departure Board and estimates are flagged. When no route is found, Chart reports feed coverage dates and nearby imported-stop and candidate-trip counts. A successful result fills the active Journey with connected, editable charted legs and the map. Previous departure bookmarks and named saved journeys remain, but the current leg selections are replaced. Save the old journey first if needed. Cancel, timeout or no route leaves the active chart unchanged. No recurring routing, new GPS polling, online route API or live arrival prediction. The bounded search may miss routes; verify timetables and walking connections with operators.

**Chart legs.** Open a starting board, expand a suitable departure, and select the gold departure bookmark (or drag the gold flag onto the service). Tap its intended alighting stop to chart that leg and open the next board. Marking a direct departure also charts its eligible alighting stop. Bookmarked departures remain highlighted at the top of the applicable departure list.

**Connected Journey (experimental).** Journey orders explicitly charted services by absolute departure time, then checks their connection to the Start and previous leg. A transfer must be within 500 m straight-line distance, with at least five minutes (longer for longer walking gaps); continuation on the same dated trip at the same stop needs no transfer margin. A chart reaching the red destination's stop or its 500 m area displays its remaining straight-line distance. Uncharted, disconnected and overlapping bookmarks remain under Other Bookmarks; only the connected sequence is numbered and followed on the Journey map. This validates manually and automatically charted services; it is not confirmation of pedestrian paths or actual vehicle service. Date/estimated-service warnings remain visible. Existing saved journeys and bookmarks are not deleted.

**Save and load.** Journey > Save stores a local snapshot. Load opens saved snapshots; tap a name to load it, or its yellow pencil to rename. Clear clears the active journey; save first if you want to retain it.

**Map access.** Tap the folded-map icon directly to the left of a result bookmark to inspect its stop or boarding platform; on subsequent stops, tap the map icon beside the onward navigation. The Journey map also shows charted legs, stop timeline and waypoints. Yellow lines represent charted routes; orange lines represent potential routes. Red waypoint pins indicate recognised hubs, orange ordinary stops. Step through waypoints using the arrows; tap a waypoint to inspect it.

**Location monitoring.** The floating crosshair centres on the device. GPS, fused and network (Wi-Fi/mobile) location can be used when available. The blue dot and accuracy circle show device position; manual map movement pauses following. Journey discovery and expanded boards can display a red nearest-stop indicator, updated as location changes. Retained matches may be stale; this is not live vehicle tracking.

## Manage data and troubleshoot

**Installed version.** Open Settings to see the actual installed APK version below the heading. Diagnostics also reports it. Version 0.72.07 uses version code 379.

**Backup and restore.** Open Settings > Transit Data & Backup. Create a complete backup ZIP and save it somewhere safe. Restore from Backup replaces applicable local data and preferences; keep a separate backup first. Progress is stage-specific. Allow sufficient storage and do not interrupt final commit. Backups are not encrypted and may contain private locations.

**Real-time data.** Provider-specific download/import options can store raw real-time snapshots where available. They do not currently power live vehicle tracking or routing and are not included in backups.

**No departures.** Check network enablement, imported feed coverage, selected date/time, direction and search filters. Enable expired estimates if a feed has ended; then download a fresh feed. Use Diagnostics and official provider websites in Transit Data & Backup to cross-check. A stop may genuinely have no scheduled service.

**Location or map problems.** Check Android location permission and location services; Wi-Fi/mobile positioning may be less accurate than GPS. Move outdoors if needed. Uncached tiles and online address searches need internet. If satellite imagery fails, use Soft Material.

**Limitations and privacy.** Imported schedules and saved journeys are local. Online maps, address lookup, downloads and web links require connectivity and may expose ordinary request information. Schedules are not real-time guarantees; overnight services, holidays, transfers, approximate route lines and location estimates require independent verification. This is an experimental release; no background tracking or arrival alerts are promised.

## Project, support and attribution

**Technology.** Java 17, Android SDK, SQLite, GTFS, MapLibre Android SDK 11.8.0, OpenFreeMap / OpenStreetMap, Gradle. Package: org.transitexplorer.veilocity. Release lint is temporarily disabled in the existing build configuration.

**Attribution.** Transit data belongs to the respective operators and is subject to their terms, including YRT Open Data Licence. Map data copyright OpenStreetMap contributors; map service OpenFreeMap; rendering MapLibre. Independent project, not endorsed by transit operators. Consult repository licence if provided.

**Voluntary support.** The coffee icon opens the support panel with PayPal, Bitcoin, GoFundMe and Arkhive links. All features remain free; verify recipients and networks before contributing. Feedback: https://github.com/Cookester81/TransitExplorer/issues . Remove private locations from screenshots and logs before sharing.

## Application screenshots

Actual Transit Explorer GTA v0.71.87 screenshots captured on December 25, 2026. The galleries show how the same app adapts to a conventional phone and an unfolded foldable. Select any image to view the full-resolution original. Displayed location, timetable and GPS details are examples captured at that time, not current service information.

### Samsung Galaxy S25 — compact portrait layout

The taller phone layout prioritizes the map and wraps departure and Journey details to fit the available width.

<table>
  <tr>
    <td width="50%" align="center"><a href="docs/screenshots/galaxy-s25/01_home_map.webp"><img src="docs/screenshots/galaxy-s25/01_home_map.webp" width="320" alt="Home map and GPS status"></a><br><b>Home map and GPS status</b></td>
    <td width="50%" align="center"><a href="docs/screenshots/galaxy-s25/02_explore_area.webp"><img src="docs/screenshots/galaxy-s25/02_explore_area.webp" width="320" alt="Resizable Explore Area and nearby transit stops"></a><br><b>Resizable Explore Area and nearby transit stops</b></td>
  </tr>
  <tr>
    <td width="50%" align="center"><a href="docs/screenshots/galaxy-s25/03_regional_finder.webp"><img src="docs/screenshots/galaxy-s25/03_regional_finder.webp" width="320" alt="Regional Bus Stop Finder and journey endpoints"></a><br><b>Regional Bus Stop Finder and journey endpoints</b></td>
    <td width="50%" align="center"><a href="docs/screenshots/galaxy-s25/04_departure_stop_sequence.webp"><img src="docs/screenshots/galaxy-s25/04_departure_stop_sequence.webp" width="320" alt="Expanded GO bus departure and scheduled stop sequence"></a><br><b>Expanded GO bus departure and scheduled stop sequence</b></td>
  </tr>
  <tr>
    <td width="50%" align="center"><a href="docs/screenshots/galaxy-s25/05_journey_map.webp"><img src="docs/screenshots/galaxy-s25/05_journey_map.webp" width="320" alt="Journey map, selected stop and GPS status"></a><br><b>Journey map, selected stop and GPS status</b></td>
    <td width="50%" align="center"><a href="docs/screenshots/galaxy-s25/06_journey_timeline.webp"><img src="docs/screenshots/galaxy-s25/06_journey_timeline.webp" width="320" alt="Compact Journey timeline with bus and subway legs"></a><br><b>Compact Journey timeline with bus and subway legs</b></td>
  </tr>
  <tr>
    <td width="50%" align="center"><a href="docs/screenshots/galaxy-s25/07_fullscreen_waypoint.webp"><img src="docs/screenshots/galaxy-s25/07_fullscreen_waypoint.webp" width="320" alt="Full-screen waypoint map with movable stop callout"></a><br><b>Full-screen waypoint map with movable stop callout</b></td>
    <td width="50%" align="center"><a href="docs/screenshots/galaxy-s25/08_transit_data_backup.webp"><img src="docs/screenshots/galaxy-s25/08_transit_data_backup.webp" width="320" alt="Transit data, GTFS imports and backup controls"></a><br><b>Transit data, GTFS imports and backup controls</b></td>
  </tr>
  <tr>
    <td width="50%" align="center"><a href="docs/screenshots/galaxy-s25/09_realtime_data_options.webp"><img src="docs/screenshots/galaxy-s25/09_realtime_data_options.webp" width="320" alt="Real-time data download and import options"></a><br><b>Real-time data download and import options</b></td>
    <td width="50%" align="center"><a href="docs/screenshots/galaxy-s25/10_timetable_validity.webp"><img src="docs/screenshots/galaxy-s25/10_timetable_validity.webp" width="320" alt="Timetable validity and expired YRT data warning"></a><br><b>Timetable validity and expired YRT data warning</b></td>
  </tr>
</table>

### Samsung Galaxy Z Fold — unfolded inner display

The wider display presents more map area, full compass labels, and departure details side by side.

<table>
  <tr>
    <td width="50%" align="center"><a href="docs/screenshots/galaxy-z-fold/01_home_map.webp"><img src="docs/screenshots/galaxy-z-fold/01_home_map.webp" width="440" alt="Wide home map and network location status"></a><br><b>Wide home map and network location status</b></td>
    <td width="50%" align="center"><a href="docs/screenshots/galaxy-z-fold/02_bookmarked_departures.webp"><img src="docs/screenshots/galaxy-z-fold/02_bookmarked_departures.webp" width="440" alt="Bookmarked stops and mixed GO and local bus departures"></a><br><b>Bookmarked stops and mixed GO and local bus departures</b></td>
  </tr>
  <tr>
    <td width="50%" align="center"><a href="docs/screenshots/galaxy-z-fold/03_go_rail_bus_departures.webp"><img src="docs/screenshots/galaxy-z-fold/03_go_rail_bus_departures.webp" width="440" alt="GO rail and double-decker bus icons with westbound filtering"></a><br><b>GO rail and double-decker bus icons with westbound filtering</b></td>
    <td width="50%" align="center"><a href="docs/screenshots/galaxy-z-fold/04_departure_filters.webp"><img src="docs/screenshots/galaxy-z-fold/04_departure_filters.webp" width="440" alt="Departure board filters and timetable estimate options"></a><br><b>Departure board filters and timetable estimate options</b></td>
  </tr>
  <tr>
    <td width="50%" align="center"><a href="docs/screenshots/galaxy-z-fold/05_journey_overview.webp"><img src="docs/screenshots/galaxy-z-fold/05_journey_overview.webp" width="440" alt="Wide Journey map and multi-leg overview"></a><br><b>Wide Journey map and multi-leg overview</b></td>
    <td width="50%" align="center"><a href="docs/screenshots/galaxy-z-fold/06_journey_expanded.webp"><img src="docs/screenshots/galaxy-z-fold/06_journey_expanded.webp" width="440" alt="Expanded journey leg with scheduled stops"></a><br><b>Expanded journey leg with scheduled stops</b></td>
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

**My other projects:** [Arkhive](https://truthunbent.github.io/veilocity/index.html)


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


## v0.71.23
- Add a draggable, collapsible Journey direction/search controls handle with independent saved sizing; remove the redundant disabled start summary while retaining endpoint search.

## v0.71.22
- Enforce equal-width Filters/Refresh and Explore toolbar controls, including the nested plus button.

## v0.71.25
- Increase the gold speedline title height by 30% without changing its width or vertical alignment.

## v0.71.30 — Journey endpoint filters
Independent active tab styling; Start and Stop filters show nearby transit stops around the selected endpoint, with typed search and online address lookup retained.


## v0.71.31 - Shared Journey compass

- Restore the compass and resizable handle in Plan Journey. Keep endpoint search controls outside the collapsible compass panel. Compass actions retain GPS departure discovery behaviour.

## v0.71.32 - Journey access

- Replace Plan Journey Show on Map with direct access to Journey management, preserving endpoints.

### v0.71.33
Long-press a Plan Journey suggestion and drag it onto Start or Stop. Tap selection remains available.

### v0.71.35
- Plan Journey first and default for new preferences; active endpoint includes a typed search field with keyboard Search for online address lookup. Drag and drop retained.

### v0.71.35
Automatically display saved Start and Stop endpoints as Journey bookmarks, separately from timed departure bookmarks.

### v0.71.37
Display the embedded Journey map for selected endpoints even without transit legs, with green Start and red Stop markers and existing map framing and controls. No automatic routing.

### v0.71.37
Unified nearby and journey search, alphabetical nearby results, relevance-ranked typed search and bottom endpoint drop zones.

### v0.71.38
Drag Start or End bookmarks onto search results to assign endpoints.

### v0.71.39
- Reuse board bookmark artwork in green and red above planner results.

### v0.71.40
- Pin selected Start and Stop results at the top with coloured board bookmarks and gold highlighting; remove duplicate endpoint labels.

### v0.71.41
- Mirror departure board styling in journey results with dot-matrix stop names, gold pinned rows and right-aligned coloured bookmark icons.

### v0.71.42
- Tap right-aligned endpoint bookmarks independently of opening departure boards; tap assigned bookmarks to clear.

### v0.71.43
- Reuse board bookmark dimensions and padding; compact icon-only draggable endpoint selectors.

### v0.71.44
- Enable direct movement-based dragging of compact endpoint flags while retaining long-press and tap actions.

### v0.71.45 — Unified Board Architecture
- Replace the separate Journey search presentation with expandable stop rows that call the existing departure-board renderer.
- Swipe left/right or tap Journey / Board to change controls without recreating the result list; keep the resizable handle and compact Start/Stop flags accessible.
- Expand a stop for its scheduled departures; expand a departure for subsequent stops; tap a subsequent stop to open its departure board and use Back to return to the retained results.
- Retain endpoint drag-and-drop, tap bookmarks, gold departure bookmarks, shared filters, timetable estimates, GPS rows and map/web schedule actions.

See [the device test checklist](docs/UNIFIED_BOARD_TEST_PLAN.md) for experimental-release verification.

### v0.71.46 — Inline Result Map Icons
- Remove the full-width Show on Map and Web Schedules actions from search results and departure board controls.
- Add a shared compact folded-map icon immediately left of result bookmarks throughout Journey stop/address results, departure boards and bookmarked Journey rows.
- Show the exact boarding platform for a departure result; subsequent-stop map icons show their individual stops.
- Preserve the existing map preview and return-to-board navigation, including the current Journey dialog and Explore/Finder state.
- On compact screens, keep map and bookmark actions together in the destination row to preserve readable route, time and direction information.

### v0.71.47 — Journey Timeline Map Icon Fix
- Repair the v0.71.46 compilation regression: remove the two obsolete openSchedule() references in the Journey map timeline.
- Use the shared folded-map icon for timeline boarding, intermediate and alighting stops, centering the existing Journey map on the corresponding marker.
- Keep web schedule actions removed from results; provider links in Transit Data & Backup remain unchanged.

### v0.71.48 — Unified Board Screen
- New Journey opens the same Board screen used by map-selected stations and onward connections. There is no separate Journey planner dialog.
- Swipe across the control area or tap the Journey / Board tabs to switch controls without rebuilding results, clearing filters, or resetting expanded rows.
- Nearby discovery starts on Journey controls; station departure boards start on Board controls. Station boards gain compass filters, stop/address search, and draggable Start/Stop endpoint flags.
- Search within a station board and return to its departures with Back or Board stop. The time window and scroll position are retained by context.
- Retain shared departure expansion, gold departure bookmarks, compact map icons, filters, time-window controls, GPS follow, and onward-stop navigation. Endpoint flags can also be dropped on boarding and subsequent stop rows.
- Back restores the previous board; a map preview returns to the same board stack. Journey returns to the current journey summary.

### v0.71.49 — Smooth Swipe Controls
- Remove the top-left Back arrow and the Journey/Board tab buttons from the shared Board; retain Android Back navigation and the upper-right close button.
- Slide both control layouts continuously with horizontal finger movement; release to settle into the adjacent page with a decelerating 240–500 ms animation (subject to Android animation settings).
- Cancel short or interrupted swipes smoothly and allow a moving page to be caught and reversed. Keep vertical scrolling and the time-window vertical gesture.
- Keep results, endpoint flags, filters, expanded rows, and the resizable handle independent of control-page motion. Provide accessibility scroll actions for page switching.

### v0.71.50 — Toggleable Compass Filters
- Turn the four compass buttons into exclusive direction filters. Select North, South, East or West; tap the active gold button again to restore all directions, or tap another direction to switch.
- Filter existing nearby and typed transit-stop results in place, including multi-direction stops with the matching direction. Do not jump to, add or automatically expand a GPS-selected result.
- Preserve the underlying stop rows, saved endpoints and departure bookmarks. Nonmatching transit rows are temporarily hidden, including bookmarked rows; endpoint-only address results remain available.
- Use the existing bounded GTFS stop-direction classification; unclassified stops remain hidden while a cardinal direction is selected. The same direction selection filters station and expanded departure boards and stays synchronized with the Board controls.
- Retain the smooth swipe controls and the Android Back gesture.

### v0.71.51 — Compass Highlight and Collapse
- Use an explicit selected-state gold background and dark digital text on compass buttons, removing inherited Android button tint so the active filter is clearly visible.
- Tap the active compass again (or choose All in Board controls) to remove the highlight, restore all directions, and collapse all expanded stop and departure results, including nested subsequent stops.
- Switching directly between cardinal directions preserves expansion state; clearing to All resets it. Bookmarks, endpoints, query, time window and other filters remain unchanged.
- Keep the smooth swipe controls and shared Board architecture.

### v0.71.52 — Three Bookmark Flags
- Place the existing gold departure bookmark between the green Start and red Stop flags on the shared Board, using the same compact 48 dp touch targets and bookmark artwork.
- Tap the gold flag to enter departure-bookmark mode, then tap a departure row or its existing bookmark to toggle the scheduled departure. The plus button still expands subsequent stops.
- Drag the gold flag onto a departure header to bookmark it directly, including the second line of narrow-screen departure rows. Repeated drops on an already bookmarked departure leave it bookmarked.
- Keep departure bookmarks separate from Start/Stop assignments. In gold mode, an unassigned stop bookmark expands its departures rather than assigning a journey endpoint. Select green or red to bookmark an address or assign an endpoint.
- Preserve the compass filters, smooth swipe controls, shared board navigation, map icons and existing departure bookmarking/leg charting behavior.

### v0.71.53 — Nested Departure Bookmark Indicators
- In yellow departure-bookmark mode, replace the inactive endpoint bookmark on parent transit-stop results with a compact stacked-bookmark icon.
- Grey indicates a stop whose departures can be opened for bookmarking. Gold indicates one or more saved departure bookmarks associated with its board. Tap the stacked icon to expand departures, without bookmarking the parent stop.
- Update the icon when departure marks change. Resolve stored boarding-platform marks in the background so collapsed or newly opened stop results can also show gold; grouped platforms and nearby-subway settings are respected. Saved marks can be outside the current date, time or route filter.
- Keep actual green/red endpoint bookmarks, map icons and single gold scheduled-departure bookmarks. Restore the ordinary endpoint selection icon when green or red is selected. Hide the inactive endpoint icon on address/PDF-only results and station titles in yellow mode.
- Preserve swipe controls, compass filtering, expanded rows and the existing departure-bookmark and charting workflows.

### v0.71.54 — Clear All Bookmarks
- Add a visible crossed-bookmark icon immediately after the red Stop flag. It uses the same compact 48 dp touch target as the three flags and replaces the previous endpoint-only clear control.
- Confirm before clearing the current Start, Stop, all gold departure bookmarks and the associated charted journey legs. Saved named journeys and imported transit data are not deleted or overwritten.
- Reset the endpoint selection to Start, remove current map endpoint/waypoint markers, refresh bookmark grouping and stacked indicators, and suppress pending automatic bookmark assignments on the open board stack.
- Retain direction, time, search and other filters, along with the existing single-bookmark actions and separate Clear highlights option.

### v0.71.55 — Compact Journey Route Icon
- Move the Journey action from the upper Journey controls onto the shared bookmark toolbar, immediately after Clear All Bookmarks.
- Replace the large Journey text button with a compact folded-map icon featuring a gold zigzag route, green Start waypoint, and red Stop waypoint.
- Retain the same Journey navigation and leave-board confirmation. The icon is available on both swipeable control layouts and all shared board contexts.
- Keep the original per-result map icons separate; retain the Search address and station Nearby stops/Board stop actions.

### v0.71.56 — Simplified Board Controls
- Remove the redundant Direction menu and make the Filters control full-width on the Board controls page.
- Use the four toggleable compass buttons on the Journey controls page as the single direction selector. The active direction remains shared across the results, station departures, and both swipeable control pages.
- Preserve gold active-direction highlighting, tap-again clearing/collapse, other board filters, and the compact bookmark/Journey toolbar.

### v0.71.57 — Inline Address Search
- Replace the standalone Search address button with a compact magnifying-glass icon at the right end of the Journey search field.
- Tapping the icon, pressing the keyboard Search action, or pressing physical Enter/number-pad Enter launches the existing address lookup. Typing still searches imported transit stops automatically.
- Keep the station Board stop/Nearby stops toggle unchanged, allowing it to occupy the available row width. Preserve compass filters, swipe controls and the bookmark toolbar.

### v0.71.58 — Three-Flag Bookmark Repair
- Correct the shared departure renderer: in green Start or red Stop mode the row bookmark assigns/removes the actual boarding-stop endpoint; in yellow mode it toggles only the scheduled departure bookmark.
- Add mode-aware endpoint bookmark buttons to expanded subsequent stops. In green/red modes select the precise stop; in yellow mode keep the existing departure-only bookmarking and stop navigation.
- Keep previously saved gold departures and charted legs independent of endpoint changes. Refresh bookmark indicators immediately when selecting a flag or changing an endpoint, without re-querying departures just to switch flags.
- Accept all three flag drops on both wide and compact departure rows, assigning endpoints rather than accidentally toggling gold bookmarks. Preserve individual map icons and the new inline address search.
- Allow assigning the other endpoint to a stop/address already marked with Start or Stop, while retaining the filled endpoint icons for removal.

### v0.71.59 — Quiet Search Results
- Suppress the premature no-matching-transit-stops message when the automatic local stop lookup returns an empty list. Hide the empty search heading too, while retaining any bookmarked endpoints.
- Keep instant transit-stop matching, explicit address lookup via the magnifying glass or keyboard Search/Enter, genuine address-result feedback and station departure headings.
- Remove the equivalent placeholder from the legacy inline stop picker.

### v0.71.60 — Address Search Prompt
- Show “No matching transit stops found. Try search” followed by the existing magnifying-glass icon when a non-empty typed transit-stop search has no local matches.
- Make the entire prompt, including its inline icon, a clickable address-search action; the field magnifier and Search/Enter key still work.
- Hide the prompt when text changes, a lookup starts, or a station departure board is restored. An empty nearby-stop search remains quiet; address results and genuine address-search feedback are unchanged.

### v0.71.61 — Journey Endpoint Styling
- Refine the Start and Stop cards in Current Journey with comfortable inner padding, a small gap between cards and adjacent legs, and separate coloured role labels above the location names.
- Use matching green Start and red Stop bookmark artwork and borders; retain the gold scheduled-departure bookmarks.
- Keep map and clear-bookmark actions aligned in compact 48 dp touch targets. Long stops and addresses can wrap on narrow screens without overlapping the icons. Existing endpoint navigation and journey behaviour are unchanged.

### v0.71.62 — Refined Journey Cards and Subtitle
- Make Current Journey endpoint cards more distinct with subtle green/red tinted backgrounds, generous inset padding, rounded borders, clear role labels, and a visible gap between cards.
- Keep the matching green/red bookmark icons and the existing map and endpoint actions.
- Correct the journey subtitle when the current Start or Stop differs from the saved snapshot. Use the current endpoints rather than a stale saved journey description; retain the saved name when its endpoints still match. This is a display-only change: saved journey IDs, names and contents are not modified.

### v0.71.63 — Installed Build Verification
- Add the actual installed APK version to the Journey header and Diagnostics so an older installation can be distinguished from the updated source.
- Keep the refined two-line green/red endpoint cards and current-endpoint subtitle from v0.71.62. No journey data, rendering behaviour or bookmarks are changed in this diagnostic release.
- Include clean-build and installation verification instructions; avoid uninstalling or clearing app data when investigating an outdated APK.

[Clean build and installation verification](docs/BUILD_VERIFICATION.md)

### v0.71.64 — Single Control Panel
- Bring Journey and Board controls into one compact, vertically resizable panel with no horizontal pages or slide/swipe requirement.
- Put the four direction buttons on one row: full names on wide screens and abbreviated compass labels on narrow screens, with the same toggle and gold selection behaviour.
- Keep date/refresh, time window and two-hour navigation, and put Filters beside the three transport icons. Preserve the station-only Board stop/Nearby stops toggle.
- Remove the Reset board text size button. Move both separate search fields to the bottom of the panel: route/destination/subsequent-stop search first, then stop/station/address search with its magnifier. Retain local stop matches, the actionable address-search prompt and keyboard Search/Enter.
- Preserve the collapse/resize handle, five bookmark/Journey controls, shared result rows, existing filter behaviour, saved journeys and pinch-to-scale. Standard vertical scrolling remains available when screen space is limited.

### v0.72.07 — Dot-Matrix Favourite Names
- Use the existing Departure Board dot-matrix renderer for saved service destination names and saved stop/station names in Favourites. Retain the original fonts for the screen heading, section labels, count, operator and route line, boarding platform, stop ID, empty-state message and buttons. No changes to favourite behaviour or the location and resource stability fixes.

### v0.72.06 — Location and Resource Stability
- Centralise foreground location acquisition in one subscription shared by all map/board consumers. Remove one-shot location cancellation paths, use 10-second updates, retry with backoff, and expose Automatic/GPS-only/Network-only/Off settings.
- Bound serial work queues, coalesce obsolete queries, release secondary map lifecycles and database resources safely, trim caches under memory pressure, and limit routing memory based on heap size.
- Add an on-demand resource diagnostic snapshot. No app identity, data storage format, favourites, journey or map UI redesign.

### v0.72.05 — Matching Home Icon Sizes
- Replace the text-based Explore plus with a centred 24dp vector icon, with a 20dp visible cross to match the filled star's visual size. Both shortcuts share the same padding and scaling, and retain their colours, button dimensions and behaviour.

### v0.72.04 — Matching Home Icon Colours
- Use the same pale gold theme colour for the filled Favourites star and normal Explore plus icon. Keep the active Finder highlight and individual favourite-state colours unchanged.

### v0.72.03 — Solid Gold Home Favourites Star
- Fill the home-screen Favourites shortcut with the existing gold star artwork. Keep the shortcut geometry and saved-state stars on departure, stop and station rows unchanged.

### v0.72.02 — Aligned Home Shortcuts
- Place Explore directly below Departure Board, and Refresh stations / Filters directly below Journey.
- Use the same proportional width, height, margins and insets for the home-screen star and plus shortcuts on folded and unfolded displays.
- Rename the favourites screen and its home shortcut to Favourites; saved stops, stations and services are unchanged.

### v0.72.01 — Favourite Stops and Stations
- Star nearby/searched stops and station board headers to save the whole departure board. The same home-screen star opens separate Stops & Stations and Services sections.
- Reopening a station favourite uses the usual current-time board with all eligible routes and platforms, without a service-specific filter. Existing saved service favourites, journey bookmarks and backups are preserved.
- Keep the star distinct from the coloured journey flags; move the stop-row action icons onto a second line when needed on compact screens.

### v0.72.00 — Favourite Departure Boards
- Add an inset star beside Departure Board on the home map; it opens a Journey-style favourites list.
- Star a scheduled departure to save its operator, exact boarding platform, route ID and headsign; a filled star removes it. Reopen the saved service using the current Toronto date and two-hour window, with the normal timetable controls.
- Keep favourites separate from journey bookmarks, preserve them across app restarts and include them in the existing preferences backup. No extra GPS polling or live arrival prediction.

### v0.71.99 — Arkhive Homepage Link
- Update the Arkhive link in the voluntary support panel and README to the Veilocity homepage. No transit or journey logic changes.

### v0.71.98 — Arkhive Link Update
- Update the Arkhive link in the voluntary support panel and README to the new Veilocity English website. No transit or journey logic changes.

### v0.71.97 — Route Search and Shared Timetable Settings
- Search local GTFS route numbers, route names and destination headsigns (for example, 165, 165 Weston or 165 Mackenzie). Distinct green vehicle-route rows with a mode icon, route number, operator, direction/headsign and nearest boarding stop expand into actual departures. Stop and address results remain separate.
- Search/Enter now performs local route and stop lookup. A separate Address action performs the online street-address lookup; routes cannot be assigned as endpoints.
- Route results use the selected board stop or Start, otherwise GPS, to find eligible boarding platforms; closer platforms take priority, and farther candidates show their distance. Respect selected network, transport, date/time, direction and estimate filters. Reuse existing direct-to-destination grouping, maps, gold bookmarks and reversible stop selections.
- Expand the terminal/station platform grouping to a 500 m area across enabled feeds (ordinary roadside stops retain 150 m grouping). Preserve the 500 m automatic Chart/connection validation tolerance rather than silently accepting a longer walk.
- Share independent future and expired timetable estimate settings between Departure Board and automatic Chart. Show the relevant feed dates and candidate counts when Chart finds no connection; estimated services remain marked and must be verified, especially on holidays.
- Add local route search, feed/headsign isolation, pickup restrictions and a synthetic Pioneer Village–YRT 165 regression fixture. Android compilation and device testing remain pending.

### v0.71.96 — Reversible Stop Bookmarks
- Display yellow bookmark icons beside eligible subsequent stops in departure mode. Tap a stop or its yellow bookmark to select that alighting point and open its onward board, without first bookmarking the departure.
- Keep automatic exploratory legs in memory, scoped to the onward board. Android Back removes that board's selection and restores any previous alighting choice; closing the board stack discards unconfirmed exploratory legs. A selected-stop indicator in the onward board header identifies the temporary selection.
- Use the Journey icon and confirm Keep to merge the explored legs and departure marks into the active Journey. Existing manually saved departures/legs remain intact unless the user explicitly unmarks them or confirms a different alighting choice for the same departure. Green/red endpoint controls and map browsing remain independent.
- Reuse the already loaded scheduled stop list for each leg, with no new stop-list query or routing search. Preserve timetable estimate warnings and exclude boarding-only, restricted and invalid-time stops from automatic leg creation.

### v0.71.95 — Home Departure Board Shortcut
- Add a Departure Board button to the left of Journey in a single home-screen row, with equal-width rounded controls.
- Open the existing nearby departure board directly, using the current data, filters and bookmarks. Closing this board returns to the map; Journey > New retains its Journey return behavior.
- Preserve guided exploration, automatic bookmark mode, manual and on-demand charting, and map controls. No new background searches or GPS polling.

### v0.71.94 — Automatic Bookmark Mode
- Default the unified Departure Board to green Start when no origin exists, and to gold departure bookmarks once Start is assigned, including when opening a nested board or returning after an endpoint change.
- Keep green and red flags manually selectable and draggable. Once an endpoint is placed, return to the default; clearing Start or clearing all bookmarks restores green. No departure is automatically bookmarked merely by switching modes.
- Preserve existing guided exploration, optional Chart, bookmark storage, and saved journeys. No new routing or GPS polling.

### v0.71.93 — Guided Exploration (experimental)
- Show a compact Start → Stop summary and a blue Towards Destination departure group when both endpoints are selected.
- Highlight meaningful geographic progress and at most three promising later alighting options, including up to two recognised potential interchanges. Direct services retain orange destination-area guidance; gold bookmarks retain priority.
- Use the existing direct-stop and expanded stop queries to read coordinates, reuse boarding positions, and group already time-ordered results without extra sorting. No new routing, background work, or GPS polling.
- Retain all other departures, manual charting, automatic Chart, saved journeys, and estimate warnings. Geographic hints are not verified transit transfers; Android APK compilation and device presentation still need validation.

### v0.71.92 — On-Demand Chart (experimental)
- Add a highlighted Chart action alongside New, Save and Load. Ask for a departure date/time and optional timetable estimates.
- Search enabled imported GTFS schedules only on request, honoring service calendars, overnight times, pickup/drop-off restrictions and approximate walking/transfer allowances.
- Populate the existing Journey stop list and map with connected charted legs; retain existing departure bookmarks and named snapshots. Cancellation, timeout or no route leaves the active chart unchanged.
- Bound searches to six hours, six vehicle legs, corridor padding (minimum 10 km), and a 60-second cancellation deadline. No added GPS polling or background routing; real-device performance and Android APK compilation still need verification.

### v0.71.91 — Manual Location Compilation Fix
- Rename the parsed coordinate array in the manual-location dialog to avoid shadowing its outer callback parameter.
- Preserve coordinate validation, the toast-free inline error, and all Connected Journey behaviour.

### v0.71.90 — Connected Journey Compilation Fix
- Give the alternatives list and nested map-selection callback distinct variable names, resolving the Java local-variable collision.
- No change to connection validation, bookmarks, saved journeys or presentation.

### v0.71.89 — Connected Journey (experimental)
- Populate Journey with chronologically connected charted legs; preserve alternative and uncharted bookmarks in a separate section.
- Use absolute GTFS service-date times, 500 m proximity and a five-minute minimum transfer allowance (longer for longer walking gaps).
- Prefer exact destination stops; cache nearby destination stop IDs by endpoint and feed revision, and exclude unavailable or conditional alighting stops from automatic charting.
- Show estimated timetable warnings and straight-line destination distance; monitor only connected legs in the Journey map. No background route solver or periodic connection validation.

### v0.71.88 — Toast-Free Feedback
- Remove all app-generated Android toast pop-ups across the map, Departure Board, Journey, settings and transit data tools. Routine actions such as bookmarking, clearing, and exporting diagnostics no longer display transient confirmations.
- Retain existing confirmations, timetable estimate warnings, import/backup results and GPS status. Use inline status or validation for ordinary guidance and progress; show a dismissible error dialog for a user action that cannot complete. Real-time snapshot status explicitly states that saved snapshots are not used for live predictions.
- No new background work, sorting, filtering or database queries. Preserve the existing screenshot galleries, licensing, package ID and data handling.

### v0.71.87 — Combined GO Train and Bus Filter Icon
- Show the existing train and double-decker bus symbols side by side, separated by a vertical divider, on the combined GO Bus / Rail filter button.
- Preserve its single-toggle behaviour and selected/unselected palette. Reuse the existing bitmap cache and centre the compound symbol, scaling it down if the button becomes unusually narrow. Individual vehicle icons in departures and Journey remain unchanged; no additional sorting, filtering or database queries.

### v0.71.86 — GO Double-Decker Bus Icon
- Render GO bus departures using a right-facing, side-on double-decker coach symbol in the shared cream-gold vehicle-icon column and Journey summaries. GO rail, subway and local bus/streetcar glyphs remain unchanged.
- Select the display glyph from the existing GTFS mode classification, independently of filter membership. GO Bus / Rail remains one filter; no new filtering, sorting, database queries or network requests. The coach symbol is cached like the other vehicle icons and denotes GO bus service, not the guaranteed physical vehicle assigned to a trip.

### v0.71.85 — Original Compass Order
- Restore the original compass control order: North, South, West, East. Keep all other recent branding, map caption and Journey refinements intact.

### v0.71.84 — Compass Control Order
- Reorder the four compass controls left-to-right as West, North, South, East, consistently for both compact and wide departure boards. Direction filtering, selected highlights and tap-again clearing remain unchanged.

### v0.71.83 — Aligned Map Captions
- Inset the main map’s Explore hint and Location/GPS status by the shared 20 dp map corner radius, aligning their starts with the straight map edge and preserving vertical spacing and all status updates.

### v0.71.82 — Red Maple Leaf
- Colour only the maple leaf in the header and launcher logos red (#E53935). Retain cream-gold (#E6DDA3) lettering, skyline, trains, original opacity and logo geometry at every density.
- Use the two-colour artwork directly instead of a single-colour tint. The normal adaptive background and Android-themed monochrome icon remain unchanged.

### v0.71.81 — Dot-Matrix Board Heading
- Render the uppercase DEPARTURE BOARD heading using the same existing dot-matrix renderer, size and cream-gold colour as station-specific board titles. Keep the handwritten JOURNEY heading and remaining presentation unchanged.

### v0.71.80 — Clean Journey Heading
- Remove the redundant CURRENT JOURNEY subheading entirely, freeing vertical space while retaining the main JOURNEY title, route map, status, controls and timeline.

### v0.71.79 — Matching Map Controls
- Match the coffee, settings, map-return and inactive Explore/Finder plus icons and Explore text to the same cream-gold (#E6DDA3) title colour resource.
- Preserve the selected Explore/Finder contrast, gold outlines, original icon artwork, existing map controls and functionality.

### v0.71.78 — Expressive Headings and Matching App Icon
- Use uppercase Oxanium SemiBold for DEPARTURE BOARD and uppercase Caveat Bold handwritten lettering for JOURNEY. Keep the Current Journey subheading in uppercase and retain the existing station/service dot-matrix typography.
- Match the adaptive and legacy launcher icon foreground to the same #E6DDA3 cream-gold colour resource as the header title and emblem. Preserve the original icon artwork, transparency, adaptive background and system-themed monochrome layer.
- Bundle both unmodified fonts and their SIL Open Font License notices for offline use. See [font provenance](docs/FONT_SOURCES.md).

### v0.71.77 — Compact Journey Actions
- Simplify the three Journey header action buttons to New, Save and Load. Keep their existing behaviour, accessibility descriptions and contextual dialog headings; retain Clear in the footer.

### v0.71.76 — Clear Journey Label
- Rename the Journey footer button from Clear Current to Clear; preserve its existing confirmation and clear-active-journey action.

### v0.71.75 — Unified Screen Colours
- Reuse Journey’s cream-gold title colour (#E6DDA3) for the main map’s branded title and header emblem, the Departure Board title and station-specific digital headings.
- Share the existing Journey gold frame colour (#E5B52C) across the three screens through the same screen palette; retain existing outline widths, corner radii, dark backgrounds and title typography.
- Preserve transport filter colours, bookmark flags, status messages, map graphics and navigation behaviour.

### v0.71.74 — Centred Departure Transport Icons
- Add a dedicated centred vehicle-icon column between the departure time and operator/route block, with equal horizontal spacing on both sides.
- Right-align departure times towards the icon column for balanced spacing. Keep the existing 30 dp wide-screen and 26 dp compact icon artwork, within 44 dp and 34 dp slots respectively.
- Use the same sizing for all shared board rows and when switching between compact and wide layouts. Filtering, bookmarks, route typography and actions remain unchanged.

### v0.71.73 — Consistent Transport Icons
- Reuse the transport-filter artwork for scheduled departure rows, expanded stop boards and bookmarked departures, including narrow and wide layouts.
- Display the same filter-category symbol in Current Journey leg summaries and the journey-map timeline instead of inconsistent generic drawings or emoji.
- GO buses and rail use the GO Bus / Rail glyph; subway uses the tunnel glyph; local buses and streetcars use the articulated bus glyph. Keep actual vehicle type in accessibility descriptions and use the question-mark glyph for unclassified/unsupported modes.
- Retain existing filter membership, operator labels, routes, expansion state, bookmarking and map actions. Map marker artwork and finder icons are unchanged.

### v0.71.72 — Compact Return Dialogue
- Reduce the normal Return confirmation width from 460 dp to a content-aware 256 dp target, with symmetric padding, centred title and balanced, equally sized Cancel / Return buttons.
- Allow expansion for larger measured button text and stack actions on especially narrow screens; maintain the existing minimum 48 dp touch height.
- Preserve the gold outline, centring, dimming, navigation and cancellation behaviour. Other dialogues and transport filters are unchanged.

### v0.71.71 — Consistent Return Confirmation
- Standardize the shared Departure Board return confirmation title to "Return" and the actions to Cancel / Return, whether returning to Journey or the map.
- Preserve the existing navigation destinations, dialog styling and cancellation behaviour. Keep the separate actual app-exit confirmation and destructive-action warnings explicit.
- Retain all v0.71.70 transport-mode filtering, bookmarks and existing documentation assets.

### v0.71.70 — Consistent Transport Mode Filtering
- Apply the existing GO bus/rail, subway, local bus/streetcar and unknown-transport category rules to nearby and typed transit-stop results before the result limits, as well as to departure rows.
- Classify stops from their actual GTFS trips and route types (including child platforms of parent stations). Hide stops that have no enabled service category; keep addresses usable and saved endpoint/departure bookmarks intact. The existing All Transport checkbox continues to control otherwise unknown route types, not bypass the three icons.
- Refresh filtered stop results when transport selection changes, cancel superseded searches, and invalidate stale expanded departures. Keep mixed-mode stops when any of their services is enabled.
- Count only matching scheduled departures and their boarding platforms, rather than reporting unfiltered counts. A stop can still have no services in a particular date/time window.
- Retain v0.71.69 screenshots, updated user guide and layout refinements.

### v0.71.69 — Departure Board Header Spacing
- Add an 8 dp gap between the Departure Board header and compass controls, matching the Journey screen.

### v0.71.68 — Journey Header Spacing
- Remove the installed version from the Journey header; retain it in Settings and Diagnostics.
- Add consistent 8 dp vertical spacing around the journey subtitle and action buttons.

### v0.71.67 — Transport Filter and Settings Version
- Rename the visible Unknown transport filter to All Transport, retaining its existing filtering behaviour.
- Display the actual installed APK version beneath the Settings heading using Android package metadata.

### v0.71.66 — Single Search Field
- Remove the separate route, destination or subsequent-stop text filter from the unified Departure Board control panel, including its unused text watcher and delayed reload callback.
- Retain the polished stop, station and address search, with live transit-stop matching, endpoint-aware hints, magnifying glass, keyboard Search/Enter and actionable address-search retry.
- Preserve compass controls, date/time, refresh, transport and board filters, station context toggle, collapse/resize handle, bookmarks and journey actions. The shorter control panel leaves more space for results.

### v0.71.65 — Signed APK Verification
- Remove stale Android Studio release-export metadata and generated baseline profile artifacts from the source package; ignore future generated APK export folders.
- Add a pre-install APK verification helper that reads the actual APK manifest using the installed Android SDK aapt/aapt2 and compares the package ID, version name and version code to the current source. Reject mismatches, including an older exported APK.
- Optionally copy an already-verified APK to a version-numbered filename, preserving its exact bytes and refusing to overwrite a different file.
- Keep the v0.71.64 single control panel and all journey/bookmark functionality unchanged. The source ZIP contains no compiled APK.

[Android Studio signed APK build and verification](docs/BUILD_VERIFICATION.md)
