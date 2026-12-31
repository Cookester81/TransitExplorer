package org.transitexplorer.veilocity;

import java.util.*;
import java.util.regex.*;

/** Route-number discovery is separate from stop and address identity. */
final class RouteSearch {
    private RouteSearch() {}
    private static final Pattern NUMBER=Pattern.compile("^([0-9]{1,5}[A-Z]?)(?:\\s+(.+))?$",Pattern.CASE_INSENSITIVE);
    static final int COLOR=0xff245c49, TEXT=0xffc5efdc;
    static final String ROUTES_SQL="SELECT feed,a,b,c,e FROM data WHERE kind='routes' AND UPPER(TRIM(b)) LIKE ?";
    // Keep feed identity on every join. Group calls by headsign and stop;
    // retain arrival-only stops for destination matching, not boarding.
    static final String CALLS_SQL="SELECT t.e,p.a,p.b,p.c,p.e,MAX(CASE WHEN COALESCE(TRIM(s.g),'') IN ('','0') AND EXISTS(SELECT 1 FROM data u INDEXED BY lookup WHERE u.kind='stop_times' AND u.feed=s.feed AND u.a=s.a AND CAST(u.e AS INTEGER)>CAST(s.e AS INTEGER) AND u.b<>s.b AND COALESCE(TRIM(u.h),'') IN ('','0')) THEN 1 ELSE 0 END) "+
        "FROM data t INDEXED BY stoplookup CROSS JOIN data s INDEXED BY lookup "+
        "JOIN data p INDEXED BY lookup ON p.kind='stops' AND p.feed=s.feed AND p.a=s.b "+
        "WHERE t.kind='trips' AND t.feed=? AND t.b=? AND s.kind='stop_times' AND s.feed=t.feed AND s.a=t.a "+
        "GROUP BY t.e,p.a,p.b,p.c,p.e";
    static final class Query {
        final String number, qualifier;
        Query(String number,String qualifier){this.number=number;this.qualifier=qualifier;}
        boolean matchesNumber(String code){
            if(code==null)return false;
            String n=code.trim().toUpperCase(Locale.ROOT);
            return n.equals(number)||number.matches("[0-9]+")&&n.matches(Pattern.quote(number)+"[A-Z]");
        }
    }
    static Query parse(String text){
        Matcher m=NUMBER.matcher(text==null?"":text.trim());
        return m.matches()?new Query(m.group(1).toUpperCase(Locale.ROOT),m.group(2)==null?"":m.group(2).trim()):null;
    }
    private static String normalize(String value){
        return value==null?"":value.toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N}]+"," ").trim();
    }
    static boolean matches(String value,String term){
        String needle=normalize(term),haystack=normalize(value);
        if(needle.isEmpty())return true;
        for(String word:needle.split(" +"))if(!haystack.contains(word))return false;
        return true;
    }
    static final class Platform {
        final String[] stop; final double distance;
        Platform(String feed,String id,String name,double distance){stop=new String[]{feed,id,name};this.distance=distance;}
    }
    static List<Platform> nearby(Collection<Platform> platforms){
        ArrayList<Platform> sorted=new ArrayList<>();
        for(Platform p:platforms)if(Double.isFinite(p.distance))sorted.add(p);
        sorted.sort(Comparator.comparingDouble(p->p.distance));
        if(sorted.isEmpty())return sorted;
        // Prefer the walking area; otherwise show the nearest boarding
        // location explicitly rather than implying it is at the selected Start.
        double radius=sorted.get(0).distance<=JourneyConnections.WALK_RADIUS_METRES?JourneyConnections.WALK_RADIUS_METRES:Math.min(5000,sorted.get(0).distance+150);
        ArrayList<Platform> result=new ArrayList<>();
        for(Platform p:sorted)if(p.distance<=radius&&result.size()<8)result.add(p);
        if(result.isEmpty())result.add(sorted.get(0));
        return result;
    }
}
