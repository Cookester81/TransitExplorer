package org.transitexplorer.veilocity;

import android.database.Cursor;
import android.os.CancellationSignal;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Consumer;
import org.json.*;

/** Reads a bounded local timetable snapshot only when Chart is requested. */
final class AutomaticJourneyData {
    static final int MAX_STOP_ROWS=45000,MAX_TIME_ROWS=600000;
    // Reserve most of the process heap for UI, routing, JNI, and other work.
    static int timeRowBudget(long heapBytes){return (int)Math.min(MAX_TIME_ROWS,Math.max(30000L,heapBytes/1024L));}
    static final String DEP_SECONDS="(CASE WHEN instr(trim(s.c),':')=0 THEN NULL ELSE CAST(substr(trim(s.c),1,instr(trim(s.c),':')-1) AS INTEGER)*3600+CAST(substr(trim(s.c),instr(trim(s.c),':')+1,2) AS INTEGER)*60+CASE WHEN instr(substr(trim(s.c),instr(trim(s.c),':')+1),':')>0 THEN CAST(substr(trim(s.c),-2) AS INTEGER) ELSE 0 END END)";
    static final String ARR_SECONDS="(CASE WHEN instr(trim(s.f),':')=0 THEN NULL ELSE CAST(substr(trim(s.f),1,instr(trim(s.f),':')-1) AS INTEGER)*3600+CAST(substr(trim(s.f),instr(trim(s.f),':')+1,2) AS INTEGER)*60+CASE WHEN instr(substr(trim(s.f),instr(trim(s.f),':')+1),':')>0 THEN CAST(substr(trim(s.f),-2) AS INTEGER) ELSE 0 END END)";
    static final class Prepared {
        final JSONArray chart;
        final String message;
        Prepared(JSONArray chart,String message){this.chart=chart;this.message=message;}
    }

