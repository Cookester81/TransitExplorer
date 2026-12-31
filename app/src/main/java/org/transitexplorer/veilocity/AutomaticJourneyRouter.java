package org.transitexplorer.veilocity;

import java.time.LocalDate;
import java.util.*;

/** On-demand, bounded round-based timetable search. No Android dependencies.
 * Input calls are ordered by GTFS stop_sequence within a dated trip.
 * Each round boards at most one additional vehicle; riding through restricted stops
 * is allowed, but boarding and alighting respect their GTFS restrictions. */
final class AutomaticJourneyRouter {
    static final int MAX_LEGS=6;
    static final long SEARCH_SECONDS=6*3600;
    static final double RADIUS=JourneyConnections.WALK_RADIUS_METRES;

    static final class Stop {
        final int index;
        final String feed,id,name;
        final JourneyConnections.Stop location;
        Stop(int index,String feed,String id,String name,double[] position) {
            this.index=index;this.feed=feed;this.id=id;this.name=name;
            location=new JourneyConnections.Stop(feed,id,position);
        }
    }

    static final class Call {
        final Stop stop;
        final String sequence;
        final long departure,arrival;
        final boolean pickup,dropoff;
        Call(Stop stop,String sequence,long departure,long arrival,boolean pickup,boolean dropoff) {
            this.stop=stop;this.sequence=sequence;this.departure=departure;this.arrival=arrival;
            this.pickup=pickup;this.dropoff=dropoff;
        }
    }

    static final class Trip {
        final String feed,id,route,type,head;
        final LocalDate date;
        final boolean estimated;
        final List<Call> calls=new ArrayList<>();
        Trip(String feed,String id,LocalDate date,String route,String type,String head,boolean estimated){
            this.feed=feed;this.id=id;this.date=date;this.route=route;this.type=type;this.head=head;this.estimated=estimated;
        }
    }

    static final class Leg {
        final Trip trip;
        final Call board,alight;
        final Leg previous;
        final int count,estimatedCount;
        Leg(Trip trip,Call board,Call alight,Leg previous){
            this.trip=trip;this.board=board;this.alight=alight;this.previous=previous;
            count=previous==null?1:previous.count+1;
            estimatedCount=(previous==null?0:previous.estimatedCount)+(trip.estimated?1:0);
        }
        String key(){return trip.feed+"|"+trip.id+"|"+trip.date+"|"+board.sequence;}
    }

    static final class Result {
        final List<Leg> legs;
        final long arrival;
        final double finalDistance;
        final boolean estimated;
        Result(Leg last,long arrival,double finalDistance){
            List<Leg> ordered=new ArrayList<>();
            for(Leg leg=last;leg!=null;leg=leg.previous)ordered.add(leg);
            Collections.reverse(ordered);legs=ordered;
            this.arrival=arrival;this.finalDistance=finalDistance;estimated=last.estimatedCount>0;
        }
    }

    static final class Ready {
        final long time;
        final Leg previous;
        Ready(long time,Leg previous){this.time=time;this.previous=previous;}
    }

    private static final class Neighbor {
        final Stop stop;
        final long transfer;
        Neighbor(Stop stop,double metres){
            this.stop=stop;transfer=Math.max(JourneyConnections.MIN_TRANSFER_SECONDS,(long)Math.ceil(metres));
        }
    }

    static boolean allowed(String rule) {
        return rule==null||rule.trim().isEmpty()||"0".equals(rule.trim());
    }

    // Match the Departure Board's comparable-weekday rule only outside feed coverage.
    static LocalDate serviceDay(LocalDate request,LocalDate first,LocalDate last,boolean estimates){
        return serviceDay(request,first,last,estimates,estimates);
    }
    static LocalDate serviceDay(LocalDate request,LocalDate first,LocalDate last,boolean future,boolean expired){
        if(first==null||last==null||first.isAfter(last))return null;
        LocalDate day=request;
        if(request.isBefore(first)){
            if(!future)return null;
            day=first.plusDays(Math.floorMod(request.getDayOfWeek().getValue()-first.getDayOfWeek().getValue(),7));
        } else if(request.isAfter(last)){
            if(!expired)return null;
            day=last.minusDays(Math.floorMod(last.getDayOfWeek().getValue()-request.getDayOfWeek().getValue(),7));
        }
        return day.isBefore(first)||day.isAfter(last)?null:day;
    }

    // Spatial buckets for nearby platforms, only expanded at reached stops.
    private static long cell(int lat,int lon){return ((long)lat<<32)|(lon&0xffffffffL);}
    private static int bucket(double coordinate){return (int)Math.floor(coordinate/.005);}
    private static Map<Long,List<Stop>> grid(List<Stop> stops){
        Map<Long,List<Stop>> result=new HashMap<>();
        for(Stop stop:stops){
            double[] p=stop.location.position;
            if(JourneyConnections.validPosition(p))result.computeIfAbsent(cell(bucket(p[0]),bucket(p[1])),key->new ArrayList<>()).add(stop);
        }
        return result;
    }
    private static List<Neighbor> neighbors(Stop stop,Map<Long,List<Stop>> grid){
        List<Neighbor> result=new ArrayList<>();
        result.add(new Neighbor(stop,0));
        double[] p=stop.location.position;
        if(!JourneyConnections.validPosition(p))return result;
        int lat=bucket(p[0]),lon=bucket(p[1]);
        int lonRange=(int)Math.ceil(RADIUS/(555*Math.max(.1,Math.cos(Math.toRadians(p[0])))))+1;
        for(int i=-2;i<=2;i++)for(int j=-lonRange;j<=lonRange;j++){
            List<Stop> group=grid.get(cell(lat+i,lon+j));
            if(group==null)continue;
            for(Stop candidate:group){
                if(candidate.index==stop.index)continue;
                double distance=JourneyConnections.distance(stop.location,candidate.location);
                if(distance<=RADIUS)result.add(new Neighbor(candidate,distance));
            }
        }
        return result;
    }

