package org.transitexplorer.veilocity;

import java.util.List;
import java.util.Objects;

/** A reusable GTFS station board or service selection, not a dated departure or journey leg. */
final class DepartureFavourite {
    final String feed, stop, routeId, head, route, stopName;
    private final boolean stationBoard;

    DepartureFavourite(String feed, String stop, String routeId, String head,
                       String route, String stopName) {
        this(false,feed,stop,routeId,head,route,stopName);
    }

    private DepartureFavourite(boolean stationBoard,String feed,String stop,String routeId,
                               String head,String route,String stopName) {
        this.stationBoard=stationBoard;
        this.feed = nonNull(feed);
        this.stop = nonNull(stop);
        this.routeId = nonNull(routeId);
        this.head = nonNull(head);
        this.route = nonNull(route);
        this.stopName = nonNull(stopName);
    }

    static DepartureFavourite station(String feed,String stop,String stopName) {
        return new DepartureFavourite(true,feed,stop,"","","",stopName);
    }

    boolean isStation() { return stationBoard; }

    private static String nonNull(String value) { return value == null ? "" : value; }

    boolean valid() {
        return !feed.trim().isEmpty() && !stop.trim().isEmpty() &&
            !"ADDRESS".equals(feed) && !"PDF".equals(feed) &&
            (stationBoard || !routeId.trim().isEmpty());
    }

    String[] boardingStop() {
        return new String[]{feed, stop, stopName.trim().isEmpty() ? "Stop " + stop : stopName};
    }

    DepartureFavourite withStopName(String name) {
        return new DepartureFavourite(stationBoard,feed,stop,routeId,head,route,name);
    }

    // GTFS IDs are scoped to a feed. Keep opposite headsigns, branches
    // and individual boarding platforms distinct. Labels are metadata only.
    @Override public boolean equals(Object other) {
        if (!(other instanceof DepartureFavourite)) return false;
        DepartureFavourite item = (DepartureFavourite) other;
        return stationBoard==item.stationBoard && feed.equals(item.feed) && stop.equals(item.stop) &&
            routeId.equals(item.routeId) && head.equals(item.head);
    }

    @Override public int hashCode() { return Objects.hash(stationBoard,feed,stop,routeId,head); }

    static boolean toggle(List<DepartureFavourite> items, DepartureFavourite item) {
        if (!item.valid()) return false;
        if (items.remove(item)) return false;
        items.add(item);
        return true;
    }
}
