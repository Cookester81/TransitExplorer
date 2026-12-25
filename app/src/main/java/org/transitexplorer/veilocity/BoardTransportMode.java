package org.transitexplorer.veilocity;

import java.util.Collection;

/** Shared route-category policy for stop discovery and scheduled departures. */
final class BoardTransportMode {
    private BoardTransportMode() {}
    static final int PENDING=-1, RAIL=1, SUBWAY=2, BUS=4, UNKNOWN=8;

    // A physical stop belongs to trips actually calling there, not nearby
    // stops of different modes. A GTFS parent station can inherit its platforms.
    static final String STOP_ROUTES_SQL=
        "SELECT DISTINCT r.e,r.b FROM data s INDEXED BY stoplookup "+
        "JOIN data t INDEXED BY lookup ON t.kind='trips' AND t.feed=s.feed AND t.a=s.a "+
        "LEFT JOIN data r INDEXED BY lookup ON r.kind='routes' AND r.feed=t.feed AND r.a=t.b "+
        "WHERE s.kind='stop_times' AND s.feed=? AND s.b=?";
    static final String CHILD_STOPS_SQL=
        "SELECT a,b FROM data WHERE kind='stops' AND feed=? AND g=?";

    static int categoryBit(String category){
        if("Train".equals(category))return RAIL;
        if("Subway".equals(category))return SUBWAY;
        if("Bus".equals(category))return BUS;
        if("Unknown transport".equals(category))return UNKNOWN;
        return 0; // no existing selector for other recognized modes (e.g. Ferry)
    }
    static int routeBit(String type,String network,String route){
        return categoryBit(routeCategory(type,network,route));
    }
    static String routeCategory(String type,String network,String route){
        return discoveryCategory(modeName(type,network,route),network);
    }
    // Vehicle artwork is independent of filter membership. GO bus and rail
    // still share the Train filter bit, but must display different vehicle icons.
    static String routeGlyphCategory(String type,String network,String route){
        String mode=modeName(type,network,route);
        if("GO".equals(network)&&"Bus".equals(mode))return "GO Bus";
        String category=discoveryCategory(mode,network);
        return categoryBit(category)==0?"Unknown transport":category;
    }
    static String categoryLabel(String category){
        if("Train".equals(category))return "GO Bus / Rail";
        if("Bus".equals(category))return "Bus / Streetcar";
        return category;
    }
    static String routeDescription(String type,String network,String route){
        String mode=modeName(type,network,route);
        String category=routeCategory(type,network,route);
        String vehicle="GO".equals(network)&&"Bus".equals(mode)?"GO Bus":mode;
        return category.equals(mode)?vehicle:vehicle+"; "+categoryLabel(category)+" filter";
    }
    static int selectedMask(Collection<String> modes){
        int mask=0;
        for(String mode:modes)mask|=categoryBit(mode);
        return mask;
    }
    static boolean matches(int selected,int stopModes){
        return stopModes!=PENDING&&(selected&stopModes)!=0;
    }
    static boolean visible(String network,int selected,int stopModes){
        if("ADDRESS".equals(network))return true;
        if("PDF".equals(network))return matches(selected,RAIL);
        return matches(selected,stopModes);
    }

    static String modeName(String type,String network,String route){String t=type==null?"":type.trim();try{int n=Integer.parseInt(t);if(n==0||n>=900&&n<1000)return "Streetcar";if(n==1||n>=400&&n<500)return "Subway";if(n==2||n>=100&&n<200)return "Train";if(n==3||n>=700&&n<900||n>=200&&n<300)return "Bus";if(n==4||n>=1000&&n<1100)return "Ferry";}catch(Exception ignored){}String f=network==null?"":network.toUpperCase(java.util.Locale.ROOT),r=route==null?"":route.trim().toUpperCase(java.util.Locale.ROOT);if(f.equals("TTC")){if(r.matches("[1245]"))return "Subway";if(r.matches("5[0-9]{2}[A-Z]?"))return "Streetcar";return "Bus";}if(f.equals("GO")){if(r.matches("(LE|LW|KI|MI|RH|ST|BR)"))return "Train";if(r.matches("[0-9]+[A-Z]?"))return "Bus";}if(f.contains("UP"))return "Train";if(f.equals("YRT")||f.equals("DRT"))return "Bus";return "Unknown transport";}
    static String discoveryCategory(String mode,String net){if("Bus".equals(mode)&&"GO".equals(net))return "Train";if("Streetcar".equals(mode))return "Bus";return mode;}
}
