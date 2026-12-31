package org.transitexplorer.veilocity;
import java.util.*;
import java.util.function.Consumer;
public final class LocationCoordinatorTest {
    static void require(boolean value,String message){if(!value)throw new AssertionError(message);}
    static class Fake implements LocationCoordinator.Driver<String>{
        final Set<String> enabled=new HashSet<>();
        final List<String> starts=new ArrayList<>();
        Consumer<String> callback; int active,stops,maximum,attempts; boolean failStart, failStop;
        public boolean available(String p){return enabled.contains(p);}
        public Runnable subscribe(String p,Consumer<String> receiver){
            attempts++;if(failStart)throw new IllegalStateException();
            starts.add(p);callback=receiver;maximum=Math.max(maximum,++active);
            return ()->{stops++;if(failStop)throw new IllegalStateException();active--;};
        }
        public String cached(String p){return null;}
    }
    public static void main(String[] args){
        Fake driver=new Fake();long[] now={0};List<String> fixes=new ArrayList<>();
        driver.enabled.addAll(Arrays.asList("gps","fused","network"));
        LocationCoordinator<String> broker=new LocationCoordinator<>(driver,fixes::add,()->now[0]);
        broker.setActive(true);broker.poll();broker.setActive(true);
        require(driver.starts.equals(List.of("fused")),"automatic makes one fused subscription");
        Consumer<String> old=driver.callback;
        old.accept("first");require("first".equals(broker.latest()),"shared fix");
        for(int i=0;i<100;i++){now[0]+=15000;broker.poll();}
        require(driver.starts.size()==1,"no restart storms when fix stale");
        broker.setActive(false);broker.setActive(false);old.accept("stale");
        require(driver.stops==1&&driver.active==0&&fixes.equals(List.of("first")),"one cleanup, stale callback ignored");
        broker.setMode(LocationCoordinator.GPS_ONLY);broker.setActive(true);
        require(driver.starts.equals(List.of("fused","gps"))&&driver.maximum==1,"one GPS provider while Wi-Fi/fused available");
        broker.setMode(LocationCoordinator.NETWORK_ONLY);
        require(driver.active==1&&driver.starts.get(2).equals("network"),"mode changes replace subscription");
        broker.setMode(LocationCoordinator.OFF);broker.poll();
        require(driver.active==0&&broker.latest()==null,"off removes provider and cached fix");
        broker.setMode(LocationCoordinator.GPS_ONLY);
        driver.enabled.remove("gps");broker.poll();
        require(driver.active==0&&driver.maximum==1,"disabled provider stops before retry");
        for(int i=0;i<4;i++){now[0]+=15000;broker.poll();}
        require(driver.active==0,"GPS-only never requests network fallback");
        driver.enabled.add("gps");now[0]+=120000;broker.poll();
        require(driver.active==1&&driver.starts.get(driver.starts.size()-1).equals("gps"),"provider recovers after bounded backoff");
        broker.setActive(false);
        Fake missing=new Fake();missing.enabled.add("gps");missing.failStart=true;long[] clock={0};
        LocationCoordinator<String> retry=new LocationCoordinator<>(missing,x->{},()->clock[0]);
        retry.setActive(true);for(int i=0;i<5;i++){clock[0]+=5000;retry.poll();}
        require(missing.attempts==1,"30-second first retry");
        clock[0]=30000;retry.poll();require(missing.attempts==2,"retry after 30 seconds");
        clock[0]=60000;retry.poll();require(missing.attempts==2,"60-second next retry");
        clock[0]=90000;missing.failStart=false;retry.poll();require(missing.active==1,"recover without overlapping requests");
        missing.failStop=true;retry.setActive(false);retry.setActive(true);
        require(retry.cleanupFailed()&&missing.active==1&&missing.maximum==1,"uncertain cleanup fails closed");
        System.out.println("LocationCoordinatorTest passed");
    }
}
