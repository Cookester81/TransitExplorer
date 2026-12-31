package org.transitexplorer.veilocity;
import java.time.LocalDate;
import java.util.*;

public final class JourneyConnectionsTest {
    static int checks=0;
    static void check(boolean value,String reason){checks++;if(!value)throw new AssertionError(reason);}
    static final long day=LocalDate.of(2026,12,25).toEpochDay()*86400;
    static long at(int hour,int min){return day+hour*3600+min*60;}
    static JourneyConnections.Stop stop(String feed,String id,double lat,double lon){
        return new JourneyConnections.Stop(feed,id,new double[]{lat,lon});
    }
    static JourneyConnections.Leg leg(String key,JourneyConnections.Stop from,JourneyConnections.Stop to,long dep,long arr,boolean estimated){
        return new JourneyConnections.Leg(key,from,to,dep,arr,estimated);
    }
    public static void main(String[] args){
        var start=stop("GO","A",43.8,-79.1);
        var hub=stop("GO","B",43.75,-79.45);
        var subway=stop("TTC","C",43.7505,-79.45);
        var last=stop("TTC","D",43.78,-79.55);
        var finalStop=stop("YRT","E",43.83,-79.56);
        var address=stop("ADDRESS","goal",43.8305,-79.56);
        var first=leg("GO|trip|2026-12-25|1",start,hub,at(23,20),at(23,55),false);
        var second=leg("TTC|t|2026-12-26|1",subway,last,at(24,5),at(24,30),false);
        var third=leg("YRT|t|2026-12-26|1",last,finalStop,at(24,40),at(25,10),true);
        var r=JourneyConnections.connect(List.of(third,second,first),start,address);
        check(r.connected.equals(List.of(first,second,third)),"chronological three-leg chain, across midnight");
        check(r.complete&&r.estimated,"estimated final service retains warning");
        check(r.finalDistance>50&&r.finalDistance<60,"straight-line final distance");
        var overlap=leg("GO|alt|2026-12-25|1",start,hub,at(23,30),at(24,0),false);
        var shortTransfer=leg("TTC|early|2026-12-25|1",subway,last,at(23,58),at(24,30),false);
        var wrongHub=leg("TTC|wrong|2026-12-26|1",start,last,at(24,0),at(24,30),false);
        r=JourneyConnections.connect(List.of(third,second,first,overlap,shortTransfer,wrongHub),start,address);
        check(r.connected.equals(List.of(first,second,third)),"alternatives not itinerary");
        check(r.alternatives.get(overlap.key).contains("Overlapping"),"overlap warning");
        check(r.alternatives.get(shortTransfer.key).contains("too short"),"short transfer warning");
        check(r.alternatives.get(wrongHub.key).contains("different interchange"),"geographic warning");
        var wrongStart=leg("GO|wrong|2026-12-25|1",hub,last,at(20,0),at(21,0),false);
        r=JourneyConnections.connect(List.of(wrongStart,first,second,third),start,address);
        check(r.alternatives.get(wrongStart.key).contains("Start"),"wrong origin not charted as leg 1");
        var continueOnBus=leg("GO|trip|2026-12-25|4",hub,last,at(23,55),at(24,30),false);
        r=JourneyConnections.connect(List.of(first,continueOnBus),start,last);
        check(r.connected.size()==2&&r.complete,"same vehicle at same stop can continue without five-minute transfer");
        var duplicate=leg("GO|trip|2026-12-25|2",start,last,at(23,59),at(24,30),false);
        r=JourneyConnections.connect(List.of(first,duplicate),start,last);
        check(r.connected.size()==1&&r.alternatives.get(duplicate.key).contains("same service"),"same trip different boarding");
        var nextDay=leg("GO|trip|2026-12-26|2",hub,last,at(24,10),at(24,30),false);
        check(!JourneyConnections.sameTrip(first.key,nextDay.key),"identical trip ID on new service date is separate");
        r=JourneyConnections.connect(List.of(first,nextDay),start,last);
        check(r.complete&&r.connected.size()==2,"next dated service can transfer");
        var afterDestination=leg("GO|next|2026-12-26|1",hub,last,at(24,10),at(24,30),false);
        r=JourneyConnections.connect(List.of(first,afterDestination),start,hub);
        check(r.connected.size()==1&&r.alternatives.containsKey(afterDestination.key),"stop itinerary at destination");
        r=JourneyConnections.connect(List.of(first),start,address);
        check(!r.complete&&r.connected.size()==1,"partial journey retained");
        var invalid=leg("GO|invalid|2026-12-25|1",start,hub,at(23,59),at(23,0),false);
        r=JourneyConnections.connect(List.of(invalid),start,address);
        check(r.connected.isEmpty()&&r.alternatives.containsKey(invalid.key),"invalid absolute times rejected");
        var unknown= new JourneyConnections.Stop("GO","A",null);
        check(JourneyConnections.distance(start,unknown)==0,"exact stop works if coordinates unavailable");
        check(Double.isInfinite(JourneyConnections.distance(start,new JourneyConnections.Stop("TTC","X",null))),"unknown stop cannot verify distance");
        var farther=stop("GO","far",43.754,-79.45);
        var walkTooShort=leg("GO|walk|2026-12-26|1",farther,last,at(24,1),at(24,30),false);
        r=JourneyConnections.connect(List.of(first,walkTooShort),start,last);
        check(r.connected.size()==1&&r.alternatives.get(walkTooShort.key).contains("too short"),"longer walk has longer allowance");
        check(JourneyConnections.connect(Collections.emptyList(),start,address).connected.isEmpty(),"no chart no fabricated legs");
        System.out.println("JourneyConnections: "+checks+" checks passed");
    }
}
