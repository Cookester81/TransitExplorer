# v0.71.45 — Unified Board Architecture: device checklist

This experimental source release is based on the supplied v0.71.44 archive.
The Journey stop-result rows and full departure boards now invoke the same
scheduled-departure query/rendering method. Addresses are endpoint-only; GO
PDF-only matches prompt the user to import GO GTFS for expandable departures.

## Build

```bash
./gradlew :app:assembleDebug
```

Run on Android 13 or later. Test on the Z Fold 5 both folded and unfolded.

## Interaction

1. With imported GTFS feeds, open Journey and search for a stop, e.g. Yorkdale.
2. Confirm the left-hand + expands actual departures in place; − collapses.
3. Expand a departure, then tap a subsequent stop. Verify the next departure
   board uses the scheduled arrival as its starting time. Back should return
   to the same previous results and expanded entries.
4. Mark and unmark a departure; verify it moves into or out of the gold
   bookmarked group, without changing endpoint flags.
5. Drag the green and red flags onto different stop results. Verify Start
   and Stop assignments, gold highlight, pin-to-top, and map endpoints.
   Repeat with long-press. Tap an unassigned row bookmark to assign the
   selected endpoint, and tap an assigned flag to remove it.
6. Swipe left across the direction controls for Board controls and right to
   return; also test both tab buttons. Check expanded rows, bookmarks and
   results scroll are retained. Resize/collapse/restore the handle.
7. Change the board date, ±2-hour window, route search, direction, transport
   types, nearby subway, highlighted-only and timetable fallback options.
   Verify open stop timetables reflect the new settings.
8. Use an expanded stop's Show on Map and Web Schedules actions. Test Back
   from a map opened by an onward board and confirm the previous stack returns.
9. Test address search with and without a network connection. Confirm that
   addresses accept endpoint flags but do not show transit departures.
10. With GPS permission and an accurate location fix, test a direction tile,
    GPS dots on bookmarked departures, and Follow current location. Test
    permission denial and no imported data gracefully.
11. Tap Journey to return to the saved/current journey view; test Clear
    Start and Stop and reopening the planner.

## Verification in preparation environment

- Java 17 source syntax parse: all Java source files.
- Archive integrity and release metadata: checked before delivery.
- Android SDK, Gradle dependency resolution, device compilation/installation
  and touchscreen tests: not performed. The checklist above is still pending.

## v0.71.46 follow-up checklist

The Web Schedules and full-width Show on Map controls were removed in v0.71.46.
Repeat step 8 using the new folded-map glyph immediately to the left of the
result bookmark. Verify that:

- All mapped stop/address rows, saved Journey endpoints and departure rows
  expose the same icon; PDF-only rows without coordinates have a disabled icon.
- A departure icon centers its actual boarding platform, even if that platform
  differs from the parent search result. Subsequent-stop icons center that stop.
- Map and bookmark are independently tappable. A map tap must not bookmark or
  expand/collapse a row. On narrow screens the two icons remain paired.
- The board heading also has a compact map icon for an empty timetable.
- Back from the map restores the original dialog/board stack, expanded rows and
  scroll position; an already-active Explore/Finder mode remains active.
- Provider websites remain available in Transit Data & Backup settings.

## v0.71.47 follow-up

- Build the project to confirm that the obsolete openSchedule(String, String)
  references are gone from the Journey timeline.
- Open a charted Journey map and test the shared map icon for each timeline
  stop. It selects the existing map marker and remains disabled where no
  coordinates are available.
- Confirm that no Web Schedules buttons remain in result or timeline rows.

## v0.71.48 — Unified screen follow-up

1. Tap New Journey from the current journey summary; verify only the shared
   Board appears, with Journey controls initially and nearby results.
2. Open a station from a map or an onward stop. Verify both control pages and
   compact flags appear; the station initially uses Board controls and the
   onward board starts at its previous service arrival time.
3. Swipe left/right over buttons, blank space and text fields, including the
   time-window button. Check that a horizontal swipe changes controls without
   activating the pressed button. Test vertical scrolling and the time-window
   vertical gesture. Verify tab taps and collapsed controls.
4. In a station board, swipe to Journey controls; type a stop or address.
   Expand the results and return using Back or Board stop. Verify the station's
   arrival window, route filter, expanded departures and prior scroll return.
5. Drag either flag directly onto a departure, subsequent stop and station
   heading. Verify each uses the exact stop as the endpoint and that departure
   bookmark taps remain separate. Confirm pinned search results and map markers.
