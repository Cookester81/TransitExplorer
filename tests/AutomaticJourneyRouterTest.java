package org.transitexplorer.veilocity;

import java.time.LocalDate;
import java.util.*;

public final class AutomaticJourneyRouterTest {
    static final LocalDate DAY=LocalDate.of(2026,12,25);
    static final long BASE=DAY.toEpochDay()*86400;
    static AutomaticJourneyRouter.Stop stop(int i,String network,double longitude){
        return new AutomaticJourneyRouter.Stop(i,network,"s"+i,"Stop "+i,new double[]{43.8,longitude});
    }
    static AutomaticJourneyRouter.Trip trip(String id,boolean estimated,LocalDate date,AutomaticJourneyRouter.Call... calls){
        AutomaticJourneyRouter.Trip t=new AutomaticJourneyRouter.Trip("GO",id,date,"94","3","Test",estimated);
        Collections.addAll(t.calls,calls);return t;
    }
    static AutomaticJourneyRouter.Call call(AutomaticJourneyRouter.Stop stop,int seq,long depart,long arrive,boolean pickup,boolean dropoff){
        return new AutomaticJourneyRouter.Call(stop,Integer.toString(seq),BASE+depart,BASE+arrive,pickup,dropoff);
    }
    static void require(boolean ok,String why){if(!ok)throw new AssertionError(why);}
    static AutomaticJourneyRouter.Result route(List<AutomaticJourneyRouter.Stop> stops,List<AutomaticJourneyRouter.Trip> trips,int limit){
        return AutomaticJourneyRouter.find(stops,trips,stops.get(0).location,stops.get(stops.size()-1).location,BASE+23*3600,BASE+29*3600,limit,()->{});
    }
    public static void main(String[] args){
        var a=stop(0,"DRT",-79.1);
        var b=stop(1,"GO",-79.2);
        var c=stop(2,"TTC",-79.201);
        var d=stop(3,"YRT",-79.3);
        List<AutomaticJourneyRouter.Stop> stops=List.of(a,b,c,d);
        var first=trip("overnight",false,DAY,call(a,1,23*3600+300,23*3600+300,true,false),call(b,2,86400+600,86400,true,true));
        var shortTransfer=trip("too-fast",false,DAY.plusDays(1),call(c,1,86400+299,86400+299,true,false),call(d,2,86400+1000,86400+1000,true,true));
        var second=trip("transfer",false,DAY.plusDays(1),call(c,1,86400+300,86400+300,true,false),call(d,2,86400+1800,86400+1800,true,true));
        require(route(stops,List.of(first,shortTransfer),6)==null,"Reject connection under five minutes");
        var result=route(stops,List.of(first,shortTransfer,second),6);
        require(result!=null&&result.legs.size()==2,"Connect across midnight using arrival, not departure");
        require(result.legs.get(1).trip==second,"Reject insufficient transfer");
        require(result.legs.get(0).key().equals("GO|overnight|2026-12-25|1"),"Preserve date and sequence");
        List<JourneyConnections.Leg> charted=new ArrayList<>();
        for(var leg:result.legs)charted.add(new JourneyConnections.Leg(leg.key(),leg.board.stop.location,leg.alight.stop.location,leg.board.departure,leg.alight.arrival,leg.trip.estimated));
        var validation=JourneyConnections.connect(charted,a.location,d.location);
        require(validation.complete&&validation.connected.size()==2,"Compatibility with Journey validation");
        require(route(stops,List.of(first,second),1)==null,"Vehicle leg bound");
        var forbidden=trip("no-board",false,DAY,call(a,1,83000,83000,false,true),call(d,2,85000,85000,true,true));
        var noAlight=trip("no-alight",false,DAY,call(a,1,83000,83000,true,true),call(d,2,85000,85000,true,false));
        require(route(stops,List.of(forbidden,noAlight),6)==null,"GTFS pickup/dropoff restrictions");
        var estimate=trip("estimate",true,DAY,call(a,1,83000,83000,true,true),call(d,2,85000,85000,true,true));
        require(!route(stops,List.of(first,second,estimate),6).estimated,"Prefer scheduled connection over faster estimate");
        require(route(stops,List.of(estimate),6).estimated,"Estimate fallback is flagged");
        require(AutomaticJourneyRouter.serviceDay(DAY,DAY.minusDays(14),DAY.minusDays(1),false)==null,"Do not silently estimate");
        require(AutomaticJourneyRouter.serviceDay(DAY,DAY.minusDays(14),DAY.minusDays(1),true).equals(DAY.minusDays(7)),"Matching weekday only");
        require(AutomaticJourneyRouter.allowed("")&&!AutomaticJourneyRouter.allowed("1")&&!AutomaticJourneyRouter.allowed("2")&&!AutomaticJourneyRouter.allowed("3"),"Respect conditional boarding");
        var direct=trip("direct",false,DAY,call(a,1,83000,83000,true,true),call(d,2,85000,85000,true,true));
        require(route(stops,List.of(first,second,direct),6).legs.size()==1,"Prefer earlier final arrival");
        boolean cancelled=false;
        try{AutomaticJourneyRouter.find(stops,List.of(direct),a.location,d.location,BASE,BASE+90000,6,()->{throw new IllegalStateException("cancel");});}
        catch(IllegalStateException expected){cancelled=true;}
        require(cancelled,"Propagate cancellation");
        System.out.println("AutomaticJourneyRouterTest passed.");
    }
}
