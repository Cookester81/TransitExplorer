## v0.72.07 — Dot-Matrix Favourite Names
- Use the existing Departure Board dot-matrix renderer for saved service destination names and saved stop/station names in Favourites. Retain the original fonts for the screen heading, section labels, count, operator and route line, boarding platform, stop ID, empty-state message and buttons. No changes to favourite behaviour or the location and resource stability fixes.

## v0.72.06 — Location and Resource Stability
- Replace independent multi-provider map sessions and repeated one-shot requests with one foreground-only location coordinator. Use 10-second updates, a 750 ms resume settling delay, and bounded 30–120 second retry backoff. Ignore stale callbacks after unregistering.
- Add Automatic, GPS-only, Network-only and Off provider settings, plus current location, memory, map and queue diagnostics. Preserve shared journey-board location and existing saved data.
- Bound serial task queues and coalesce replaceable map, stop, address and direction work; remove superseded lookup callbacks and cancel queries.
- Release journey map lifecycles, close SQLite only after workers complete, trim derived caches on memory pressure, and cap automatic chart rows according to Java heap. Limit route-neighbor cache entries; no silent partial journey on budget exhaustion.
- This is a targeted mitigation for Fold 5 location framework crashes, not a proven ROM repair. Verify on device with repeated app switches and memory snapshots.

## v0.72.05 — Matching Home Icon Sizes
- Replace the text-based Explore plus with a centred 24dp vector icon, with a 20dp visible cross to match the filled star's visual size. Both shortcuts share the same padding and scaling, and retain their colours, button dimensions and behaviour.

## v0.72.04 — Matching Home Icon Colours
- Use the same pale gold theme colour for the filled Favourites star and normal Explore plus icon. Keep the active Finder highlight and individual favourite-state colours unchanged.

## v0.72.03 — Solid Gold Home Favourites Star
- Fill the home-screen Favourites shortcut with the existing gold star artwork. Keep the shortcut geometry and saved-state stars on departure, stop and station rows unchanged.

## v0.72.02 — Aligned Home Shortcuts
- Place Explore directly below Departure Board, and Refresh stations / Filters directly below Journey.
- Use the same proportional width, height, margins and insets for the home-screen star and plus shortcuts on folded and unfolded displays.
- Rename the favourites screen and its home shortcut to Favourites; saved stops, stations and services are unchanged.

## v0.72.01 — Favourite Stops and Stations
- Star nearby/searched stops and station board headers to save the whole departure board. The same home-screen star opens separate Stops & Stations and Services sections.
- Reopening a station favourite uses the usual current-time board with all eligible routes and platforms, without a service-specific filter. Existing saved service favourites, journey bookmarks and backups are preserved.
- Keep the star distinct from the coloured journey flags; move the stop-row action icons onto a second line when needed on compact screens.

## v0.72.00 — Favourite Departure Boards
- Add an inset star beside Departure Board on the home map; it opens a Journey-style favourites list.
- Star a scheduled departure to save its operator, exact boarding platform, route ID and headsign; a filled star removes it. Reopen the saved service using the current Toronto date and two-hour window, with the normal timetable controls.
- Keep favourites separate from journey bookmarks, preserve them across app restarts and include them in the existing preferences backup. No extra GPS polling or live arrival prediction.

## v0.71.99 — Arkhive Homepage Link
- Update the Arkhive link in the voluntary support panel and README to the Veilocity homepage. No transit or journey logic changes.

## v0.71.98 — Arkhive Link Update
- Update the Arkhive link in the voluntary support panel and README to the new Veilocity English website. No transit or journey logic changes.

## v0.71.97 — Route Search and Shared Timetable Settings
- Search local GTFS route numbers, route names and destination headsigns (for example, 165, 165 Weston or 165 Mackenzie). Distinct green vehicle-route rows with a mode icon, route number, operator, direction/headsign and nearest boarding stop expand into actual departures. Stop and address results remain separate.
- Search/Enter now performs local route and stop lookup. A separate Address action performs the online street-address lookup; routes cannot be assigned as endpoints.
- Route results use the selected board stop or Start, otherwise GPS, to find eligible boarding platforms; closer platforms take priority, and farther candidates show their distance. Respect selected network, transport, date/time, direction and estimate filters. Reuse existing direct-to-destination grouping, maps, gold bookmarks and reversible stop selections.
- Expand the terminal/station platform grouping to a 500 m area across enabled feeds (ordinary roadside stops retain 150 m grouping). Preserve the 500 m automatic Chart/connection validation tolerance rather than silently accepting a longer walk.
- Share independent future and expired timetable estimate settings between Departure Board and automatic Chart. Show the relevant feed dates and candidate counts when Chart finds no connection; estimated services remain marked and must be verified, especially on holidays.
- Add local route search, feed/headsign isolation, pickup restrictions and a synthetic Pioneer Village–YRT 165 regression fixture. Android compilation and device testing remain pending.

## v0.71.96 — Reversible Stop Bookmarks
- Display yellow bookmark icons beside eligible subsequent stops in departure mode. Tap a stop or its yellow bookmark to select that alighting point and open its onward board, without first bookmarking the departure.
- Keep automatic exploratory legs in memory, scoped to the onward board. Android Back removes that board's selection and restores any previous alighting choice; closing the board stack discards unconfirmed exploratory legs. A selected-stop indicator in the onward board header identifies the temporary selection.
- Use the Journey icon and confirm Keep to merge the explored legs and departure marks into the active Journey. Existing manually saved departures/legs remain intact unless the user explicitly unmarks them or confirms a different alighting choice for the same departure. Green/red endpoint controls and map browsing remain independent.
- Reuse the already loaded scheduled stop list for each leg, with no new stop-list query or routing search. Preserve timetable estimate warnings and exclude boarding-only, restricted and invalid-time stops from automatic leg creation.

## v0.71.95 — Home Departure Board Shortcut
- Add a Departure Board button to the left of Journey in a single home-screen row, with equal-width rounded controls.
- Open the existing nearby departure board directly, using the current data, filters and bookmarks. Closing this board returns to the map; Journey > New retains its Journey return behavior.
- Preserve guided exploration, automatic bookmark mode, manual and on-demand charting, and map controls. No new background searches or GPS polling.