6. Tap an onward stop, Back to the previous board, then use map icons and
   return from map previews. Verify the stack, live/Explore context, and the
   prior result state. Check that Follow current location is off on leaving a
   board and can be re-enabled intentionally through Filters.
7. Repeat the previous release's regression checks on folded and unfolded
   screens. Confirm the GPL license, GTFS data/backup behavior and provider
   links under Transit Data & Backup are unchanged.

Full Android compilation, installation and these device interactions remain
pending; the workspace does not include the Android SDK.

## v0.71.49 — Smooth swipe controls

These checks supersede the visible-tab instructions above.

1. Open New Journey and an onward station board. The top-left Back arrow and
   the Journey/Board tab row should be absent; the title, close icon and
   station map/bookmark actions should remain.
2. Slowly drag left over the controls. Both pages should move side by side
   with the finger, and the next page should progressively enter view. Release
   and check the gentle snap. Swipe right to return. Test short/cancelled
   drags, rapid reversals, starts over buttons and blank space, and paused
   drags at halfway. No underlying control should be triggered by a swipe.
3. Test vertical control scrolling and the time-window vertical shortcut,
   text field editing, taps, the resizable handle and collapsed state.
4. Scroll and expand results, set filters and endpoint flags, then swipe
   several times. Verify the result position, selections and expanded rows
   remain intact. Rotate/fold/unfold and confirm the selected controls fit.
5. Use Android Back to return to the previous board or search context and
   the top-right close action to exit. Test TalkBack scroll-left/right
   accessibility actions to switch control pages.

Java syntax and ZIP integrity checks are performed before delivery. Full
Android compilation, accessibility and touchscreen/animation testing remain
pending.

## v0.71.50 — Toggleable compass filters

The pure Java filter checks can run independently of the Android SDK:

```bash
mkdir -p /tmp/compass-test
javac -source 17 -target 17 -d /tmp/compass-test \
  app/src/main/java/org/transitexplorer/veilocity/CompassFilter.java \
  tests/CompassFilterTest.java
java -cp /tmp/compass-test org.transitexplorer.veilocity.CompassFilterTest
```

The 169 checks cover each cardinal direction, all 16 direction combinations,
unknown/pending data, labels, switching directions, and toggling off.

Device checklist:

1. Open New Journey and select East. The button becomes gold and only
   matching transit-stop rows display, including multi-direction stops
   whose inferred mask includes East. No stop should expand or be added
   automatically. Tap East again and verify all results return.
2. Repeat for North, South and West; switch directly between two active
   filters. Check that the Board controls' direction selector agrees.
3. Expand and bookmark stops and departures, set Start/Stop, then choose a
   different direction and clear it. Nonmatching transit rows should hide
   temporarily without removing the underlying bookmark or expanded state.
4. Open a station board and swipe to Journey controls. Filter its
   departures, toggle the direction off and verify all departures return.
   Repeat within expanded nearby/typed search results.
5. Test an unmatched direction, rapid toggles while stop directions are
   being calculated, typed stop search and address search. Unknown
   directions do not match cardinal filters; endpoint-only addresses remain
   available regardless of the direction.
6. Confirm that normal swipe controls, maps, time window, filters,
   GPS follow and Android Back still work on folded and unfolded screens.

JVM filter checks and Java syntax/ZIP validation passed in preparation.
Android compilation, GTFS device behavior and touchscreen tests remain
pending.

## v0.71.51 — Compass highlight and collapse

The pure Java regression checks now total 194, including whether a
direction transition clears the current compass filter.

1. Tap each compass button. Verify only the selected tile is gold with
   dark digital text; other tiles retain the dark background. Check both
   folded and unfolded layouts, including a board opened with a direction
   already selected.
2. Expand a matching stop and a departure within it. Tap the selected
   compass a second time. The tile should return to its normal color,
   all directions should be visible, and all stop/departure expansion
   controls should show +. Reopen a stop to confirm old nested
   expansions do not return. Verify saved bookmarks and endpoints remain.
3. Repeat in a station departure board with multiple expanded trips.
   Deselect the active compass, and also test choosing All via Board
   controls. Confirm immediate collapse and continued collapse after the
   timetable refresh finishes, even while stop details are loading.
4. Switch directly from one selected cardinal direction to a different
   one: only one tile is highlighted and the previous expansion state
   is retained. Clear the direction to collapse all results.
5. Verify swipe controls, map icons, search filters, date/time window and
   native Back navigation still work.

JVM filter checks, Java syntax and ZIP integrity passed. Android
compilation and visual/touchscreen verification remain outstanding.

## v0.71.52 — Three bookmark flags

