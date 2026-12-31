package org.transitexplorer.veilocity;
import android.database.Cursor;
import java.util.*;

/** Static directed connectivity, not a timetable journey search. */
final class StationPlanner {
 static class Stop {String[] station; double[] xy; int node=-1; Stop(String[] s,double[] p){station=s;xy=p;}}
 static class Edge {int to; double cost; Edge(int t,double c){to=t;cost=c;}}
 static class State {int n,h; double cost; State(int n,int h,double c){this.n=n;this.h=h;cost=c;}}
 static String key(String f,String s){return f+"\n"+s;}
 static class Cached {String key; HashMap<String,Stop> stops; ArrayList<Stop> nodes; ArrayList<HashMap<Integer,Double>> graph; int hubs;}
 static volatile Cached cache;
 static void clearCache(){cache=null;}
 static List<String[]> plan(MainActivity a,String[] start,String[] end) {
  return plan(a,start,end,null,8);
 }
 static List<String[]> plan(MainActivity a,String[] start,String[] end,MainActivity.Departure selected,int limit) {
  return plan(a,start,end,selected,limit,a.corridorKm);
 }
 static List<String[]> plan(MainActivity a,String[] start,String[] end,MainActivity.Departure selected,int limit,int padding) {
  double[] from=a.coords(start),to=a.coords(end); if(from==null||to==null)throw new IllegalArgumentException("Choose both addresses first");
  long deadline=android.os.SystemClock.elapsedRealtime()+45000;
  String cacheKey=System.identityHashCode(a.feed)+":"+a.feed.revision+":"+Arrays.toString(from)+":"+Arrays.toString(to)+":"+a.destinationRadius+":"+padding; ArrayList<String> nets=new ArrayList<>();for(String net:MainActivity.NETWORKS)if(a.enabled(net))nets.add(net);cacheKey+=nets;
  HashMap<String,Stop> stops; ArrayList<Stop> nodes; ArrayList<HashMap<Integer,Double>> graph; int hubCount;
  Cached snapshot=cache;
  if(snapshot!=null&&cacheKey.equals(snapshot.key)){stops=snapshot.stops;nodes=snapshot.nodes;graph=snapshot.graph;hubCount=snapshot.hubs;}else{
  stops=new HashMap<>(); nodes=new ArrayList<>(); ArrayList<Stop> hubs=new ArrayList<>();
  double[] box=a.corridor(from,to,padding);
  try(Cursor c=a.feed.stops(box[0],box[1],box[2],box[3])){
   while(c.moveToNext()){if(!a.enabled(c.getString(0)))continue;try{Stop s=new Stop(new String[]{c.getString(0),c.getString(1),c.getString(2)},new double[]{Double.parseDouble(c.getString(3)),Double.parseDouble(c.getString(4))});stops.put(key(s.station[0],s.station[1]),s);if(a.hub(s.station[2]))hubs.add(s);}catch(NumberFormatException ignored){}}
  }
  // Cluster nearby named hubs; attach nearby platforms to the same node.
  for(Stop s:hubs){int nearest=-1;double best=400;for(int j=0;j<nodes.size();j++){double d=a.metres(s.xy,nodes.get(j).xy);if(d<best){best=d;nearest=j;}}if(nearest<0){nearest=nodes.size();nodes.add(s);}s.node=nearest;}
  hubCount=nodes.size();
  for(Stop s:stops.values()){if(s.node>=0)continue;double best=400;for(int j=0;j<hubCount;j++){double d=a.metres(s.xy,nodes.get(j).xy);if(d<best){best=d;s.node=j;}}if(s.node<0&&(a.metres(from,s.xy)<=3000||a.metres(to,s.xy)<=a.destinationRadius)){s.node=nodes.size();nodes.add(s);}}
  int n=nodes.size(); if(n==0||nets.isEmpty())return Collections.emptyList();
  graph=new ArrayList<>();for(int i=0;i<n;i++)graph.add(new HashMap<>());
  HashSet<String> patterns=new HashSet<>(); ArrayList<Integer> path=new ArrayList<>();ArrayList<Double> dist=new ArrayList<>();String last="";Stop previous=null;double length=0;
  ArrayList<String> args=new ArrayList<>(nets);for(double bound:box)args.add(Double.toString(bound));
  a.diag("GEO boundary paddingKm="+padding+" stops="+stops.size()+" hubs="+hubCount);
  try(Cursor c=a.feed.getReadableDatabase().rawQuery("SELECT s.feed,s.a,s.b FROM data p CROSS JOIN data s INDEXED BY stoplookup ON s.kind='stop_times' AND s.feed=p.feed AND s.b=p.a WHERE p.kind='stops' AND p.feed IN ("+String.join(",",Collections.nCopies(nets.size(),"?"))+") AND CAST(p.c AS REAL) BETWEEN ? AND ? AND CAST(p.e AS REAL) BETWEEN ? AND ? ORDER BY s.feed,s.a,CAST(s.e AS INTEGER)",args.toArray(new String[0]))){
   while(c.moveToNext()){if(android.os.SystemClock.elapsedRealtime()>deadline)throw new IllegalStateException("Station index preparation timed out; manual connections remain available");String trip=key(c.getString(0),c.getString(1));if(!trip.equals(last)){add(graph,path,dist,patterns,hubCount);path.clear();dist.clear();previous=null;length=0;last=trip;}
    Stop s=stops.get(key(c.getString(0),c.getString(2)));if(s==null)continue;if(previous!=null)length+=a.metres(previous.xy,s.xy);previous=s;if(s.node>=0&&(path.isEmpty()||path.get(path.size()-1)!=s.node)){path.add(s.node);dist.add(length);}
   }add(graph,path,dist,patterns,hubCount);
  }
  Cached built=new Cached();built.key=cacheKey;built.stops=stops;built.nodes=nodes;built.graph=graph;built.hubs=hubCount;cache=built;
  }
  int n=nodes.size();
  double[][] best=new double[9][n];int[][] parent=new int[9][n];for(int h=0;h<9;h++){Arrays.fill(best[h],Double.POSITIVE_INFINITY);Arrays.fill(parent[h],-1);}PriorityQueue<State> q=new PriorityQueue<>(Comparator.comparingDouble(s->s.cost));
  if(selected==null){for(int i=0;i<n;i++){double d=a.metres(from,nodes.get(i).xy);if(d<=3000&&(start[0].equals("ADDRESS")||stops.containsKey(key(start[0],start[1]))&&stops.get(key(start[0],start[1])).node==i)){best[0][i]=d*3;q.add(new State(i,0,d*3));}}}else{
   try(Cursor c=a.feed.getReadableDatabase().rawQuery("SELECT b,c FROM data WHERE kind='stop_times' AND feed=? AND a=? AND CAST(e AS INTEGER)>CAST(? AS INTEGER)",new String[]{selected.feed,selected.trip,selected.seq})){
    while(c.moveToNext()){Stop stop=stops.get(key(selected.feed,c.getString(0)));if(stop==null||stop.node<0)continue;int v=stop.node;long at=MainActivity.absolute(selected.date,c.getString(1));if(at<selected.minute)continue;double walk=a.metres(to,stop.xy);if(v>=hubCount&&walk>a.destinationRadius)continue;double cost=(at-selected.minute)*8.0;if(cost<best[0][v]){best[0][v]=cost;q.add(new State(v,0,cost));}}
   }
  }
  State finish=null;double finishCost=Double.POSITIVE_INFINITY;
  while(!q.isEmpty()){State s=q.poll();if(s.cost!=best[s.h][s.n]||s.cost>=finishCost)continue;double walk=a.metres(to,nodes.get(s.n).xy);if((s.h>0||selected!=null)&&walk<=a.destinationRadius&&(end[0].equals("ADDRESS")||stops.containsKey(key(end[0],end[1]))&&stops.get(key(end[0],end[1])).node==s.n)&&s.cost+walk*3<finishCost){finish=s;finishCost=s.cost+walk*3;}if(s.h==limit)continue;if(s.h>0&&s.n>=hubCount)continue;
   for(Map.Entry<Integer,Double> e:graph.get(s.n).entrySet()){int v=e.getKey();double cost=s.cost+e.getValue()+2500;if(cost<best[s.h+1][v]){best[s.h+1][v]=cost;parent[s.h+1][v]=s.n;q.add(new State(v,s.h+1,cost));}}
  }
  if(finish==null)return Collections.emptyList();ArrayList<String[]> result=new ArrayList<>();int v=finish.n;for(int h=finish.h;h>0;h--){result.add(nodes.get(v).station);v=parent[h][v];}result.add(nodes.get(v).station);Collections.reverse(result);if(!start[0].equals("ADDRESS"))result.set(0,start);if(!end[0].equals("ADDRESS"))result.set(result.size()-1,end);if(result.size()>limit)return Collections.emptyList();return result;
 }
 static void add(ArrayList<HashMap<Integer,Double>> graph,ArrayList<Integer> p,ArrayList<Double> d,HashSet<String> seen,int hubs){if(p.size()<2||!seen.add(p.toString()))return;for(int i=0;i<p.size()-1;i++)for(int j=i+1;j<p.size();j++){int u=p.get(i),v=p.get(j);if(u==v)continue;double cost=Math.max(1,d.get(j)-d.get(i));graph.get(u).merge(v,cost,Math::min);}}
}