    static Result find(List<Stop> stops,List<Trip> trips,JourneyConnections.Stop origin,
                       JourneyConnections.Stop destination,long start,long end,int maxLegs,
                       Runnable check){
        if(stops.isEmpty()||trips.isEmpty()||origin==null||destination==null||end<=start)return null;
        Map<Long,List<Stop>> grid=grid(stops);
        Map<Integer,List<Neighbor>> neighborCache=new LinkedHashMap<Integer,List<Neighbor>>(128,.75f,true){
            @Override protected boolean removeEldestEntry(Map.Entry<Integer,List<Neighbor>> eldest){return size()>1024;}
        };
        // Confirmed schedules first; only use estimated trips when no fully scheduled route exists.
        Result result=search(stops,trips,origin,destination,start,end,maxLegs,false,grid,neighborCache,check);
        if(result==null&&trips.stream().anyMatch(t->t.estimated))
            result=search(stops,trips,origin,destination,start,end,maxLegs,true,grid,neighborCache,check);
        return result;
    }

    private static boolean better(Ready old,long time,Leg previous){
        if(old==null||time<old.time)return true;
        if(time!=old.time)return false;
        int estimates=previous==null?0:previous.estimatedCount;
        return old.previous!=null&&estimates<old.previous.estimatedCount;
    }

    private static Result search(List<Stop> stops,List<Trip> trips,JourneyConnections.Stop origin,
                                 JourneyConnections.Stop destination,long start,long end,int maxLegs,
                                 boolean allowEstimated,Map<Long,List<Stop>> grid,
                                 Map<Integer,List<Neighbor>> neighborCache,Runnable check){
        Ready[] ready=new Ready[stops.size()];
        double[] endDistances=new double[stops.size()];
        for(Stop stop:stops){
            check.run();
            double distance=JourneyConnections.distance(origin,stop.location);
            if(distance<=RADIUS)ready[stop.index]=new Ready(start+(long)Math.ceil(distance),null);
            endDistances[stop.index]=JourneyConnections.distance(stop.location,destination);
        }
        Result best=null;
        for(int round=0;round<maxLegs;round++){
            check.run();
            Leg[] arrived=new Leg[stops.size()];
            boolean reached=false;
            for(Trip trip:trips){
                check.run();
                if(trip.estimated&&!allowEstimated)continue;
                Call boarding=null;
                Leg previous=null;
                for(Call call:trip.calls){
                    // Alight before boarding at this occurrence; no zero-stop "legs".
                    if(boarding!=null&&call.dropoff&&call.arrival>=boarding.departure&&call.arrival<=end){
                        Leg old=arrived[call.stop.index];
                        int estimates=(previous==null?0:previous.estimatedCount)+(trip.estimated?1:0);
                        if(old==null||call.arrival<old.alight.arrival||
                           (call.arrival==old.alight.arrival&&estimates<old.estimatedCount)){
                            arrived[call.stop.index]=new Leg(trip,boarding,call,previous);
                            reached=true;
                        }
                    }
                    Ready candidate=ready[call.stop.index];
                    if(boarding==null&&call.pickup&&call.departure!=Long.MIN_VALUE&&
                            candidate!=null&&candidate.time<=call.departure&&call.departure<=end){
                        // The same dated vehicle can already be ridden through to this call.
                        if(candidate.previous!=null&&candidate.previous.trip==trip)continue;
                        boarding=call;previous=candidate.previous;
                    }
                }
            }
            if(!reached)break;
            Ready[] next=new Ready[stops.size()];
            boolean continuation=false;
            for(Stop stop:stops){
                Leg leg=arrived[stop.index];
                if(leg==null)continue;
                check.run();
                double distance=endDistances[stop.index];
                if(distance<=RADIUS){
                    long arrival=leg.alight.arrival+(long)Math.ceil(distance);
                    if(arrival<=end&&(best==null||arrival<best.arrival||
                        (arrival==best.arrival&&leg.count<best.legs.size())))
                        best=new Result(leg,arrival,distance);
                }
                if(distance<=RADIUS||round+1>=maxLegs||leg.alight.arrival>=end||(best!=null&&leg.alight.arrival>=best.arrival))continue;
                for(Neighbor neighbor:neighborCache.computeIfAbsent(stop.index,key->neighbors(stop,grid))){
                    long time=leg.alight.arrival+neighbor.transfer;
                    if(time>end||(best!=null&&time>=best.arrival))continue;
                    if(better(next[neighbor.stop.index],time,leg)){next[neighbor.stop.index]=new Ready(time,leg);continuation=true;}
                }
            }
            if(!continuation)break;
            ready=next;
        }
        return best;
    }
}