1. Open New Journey, a map-selected station, and an onward station board.
   The compact flags should appear in green, gold, red order. The gold
   artwork/color should match the existing marked-departure icon.
2. Select gold and tap a scheduled departure: its bookmark should toggle
   and the marked result should enter the existing bookmarked group.
   Verify a row tap in gold mode marks rather than expands, and that +
   still expands and collapses subsequent stops. Map and bookmark icons
   must remain independent.
3. Drag gold onto an unmarked departure header (both wide and compact
   layouts). Verify highlight on the target and the existing gold
   bookmark result after drop. Repeat the drop: the result should remain
   marked. The ordinary row bookmark tap must still remove it.
4. Drag gold over a stop or address result, station title, or subsequent
   stop: no Start/Stop assignment should occur. In gold mode an
   unassigned transit-stop bookmark should open its departures, while an
   address requires selection of Start or Stop.
5. Select green or red and tap/drag endpoint flags as before. Confirm
   that this exits gold mode, endpoints retain their colors and unrelated
   departure marks persist. Follow a bookmarked departure to verify the
   existing journey-leg charting and direct-destination behavior.
6. Recheck direction filters, clearing and collapsing results, smooth
   control-page swiping, narrow-screen layout, GPS, maps, and native Back.

The Java 17 syntax and archive checks are performed before release; the
Android build and actual drag/drop, visual and touchscreen checks remain
pending.

## v0.71.53 — Nested departure bookmark indicators

Pure Java regression checks:

```bash
mkdir -p /tmp/stacked-tests
javac -source 17 -target 17 -d /tmp/stacked-tests \
  app/src/main/java/org/transitexplorer/veilocity/CompassFilter.java \
  app/src/main/java/org/transitexplorer/veilocity/DepartureBookmarkKey.java \
  tests/CompassFilterTest.java tests/DepartureBookmarkKeyTest.java
java -cp /tmp/stacked-tests org.transitexplorer.veilocity.CompassFilterTest
java -cp /tmp/stacked-tests org.transitexplorer.veilocity.DepartureBookmarkKeyTest
```

1. Open New Journey with GTFS data and select yellow. Verify parent transit
   stops display a grey stacked icon to the right of the map action instead
   of the inactive endpoint bookmark. Tap it to expand the stop without
   marking the stop. Existing green/red endpoint flags remain visible.
2. Within the expanded stop, mark a departure with its regular single
   bookmark or gold drag. The parent stack should turn gold. Mark another
   departure, unmark one, then unmark the last: the stack stays gold until
   its final associated departure mark is removed.
3. Collapse and reopen a bookmarked stop; close the board and reopen it.
   Verify the background lookup restores the gold stack without requiring
   expansion. Test a grouped station platform and nearby subway setting.
   Saved marks outside the current filters may still make the stack gold.
4. Select green or red again: the ordinary endpoint bookmark returns.
   Test address and PDF-only results, for which no nested GTFS departure
   stack should appear; assigned endpoint flags remain intact.
5. In the direct station board header, yellow mode suppresses only the
   inactive endpoint icon because departures are already visible.
6. Test folded/unfolded layouts, changes of compass and other filters,
   map actions, direct departure drag/drop, and navigation. Verify stack
   changes do not move or reorder parent stop results.

194 compass and 17 bookmark-key JVM checks, Java syntax and archive
integrity passed in preparation. Android compilation, timetable lookup
with the installed GTFS feeds, and visual/touchscreen testing remain
outstanding.

## v0.71.54 — Clear all bookmarks

1. Open New Journey and an onward station board on folded and unfolded
   displays. Verify four compact controls in order: green, gold, red,
   crossed-bookmark icon. The fourth glyph should be visibly drawn.
2. Assign Start and Stop, mark several departures, and chart a leg.
   Save a named copy of the journey. Tap the crossed bookmark and cancel;
   verify no state changes. Tap again and confirm.
3. Verify Start/Stop map markers, active charted legs, gold marks and
   gold stacked indicators are cleared. Previously marked departures
   should appear in their normal unmarked group and previously pinned
   endpoints should return to ordinary results if still in the search.
4. Use Back to return to earlier boards and check the same cleared state.
   Verify the icon also works when a time/direction or route filter is
   active, without changing that filter. Highlighted-only may show no
   departures until disabled.
5. Reload the saved named journey: the prior saved snapshot should still
   include its original endpoints, bookmarks and chart. Verify GTFS feeds
   and data backup settings are unchanged. Test the empty-state clear
   operation and confirm the existing gold-only Clear highlights option
   remains available.