## v0.71.94 — Automatic Bookmark Mode
- Default the unified Departure Board to green Start when no origin exists, and to gold departure bookmarks once Start is assigned, including when opening a nested board or returning after an endpoint change.
- Keep green and red flags manually selectable and draggable. Once an endpoint is placed, return to the default; clearing Start or clearing all bookmarks restores green. No departure is automatically bookmarked merely by switching modes.
- Preserve existing guided exploration, optional Chart, bookmark storage, and saved journeys. No new routing or GPS polling.

## v0.71.93 — Guided Exploration (experimental)
- Show a compact Start → Stop summary and a blue Towards Destination departure group when both endpoints are selected.
- Highlight meaningful geographic progress and at most three promising later alighting options, including up to two recognised potential interchanges. Direct services retain orange destination-area guidance; gold bookmarks retain priority.
- Use the existing direct-stop and expanded stop queries to read coordinates, reuse boarding positions, and group already time-ordered results without extra sorting. No new routing, background work, or GPS polling.
- Retain all other departures, manual charting, automatic Chart, saved journeys, and estimate warnings. Geographic hints are not verified transit transfers; Android APK compilation and device presentation still need validation.

## v0.71.92 — On-Demand Chart (experimental)
- Add a highlighted Chart action alongside New, Save and Load. Ask for a departure date/time and optional timetable estimates.
- Search enabled imported GTFS schedules only on request, honoring service calendars, overnight times, pickup/drop-off restrictions and approximate walking/transfer allowances.
- Populate the existing Journey stop list and map with connected charted legs; retain existing departure bookmarks and named snapshots. Cancellation, timeout or no route leaves the active chart unchanged.
- Bound searches to six hours, six vehicle legs, corridor padding (minimum 10 km), and a 60-second cancellation deadline. No added GPS polling or background routing; real-device performance and Android APK compilation still need verification.

## v0.71.91 — Manual Location Compilation Fix
- Fix the Java variable-name collision in manualLocation(int) reported by the Android compiler.
- Keep coordinate validation, toast-free inline error feedback and connected Journey logic unchanged.

## v0.71.90 — Connected Journey Compilation Fix
- Resolve the Java local-variable naming conflict in the Journey worker and nested map-selection callback.
- Retain all v0.71.89 connection-validation behaviour and styling.

## v0.71.89 — Connected Journey (experimental)
- Keep manually charted legs distinct from alternative/uncharted bookmarks, validate chronology and approximate interchange proximity on opening or refreshing Journey, and limit Journey map/GPS progress to the connected sequence.
- Check absolute service-date times across midnight; minimum five-minute transfer, with longer allowances for longer walking gaps within 500 m. Allow explicit same-trip continuation at the same stop. Report incomplete journeys and estimated services.
- Prefer an exact destination stop before nearest permissible alighting stop within 500 m. Cache destination-area stop IDs until the selected endpoint or feed revision changes; retain all gold bookmarks and saved snapshots.
- This is a test of chronological validation, not automatic network-wide routing. No new GPS polling or live predictions.

## v0.71.88 — Toast-Free Feedback
- Remove all app-generated Android toast pop-ups across the map, Departure Board, Journey, settings and transit data tools. Routine actions such as bookmarking, clearing, and exporting diagnostics no longer display transient confirmations.
- Retain existing confirmations, timetable estimate warnings, import/backup results and GPS status. Use inline status or validation for ordinary guidance and progress; show a dismissible error dialog for a user action that cannot complete. Real-time snapshot status explicitly states that saved snapshots are not used for live predictions.
- No new background work, sorting, filtering or database queries. Preserve the existing screenshot galleries, licensing, package ID and data handling.

## v0.71.87 — Combined GO Train and Bus Filter Icon
- Show the existing train and double-decker bus symbols side by side, separated by a vertical divider, on the combined GO Bus / Rail filter button.
- Preserve its single-toggle behaviour and selected/unselected palette. Reuse the existing bitmap cache and centre the compound symbol, scaling it down if the button becomes unusually narrow. Individual vehicle icons in departures and Journey remain unchanged; no additional sorting, filtering or database queries.
- Documentation refresh (2026-12-25): replace the screenshot gallery with actual Galaxy S25 and unfolded Galaxy Z Fold captures, and refresh the eight phone store screenshots. No APK or version change.

## v0.71.86 — GO Double-Decker Bus Icon
- Render GO bus departures using a right-facing, side-on double-decker coach symbol in the shared cream-gold vehicle-icon column and Journey summaries. GO rail, subway and local bus/streetcar glyphs remain unchanged.
- Select the display glyph from the existing GTFS mode classification, independently of filter membership. GO Bus / Rail remains one filter; no new filtering, sorting, database queries or network requests. The coach symbol is cached like the other vehicle icons and denotes GO bus service, not the guaranteed physical vehicle assigned to a trip.

## v0.71.85 — Original Compass Order
- Restore the original compass control order: North, South, West, East. Keep all other recent branding, map caption and Journey refinements intact.

## v0.71.84 — Compass Control Order
- Reorder the four compass controls left-to-right as West, North, South, East, consistently for both compact and wide departure boards. Direction filtering, selected highlights and tap-again clearing remain unchanged.

## v0.71.83 — Aligned Map Captions
- Inset the main map’s Explore hint and Location/GPS status by the shared 20 dp map corner radius, aligning their starts with the straight map edge and preserving vertical spacing and all status updates.

