package org.transitexplorer.veilocity;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.util.*;
import java.time.LocalDate;
import org.maplibre.geojson.*;
class RouteDrawing {
 final double[] box; final Map<String,Segment> segments=new HashMap<>();
 static class Segment {double[] p;int count;Segment(double[] p,int n){this.p=p;count=n;}}
 RouteDrawing(double[] box){this.box=box;}
 static double[] clip(double x,double y,double X,double Y,double[] b){double dx=X-x,dy=Y-y,lo=0,hi=1;double[] p={-dx,dx,-dy,dy},q={x-b[0],b[2]-x,y-b[1],b[3]-y};for(int i=0;i<4;i++){if(p[i]==0){if(q[i]<0)return null;}else{double r=q[i]/p[i];if(p[i]<0)lo=Math.max(lo,r);else hi=Math.min(hi,r);if(lo>hi)return null;}}return new double[]{x+lo*dx,y+lo*dy,x+hi*dx,y+hi*dy};}
 void add(double x,double y,double X,double Y,int n){if(x==X&&y==Y)return;double[] p=clip(x,y,X,Y,box);if(p==null)return;String a=Math.round(p[0]*100000)+":"+Math.round(p[1]*100000),b=Math.round(p[2]*100000)+":"+Math.round(p[3]*100000);String key=a.compareTo(b)<0?a+"/"+b:b+"/"+a;Segment old=segments.get(key);if(old==null)segments.put(key,new Segment(p,n));else old.count+=n;}
 void read(Feed feed,Set<String> visible,LocalDate date){SQLiteDatabase db=feed.getReadableDatabase();String active=feed.active(date.format(java.time.format.DateTimeFormatter.BASIC_ISO_DATE),date.getDayOfWeek().getValue());for(String network:visible){if(Thread.currentThread().isInterrupted())return;
 Map<String,Integer> shapes=new HashMap<>();try(Cursor c=db.rawQuery("SELECT t.f,count(*) FROM data t WHERE t.kind='trips' AND t.feed=? AND t.f<>'' AND "+active+" GROUP BY t.f",new String[]{network})){while(c.moveToNext())shapes.put(c.getString(0),c.getInt(1));}
 Set<String> drawn=new HashSet<>();try(Cursor c=db.rawQuery("SELECT a,b,c FROM data WHERE kind='shapes' AND feed=? ORDER BY a,CAST(e AS INTEGER)",new String[]{network})){String prev="";double x=0,y=0;while(c.moveToNext()){String id=c.getString(0);double X=c.getDouble(2),Y=c.getDouble(1);Integer n=shapes.get(id);if(n!=null&&id.equals(prev)){add(x,y,X,Y,n);drawn.add(id);}prev=id;x=X;y=Y;}}
 // Existing databases have no shapes: reconstruct actual consecutive stop order, not arbitrary nearby stops.
 Map<String,double[]> stops=new HashMap<>();try(Cursor c=db.rawQuery("SELECT a,c,e FROM data WHERE kind='stops' AND feed=?",new String[]{network})){while(c.moveToNext())stops.put(c.getString(0),new double[]{c.getDouble(2),c.getDouble(1)});}
 try(Cursor c=db.rawQuery("SELECT t.a,t.f,s.b FROM data t JOIN data s ON s.kind='stop_times' AND s.feed=t.feed AND s.a=t.a WHERE t.kind='trips' AND t.feed=? AND "+active+" ORDER BY t.a,CAST(s.e AS INTEGER)",new String[]{network})){String prev="";double[] p=null;while(c.moveToNext()){if(Thread.currentThread().isInterrupted())return;String trip=c.getString(0);if(drawn.contains(c.getString(1)))continue;double[] q=stops.get(c.getString(2));if(trip.equals(prev)&&p!=null&&q!=null)add(p[0],p[1],q[0],q[1],1);prev=trip;p=q;}}
 }}
 List<List<Feature>> features(int level){List<List<Feature>> out=Arrays.asList(new ArrayList<>(),new ArrayList<>(),new ArrayList<>());for(Segment s:segments.values()){int bucket=s.count>=48?2:s.count>=16?1:0;double[] p=s.p;out.get(bucket).add(Feature.fromGeometry(LineString.fromLngLats(Arrays.asList(Point.fromLngLat(p[0],p[1]),Point.fromLngLat(p[2],p[3])))));}return out;}
}
