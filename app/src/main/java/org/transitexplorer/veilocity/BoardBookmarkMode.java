package org.transitexplorer.veilocity;

import java.util.Objects;

/** Separates journey endpoints from saved scheduled departures. */
final class BoardBookmarkMode {
    static final int DEPARTURE=7, STOP=8, START=9;

    private BoardBookmarkMode() {}

    static boolean isEndpoint(int role) {
        return role==START||role==STOP;
    }

    /** Once the origin exists, ordinary bookmarking charts departures. */
    static int defaultRole(boolean hasStart) {
        return hasStart?DEPARTURE:START;
    }

    static int activeRole(boolean departureMode,int endpoint) {
        return departureMode?DEPARTURE:isEndpoint(endpoint)?endpoint:START;
    }

    static boolean matches(String[] item,String[] endpoint) {
        return item!=null&&endpoint!=null&&item.length>=2&&endpoint.length>=2
                &&Objects.equals(item[0],endpoint[0])&&Objects.equals(item[1],endpoint[1]);
    }

    static boolean isSaved(int role,String[] item,String[] start,String[] stop,boolean departureSaved) {
        if(role==START)return matches(item,start);
        if(role==STOP)return matches(item,stop);
        return role==DEPARTURE&&departureSaved;
    }
}