211 JVM regression checks, Java syntax, ZIP integrity and scoped storage
checks passed in preparation. Android build and visual/touchscreen
testing remain outstanding.

## v0.71.55 — Compact Journey route icon

1. Open New Journey and an onward station board. Verify toolbar order:
   Start, Departure, Stop, Clear all, Journey route map. Confirm the
   green/red waypoints and angled gold route line are visible on the map.
2. Swipe between Journey and Board controls and collapse/restore the
   handle. The Journey route icon should remain available. Confirm the
   old large Journey button no longer occupies the upper control region.
3. Tap the route icon; the existing leave-board confirmation and current
   Journey summary should open as before. Cancel once and verify no
   result, bookmark or navigation-state changes. Verify an ordinary
   individual result-map icon still opens that result's map preview.
4. Test Search address and Nearby stops/Board stop on folded and
   unfolded screens. Ensure the five compact actions do not clip.

The existing 211 JVM logic checks, Java syntax, vector XML structure and
ZIP checks passed. Android compilation, icon appearance and touchscreen
testing remain outstanding.

## v0.71.56 — Simplified Board controls

1. Swipe to Board controls on New Journey and station boards. Verify the
   redundant Direction menu is absent and Filters occupies the full row.
2. Swipe to Journey controls, tap East, and return to Board controls.
   Verify the East filter remains active in the results. Swipe back and
   tap East again; confirm all directions return and expanded rows collapse.
3. Test North, South and West in the same way. The time/date controls,
   route search, transport buttons, Filters, reset text size, and five
   toolbar icons should work as before. Earlier references to the removed
   Direction menu in this checklist are superseded by the compass buttons.

JVM regression checks, Java syntax and ZIP integrity passed. Android
compilation and touchscreen/visual testing remain outstanding.

## v0.71.57 — Inline address search

1. On the root board and a station board, verify that the magnifier is at
   the right of the search field and no separate Search address button
   remains. Check folded and unfolded widths.
2. Type a known transit stop and verify that matching imported stops
   continue to appear automatically. Enter an address or place name and
   tap the magnifier; verify that address results appear and the keyboard
   closes.
3. Repeat with the software keyboard Search action, physical Enter and
   number-pad Enter. Verify that each press launches one lookup and that
   holding Enter does not issue repeated lookups. Edit a query during an
   outstanding lookup; verify that stale address results do not replace
   the new search.
4. On a station board, verify that Nearby stops/Board stop retains its
   original behaviour and occupies the full row. Check compass selection,
   horizontal control swipes and the bookmark toolbar.

All 211 existing JVM logic checks and Java 17 syntax parsing passed.
Android compilation and touchscreen/keyboard testing remain outstanding.

## v0.71.58 — Three-flag bookmark repair

1. Search a nearby stop and select the green flag. Tap the stop's outline
   bookmark; verify the Start is set, the row pins to BOOKMARKED RESULTS,
   and the bookmark becomes green. Select red and repeat for Stop.
2. Select an address using the inline magnifier or keyboard and bookmark
   it as Start or Stop. Switch flags while retaining the address result.
   Confirm the other endpoint can be assigned without first clearing the
   existing one, and that each filled endpoint icon can remove its role.
3. Expand a transit stop and choose green. Tap a scheduled departure's
   bookmark, verifying Start uses that exact boarding stop (including
   departures from nearby grouped platforms). Repeat in red; neither
   operation should toggle a yellow departure mark. Tap an already
   selected endpoint in that mode to remove it.
4. Switch to yellow without reloading the board. Bookmark a scheduled
   departure; verify it moves into BOOKMARKED DEPARTURES. Switch to green
   and red; verify the correct icon and that the yellow mark remains
   independent. Switch back to yellow and remove the saved departure.
5. Expand a departure. In green/red modes tap an endpoint icon on a
   subsequent stop; verify the selected stop, not the boarding stop, is
   assigned. The map and chevron/navigation still work. In yellow mode
   the subsequent-stop endpoint icons are hidden and trip bookmarks remain
   on departure rows.
6. Drag each flag onto the first or second line of folded-screen departure
   rows. Green/red assign the boarding stop; yellow saves the departure.
   Drop onto a subsequent stop to assign that stop. Drag green/red onto
   ordinary stop and address results. Confirm map icons, expansion,
   bookmarks, compass filters and swipe controls still work when unfolded.
7. Test the shared station-title bookmark and direct station departures,
   then clear all using the existing confirmation. Confirm both endpoints
   and gold departure bookmarks clear. Verify named saved journeys remain.