    static Prepared search(MainActivity app,String[] origin,String[] destination,LocalDateTime requested,
                           Set<String> networks,int padding,boolean futureEstimates,boolean expiredEstimates,CancellationSignal cancel,
                           Consumer<String> progress)throws Exception {
        cancel.throwIfCanceled();
        double[] from=app.coords(origin),to=app.coords(destination);
        if(!JourneyConnections.validPosition(from)||!JourneyConnections.validPosition(to))
            return new Prepared(null,"Start or Stop coordinates are unavailable. Select both endpoints again.");
        if(networks.isEmpty())return new Prepared(null,"No enabled transit networks. Enable and import local timetable data first.");
        JourneyConnections.Stop startPoint=new JourneyConnections.Stop(origin[0],origin[1],from);
        JourneyConnections.Stop endPoint=new JourneyConnections.Stop(destination[0],destination[1],to);
        if(JourneyConnections.distance(startPoint,endPoint)<=AutomaticJourneyRouter.RADIUS)
            return new Prepared(null,"The selected endpoints are already within 500 m of each other. A vehicle leg may not be needed.");
        long earliest=requested.toLocalDate().toEpochDay()*86400+requested.toLocalTime().toSecondOfDay();
        long latest=earliest+AutomaticJourneyRouter.SEARCH_SECONDS;
        double[] bounds=app.corridor(from,to,padding);
        ArrayList<AutomaticJourneyRouter.Stop> stops=new ArrayList<>();
        Map<String,Map<String,AutomaticJourneyRouter.Stop>> byNetwork=new HashMap<>();
        for(String network:networks)byNetwork.put(network,new HashMap<>());
        progress.accept("Reading stops inside the search boundary…");
        String stopSql="SELECT feed,a,b,c,e FROM data WHERE kind='stops' AND feed IN ("+
                String.join(",",Collections.nCopies(networks.size(),"?"))+
                ") AND CAST(c AS REAL) BETWEEN CAST(? AS REAL) AND CAST(? AS REAL) AND CAST(e AS REAL) BETWEEN CAST(? AS REAL) AND CAST(? AS REAL)";
        ArrayList<String> stopArgs=new ArrayList<>(networks);
        for(double bound:bounds)stopArgs.add(Double.toString(bound));
        try(Cursor cursor=app.feed.getReadableDatabase().rawQuery(stopSql,stopArgs.toArray(new String[0]),cancel)){
            while(cursor.moveToNext()){
                cancel.throwIfCanceled();
                Map<String,AutomaticJourneyRouter.Stop> ids=byNetwork.get(cursor.getString(0));
                if(ids==null||ids.containsKey(cursor.getString(1)))continue;
                double[] xy;
                try {xy=new double[]{Double.parseDouble(cursor.getString(3)),Double.parseDouble(cursor.getString(4))};}
                catch(RuntimeException invalid){continue;}
                if(!JourneyConnections.validPosition(xy))continue;
                if(stops.size()>=MAX_STOP_ROWS)throw new IllegalStateException("Search boundary contains too many stops. Reduce the boundary.");
                AutomaticJourneyRouter.Stop stop=new AutomaticJourneyRouter.Stop(stops.size(),cursor.getString(0),cursor.getString(1),cursor.getString(2),xy);
                stops.add(stop);ids.put(stop.id,stop);
            }
        }
        if(stops.isEmpty())return new Prepared(null,"No imported transit stops in the search boundary.");
        ArrayList<AutomaticJourneyRouter.Trip> trips=new ArrayList<>();
        Set<String> coverageWarnings=new LinkedHashSet<>();
        int timeRows=0;final int timeRowBudget=timeRowBudget(Runtime.getRuntime().maxMemory());
        LocalDate base=requested.toLocalDate(),lastDay=LocalDate.ofEpochDay(Math.floorDiv(latest,86400));
        for(String network:networks){
            cancel.throwIfCanceled();
            Map<String,AutomaticJourneyRouter.Stop> ids=byNetwork.get(network);
            if(ids.isEmpty())continue;
            progress.accept("Reading "+network+" schedules…");
            LocalDate first=app.firstServiceDate(network),last=app.lastServiceDate(network);
            // Previous service day includes GTFS departures at 24:00 and later.
            for(LocalDate requestedDay=base.minusDays(1);!requestedDay.isAfter(lastDay);requestedDay=requestedDay.plusDays(1)){
                cancel.throwIfCanceled();
                LocalDate serviceDay=AutomaticJourneyRouter.serviceDay(requestedDay,first,last,futureEstimates,expiredEstimates);
                if(!requestedDay.isBefore(base)){
                    if(last!=null&&requestedDay.isAfter(last))coverageWarnings.add(network+" timetable expired "+last+(serviceDay==null?" (excluded)":" (estimated from "+serviceDay+")"));
                    else if(first!=null&&requestedDay.isBefore(first))coverageWarnings.add(network+" timetable starts "+first+(serviceDay==null?" (excluded)":" (estimated from "+serviceDay+")"));
                    else if(serviceDay==null)coverageWarnings.add(network+" has no usable timetable for selected date");
                }
                if(serviceDay==null)continue;
                boolean estimated=!serviceDay.equals(requestedDay);
                long midnight=requestedDay.toEpochDay()*86400;
                long low=Math.max(0,earliest-midnight),high=latest-midnight;
                if(high<low)continue;
                String active=app.feed.active(serviceDay.format(DateTimeFormatter.BASIC_ISO_DATE),serviceDay.getDayOfWeek().getValue());
                String sql="SELECT t.a,r.b,r.e,t.e,s.b,s.e,s.c,s.f,s.g,s.h "+
                    "FROM data t INDEXED BY lookup CROSS JOIN data s INDEXED BY lookup "+
                    "JOIN data p INDEXED BY lookup ON p.kind='stops' AND p.feed=s.feed AND p.a=s.b "+
                    "LEFT JOIN data r ON r.kind='routes' AND r.feed=t.feed AND r.a=t.b "+
                    "WHERE t.kind='trips' AND t.feed=? AND "+active+
                    " AND s.kind='stop_times' AND s.feed=t.feed AND s.a=t.a AND ("+
                    DEP_SECONDS+" BETWEEN CAST(? AS INTEGER) AND CAST(? AS INTEGER) OR "+
                    ARR_SECONDS+" BETWEEN CAST(? AS INTEGER) AND CAST(? AS INTEGER)) "+
                    "AND CAST(p.c AS REAL) BETWEEN CAST(? AS REAL) AND CAST(? AS REAL) "+
                    "AND CAST(p.e AS REAL) BETWEEN CAST(? AS REAL) AND CAST(? AS REAL) "+
                    "ORDER BY t.a,CAST(s.e AS INTEGER)";
                String[] args={network,Long.toString(low),Long.toString(high),Long.toString(low),Long.toString(high),
                    Double.toString(bounds[0]),Double.toString(bounds[1]),Double.toString(bounds[2]),Double.toString(bounds[3])};
                AutomaticJourneyRouter.Trip trip=null;
                try(Cursor cursor=app.feed.getReadableDatabase().rawQuery(sql,args,cancel)){
                    while(cursor.moveToNext()){
                        cancel.throwIfCanceled();
                        if(++timeRows>timeRowBudget)throw new IllegalStateException("Timetable memory budget reached. Reduce the search boundary or select fewer networks.");
                        String tripId=cursor.getString(0);
                        if(trip==null||!trip.id.equals(tripId)){
                            if(trip!=null&&trip.calls.size()>1)trips.add(trip);
                            trip=new AutomaticJourneyRouter.Trip(network,tripId,requestedDay,cursor.getString(1),cursor.getString(2),cursor.getString(3),estimated);
                        }
                        AutomaticJourneyRouter.Stop stop=ids.get(cursor.getString(4));
                        if(stop==null)continue;
                        long departure=MainActivity.absolute(requestedDay,cursor.getString(6));
                        long arrival=MainActivity.absolute(requestedDay,cursor.getString(7));
                        if(departure==Long.MIN_VALUE&&arrival==Long.MIN_VALUE)continue;
                        if(departure==Long.MIN_VALUE)departure=arrival;
                        if(arrival==Long.MIN_VALUE)arrival=departure;
                        if(arrival>departure)continue;
                        trip.calls.add(new AutomaticJourneyRouter.Call(stop,cursor.getString(5),departure,arrival,
                            AutomaticJourneyRouter.allowed(cursor.getString(8)),AutomaticJourneyRouter.allowed(cursor.getString(9))));
                    }
                }
                if(trip!=null&&trip.calls.size()>1)trips.add(trip);
            }
        }
        progress.accept("Connecting services and checking transfer times…");
        AutomaticJourneyRouter.Result result=AutomaticJourneyRouter.find(stops,trips,startPoint,endPoint,
                earliest,latest,AutomaticJourneyRouter.MAX_LEGS,cancel::throwIfCanceled);
        if(result==null){
            String explanation="No connected journey found within six hours and the "+padding+" km search boundary. Try another departure time, widen the boundary, or update your transit data.";
            if(!coverageWarnings.isEmpty())explanation+="\n\n"+String.join("\n",coverageWarnings)+"\nUpdate expired feeds or enable estimates only if you can verify the services.";
            int boardable=0,alightable=0;
            for(AutomaticJourneyRouter.Stop stop:stops){if(JourneyConnections.distance(startPoint,stop.location)<=AutomaticJourneyRouter.RADIUS)boardable++;if(JourneyConnections.distance(endPoint,stop.location)<=AutomaticJourneyRouter.RADIUS)alightable++;}
            explanation+="\n\nImported stops within 500 m: Start "+boardable+", Stop "+alightable+". Candidate scheduled trips: "+trips.size()+".";
            if(boardable==0||alightable==0)explanation+=" Select a nearby transit stop and try again.";
            app.diag("AUTO CHART no connection startStops="+boardable+" endStops="+alightable+" trips="+trips.size()+" "+coverageWarnings);
            return new Prepared(null,explanation);
        }
        progress.accept("Preparing the journey map and stop list…");
        JSONArray chart=new JSONArray();
        for(AutomaticJourneyRouter.Leg leg:result.legs){
            cancel.throwIfCanceled();
            chart.put(materialize(app,leg,cancel));
        }
        app.diag("AUTO CHART stops="+stops.size()+" trips="+trips.size()+" timeRows="+timeRows+" legs="+chart.length()+" estimated="+result.estimated);
        return new Prepared(chart,"");
    }

