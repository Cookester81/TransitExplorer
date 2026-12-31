package org.transitexplorer.veilocity;
import android.database.Cursor;
import android.os.CancellationSignal;
import java.time.*;
import java.util.*;
import org.maplibre.android.geometry.LatLng;

/** Scheduled connection scan, with bounded walking transfers and boarding rounds. */
final class JourneyPlanner {
 static class Stop {String name; double lat,lon; int id; Stop(String n,double a,double b,int i){name=n;lat=a;lon=b;id=i;}}
 static class Edge {Stop a,b; int dep,arr; String trip,label; Edge(Stop a,Stop b,int d,int e,String t,String l){this.a=a;this.b=b;dep=d;arr=e;trip=t;label=l;}}
 static class Path {Stop stop; int time; Path prev; Edge edge; Path(Stop s,int t,Path p,Edge e){stop=s;time=t;prev=p;edge=e;}}
 static class Result {String preference=""; Path path; int arrival, start; Result(Path p,int a,int s){path=p;arrival=a;start=s;}}
 static double dist(double a,double b,double c,double d){return Math.hypot((a-c)*111000,(b-d)*111000*Math.cos(Math.toRadians((a+c)/2)));}
 static int walk(double d){return (int)Math.ceil(d/1.2);}
 static int sec(String s){try{String[] p=s.split(":");return Integer.parseInt(p[0])*3600+Integer.parseInt(p[1])*60+Integer.parseInt(p[2]);}catch(Exception e){return -1;}}
 static String clock(int t){return String.format(Locale.CANADA,"%02d:%02d%s",Math.floorMod(t,86400)/3600,Math.floorMod(t,3600)/60,t>=86400?" (+"+(t/86400)+" day)":"");}
 static String cell(double a,double b){return ((int)Math.floor(a/.005))+":"+((int)Math.floor(b/.005));}
 static List<Stop> nearby(Map<String,List<Stop>> grid,Stop s){List<Stop> out=new ArrayList<>();int a=(int)Math.floor(s.lat/.005),b=(int)Math.floor(s.lon/.005);for(int i=-2;i<=2;i++)for(int j=-2;j<=2;j++){List<Stop> v=grid.get((a+i)+":"+(b+j));if(v!=null)out.addAll(v);}return out;}
 static boolean hub(Stop s){String n=s.name.toLowerCase(Locale.ROOT);return n.contains("station") || n.contains("terminal") || n.contains("interchange") || n.contains("transit centre");}
 static void check(CancellationSignal signal){signal.throwIfCanceled();if(Thread.currentThread().isInterrupted())throw new java.util.concurrent.CancellationException();}
 static String gt(int t){return String.format(Locale.ROOT,"%02d:%02d:%02d",t/3600,t%3600/60,t%60);}
 static List<Result> plan(Feed feed,LatLng origin,LatLng dest,LocalDate date,int start,int radius,Set<String> networks,CancellationSignal signal,java.util.function.Consumer<String> progress)throws Exception{
  Map<String,Stop> stops=new HashMap<>();List<Stop> all=new ArrayList<>();Map<String,List<Stop>> grid=new HashMap<>();
  double pad=.14; double south=Math.min(origin.getLatitude(),dest.getLatitude())-pad,north=Math.max(origin.getLatitude(),dest.getLatitude())+pad,west=Math.min(origin.getLongitude(),dest.getLongitude())-.20,east=Math.max(origin.getLongitude(),dest.getLongitude())+.20;
  try(Cursor c=feed.stops(south,north,west,east)){while(c.moveToNext()){check(signal);if(!networks.contains(c.getString(0)))continue;Stop s=new Stop(c.getString(2)+" ["+c.getString(0)+"]",c.getDouble(3),c.getDouble(4),all.size());all.add(s);stops.put(c.getString(0)+":"+c.getString(1),s);grid.computeIfAbsent(cell(s.lat,s.lon),k->new ArrayList<>()).add(s);}}
  List<Edge> edges=new ArrayList<>();int end=start+5*3600;progress.accept("Loading relevant scheduled services…");
  for(int offset=-1;offset<=1;offset++){check(signal);if(offset==1&&end<86400)continue;LocalDate day=date.plusDays(offset);String active=feed.active(day.format(java.time.format.DateTimeFormatter.BASIC_ISO_DATE),day.getDayOfWeek().getValue());
   int lo=Math.max(0,start-offset*86400),hi=end-offset*86400;if(hi<0)continue;
   String sql="SELECT s.feed,s.a,s.b,s.c,t.e,r.b FROM data s JOIN data t ON t.kind='trips' AND t.feed=s.feed AND t.a=s.a LEFT JOIN data r ON r.kind='routes' AND r.feed=t.feed AND r.a=t.b WHERE s.kind='stop_times' AND CAST(substr(s.c,1,instr(s.c,':')-1) AS INTEGER)*3600+CAST(substr(s.c,-5,2) AS INTEGER)*60+CAST(substr(s.c,-2) AS INTEGER) BETWEEN CAST(? AS INTEGER) AND CAST(? AS INTEGER) AND "+active+" ORDER BY s.feed,s.a,CAST(s.e AS INTEGER)";
   try(Cursor c=feed.getReadableDatabase().rawQuery(sql,new String[]{""+lo,""+hi},signal)){String last="";Stop prev=null;int pt=-1,seq=0;while(c.moveToNext()){check(signal);String net=c.getString(0);if(!networks.contains(net))continue;String key=net+":"+c.getString(1)+":"+offset;Stop s=stops.get(net+":"+c.getString(2));int time=sec(c.getString(3));if(time>=0)time+=offset*86400;else time=Integer.MIN_VALUE;if(key.equals(last)&&prev!=null&&s!=null&&pt>=start&&time>=pt&&time<=end)edges.add(new Edge(prev,s,pt,time,key,net+" "+c.getString(5)+" → "+c.getString(4)));last=key;prev=s;pt=time;}}
  }
  check(signal);edges.sort(Comparator.comparingInt(e->e.dep));Map<Integer,List<Stop>> cache=new HashMap<>();List<Result> results=new ArrayList<>();
  for(int mode=0;mode<2;mode++){check(signal);boolean prefer=mode==0;progress.accept(prefer?"Searching station and terminal connections…":"Searching alternative connections…");int max=4;Path[][] best=new Path[max+1][all.size()];for(Stop s:all){double d=dist(origin.getLatitude(),origin.getLongitude(),s.lat,s.lon);if(d<=radius)best[0][s.id]=new Path(s,start+walk(d),null,null);}
   Map<String,Path[]> onboard=new HashMap<>();for(Edge e:edges){check(signal);Path[] riding=onboard.computeIfAbsent(e.trip,k->new Path[max+1]);for(int k=1;k<=max;k++){Path p=riding[k];Path board=best[k-1][e.a.id];if((p==null||p.stop!=e.a)&&board!=null&&board.time+(k==1?0:prefer?600:120)<=e.dep&&(k==1||!prefer||hub(e.a)||hub(board.prev==null?board.stop:board.prev.stop)))p=board;if(p==null||p.stop!=e.a)continue;Path next=new Path(e.b,e.arr,p,e);riding[k]=next;if(best[k][e.b.id]!=null&&best[k][e.b.id].time<=e.arr)continue;best[k][e.b.id]=next;if(k==max||prefer&&!hub(e.b))continue;for(Stop s:cache.computeIfAbsent(e.b.id,key->{List<Stop> ns=nearby(grid,e.b);ns.removeIf(x->x==e.b||dist(x.lat,x.lon,e.b.lat,e.b.lon)>450);return ns;})){int t=e.arr+walk(dist(s.lat,s.lon,e.b.lat,e.b.lon));if(best[k][s.id]==null||best[k][s.id].time>t)best[k][s.id]=new Path(s,t,next,null);}}}
   Result winner=null,few=null;for(int k=1;k<=max;k++){Result round=null;for(Stop s:all){Path p=best[k][s.id];if(p==null)continue;double d=dist(s.lat,s.lon,dest.getLatitude(),dest.getLongitude());if(d>1200)continue;int t=p.time+walk(d);if(round==null||t<round.arrival)round=new Result(p,t,start);}if(round!=null){if(few==null)few=round;if(winner==null||round.arrival<winner.arrival)winner=round;}}
   if(winner!=null){winner.preference=prefer?"Station-preferred • 10 min transfers":"Fastest found";results.add(winner);}if(!prefer&&few!=null&&few!=winner){few.preference="Fewest boardings";results.add(few);}
  }return results;
 }
 static List<Path> chain(Result r){List<Path> p=new ArrayList<>();for(Path x=r.path;x!=null;x=x.prev)p.add(x);Collections.reverse(p);return p;}
 static String describe(Result r){List<Path> p=chain(r);StringBuilder b=new StringBuilder(r.preference+"\nArrive "+clock(r.arrival)+" • "+((r.arrival-r.start+59)/60)+" min\n\nWalk to "+p.get(0).stop.name+" • "+clock(p.get(0).time)+"\n");for(int i=1;i<p.size();){Path x=p.get(i);if(x.edge==null){b.append("Walk transfer to ").append(x.stop.name).append(" • ").append(clock(x.time)).append('\n');i++;continue;}int j=i;while(j+1<p.size()&&p.get(j+1).edge!=null&&p.get(j+1).edge.trip.equals(x.edge.trip))j++;b.append("\n").append(clock(x.edge.dep)).append("  ").append(x.edge.label).append("\nBoard: ").append(x.edge.a.name).append("\nAlight: ").append(p.get(j).stop.name).append(" • ").append(clock(p.get(j).time)).append('\n');i=j+1;}return b.append("\nWalk to destination • arrive ").append(clock(r.arrival)).toString();}
}