823 JVM checks (including 612 new bookmark-role checks) and Java 17 syntax
parsing passed. Android compilation, rendering and touchscreen testing
remain outstanding.

## v0.71.59 — Quiet search results

1. Type a place or address that does not match imported transit stops.
   Wait for the automatic stop lookup to complete. The results area
   should be quiet, without a premature no-matching message or blank
   heading. Any pinned endpoints remain available.
2. Tap the magnifier or press keyboard Search/Enter. Verify the address
   lookup status and returned addresses, or genuine no-address-match
   feedback. Confirm matching transit stops still appear as you type.
3. Repeat with a compass filter selected, and use Nearby stops/Board stop
   to return to station departures. The departure header must be visible.
4. Verify the legacy inline stop picker also leaves an empty results list
   instead of displaying a non-result placeholder row.

All 823 JVM logic checks and Java 17 syntax parsing passed. Android
compilation and touchscreen testing remain outstanding.

## v0.71.60 — Address search prompt

1. Type a non-empty place name with no local stop matches. Verify the
   message “No matching transit stops found. Try search” has the same
   magnifying-glass icon immediately after it. On folded screens the
   text can wrap, with the icon staying alongside the final word.
2. Tap the icon or the message. The existing address lookup must begin,
   hide the keyboard and replace the prompt with genuine search feedback.
   Repeat using the field icon and keyboard Search/Enter.
3. Edit or clear the query while the prompt is displayed. The old prompt
   disappears immediately; matching stops return as usual. A blank nearby
   search must not suggest an address lookup.
4. Check station departure headings after returning via Board stop,
   and check compass filters and the three bookmark modes.

This replaces the deliberately silent typed-search empty state in v0.71.59.
The legacy inline picker remains quiet.

All 823 existing JVM checks and Java 17 syntax parsing passed. Android
compilation and touchscreen/visual testing remain outstanding.

## v0.71.61 — Journey endpoint styling

1. Set Start and Stop, including a long address, and open Current Journey.
   Verify both cards have visible left/right and top/bottom padding.
   The upper START/STOP label is distinct from the larger location name.
2. Confirm green Start and red Stop borders and bookmark icons; departure
   rows retain their gold bookmarks. Verify long addresses wrap rather
   than clipping or colliding with the map/bookmark icons on folded screens.
3. Tap each location to open the existing nearby board; tap its map icon
   to preview the same endpoint. Select the corresponding bookmark to
   remove only that endpoint using the existing behaviour.
4. Check expanded legs, map resizing, and saved-journey navigation on
   both narrow and wide screens. The v0.71.60 search prompt is unchanged.

All 823 existing JVM checks and Java 17 syntax parsing passed. Android
compilation and touchscreen/visual testing remain outstanding.

## v0.71.62 — Refined Journey cards and subtitle

1. Check the installed app version in Android App info or Diagnostics:
   this build is 0.71.62 (version code 334). Rebuild/install the updated
   source if the older single-line START/STOP cards with gold bookmarks
   are still present.
2. Set Start and Stop with no legs and open Current Journey. The two cards
   must have separate labels, visible space between them, inset text,
   subtle matching green/red backgrounds and coloured bookmark icons.
   Repeat with a long address and expanded legs on both screen widths.
3. Load a named saved journey. Its name should appear when the selected
   endpoints match the saved snapshot. Change either endpoint and open
   Journey again; the subtitle must describe the current selection.
4. Clear one or both endpoints and check the subtitle and corresponding
   cards. Verify the saved journey name and content are unchanged and
   loading that saved journey restores its original subtitle/endpoints.
5. Verify map preview and endpoint removal/navigation continue to work.

All 836 JVM logic checks (13 new subtitle checks) and Java 17 syntax
parsing passed. Android compilation and visual/touchscreen testing remain
outstanding.

## v0.71.63 — Installed build verification

1. Follow docs/BUILD_VERIFICATION.md. Confirm Android App info and the
   Journey header report 0.71.63. Diagnostics must report the same version.
2. Confirm the v0.71.62 endpoint styling and current journey subtitle on
   wide and narrow screens; no other journey behaviour should change.
3. Ensure all existing bookmarks, saved journeys and feed data are still
   present after an in-place update using the same signing key.

All 836 existing JVM logic checks and Java 17 syntax parsing passed.
Android compilation and device testing remain outstanding.

## v0.71.64 — Single control panel

This supersedes earlier horizontal swipe/page-switching tests.

1. Open Departure Board from New Journey and from a station. Verify
   all compass, date/refresh, time-window, transport and filter controls
   are in one panel, not hidden on a second page. Swipe horizontally
   across the controls; no page should move or switch.