    // Re-read only selected legs, retaining intermediate stops outside the search bounds.
    // Store the same chart/key schema as the Departure Board, including requested service day.
    static JSONObject materialize(MainActivity app,AutomaticJourneyRouter.Leg leg,CancellationSignal cancel)throws Exception{
        AutomaticJourneyRouter.Trip trip=leg.trip;
        JSONArray path=new JSONArray();
        String sql="SELECT s.b,COALESCE(p.b,s.b),s.c,s.f,s.e FROM data s "+
            "LEFT JOIN data p ON p.kind='stops' AND p.feed=s.feed AND p.a=s.b "+
            "WHERE s.kind='stop_times' AND s.feed=? AND s.a=? AND CAST(s.e AS INTEGER) BETWEEN CAST(? AS INTEGER) AND CAST(? AS INTEGER) "+
            "ORDER BY CAST(s.e AS INTEGER)";
        try(Cursor cursor=app.feed.getReadableDatabase().rawQuery(sql,new String[]{trip.feed,trip.id,leg.board.sequence,leg.alight.sequence},cancel)){
            while(cursor.moveToNext()){
                cancel.throwIfCanceled();
                boolean first=leg.board.sequence.equals(cursor.getString(4));
                long arrival=MainActivity.absolute(trip.date,cursor.getString(3));
                long departure=MainActivity.absolute(trip.date,cursor.getString(2));
                long time=first?leg.board.departure:arrival==Long.MIN_VALUE?departure:arrival;
                if(time==Long.MIN_VALUE)continue;
                path.put(new JSONObject().put("id",cursor.getString(0)).put("name",cursor.getString(1)).put("time",time).put("arrival",!first&&arrival!=Long.MIN_VALUE));
            }
        }
        if(path.length()<2||!leg.board.stop.id.equals(path.getJSONObject(0).optString("id"))||
                !leg.alight.stop.id.equals(path.getJSONObject(path.length()-1).optString("id"))||
                path.getJSONObject(path.length()-1).optLong("time")!=leg.alight.arrival)
            throw new IllegalStateException("Timetable changed or a selected leg could not be charted. Try again.");
        return new JSONObject().put("key",leg.key()).put("feed",trip.feed).put("route",trip.route)
                .put("type",trip.type).put("from",leg.board.stop.id).put("to",leg.alight.stop.id)
                .put("toName",leg.alight.stop.name).put("estimated",trip.estimated)
                .put("dep",leg.board.departure).put("arr",leg.alight.arrival).put("path",path);
    }
}
