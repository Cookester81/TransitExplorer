package org.transitexplorer.veilocity;

import java.time.LocalDate;
import java.util.*;

public final class RouteSearchTest {
    static void require(boolean b,String reason){if(!b)throw new AssertionError(reason);}
    public static void main(String[] args){
        var number=RouteSearch.parse("165");
        require(number!=null&&number.matchesNumber("165")&&number.matchesNumber("165A"),"Find route and branches");
        require(!number.matchesNumber("1650")&&!number.matchesNumber("1165"),"Do not match other routes");
        var destination=RouteSearch.parse("165 Mackenzie");
        require(destination!=null&&RouteSearch.matches("MAJOR MACKENZIE WEST TERMINAL",destination.qualifier),"Destination headsign");
        require(RouteSearch.matches("Weston",RouteSearch.parse("165 Weston").qualifier),"Route long name");
        require(RouteSearch.parse("Pioneer Village")==null,"Ordinary station search");
        require(RouteSearch.parse("3600 Major Mackenzie Dr W").matchesNumber("165")==false,"Street number must not match unrelated route");
        require(!RouteSearch.matches("Pioneer Village","Mackenzie"),"Keep direction group distinct");
        var p1=new RouteSearch.Platform("YRT","14","Pioneer Village",417);
        var p2=new RouteSearch.Platform("YRT","15","Other platform",490);
        var p3=new RouteSearch.Platform("YRT","16","Further stop",501);
        require(RouteSearch.nearby(List.of(p3,p2,p1)).equals(List.of(p1,p2)),"Use all nearby eligible platforms in walking radius");
        require(RouteSearch.nearby(List.of(p3)).equals(List.of(p3)),"Offer farther boarding stop with explicit distance");
        require(RouteSearch.nearby(List.of()).isEmpty(),"No position or boarding stop");
        LocalDate day=LocalDate.of(2026,12,26),first=LocalDate.of(2026,11,1),last=LocalDate.of(2026,12,19);
        require(AutomaticJourneyRouter.serviceDay(day,first,last,true,false)==null,"Future on does not enable expired");
        require(AutomaticJourneyRouter.serviceDay(day,first,last,false,true).equals(last),"Shared expired setting enables earlier Saturday");
        require(AutomaticJourneyRouter.serviceDay(first.minusDays(1),first,last,false,true)==null,"Expired on does not enable future");
        long start=day.toEpochDay()*86400+8*3600;
        var origin=new JourneyConnections.Stop("TTC","station",new double[]{43.78,-79.53});
        var boarding=new AutomaticJourneyRouter.Stop(0,"YRT","14","Pioneer Village Terminal",new double[]{43.78375,-79.53});
        var alighting=new AutomaticJourneyRouter.Stop(1,"YRT","4310","Major Mackenzie / Vellore Woods",new double[]{43.845,-79.56});
        var goal=new JourneyConnections.Stop("ADDRESS","fixture",new double[]{43.846,-79.56});
        var trip=new AutomaticJourneyRouter.Trip("YRT","165fixture",day,"165","3","Major Mackenzie",true);
        trip.calls.add(new AutomaticJourneyRouter.Call(boarding,"1",start+600,start+600,true,false));
        trip.calls.add(new AutomaticJourneyRouter.Call(alighting,"2",start+2400,start+2400,false,true));
        var result=AutomaticJourneyRouter.find(List.of(boarding,alighting),List.of(trip),origin,goal,start,start+21600,6,()->{});
        require(result!=null&&result.estimated&&result.legs.size()==1&&result.legs.get(0).trip.route.equals("165"),"Fixture: TTC station to YRT 165 via nearby boarding platform");
        System.out.println("RouteSearchTest passed.");
    }
}
