package org.transitexplorer.veilocity;

import java.util.Locale;

/** Shared compass labels and directional stop membership (not a GPS bearing to the stop). */
final class CompassFilter {
    static final int WEST=1, EAST=2, SOUTH=4, NORTH=8, UNKNOWN=0, PENDING=-1;
    static final String ALL="All";

    private CompassFilter() {}

    static int bit(String direction) {
        if(direction==null)return UNKNOWN;
        switch(direction){
            case "← W":return WEST;
            case "→ E":return EAST;
            case "↓ S":return SOUTH;
            case "↑ N":return NORTH;
            default:return UNKNOWN;
        }
    }

    static int namedMask(String name){
        if(name==null)return UNKNOWN;
        String value=name.toLowerCase(Locale.ROOT);
        if(value.contains("eastbound"))return EAST;
        if(value.contains("westbound"))return WEST;
        if(value.contains("northbound"))return NORTH;
        if(value.contains("southbound"))return SOUTH;
        return UNKNOWN;
    }

    static String label(int mask){
        switch(mask){
            case WEST:return "← W";
            case EAST:return "→ E";
            case SOUTH:return "↓ S";
            case NORTH:return "↑ N";
            case WEST|EAST:return "↔ E/W";
            case NORTH|SOUTH:return "↕ N/S";
            default:return "✥ MULTI";
        }
    }

    static String toggle(String current,String requested){
        return requested.equals(current)?ALL:requested;
    }

    static boolean cleared(String current,String next){
        return bit(current)!=UNKNOWN&&ALL.equals(next);
    }

    static boolean matches(String selected,int mask){
        int wanted=bit(selected);
        // Never treat an unclassified or unknown stop as matching every direction.
        return wanted==UNKNOWN||(mask>0&&(mask&wanted)!=0);
    }
}
