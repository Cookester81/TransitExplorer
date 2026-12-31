package org.transitexplorer.veilocity;
import android.database.sqlite.*;import android.database.Cursor;import android.content.*;import java.io.*;import java.util.*;import java.util.zip.*;import java.time.*;
class Feed extends SQLiteOpenHelper {
 Feed(Context c){super(c,"transit.db",null,2);}
 public void onCreate(SQLiteDatabase d){d.execSQL("CREATE TABLE data(feed TEXT, kind TEXT, a TEXT,b TEXT,c TEXT,e TEXT,f TEXT,g TEXT,h TEXT,i TEXT,j TEXT,k TEXT)");d.execSQL("CREATE INDEX lookup ON data(kind,feed,a)");d.execSQL("CREATE INDEX stoplookup ON data(kind,feed,b)");routingIndex(d);}
 public void onUpgrade(SQLiteDatabase d,int a,int b){routingIndex(d);}
 void routingIndex(SQLiteDatabase d){d.execSQL("CREATE INDEX IF NOT EXISTS routing_order ON data(kind,feed,a,CAST(e AS INTEGER),b,c)");}
 volatile long revision=0;
 // Cache only derived GTFS categories; imports and restores increment revision.
 private final LinkedHashMap<String,Integer> stopTransportCache=new LinkedHashMap<>(64,.75f,true){
  @Override protected boolean removeEldestEntry(Map.Entry<String,Integer> entry){return size()>4096;}
 };
 private long stopTransportRevision=-1;
 int stopTransportMask(String net,String id,android.os.CancellationSignal cancel){
  String key=net+"|"+id;long rev=revision;
  synchronized(stopTransportCache){
   if(stopTransportRevision!=rev){stopTransportCache.clear();stopTransportRevision=rev;}
   Integer cached=stopTransportCache.get(key);if(cached!=null)return cached;
  }
  SQLiteDatabase db=getReadableDatabase();
  int mask=directStopTransportMask(db,net,id,cancel);
  for(String[] child:stationChildStops(net,id,cancel))mask|=directStopTransportMask(db,net,child[1],cancel);
  synchronized(stopTransportCache){if(revision==rev&&stopTransportRevision==rev)stopTransportCache.put(key,mask);}
  return mask;
 }
 ArrayList<String[]> stationChildStops(String net,String id,android.os.CancellationSignal cancel){
  ArrayList<String[]> children=new ArrayList<>();
  SQLiteDatabase db=getReadableDatabase();
  try(Cursor c=db.rawQuery("SELECT f FROM data WHERE kind='stops' AND feed=? AND a=?",new String[]{net,id},cancel)){
   if(!c.moveToFirst()||!"1".equals(c.getString(0)))return children;
  }
  try(Cursor c=db.rawQuery(BoardTransportMode.CHILD_STOPS_SQL,new String[]{net,id},cancel)){
   while(c.moveToNext())children.add(new String[]{net,c.getString(0),c.getString(1)});
  }
  return children;
 }
 private int directStopTransportMask(SQLiteDatabase db,String net,String id,android.os.CancellationSignal cancel){
  int mask=0;
  try(Cursor c=db.rawQuery(BoardTransportMode.STOP_ROUTES_SQL,new String[]{net,id},cancel)){
   while(c.moveToNext())mask|=BoardTransportMode.routeBit(c.getString(0),net,c.getString(1));
  }
  return mask;
 }

