package org.transitexplorer.veilocity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;

public final class DepartureFavouriteTest {
    private static int checks;
    private static void check(boolean ok) {
        checks++;
        if (!ok) throw new AssertionError("Departure favourite check " + checks + " failed");
    }
    private static DepartureFavourite service(String feed,String stop,String routeId,String head) {
        return new DepartureFavourite(feed,stop,routeId,head,"92","Yorkdale Bus Terminal");
    }
    public static void main(String[] args) {
        DepartureFavourite east=service("GO","00019","R92","DC OSHAWA GO");
        DepartureFavourite renamed=new DepartureFavourite("GO","00019","R92","DC OSHAWA GO","92X","Yorkdale");
        check(east.valid());
        check(east.equals(renamed)&&east.hashCode()==renamed.hashCode());
        check(!east.equals(service("GO","00019","R92","YORKDALE TERM")));
        check(!east.equals(service("GO","00020","R92","DC OSHAWA GO")));
        check(!east.equals(service("YRT","00019","R92","DC OSHAWA GO")));
        check(!east.equals(service("GO","00019","R94","DC OSHAWA GO")));
        check(new HashSet<>(Arrays.asList(east,renamed)).size()==1);
        check(Arrays.equals(east.boardingStop(),new String[]{"GO","00019","Yorkdale Bus Terminal"}));
        check(east.withStopName(null).boardingStop()[2].equals("Stop 00019"));
        check(!service("GO","","R92","").valid());
        check(!service("","00019","R92","").valid());
        check(!service("GO","00019",null,"").valid());
        check(service("GO","00019","R92",null).equals(service("GO","00019","R92","")));
        ArrayList<DepartureFavourite> items=new ArrayList<>();
        check(DepartureFavourite.toggle(items,east)&&items.size()==1);
        check(!DepartureFavourite.toggle(items,renamed)&&items.isEmpty());
        check(DepartureFavourite.toggle(items,east));
        check(DepartureFavourite.toggle(items,service("GO","00019","R92","YORKDALE TERM"))&&items.size()==2);
        check(!DepartureFavourite.toggle(items,service("GO","","R92",""))&&items.size()==2);
        check(!DepartureFavourite.toggle(items,east)&&items.size()==1);
        check(items.get(0).head.equals("YORKDALE TERM"));
        DepartureFavourite station=DepartureFavourite.station("GO","00019","Yorkdale Bus Terminal");
        DepartureFavourite stationRenamed=DepartureFavourite.station("GO","00019","Yorkdale");
        check(station.valid()&&station.isStation());
        check(!east.isStation());
        check(!station.equals(east));
        check(station.equals(stationRenamed)&&station.hashCode()==stationRenamed.hashCode());
        check(!station.equals(DepartureFavourite.station("TTC","00019","Yorkdale")));
        check(!station.equals(DepartureFavourite.station("GO","00020","Yorkdale")));
        check(station.withStopName("New name").isStation());
        check(station.withStopName("New name").equals(station));
        check(!DepartureFavourite.station("GO","","").valid());
        check(!DepartureFavourite.station("ADDRESS","x","Address").valid());
        check(!DepartureFavourite.station("PDF","x","PDF timetable").valid());
        check(!service("GO","00019","","").valid());
        items.clear();
        check(DepartureFavourite.toggle(items,station));
        check(DepartureFavourite.toggle(items,east)&&items.size()==2);
        check(!DepartureFavourite.toggle(items,stationRenamed)&&items.size()==1&&items.contains(east));
        check(DepartureFavourite.toggle(items,station));
        check(!DepartureFavourite.toggle(items,east)&&items.size()==1&&items.contains(station));
        System.out.println("DepartureFavourite: "+checks+" checks passed");
    }
}