2. On an unfolded screen, verify all four compass buttons fit on a
   single row with full names. On a folded/narrow screen, confirm compact
   arrow-and-letter labels remain legible and tappable. Select a direction
   and tap it again to restore all directions and collapse expansions.
3. Verify train/subway/bus toggles and Filters fit on the same row.
   Test date, refresh, +/-2h and direct time selection, plus the existing
   vertical two-hour shortcut. Board text size reset is no longer shown;
   pinch-to-scale still works in results.
4. Verify both search fields are together at the bottom, route search
   first and stop/address search last. Type a route or subsequent stop
   to filter departures, and type a station or address in the second
   field to search stops. Press its magnifier/keyboard Search or the
   actionable no-stop-match prompt for address lookup.
5. On station boards, Nearby stops/Board stop must continue to toggle
   the existing result contexts. Confirm saved endpoints, gold marks,
   nested stop expansion, map actions, and clear-all/Journey still work.
6. Test the control handle: collapse, restore, drag to resize, and
   vertically scroll the controls if space is restricted by a keyboard,
   landscape or smaller viewport. The results scroll independently.
7. Check that Android App info and the Journey header report v0.71.64.

All 848 JVM logic checks (12 new responsive-layout checks) and Java 17
syntax parsing passed. Android compilation and visual/touchscreen testing
remain outstanding.

## v0.71.65 — Signed APK verification

1. Confirm the new source archive contains no APKs, AABs, generated release
   metadata or exported baseline profiles.
2. Follow docs/BUILD_VERIFICATION.md to create a new signed APK with the
   existing signing key in a fresh output directory.
3. Run tools/verify_apk.py on the signed APK. It must report the correct
   package ID, version 0.71.65 and version code 337 before making a
   version-named copy. Verify an older APK (e.g. v0.71.60) is rejected.
4. Install the verified APK in place and confirm the running version in
   Android App info and Journey. Verify the single panel, searches and
   existing endpoints/bookmarks remain unchanged.

848 existing JVM checks, seven new APK-verifier unit tests (mocked SDK
output), Java syntax and archive integrity were checked. Android
compilation and actual APK/device verification remain outstanding.

## v0.71.66 — Single search field

This supersedes the two-search-field check in v0.71.64 above.

1. From New Journey and a station departure board, confirm only the
   stop/station/address search appears below the control buttons. No
   separate route/destination/subsequent-stop field or empty row remains.
2. Type a stop name and confirm automatic local stop matches. Enter an
   address or business name and submit with the magnifier, Search/Enter
   or the actionable address-search retry. Confirm results still appear.
3. Confirm endpoint-aware hints, Nearby stops/Board stop, compass toggles,
   transport/board filters, date/time, refresh and bookmark modes work
   independently of the retained search.
4. Test collapse, resizing and result scrolling in portrait and landscape.
   Verify signed APK metadata: version 0.71.66, version code 338.

Android compilation and visual/touchscreen testing remain outstanding.

## v0.71.70 — Transport mode consistency

1. Near a GO and DRT corridor, disable local bus/streetcar. GO bus/rail
   results remain only when the GO/rail icon is enabled; DRT-only results
   disappear. Re-enable local bus/streetcar and verify they return.
2. Repeat with typed stop search, with subway-only and with all three
   main icons off. The All Transport checkbox retains its existing
   unknown-mode setting; known services must not leak through.
3. Test a mixed-mode GTFS stop and parent station with rail or subway
   and bus child platforms. Any enabled actual service is sufficient.
   An unrelated nearby stop does not confer its mode on a local stop.
4. Confirm filtering occurs before the 20-nearby/100-typed limits so
   excluded stops do not block eligible stops. Toggle rapidly while a
   search is in progress and confirm stale results cannot return.
5. Expand stops and departures, switch transport modes and verify
   incompatible results and stale departure rows disappear. Verify
   matching departure/platform counts, direction and time filters.
6. Save green/red endpoints and gold departures, then hide their
   service mode. Verify all bookmarks are retained and reappear when
   their mode is enabled. Explicit addresses remain selectable.
7. Verify Android Settings reports v0.71.70, version code 342.

The new JVM policy and synthetic SQLite query tests do not substitute for
Android compilation or on-device GTFS filtering/performance checks.

## v0.71.71 — Return confirmation
1. Open Departure Board from Journey. Close using X (and separately the
   Android back gesture from the root board). Confirm the title is Return,
   with CANCEL and RETURN actions. Cancel must leave the board untouched;
   Return must restore Journey.
