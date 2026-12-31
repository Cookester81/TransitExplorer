package org.transitexplorer.veilocity;

import java.util.*;

/** Validates explicitly charted services, not the whole transit network. All times
 * are absolute GTFS service-date seconds, including times beyond 24:00. */
final class JourneyConnections {
    static final double WALK_RADIUS_METRES = 500;
    static final long MIN_TRANSFER_SECONDS = 300;

    static final class Stop {
        final String feed, id;
        final double[] position;
        Stop(String feed, String id, double[] position) {
            this.feed=feed; this.id=id; this.position=position;
        }
    }

    static final class Leg {
        final String key;
        final Stop from, to;
        final long departure, arrival;
        final boolean estimated;
        Leg(String key, Stop from, Stop to, long departure, long arrival, boolean estimated) {
            this.key=key; this.from=from; this.to=to;
            this.departure=departure; this.arrival=arrival; this.estimated=estimated;
        }
    }

    static final class Result {
        final List<Leg> connected = new ArrayList<>();
        final Map<String,String> alternatives = new LinkedHashMap<>();
        boolean complete, estimated;
        double finalDistance=Double.POSITIVE_INFINITY;
    }

    static boolean exact(Stop a, Stop b) {
        return a!=null && b!=null && a.id!=null && !a.id.isEmpty()
                && Objects.equals(a.feed,b.feed) && Objects.equals(a.id,b.id);
    }

    static boolean validPosition(double[] a) {
        return a!=null && a.length>=2 && Double.isFinite(a[0]) && Double.isFinite(a[1])
                && Math.abs(a[0])<=90 && Math.abs(a[1])<=180;
    }

    static double distance(Stop a, Stop b) {
        if(exact(a,b)) return 0;
        if(a==null || b==null || !validPosition(a.position) || !validPosition(b.position))
            return Double.POSITIVE_INFINITY;
        double lat1=Math.toRadians(a.position[0]), lat2=Math.toRadians(b.position[0]);
        double dh=(lat2-lat1)/2, dl=Math.toRadians(b.position[1]-a.position[1])/2;
        double h=Math.sin(dh)*Math.sin(dh)+Math.cos(lat1)*Math.cos(lat2)*Math.sin(dl)*Math.sin(dl);
        return 12742000*Math.asin(Math.sqrt(Math.max(0,Math.min(1,h))));
    }

    static boolean sameTrip(String first,String second) {
        String[] a=DepartureBookmarkKey.parts(first),b=DepartureBookmarkKey.parts(second);
        return a!=null && b!=null && a[0].equals(b[0]) && a[1].equals(b[1]) && a[2].equals(b[2]);
    }

    static boolean laterSequence(String first,String second) {
        String[] a=DepartureBookmarkKey.parts(first),b=DepartureBookmarkKey.parts(second);
        try { return a!=null && b!=null && Long.parseLong(b[3])>Long.parseLong(a[3]); }
        catch(NumberFormatException ignored) { return false; }
    }

    static boolean valid(Leg leg) {
        return leg.from!=null && leg.to!=null && leg.from.id!=null && !leg.from.id.isEmpty()
                && leg.to.id!=null && !leg.to.id.isEmpty() && leg.departure!=Long.MIN_VALUE
                && leg.arrival!=Long.MIN_VALUE && leg.arrival>=leg.departure;
    }

    // Chronological, greedy validation of the user's charted legs only.
    // Never invent a connection or remove a bookmark; rejected legs remain alternatives.
    static Result connect(Collection<Leg> charted, Stop start, Stop destination) {
        List<Leg> ordered=new ArrayList<>(charted);
        ordered.sort(Comparator.comparingLong((Leg l)->l.departure).thenComparingLong(l->l.arrival).thenComparing(l->l.key));
        Result result=new Result();
        Leg prior=null;
        for(Leg leg:ordered) {
            String reason=null;
            if(!valid(leg)) reason="Incomplete chart • choose an alighting stop";
            else if(result.complete) reason="Alternative • destination already reached in chart";
            else if(prior==null && start!=null && distance(start,leg.from)>WALK_RADIUS_METRES)
                reason="Not connected to Start";
            else if(prior!=null) {
                if(leg.departure<prior.arrival) reason="Overlapping service • departs before previous arrival";
                else if(sameTrip(prior.key,leg.key)) {
                    if(!exact(prior.to,leg.from)||!laterSequence(prior.key,leg.key))
                        reason="Alternative boarding on the same service";
                } else {
                    double gap=distance(prior.to,leg.from);
                    if(gap>WALK_RADIUS_METRES) reason="Not connected • different interchange";
                    else {
                        // 5 minutes minimum; at longer walking gaps allow ~1 m/s.
                        long allowance=Math.max(MIN_TRANSFER_SECONDS,(long)Math.ceil(gap));
                        if(leg.departure-prior.arrival<allowance)
                            reason="Connection too short • allow at least "+((allowance+59)/60)+" min";
                    }
                }
            }
            if(reason!=null) { result.alternatives.put(leg.key,reason); continue; }
            result.connected.add(leg); prior=leg; result.estimated|=leg.estimated;
            if(destination!=null) {
                result.finalDistance=distance(leg.to,destination);
                result.complete=result.finalDistance<=WALK_RADIUS_METRES;
            }
        }
        return result;
    }
}