 static final String BUS_INDEX_SQL="INSERT OR IGNORE INTO go_bus_stops SELECT s.b FROM data r INDEXED BY lookup CROSS JOIN data t INDEXED BY stoplookup CROSS JOIN data s INDEXED BY lookup WHERE r.kind='routes' AND r.feed='GO' AND (TRIM(r.e)='3' OR CAST(r.e AS INTEGER) BETWEEN 200 AND 299 OR CAST(r.e AS INTEGER) BETWEEN 700 AND 899 OR (COALESCE(TRIM(r.e),'')='' AND r.b GLOB '[0-9]*')) AND t.kind='trips' AND t.feed='GO' AND t.b=r.a AND s.kind='stop_times' AND s.feed='GO' AND s.a=t.a";
 void invalidateBusIndex(SQLiteDatabase d){d.execSQL("CREATE TABLE IF NOT EXISTS go_bus_stops(stop_id TEXT PRIMARY KEY)");d.execSQL("CREATE TABLE IF NOT EXISTS go_bus_index_state(ready INTEGER)");d.delete("go_bus_index_state",null,null);}
 Set<String> goBusIds(){SQLiteDatabase d=getWritableDatabase();d.beginTransaction();try{d.execSQL("CREATE TABLE IF NOT EXISTS go_bus_stops(stop_id TEXT PRIMARY KEY)");d.execSQL("CREATE TABLE IF NOT EXISTS go_bus_index_state(ready INTEGER)");boolean ready;try(Cursor c=d.rawQuery("SELECT ready FROM go_bus_index_state LIMIT 1",null)){ready=c.moveToFirst();}if(!ready){d.delete("go_bus_stops",null,null);d.execSQL(BUS_INDEX_SQL);d.execSQL("INSERT INTO go_bus_index_state VALUES(1)");}Set<String> ids=new HashSet<>();try(Cursor c=d.rawQuery("SELECT stop_id FROM go_bus_stops",null)){while(c.moveToNext())ids.add(c.getString(0));}d.setTransactionSuccessful();return ids;}finally{d.endTransaction();}}
 boolean isLocalBusStop(String net,String id,android.os.CancellationSignal cancel){try(Cursor c=getReadableDatabase().rawQuery("SELECT 1 FROM data s INDEXED BY stoplookup CROSS JOIN data t INDEXED BY lookup CROSS JOIN data r INDEXED BY lookup WHERE s.kind='stop_times' AND s.feed=? AND s.b=? AND t.kind='trips' AND t.feed=s.feed AND t.a=s.a AND r.kind='routes' AND r.feed=t.feed AND r.a=t.b AND (TRIM(r.e)='3' OR CAST(r.e AS INTEGER) BETWEEN 200 AND 299 OR CAST(r.e AS INTEGER) BETWEEN 700 AND 899) LIMIT 1",new String[]{net,id},cancel)){return c.moveToFirst();}}
 static List<String> csv(String s){List<String> r=new ArrayList<>();StringBuilder b=new StringBuilder();boolean q=false;for(int i=0;i<s.length();i++){char c=s.charAt(i);if(c=='\"'){if(q&&i+1<s.length()&&s.charAt(i+1)=='\"'){b.append(c);i++;}else q=!q;}else if(c==','&&!q){r.add(b.toString());b.setLength(0);}else b.append(c);}r.add(b.toString());return r;}
 static final String[][] specs={{"shapes","shape_id","shape_pt_lat","shape_pt_lon","shape_pt_sequence"},{"stops","stop_id","stop_name","stop_lat","stop_lon","location_type","parent_station"},{"routes","route_id","route_short_name","route_long_name","route_type"},{"trips","trip_id","route_id","service_id","trip_headsign","shape_id"},{"stop_times","trip_id","stop_id","departure_time","stop_sequence","arrival_time","pickup_type","drop_off_type"},{"calendar","service_id","start_date","end_date","monday","tuesday","wednesday","thursday","friday","saturday","sunday"},{"calendar_dates","service_id","date","exception_type"}};
 void load(InputStream in,String name)throws Exception{SQLiteDatabase d=getWritableDatabase();d.beginTransaction();Set<String> seen=new HashSet<>();try(ZipInputStream z=new ZipInputStream(new BufferedInputStream(in,65536))){d.delete("data","feed=?",new String[]{name});ZipEntry en;while((en=z.getNextEntry())!=null){String file=en.getName();file=file.substring(file.lastIndexOf('/')+1);for(String[] spec:specs){if(!file.equals(spec[0]+".txt"))continue;BufferedReader r=new BufferedReader(new InputStreamReader(z,java.nio.charset.StandardCharsets.UTF_8));String header=r.readLine();if(header==null)continue;List<String> h=csv(header.replace("\ufeff",""));int[] ix=new int[spec.length-1];for(int i=0;i<ix.length;i++)ix[i]=h.indexOf(spec[i+1]);String line;long rows=0;SQLiteStatement st=d.compileStatement("INSERT INTO data VALUES(?,?,?,?,?,?,?,?,?,?,?,?)");while((line=r.readLine())!=null){List<String> v=csv(line);st.clearBindings();st.bindString(1,name);st.bindString(2,spec[0]);for(int i=0;i<10;i++)st.bindString(i+3,i<ix.length&&ix[i]>=0&&ix[i]<v.size()?v.get(ix[i]):"");st.executeInsert();rows++;}st.close();if(rows>0)seen.add(spec[0]);}}if(!seen.containsAll(Arrays.asList("stops","routes","trips","stop_times"))||(!seen.contains("calendar")&&!seen.contains("calendar_dates")))throw new IOException("Incomplete GTFS feed");if(name.equals("GO"))invalidateBusIndex(d);d.setTransactionSuccessful();revision++;}finally{d.endTransaction();}}
 String summary(String name){StringBuilder b=new StringBuilder();try(Cursor c=getReadableDatabase().rawQuery("SELECT kind,count(*) FROM data WHERE feed=? GROUP BY kind ORDER BY kind",new String[]{name})){while(c.moveToNext()){if(b.length()>0)b.append(" • ");b.append(c.getString(0)).append(": ").append(c.getLong(1));}}return b.toString();}
 boolean hasTransitStops(){try(Cursor c=getReadableDatabase().rawQuery("SELECT 1 FROM data WHERE kind='stops' LIMIT 1",null)){return c.moveToFirst();}}
 int count(String name){try(Cursor c=getReadableDatabase().rawQuery("SELECT count(*) FROM data WHERE kind='stops' AND feed=?",new String[]{name})){return c.moveToFirst()?c.getInt(0):0;}}
 void clearDerivedCaches(){synchronized(stopTransportCache){stopTransportCache.clear();stopTransportRevision=-1;}}
 Cursor stops(double s,double n,double w,double e){return stops(s,n,w,e,null);}
 Cursor stops(double s,double n,double w,double e,android.os.CancellationSignal cancel){return getReadableDatabase().rawQuery("SELECT feed,a,b,c,e FROM data WHERE kind='stops' AND CAST(c AS REAL) BETWEEN ? AND ? AND CAST(e AS REAL) BETWEEN ? AND ? ORDER BY b",new String[]{""+s,""+n,""+w,""+e},cancel);}
 String active(String date,int dow){String col=new String[]{"e","f","g","h","i","j","k"}[dow-1];return "(EXISTS(SELECT 1 FROM data x WHERE x.kind='calendar_dates' AND x.feed=t.feed AND x.a=t.c AND x.b='"+date+"' AND x.c='1') OR (EXISTS(SELECT 1 FROM data x WHERE x.kind='calendar' AND x.feed=t.feed AND x.a=t.c AND x.b<='"+date+"' AND x.c>='"+date+"' AND x."+col+"='1') AND NOT EXISTS(SELECT 1 FROM data x WHERE x.kind='calendar_dates' AND x.feed=t.feed AND x.a=t.c AND x.b='"+date+"' AND x.c='2')))";}
 String progress(double lat,double lon,double destLat,double destLon){double scale=Math.cos(Math.toRadians(destLat));double base=Math.pow(lat-destLat,2)+Math.pow((lon-destLon)*scale,2);return " AND EXISTS (SELECT 1 FROM data u JOIN data p ON p.kind='stops' AND p.feed=u.feed AND p.a=u.b WHERE u.kind='stop_times' AND u.feed=s.feed AND u.a=s.a AND CAST(u.e AS INTEGER)>CAST(s.e AS INTEGER) AND ((CAST(p.c AS REAL)-("+destLat+"))*(CAST(p.c AS REAL)-("+destLat+"))+(CAST(p.e AS REAL)-("+destLon+"))*(CAST(p.e AS REAL)-("+destLon+"))*"+(scale*scale)+")<"+Math.pow(Math.max(0,Math.sqrt(base)-0.0009),2)+")";}
 boolean hasProgress(String network,String id,LocalDate date,double lat,double lon,double dl,double dn){try(Cursor c=getReadableDatabase().rawQuery("SELECT 1 FROM data s JOIN data t ON t.kind='trips' AND t.feed=s.feed AND t.a=s.a WHERE s.kind='stop_times' AND s.feed=? AND s.b=? AND "+active(date.format(java.time.format.DateTimeFormatter.BASIC_ISO_DATE),date.getDayOfWeek().getValue())+progress(lat,lon,dl,dn)+" LIMIT 1",new String[]{network,id})){return c.moveToFirst();}}
 String departures(String feed,String id,LocalDate date,org.maplibre.android.geometry.LatLng dest,org.maplibre.android.geometry.LatLng origin,String after){String day=date.format(java.time.format.DateTimeFormatter.BASIC_ISO_DATE);StringBuilder b=new StringBuilder(feed+" • "+date+"\nScheduled departures\n\n");try(Cursor c=getReadableDatabase().rawQuery("SELECT s.c,r.b,t.e FROM data s JOIN data t ON t.kind='trips' AND t.feed=s.feed AND t.a=s.a LEFT JOIN data r ON r.kind='routes' AND r.feed=t.feed AND r.a=t.b WHERE s.kind='stop_times' AND s.feed=? AND s.b=? AND "+active(day,date.getDayOfWeek().getValue())+(dest!=null&&origin!=null?progress(origin.getLatitude(),origin.getLongitude(),dest.getLatitude(),dest.getLongitude()):"")+(after.isEmpty()?"":" AND s.c>='"+after+"'")+" ORDER BY s.c LIMIT 500",new String[]{feed,id})){while(c.moveToNext())b.append(c.getString(0)).append("   ").append(c.getString(1)).append(" → ").append(c.getString(2)).append("\n");}return b.toString();}
}