2. Open Departure Board from the map. Repeat: the same Return confirmation
   must appear, but Return must restore the map, not Journey.
3. The Journey toolbar action should continue to return to Journey.
   Subsequent-stop back navigation and search restoration remain unchanged.
4. Confirm the actual exit-app and clear-bookmarks confirmations still
   identify their distinct actions. Verify Settings reports 0.71.71 (343).

## v0.71.72 — Compact Return dialogue
1. Open a Return confirmation on a phone and unfolded tablet. At normal
   font size, the panel should be approximately 256 dp wide with a centred
   title and matching button widths, without the previous empty space.
2. Test increased system font size and narrower windows. The dialogue must
   stay within screen margins and expand or stack buttons where needed.
3. Confirm the gold outline, dimming, Cancel and Return destinations are
   unchanged. Other confirmations must retain their previous presentation.
4. Verify Settings reports 0.71.72 (344).

## v0.71.73 — Shared transport artwork
1. Compare GO rail and GO bus departures with the GO Bus / Rail button;
   both use its glyph. Compare subway and local bus/streetcar departures
   with their corresponding buttons. The row artwork is scaled for its
   available space; labels, actual-mode accessibility and colors remain clear.
2. Repeat across nearby stop expansions, standalone and subsequent-stop
   boards, and gold bookmarked departures in both portrait and unfolded
   layouts. The unknown route glyph is a question mark.
3. Compare Current Journey leg headings and the journey-map timeline.
   Expanding/collapsing a leg must preserve its inline glyph; map and
   bookmark actions must continue working.
4. Toggle all transport categories and verify the same stops/departures as
   before. Map marker and finder artwork remains untouched. Settings must
   report v0.71.73 (345).

## v0.71.74 — Centred board transport icons
1. On a wide board, compare local bus, subway and GO bus/rail rows. Each
   vehicle glyph should be centred between the right-aligned departure
   time and the green operator/route badge, with neither side touching.
2. Repeat in the compact board, including resizing/rotation and pinched
   text size. Icon artwork must remain intact and spacing symmetric.
3. Check nearby-stop expansions, bookmarked departures and subsequent
   station boards; all use the shared renderer. Verify estimated times,
   expansions, route text, filters, map and bookmark actions still work.
4. Settings must report 0.71.74 (346).


## v0.71.75 — Unified screen colours
1. Compare the map title and emblem, Departure Board title, station-specific
   digital heading and Journey title: all use #E6DDA3. The typography and
   original emblem artwork remain intact.
2. Check the main map, board, and Journey outer borders. All retain the
   existing #E5B52C gold colour and their existing widths and corner radii.
3. Check selected filters, green/yellow/red flags, GPS indicators, digital
   result rows, and map pins: these functional colours must not change.
4. Repeat with the phone folded and unfolded. Settings reports 0.71.75 (347).

## v0.71.76 — Clear Journey label
1. Open Journey. The footer button is labelled Clear.
2. Tap Clear and verify the existing confirmation and cancel/clear paths.
   Saved journeys remain accessible. Settings reports 0.71.76 (348).

## v0.71.77 — Compact Journey actions
1. Journey shows New, Save, Load and Clear without redundant wording.
2. New opens the unified departure board, Save opens journey naming, and Load opens saved journeys. Their existing dismissal and cancellation paths remain unchanged.
3. Settings reports 0.71.77 (349).

## v0.71.78 — Expressive headings and matching launcher icon
1. Journey uses uppercase handwritten JOURNEY, and the nearby/search board
   uses uppercase DEPARTURE BOARD in Oxanium SemiBold. CURRENT JOURNEY retains
   the previous readable subheading typeface.
2. Open a station board and inspect expanded results; stop headings and
   departure typography retain the existing digital presentation. Repeat in
   narrow and unfolded layouts; long headings may wrap without clipping.
3. Install the signed APK and inspect the ordinary launcher icon, app drawer
   and app details. The existing logo should use #E6DDA3, matching the
   header emblem. The adaptive background and original silhouette remain
   unchanged. Android themed icons still use the system-selected colour.
4. Verify the icon after a launcher cache refresh if the old icon persists.
   Settings reports 0.71.78 (350).

## v0.71.79 — Matching map control colours
1. On the main map, compare coffee, settings, Explore and the inactive plus
   with the title and app emblem; their foregrounds use #E6DDA3.
2. Open the map from a board; its map-return glyph uses the same colour.
3. Toggle Explore and Finder; the existing selected treatments and original
   gold outlines remain intact, and inactive controls return to cream.