## v0.71.82 — Red Maple Leaf
- Colour only the maple leaf in the header and launcher logos red (#E53935). Retain cream-gold (#E6DDA3) lettering, skyline, trains, original opacity and logo geometry at every density.
- Use the two-colour artwork directly instead of a single-colour tint. The normal adaptive background and Android-themed monochrome icon remain unchanged.

## v0.71.81 — Dot-Matrix Board Heading
- Render the uppercase DEPARTURE BOARD heading using the same existing dot-matrix renderer, size and cream-gold colour as station-specific board titles. Keep the handwritten JOURNEY heading and remaining presentation unchanged.

## v0.71.80 — Clean Journey Heading
- Remove the redundant CURRENT JOURNEY subheading entirely, freeing vertical space while retaining the main JOURNEY title, route map, status, controls and timeline.

## v0.71.79 — Matching Map Controls
- Match the coffee, settings, map-return and inactive Explore/Finder plus icons and Explore text to the same cream-gold (#E6DDA3) title colour resource.
- Preserve the selected Explore/Finder contrast, gold outlines, original icon artwork, existing map controls and functionality.

## v0.71.78 — Expressive Headings and Matching App Icon
- Use uppercase Oxanium SemiBold for DEPARTURE BOARD and uppercase Caveat Bold handwritten lettering for JOURNEY. Keep the Current Journey subheading in uppercase and retain the existing station/service dot-matrix typography.
- Match the adaptive and legacy launcher icon foreground to the same #E6DDA3 cream-gold colour resource as the header title and emblem. Preserve the original icon artwork, transparency, adaptive background and system-themed monochrome layer.
- Bundle both unmodified fonts and their SIL Open Font License notices for offline use. See docs/FONT_SOURCES.md.

## v0.71.77 — Compact Journey Actions
- Simplify the three Journey header action buttons to New, Save and Load. Keep their existing behaviour, accessibility descriptions and contextual dialog headings; retain Clear in the footer.

## v0.71.76 — Clear Journey Label
- Rename the Journey footer button from Clear Current to Clear; preserve its existing confirmation and clear-active-journey action.

## v0.71.75 — Unified Screen Colours
- Reuse Journey’s cream-gold title colour (#E6DDA3) for the main map’s branded title and header emblem, the Departure Board title and station-specific digital headings.
- Share the existing Journey gold frame colour (#E5B52C) across the three screens through the same screen palette; retain existing outline widths, corner radii, dark backgrounds and title typography.
- Preserve transport filter colours, bookmark flags, status messages, map graphics and navigation behaviour.

## v0.71.74 — Centred Departure Transport Icons
- Add a dedicated centred vehicle-icon column between the departure time and operator/route block, with equal horizontal spacing on both sides.
- Right-align departure times towards the icon column for balanced spacing. Keep the existing 30 dp wide-screen and 26 dp compact icon artwork, within 44 dp and 34 dp slots respectively.
- Use the same sizing for all shared board rows and when switching between compact and wide layouts. Filtering, bookmarks, route typography and actions remain unchanged.

## v0.71.73 — Consistent Transport Icons
- Reuse the transport-filter artwork for scheduled departure rows, expanded stop boards and bookmarked departures, including narrow and wide layouts.
- Display the same filter-category symbol in Current Journey leg summaries and the journey-map timeline instead of inconsistent generic drawings or emoji.
- GO buses and rail use the GO Bus / Rail glyph; subway uses the tunnel glyph; local buses and streetcars use the articulated bus glyph. Keep actual vehicle type in accessibility descriptions and use the question-mark glyph for unclassified/unsupported modes.
- Retain existing filter membership, operator labels, routes, expansion state, bookmarking and map actions. Map marker artwork and finder icons are unchanged.

## v0.71.72 — Compact Return Dialogue
- Reduce the normal Return confirmation width from 460 dp to a content-aware 256 dp target, with symmetric padding, centred title and balanced, equally sized Cancel / Return buttons.
- Allow expansion for larger measured button text and stack actions on especially narrow screens; maintain the existing minimum 48 dp touch height.
- Preserve the gold outline, centring, dimming, navigation and cancellation behaviour. Other dialogues and transport filters are unchanged.

## v0.71.71 — Consistent Return Confirmation
- Standardize the shared Departure Board return confirmation title to "Return" and the actions to Cancel / Return, whether returning to Journey or the map.
- Preserve the existing navigation destinations, dialog styling and cancellation behaviour. Keep the separate actual app-exit confirmation and destructive-action warnings explicit.
- Retain all v0.71.70 transport-mode filtering, bookmarks and existing documentation assets.

## v0.71.70 — Consistent Transport Mode Filtering
- Apply the existing GO bus/rail, subway, local bus/streetcar and unknown-transport category rules to nearby and typed transit-stop results before the result limits, as well as to departure rows.
- Classify stops from their actual GTFS trips and route types (including child platforms of parent stations). Hide stops that have no enabled service category; keep addresses usable and saved endpoint/departure bookmarks intact. The existing All Transport checkbox continues to control otherwise unknown route types, not bypass the three icons.
- Refresh filtered stop results when transport selection changes, cancel superseded searches, and invalidate stale expanded departures. Keep mixed-mode stops when any of their services is enabled.
- Count only matching scheduled departures and their boarding platforms, rather than reporting unfiltered counts. A stop can still have no services in a particular date/time window.
- Retain v0.71.69 screenshots, updated user guide and layout refinements.

## v0.71.69 — Documentation and screenshot refresh
- Refresh the README and screenshot gallery with twelve captures, including bookmarked departures and the filter menu.
- Update the illustrated PDF user guide and build verification instructions for the current release.
- Refresh eight Fastlane store screenshots. Documentation only; version and application code unchanged.

## v0.71.69 — Departure Board Header Spacing
- Add an 8 dp gap between the Departure Board header and compass controls, matching the Journey screen.

## v0.71.68 — Journey Header Spacing
- Remove the installed version from the Journey header; retain it in Settings and Diagnostics.
- Add consistent 8 dp vertical spacing around the journey subtitle and action buttons.

## v0.71.67 — Transport Filter and Settings Version
- Rename the visible Unknown transport filter to All Transport, retaining its existing filtering behaviour.
- Display the actual installed APK version beneath the Settings heading using Android package metadata.

## v0.71.66 — Single Search Field
- Remove the separate route, destination or subsequent-stop text filter from the unified Departure Board control panel, including its unused text watcher and delayed reload callback.
- Retain the polished stop, station and address search, with live transit-stop matching, endpoint-aware hints, magnifying glass, keyboard Search/Enter and actionable address-search retry.
- Preserve compass controls, date/time, refresh, transport and board filters, station context toggle, collapse/resize handle, bookmarks and journey actions. The shorter control panel leaves more space for results.

## v0.71.65 — Signed APK Verification
- Remove stale Android Studio release-export metadata and generated baseline profile artifacts from the source package; ignore future generated APK export folders.
- Add a pre-install APK verification helper that reads the actual APK manifest using the installed Android SDK aapt/aapt2 and compares the package ID, version name and version code to the current source. Reject mismatches, including an older exported APK.
- Optionally copy an already-verified APK to a version-numbered filename, preserving its exact bytes and refusing to overwrite a different file.
- Keep the v0.71.64 single control panel and all journey/bookmark functionality unchanged. The source ZIP contains no compiled APK.

## v0.71.64 — Single Control Panel
- Bring Journey and Board controls into one compact, vertically resizable panel with no horizontal pages or slide/swipe requirement.
- Put the four direction buttons on one row: full names on wide screens and abbreviated compass labels on narrow screens, with the same toggle and gold selection behaviour.
- Keep date/refresh, time window and two-hour navigation, and put Filters beside the three transport icons. Preserve the station-only Board stop/Nearby stops toggle.
- Remove the Reset board text size button. Move both separate search fields to the bottom of the panel: route/destination/subsequent-stop search first, then stop/station/address search with its magnifier. Retain local stop matches, the actionable address-search prompt and keyboard Search/Enter.
- Preserve the collapse/resize handle, five bookmark/Journey controls, shared result rows, existing filter behaviour, saved journeys and pinch-to-scale. Standard vertical scrolling remains available when screen space is limited.

## v0.71.63 — Installed Build Verification
- Add the actual installed APK version to the Journey header and Diagnostics so an older installation can be distinguished from the updated source.
- Keep the refined two-line green/red endpoint cards and current-endpoint subtitle from v0.71.62. No journey data, rendering behaviour or bookmarks are changed in this diagnostic release.
- Include clean-build and installation verification instructions; avoid uninstalling or clearing app data when investigating an outdated APK.

## v0.71.62 — Refined Journey Cards and Subtitle
- Make Current Journey endpoint cards more distinct with subtle green/red tinted backgrounds, generous inset padding, rounded borders, clear role labels, and a visible gap between cards.
- Keep the matching green/red bookmark icons and the existing map and endpoint actions.
- Correct the journey subtitle when the current Start or Stop differs from the saved snapshot. Use the current endpoints rather than a stale saved journey description; retain the saved name when its endpoints still match. This is a display-only change: saved journey IDs, names and contents are not modified.

## v0.71.61 — Journey Endpoint Styling
- Refine the Start and Stop cards in Current Journey with comfortable inner padding, a small gap between cards and adjacent legs, and separate coloured role labels above the location names.
- Use matching green Start and red Stop bookmark artwork and borders; retain the gold scheduled-departure bookmarks.
- Keep map and clear-bookmark actions aligned in compact 48 dp touch targets. Long stops and addresses can wrap on narrow screens without overlapping the icons. Existing endpoint navigation and journey behaviour are unchanged.

## v0.71.60 — Address Search Prompt
- Show “No matching transit stops found. Try search” followed by the existing magnifying-glass icon when a non-empty typed transit-stop search has no local matches.
- Make the entire prompt, including its inline icon, a clickable address-search action; the field magnifier and Search/Enter key still work.
- Hide the prompt when text changes, a lookup starts, or a station departure board is restored. An empty nearby-stop search remains quiet; address results and genuine address-search feedback are unchanged.

## v0.71.59 — Quiet Search Results
- Suppress the premature no-matching-transit-stops message when the automatic local stop lookup returns an empty list. Hide the empty search heading too, while retaining any bookmarked endpoints.
- Keep instant transit-stop matching, explicit address lookup via the magnifying glass or keyboard Search/Enter, genuine address-result feedback and station departure headings.
- Remove the equivalent placeholder from the legacy inline stop picker.

## v0.71.58 — Three-Flag Bookmark Repair
- Correct the shared departure renderer: in green Start or red Stop mode the row bookmark assigns/removes the actual boarding-stop endpoint; in yellow mode it toggles only the scheduled departure bookmark.
- Add mode-aware endpoint bookmark buttons to expanded subsequent stops. In green/red modes select the precise stop; in yellow mode keep the existing departure-only bookmarking and stop navigation.
- Keep previously saved gold departures and charted legs independent of endpoint changes. Refresh bookmark indicators immediately when selecting a flag or changing an endpoint, without re-querying departures just to switch flags.
- Accept all three flag drops on both wide and compact departure rows, assigning endpoints rather than accidentally toggling gold bookmarks. Preserve individual map icons and the new inline address search.
- Allow assigning the other endpoint to a stop/address already marked with Start or Stop, while retaining the filled endpoint icons for removal.

## v0.71.57 — Inline Address Search
- Replace the standalone Search address button with a compact magnifying-glass icon at the right end of the Journey search field.
- Tapping the icon, pressing the keyboard Search action, or pressing physical Enter/number-pad Enter launches the existing address lookup. Typing still searches imported transit stops automatically.
- Keep the station Board stop/Nearby stops toggle unchanged, allowing it to occupy the available row width. Preserve compass filters, swipe controls and the bookmark toolbar.

## v0.71.56 — Simplified Board Controls
- Remove the redundant Direction menu and make the Filters control full-width on the Board controls page.
- Use the four toggleable compass buttons on the Journey controls page as the single direction selector. The active direction remains shared across the results, station departures, and both swipeable control pages.
- Preserve gold active-direction highlighting, tap-again clearing/collapse, other board filters, and the compact bookmark/Journey toolbar.

## v0.71.55 — Compact Journey Route Icon
- Move the Journey action from the upper Journey controls onto the shared bookmark toolbar, immediately after Clear All Bookmarks.
- Replace the large Journey text button with a compact folded-map icon featuring a gold zigzag route, green Start waypoint, and red Stop waypoint.
- Retain the same Journey navigation and leave-board confirmation. The icon is available on both swipeable control layouts and all shared board contexts.
- Keep the original per-result map icons separate; retain the Search address and station Nearby stops/Board stop actions.

## v0.71.54 — Clear All Bookmarks
- Add a visible crossed-bookmark icon immediately after the red Stop flag. It uses the same compact 48 dp touch target as the three flags and replaces the previous endpoint-only clear control.
- Confirm before clearing the current Start, Stop, all gold departure bookmarks and the associated charted journey legs. Saved named journeys and imported transit data are not deleted or overwritten.
- Reset the endpoint selection to Start, remove current map endpoint/waypoint markers, refresh bookmark grouping and stacked indicators, and suppress pending automatic bookmark assignments on the open board stack.
- Retain direction, time, search and other filters, along with the existing single-bookmark actions and separate Clear highlights option.

## v0.71.53 — Nested Departure Bookmark Indicators
- In yellow departure-bookmark mode, replace the inactive endpoint bookmark on parent transit-stop results with a compact stacked-bookmark icon.
- Grey indicates a stop whose departures can be opened for bookmarking. Gold indicates one or more saved departure bookmarks associated with its board. Tap the stacked icon to expand departures, without bookmarking the parent stop.
- Update the icon when departure marks change. Resolve stored boarding-platform marks in the background so collapsed or newly opened stop results can also show gold; grouped platforms and nearby-subway settings are respected. Saved marks can be outside the current date, time or route filter.
- Keep actual green/red endpoint bookmarks, map icons and single gold scheduled-departure bookmarks. Restore the ordinary endpoint selection icon when green or red is selected. Hide the inactive endpoint icon on address/PDF-only results and station titles in yellow mode.
- Preserve swipe controls, compass filtering, expanded rows and the existing departure-bookmark and charting workflows.

## v0.71.52 — Three Bookmark Flags
- Place the existing gold departure bookmark between the green Start and red Stop flags on the shared Board, using the same compact 48 dp touch targets and bookmark artwork.
- Tap the gold flag to enter departure-bookmark mode, then tap a departure row or its existing bookmark to toggle the scheduled departure. The plus button still expands subsequent stops.
- Drag the gold flag onto a departure header to bookmark it directly, including the second line of narrow-screen departure rows. Repeated drops on an already bookmarked departure leave it bookmarked.
- Keep departure bookmarks separate from Start/Stop assignments. In gold mode, an unassigned stop bookmark expands its departures rather than assigning a journey endpoint. Select green or red to bookmark an address or assign an endpoint.
- Preserve the compass filters, smooth swipe controls, shared board navigation, map icons and existing departure bookmarking/leg charting behavior.

## v0.71.51 — Compass Highlight and Collapse
- Use an explicit selected-state gold background and dark digital text on compass buttons, removing inherited Android button tint so the active filter is clearly visible.
- Tap the active compass again (or choose All in Board controls) to remove the highlight, restore all directions, and collapse all expanded stop and departure results, including nested subsequent stops.
- Switching directly between cardinal directions preserves expansion state; clearing to All resets it. Bookmarks, endpoints, query, time window and other filters remain unchanged.
- Keep the smooth swipe controls and shared Board architecture.

## v0.71.50 — Toggleable Compass Filters
- Turn the four compass buttons into exclusive direction filters. Select North, South, East or West; tap the active gold button again to restore all directions, or tap another direction to switch.
- Filter existing nearby and typed transit-stop results in place, including multi-direction stops with the matching direction. Do not jump to, add or automatically expand a GPS-selected result.
- Preserve the underlying stop rows, saved endpoints and departure bookmarks. Nonmatching transit rows are temporarily hidden, including bookmarked rows; endpoint-only address results remain available.
- Use the existing bounded GTFS stop-direction classification; unclassified stops remain hidden while a cardinal direction is selected. The same direction selection filters station and expanded departure boards and stays synchronized with the Board controls.
- Retain the smooth swipe controls and the Android Back gesture.

## v0.71.49 — Smooth Swipe Controls
- Remove the top-left Back arrow and the Journey/Board tab buttons from the shared Board; retain Android Back navigation and the upper-right close button.
- Slide both control layouts continuously with horizontal finger movement; release to settle into the adjacent page with a decelerating 240–500 ms animation (subject to Android animation settings).
- Cancel short or interrupted swipes smoothly and allow a moving page to be caught and reversed. Keep vertical scrolling and the time-window vertical gesture.
- Keep results, endpoint flags, filters, expanded rows, and the resizable handle independent of control-page motion. Provide accessibility scroll actions for page switching.

## v0.71.48 — Unified Board Screen
- New Journey opens the same Board screen used by map-selected stations and onward connections. There is no separate Journey planner dialog.
- Swipe across the control area or tap the Journey / Board tabs to switch controls without rebuilding results, clearing filters, or resetting expanded rows.
- Nearby discovery starts on Journey controls; station departure boards start on Board controls. Station boards gain compass filters, stop/address search, and draggable Start/Stop endpoint flags.
- Search within a station board and return to its departures with Back or Board stop. The time window and scroll position are retained by context.
- Retain shared departure expansion, gold departure bookmarks, compact map icons, filters, time-window controls, GPS follow, and onward-stop navigation. Endpoint flags can also be dropped on boarding and subsequent stop rows.
- Back restores the previous board; a map preview returns to the same board stack. Journey returns to the current journey summary.

## v0.71.47 — Journey Timeline Map Icon Fix
- Repair the v0.71.46 compilation regression: remove the two obsolete openSchedule() references in the Journey map timeline.
- Use the shared folded-map icon for timeline boarding, intermediate and alighting stops, centering the existing Journey map on the corresponding marker.
- Keep web schedule actions removed from results; provider links in Transit Data & Backup remain unchanged.

## v0.71.46 — Inline Result Map Icons
- Remove the full-width Show on Map and Web Schedules actions from search results and departure board controls.
- Add a shared compact folded-map icon immediately left of result bookmarks throughout Journey stop/address results, departure boards and bookmarked Journey rows.
- Show the exact boarding platform for a departure result; subsequent-stop map icons show their individual stops.
- Preserve the existing map preview and return-to-board navigation, including the current Journey dialog and Explore/Finder state.
- On compact screens, keep map and bookmark actions together in the destination row to preserve readable route, time and direction information.

## v0.71.45 — Unified Board Architecture
- Replace the separate Journey search presentation with expandable stop rows that call the existing departure-board renderer.
- Swipe left/right or tap Journey / Board to change controls without recreating the result list; keep the resizable handle and compact Start/Stop flags accessible.
- Expand a stop for its scheduled departures; expand a departure for subsequent stops; tap a subsequent stop to open its departure board and use Back to return to the retained results.
- Retain endpoint drag-and-drop, tap bookmarks, gold departure bookmarks, shared filters, timetable estimates, GPS rows and map/web schedule actions.

## v0.71.44
- Enable direct movement-based dragging of compact endpoint flags while retaining long-press and tap actions.

## v0.71.43
- Reuse board bookmark dimensions and padding; compact icon-only draggable endpoint selectors.

## v0.71.42
- Tap right-aligned endpoint bookmarks independently of opening departure boards; tap assigned bookmarks to clear.

## v0.71.41
- Mirror departure board styling in journey results with dot-matrix stop names, gold pinned rows and right-aligned coloured bookmark icons.

## v0.71.40
- Pin selected Start and Stop results at the top with coloured board bookmarks and gold highlighting; remove duplicate endpoint labels.

## v0.71.39
- Move draggable Start and Stop bookmarks above results and reuse board icon.

## v0.71.38
- Reverse endpoint drag and drop: drag Start or End bookmarks onto results.

## v0.71.37
- Unified journey search and nearby departures; bottom endpoint drop zones.

## v0.71.36
- Display the embedded Journey map for selected endpoints even without transit legs, with green Start and red Stop markers and existing map framing and controls. No automatic routing.

## v0.71.35
- Automatically display saved Start and Stop endpoints as Journey bookmarks, separately from timed departure bookmarks.

## v0.71.34 — Typed endpoints
Plan Journey first and default for new preferences; active endpoint includes a typed search field with keyboard Search for online address lookup. Drag and drop retained.

## v0.71.30 — Journey endpoint filters
Independent active tab styling; Start and Stop filters show nearby transit stops around the selected endpoint, with typed search and online address lookup retained.

## v0.71.29
- Separate GPS nearby departures from endpoint planning with remembered tabs and independent results.

## v0.71.28
- Add Show on Map to Journey endpoint search, preserving selected locations and framing the journey.

## v0.71.27
- Restore nearby stop results for both endpoint modes and keep the results area visible with empty-state feedback.

## v0.71.26
- Keep endpoint search controls visible independently of the resizable direction panel during keyboard resizing.

## v0.71.25
- Increase the gold speedline title height by 30% without changing its width or vertical alignment.

## v0.71.24
- Vertically center the gold speedline title beside the logo and increase its nominal size to 26dp, retaining responsive width scaling.

## v0.71.23
- Add a draggable, collapsible Journey direction/search controls handle with independent saved sizing; remove the redundant disabled start summary while retaining endpoint search.

## v0.71.22
- Enforce equal-width Filters/Refresh and Explore toolbar controls, including the nested plus button.

## v0.71.21
- Equalize map toolbar controls and separate departure-map return into a conditional header close button; retain nested Explore plus and discovery logic.

## v0.71.20
- Group Explore and the independent local bus finder in a single gold-bordered control with a wide inset plus button; preserve existing discovery logic.

## v0.71.19
- Restore original Explore Area station and GO bus discovery and movable local bus finder; remove per-stop transport classification queries from map exploration. Retain articulated bus icon for local bus discovery and existing departure board filters.

## v0.71.18
- Resolve station transport modes from GTFS child platforms and prevent general station discovery from overriding subway and rail filters.

## v0.71.17
- Bottom-align the gold Transit Explorer GTA title with the branding icon while retaining the existing header height and styling.

## v0.71.16
- Consolidate discovery into Stations, GO Bus / Rail, Subway and Bus / Streetcar; enable all four on startup and group departure filters consistently.

## v0.71.15
- Temporarily remove ferry discovery and departure filter controls; retain GTFS route classification and the remaining transport options.

## v0.71.14
- Replace the ferry discovery wave symbol with a gold side-profile passenger boat icon, retaining existing filter behavior.

## v0.71.13
- Unified transport discovery icons and direct departure mode filters; automatic exploration rectangle visibility.

## v0.71.12
- Consolidate departure board filters in a themed dialog with transport type checkboxes, direction selection and timetable options.

## v0.71.11
- Replace bulb with articulated bus finder; keep toolbar control visible and default finder off. Tapping finder from main map enters Explore Area.

## v0.71.10
- Place the transparent gold full-screen Journey close control beside the compass, retaining a 48dp touch target.

## v0.71.09
- Move the full-screen Journey map close button below the compass to avoid overlap.

## v0.71.08
- Apply the shared gold and charcoal theme to departure board exit confirmations, with responsive dialog width.

## v0.71.07
- Fixed Journey map controls: left up arrow retreats, right down arrow advances in waypoint order, independent of travel direction.

## v0.71.06
- Simplified direction-dependent map arrows.

## v0.71.05
- Standardize departure board header spacing and vertically center the close button; recover missing stop names or display the stop ID.

## v0.71.04
- Preserve departure board history for Back navigation; confirm session exit from the original board or any X button. Remove the gold perimeter in full-screen Journey maps and restore it on close.

## v0.71.03
- Add maximum Journey timeline expansion by hiding header details while retaining the title, map controls and footer. Preserve departure board return confirmation.

## v0.71.02
- Preserve the open Journey when visiting departure boards and confirm return through X, Back or Return to Journey.

## v0.71.01
- Add full-screen Journey map with close overlay and preserved map session.

## v0.71.00
- Replace launcher, themed monochrome, header and listing icons with flat gold GTA artwork on transparent backgrounds.

## v0.70.99
- Make white and near-white icon pixels transparent.

## v0.70.98

Enlarge the main header icon from 38 to 53 dp and make its outer rounded corners transparent. Retain launcher artwork and journey functionality.

## v0.70.97

Replace full-colour launcher, header and listing artwork with the Material-style GTA icon without official transit agency emblems. Retain themed monochrome icon.

## v0.70.96

Use the full-colour GTA artwork for launcher and main header, with adaptive icon safe-zone padding and the single-line GTA speedline title.

## v0.70.95
- Rename to Transit Explorer GTA and refresh launcher, header and listing branding.
- Retain package ID and existing journey functionality.

## v0.70.91
- Rename My Journey to Journey throughout the app interface.

## v0.70.89
- Add 6 dp of spacing below the main header toolbar.

## v0.70.88
- Remove Main Map from the header wordmark; retain the original icon and speedline styling.

## v0.70.86
- Use the original launcher icon and a responsive single-line italic gold wordmark with speed-line cutouts on the main map.

## v0.70.85
- Extend dot-matrix lettering to digits 0–9 and departure stop labels; preserve timetable and journey data.

## v0.70.82
- Render @ in the existing digital dot-matrix lettering.

## v0.70.81
- Hide the Transit Data & Backup scrollbar while retaining touch scrolling.

## v0.70.80
- Digital dot-matrix board headings and compass lettering.

## v0.70.79
- Digital dot-matrix journey map chevrons.

## v0.70.78
- Direction-relative journey map arrows.

## v0.70.75

- Fit journey maps to resolved bookmarked and charted stops after layout; use a local camera fallback when coordinates are unavailable.

## v0.70.74

- Board X confirms direct exit to direction selection from any board. Back retains scoped confirmation.

## v0.70.73

- Scope exit confirmation to boards returning to direction selection.

## v0.70.71

- Show last successful download/import date, scheduled service date range and validity status on each transit provider card. Unknown dates are explicitly labelled.

## v0.70.70

- Added departure board exit confirmation for the X, Back button and Android back navigation. Existing return paths and journey selections are retained.

## v0.70.69

- Added a fixed 12dp gap below the Transit Data & Backup header.

## v0.70.68

Moved the Main Map golden border to the outer screen perimeter, enclosing all controls and removing the internal map outline.

## v0.70.67
- Vertically centred integrated endpoint broom icons with consistent right padding.

## v0.70.63
Moved the journey direction outline to the outer dialog window, including header and footer; restored neutral compass tile borders.

## v0.70.62
Extended golden-yellow borders to departure board controls and results, direction selection popup and compass tiles, and Journey popup and content area.

## v0.70.61
Extended the shared 2dp golden-yellow panel outline to settings, support panels, journey leg headers, legacy board cards and rounded dialogs. Preserved button styling, map overlays and transit data behavior.

## v0.70.60
- Added 2dp golden-yellow borders to all transit provider cards.

## v0.70.58 — Manual transit data setup
- Remove bulk and unattended downloads; show installed and missing scheduled feeds on startup with direct access to individual provider settings and backup restoration.

## v0.70.56 — YRT official website access
- Guide users through official registration and manual ZIP import with a dedicated YRT picker.
- Continue other downloads independently; exclude YRT from unattended refresh.
- Remove obsolete YRT download URLs; keep existing data on failed validation.

## v0.70.55 — Departure stop replacement
- Suppress planner navigation when replacing a departure board from its map preview.
- Preserve the original planner return context on the replacement board without auto-bookmarking.

## v0.70.54 — Contextual Android Back and exit confirmation
- Android Back uses the Explore toolbar return action, restoring departures when opened from a board.
- Back from ordinary Explore returns to the main map; Back at the main map asks before exiting.
- Use legacy Back dispatch for the activity on Android 13+ to support the contextual handler.

## v0.70.53 — Consistent stop map navigation
- Board Show on Map always opens the selected stop in Explore Area, including with a loaded journey.
- Remove standalone journey map entry points; saved journeys open in Journey.

## v0.70.52 — Contextual board back navigation
- Remove live journey exit confirmation and standardize board Back button.
- Restore journey planner after leaving a direction-discovered or planner-selected board.

## v0.70.51 — Compact journey diagnostics
- Remove redundant legend and selected waypoint text from embedded journey map.
- Compact GPS status with tap-to-view full diagnostics and natural wrapping.

## v0.70.50 — Movable GPS control
- Drag GPS crosshair within main and journey maps; retain tap to recenter and long-press settings.
- Save normalized positions separately and adapt to map resizing.

## v0.70.49 — Embedded journey map test
- Embed map and draggable divider in Journey; remove duplicate map controls.
- Map waypoint selection highlights matching charted stop in bookmark list.

## v0.70.48 — Journey map divider test

- Add draggable golden map/timeline divider with tap collapse and restore.
- Add Journey/Map navigation to Journey, retaining the underlying journey dialog.
- Use rounded floating map dialog when opened from Journey.

## v0.70.47 — Full-size journey planner

- Match Journey window dimensions and expand nearby stop results into available space.
- Retain direction controls, endpoint search, close and clear actions.

## v0.70.46 — Consistent location follow label

- Rename GPS Indicator to Follow current location in all departure board layouts, matching Journey.
- Preserve existing monitoring and refresh behaviour.

## v0.70.45 — Saved journey presentation

- Wrap saved journey names naturally with left alignment and separate subdued leg/bookmark counts.
- Add internal spacing while retaining rename, load and long-press actions.

## v0.70.44 — Floating Journey dialogue

- Present unified Journey in a near-full-size rounded floating window over the dimmed map.
- Match the planner close icon and retain existing journey controls and GPS updates.

## v0.70.43 — Extended map navigation touch zones

- Enable full-height 56dp edge tap zones while keeping golden arrows centred.
- Pass drags and multi-touch gestures through to the map; preserve floating GPS control.

## v0.70.42 — Journey map navigation

- Keep Journey open beneath its map so Back restores the existing view.
- Compact Back button and transparent golden edge arrows for stop navigation.

## v0.70.41 — Unified journey interface

- Combine journey management and expandable bookmarked stop lists in one screen.
- Compact navigation and ordering controls; update GPS markers in place.

## v0.70.40 — Bookmark-driven GPS monitoring

- Restrict departure stop GPS matching and red indicators to bookmarked departures.
- Stop unbookmarked row polling and restart monitoring on bookmark or row reattachment.
- Remove GPS-triggered automatic bookmarking; retain explicit journey selection and chart tracking.

## v0.70.39

- Pin bookmarked departures above normal board groups; restore original group and chronological order when unbookmarked. Retain existing expanded row views.

## v0.70.38

- Refresh visible GPS stop indicators in place every 30 seconds when enabled, without reloading departure rows or resetting scroll position. Existing two-second GPS monitoring and manual timetable refresh remain unchanged.

## v0.70.37

- Open the direction and stop-search planner directly from New Journey, bypassing the active-journey GPS discovery shortcut without clearing the saved chart.

## v0.70.36

- Add opt-in GPS Indicator 30-second departure refresh, disabled on board focus loss or dismissal. Preserve expanded departure keys and restore scroll position on refresh.
- Tint nearest-stop GPS bullets dark red when stationary or location is stale; bright red when motion is detected.

## v0.70.35

- Add a persistent Current Journey title and right-aligned New Journey button to the charted GPS journey view. Keep the changing leg label separate.
- Open the existing journey planner directly without clearing the active chart or bookmarks; normal planner actions remain unchanged.

## v0.70.34

- Show GPS nearest-stop indicators on all expanded departure boards, including Explore Area. Only the focused visible board processes position matches; automatic journey bookmarking remains limited to live journey mode.
- Enable shared departure bookmarks and highlight controls in Explore Area; refresh attached bookmark rows when shared preferences change.

## v0.70.33

- Refresh Explore Area after its overlay is laid out, so the enabled finder can populate without manual camera movement. Existing radius and cancellation rules retained.

# Development history

Historical notes describe earlier builds and may no longer apply.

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
Journey now offers a GPS-assisted charted stop board, nearest-leg selection, a red nearest-stop indicator and optional automatic scrolling. Uses saved stop coordinates and scheduled times as a tie-breaker; not live vehicle tracking. Requires a fresh accurate foreground location.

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

### v0.70.01
- Enlarged draggable Material Finder to 84dp, centred bulb on the Explore Area top border, and added a translucent silver glow scaled to the existing 1 km detection radius.

### v0.70.06 — Journey controls
Moved start, destination and clear-endpoint controls into Journey to free main map space. Existing endpoint search and persistence retained.

### v0.70.07 — Journey direction controls
- Rename Current Journey to Journey.
- Add Search address beneath the compass direction tiles, opening the existing start address/stop picker.

### v0.70.08 — Journey endpoint controls
Start, destination and clear endpoint controls now appear below the Journey compass buttons instead of in Journey. Existing endpoint selection and persistence are retained.

### v0.70.09 — Load Journey
Tap a saved journey to load it, tap its yellow pencil to rename, or hold its name for additional actions.

### v0.70.11
Inline start suggestions show up to 20 nearby stops within 5 km, ordered by hybrid location distance. Typed search remains available.

### v0.70.12 — Simplified endpoint search
Removed manual coordinate and current-location buttons from endpoint pickers; automatic nearby suggestions and hybrid positioning remain.

### v0.70.13 — Direct Journey Boards
Selecting an inline start stop opens its departure board directly and bookmarks the earliest non-estimated departure at that exact stop once, if available. Existing bookmarks remain intact.

### v0.70.14 — Movable map information panels
Marker information windows on the main and journey maps support drag gestures without changing stop coordinates. Taps retain the existing info-window action.

### v0.70.15
Restore pointed white map bubbles with bold titles and a dynamic marker tether; retain drag interaction on both maps.

### v0.70.16 — Persistent bubble placement
Manually dragged map bubbles retain their map-relative screen position during camera movement and zoom while open. The tether continues tracking the geographic marker. Placement is clamped to the visible map; untouched bubbles retain default positioning.

### v0.70.18
Shared inline Search start / Search stop controls and online address results.

### v0.70.19 — Shared Journey Results
Inline online endpoint lookups now show loading, matches and empty results in the existing stop list without a modal progress dialog.

### v0.70.20 — Journey dialog controls
Dismiss with the top-right X without clearing endpoints. Clear Start and Stop is now a non-dismissing footer action with a broom icon. Search button labels use title case.

### v0.70.21 — Active endpoint search
Search Start and Search Stop retain a gold highlight until a result is selected, endpoints are cleared, or the other search mode is activated.

### v0.70.23 — Journey auto-fit
Closing the Journey dialog with X fits both endpoints and charted stop coordinates when outside the padded map viewport. GPS following pauses to preserve the overview; location tracking remains enabled.

### v0.70.24 — Centred Journey close icon
- Draw the close X at the exact centre of its existing rounded button, independent of font metrics.

### v0.70.25 — Endpoint marker colours
Start markers use green and final destination markers use red on the main map. Other marker colours remain unchanged.

### v0.70.26 — Persistent Explore Endpoints
Start and destination pins are restored during both immediate and asynchronous Explore Area refreshes.

### v0.70.27 — Explore endpoint visibility
Preserve endpoint annotations during exploration refreshes, draw their pins above the selection overlay, and retain the existing camera when entering Explore with selected endpoints.

### v0.70.28 — Single Endpoint Markers
Remove duplicate Explore overlay endpoint pin drawing; retain native persistent start and destination markers in both map modes.

### v0.70.29
Use a single GeoJSON endpoint layer across Explore and normal map modes instead of native endpoint annotations.

### v0.70.30 — Expired timetable estimates
Default-enabled independent departure board option uses the last matching weekday within feed coverage for expired schedules. Estimated times retain the ~ prefix; valid dates are unchanged.

### v0.70.31 — Responsive timetable options
All three departure board checkboxes share a width-aware layout: compact horizontal labels when space permits, full labels stacked otherwise. Existing preferences and timetable logic are unchanged.

### v0.70.32
Timetable checkbox labels retain normal text styling and colour regardless of checked state; responsive layout retained.

## v0.70.65
Added a fixed top-right departure board close button returning to direction selection. Existing Back behavior retained.

## v0.70.84
- Improved destination lettering spacing without changing route data.


## v0.70.87 — Horizontal journey arrows
Journey map navigation uses left and right only; north/south and tied horizontal votes retain the previous orientation. Initial ambiguous direction defaults to right advancing.

## v0.70.90 — Return to Journey
Rename the departure board Start Journey button to Return to Journey. Existing navigation behavior is unchanged.