4. Verify the ordinary launcher icon and screen headings are unchanged.
   Settings reports 0.71.79 (351).

## v0.71.80 — Clean Journey heading
1. Open Journey with and without active endpoints/legs. The CURRENT JOURNEY subheading is absent, with no empty placeholder.
2. Confirm map resizing, fullscreen, GPS status, journey list and controls remain intact. Settings reports 0.71.80 (352).

## v0.71.81 — Dot-matrix board heading
1. Open the nearby departure board. DEPARTURE BOARD uses the same cream-gold dot-matrix lettering and size as the station-specific board title.
2. Check narrow and unfolded layouts, wrapping if necessary; confirm JOURNEY retains its handwritten heading and controls/results remain unchanged. Settings reports 0.71.81 (353).

## v0.71.82 — Red maple leaf logo
1. The main header emblem has a red maple leaf and otherwise retains the
   same cream-gold lettering, trains, skyline and silhouette.
2. Install the signed APK and inspect its ordinary adaptive and app-info
   icons. The leaf is red, the artwork is cream-gold, and the dark background
   is unchanged. System-themed launcher icons remain monochrome.
3. Confirm the titles, borders, navigation, filters and result icons are
   unchanged. Settings reports 0.71.82 (354).

## v0.71.83 — Aligned main map captions
1. Above and below the main map, the hint and GPS status start at the tangent of the rounded corner; both use the same 20 dp inset.
2. Enter Explore and toggle GPS, checking long status messages wrap within the available width. Vertical padding and the map itself are unchanged.
3. Repeat folded/unfolded. Settings reports 0.71.83 (355).

## v0.71.84 — Compass control order
1. Open the unified board on folded and unfolded displays. From left to right, buttons show West, North, South, East (or W, N, S, E).
2. Tap each direction and verify the corresponding subset and selected highlight; tap it again to restore all directions and collapse expanded rows.
3. Repeat on a station board. Settings reports 0.71.84 (356).

## v0.71.85 — Original compass order
1. On both compact and wide boards verify North, South, West, East, in that order.
2. Confirm direction filters, selection highlights and clearing behave as before; other recent refinements remain present. Settings reports 0.71.85 (357).

## v0.71.86 — GO double-decker bus artwork
1. Open the GO departures at Kingston Rd. @ Fairport Rd. Routes 92 and 94 show the new right-facing double-decker bus icon in cream-gold, centred in the existing icon column. Confirm both folded and unfolded layouts.
2. Open GO rail departures and compare: train glyph unchanged. Subway and local bus/streetcar glyphs remain unchanged.
3. Toggle the first transport selector independently: GO bus and GO rail still appear together; local-only and subway-only results are excluded unless enabled. With all three selectors off, known GO service is excluded.
4. Expand nearby stops and bookmark a GO bus departure; check the board row, Journey leg label and journey-map timeline share the new icon.
5. Confirm refreshed rows and reopened boards retain the same icons and existing data/filter behaviour. Settings reports 0.71.86 (358).

## v0.71.87 — Combined GO filter artwork
1. Open Departure Board in folded and unfolded layouts. First filter shows train | double-decker bus, centred together in the existing button. Confirm both are legible and neither clips, including in narrow multi-window mode.
2. Tap either side of the compound icon: both GO service types toggle together. Both symbols retain the same selected/unselected colours. Subway and local bus/streetcar controls are unchanged.
3. Open a GO bus and GO rail departure and Journey leg: individual vehicle artwork remains distinct, never the combined mark. Stop results remain uncluttered.
4. Settings reports 0.71.87 (359).

## v0.71.88 — Toast-free feedback
1. On both phone and unfolded foldable layouts, bookmark and unbookmark Start, Stop and individual departures; clear bookmarks or the active journey after confirming. Check that state changes remain visible and no app toast appears.
2. Open an estimated departure and Journey leg. Confirm that estimated times and the verify-timetable warning remain visible without a toast.
3. Open a stop on the map and exercise the GPS acquisition/fallback flow. Confirm that existing status and failure guidance remain visible. If satellite imagery is unavailable, confirm street-map fallback without any automatic pop-up.
4. Exercise journey save/rename, diagnostics export, real-time snapshot import, and invalid input. Successful routine actions should be silent; genuine failures must provide actionable feedback, and invalid coordinates should retain focus in the original dialog.
5. Confirm that snapshot status identifies stored files as not used for live predictions. Check that existing backup/restore and destructive-action confirmations are unaffected.
6. Settings reports 0.71.88 (360). Android-generated system notifications, permissions, clipboard UI and accessibility feedback are managed by Android and are not suppressed.
