package org.transitexplorer.veilocity;

import java.util.*;
import java.util.function.*;

/**
 * Foreground-only, single-provider location broker. All calls (including
 * delivered fixes) are serialized on the activity/main thread by its driver.
 * Display sessions never own Android registrations or CancellationSignals.
 */
final class LocationCoordinator<F> {
    static final String AUTOMATIC="automatic", GPS_ONLY="gps", NETWORK_ONLY="network", OFF="off";
    static final long UPDATE_MS=10000, CHECK_MS=15000, FIRST_RETRY_MS=30000, MAX_RETRY_MS=120000;
    interface Driver<F> {
        boolean available(String provider);
        Runnable subscribe(String provider, Consumer<F> receiver);
        F cached(String provider);
    }
    private final Driver<F> driver;
    private final Consumer<F> receiver;
    private final LongSupplier clock;
    private String mode=AUTOMATIC, provider;
    private Runnable unsubscribe;
    private boolean active, cleanupFailed;
    private long generation, nextAttempt, retry=FIRST_RETRY_MS;
    private int nextChoiceIndex;
    private F latest;

    LocationCoordinator(Driver<F> driver, Consumer<F> receiver, LongSupplier clock) {
        this.driver=driver; this.receiver=receiver; this.clock=clock;
    }
    String provider(){return provider;}
    F latest(){return latest;}
    boolean active(){return active;}
    boolean cleanupFailed(){return cleanupFailed;}
    void setMode(String requested){
        String value=GPS_ONLY.equals(requested)||NETWORK_ONLY.equals(requested)||OFF.equals(requested)?requested:AUTOMATIC;
        if(mode.equals(value))return;
        stop(); mode=value; latest=null; nextAttempt=0; retry=FIRST_RETRY_MS;nextChoiceIndex=0;
        if(active)poll();
    }
    void setActive(boolean value){
        if(active==value)return;
        active=value;
        if(!active){stop();nextAttempt=0;retry=FIRST_RETRY_MS;nextChoiceIndex=0;}
        else poll();
    }
    List<String> choices(){
        if(OFF.equals(mode))return Collections.emptyList();
        if(GPS_ONLY.equals(mode))return Collections.singletonList("gps");
        if(NETWORK_ONLY.equals(mode))return Collections.singletonList("network");
        return Arrays.asList("fused","gps","network");
    }
    private boolean available(String candidate){
        try{return driver.available(candidate);}catch(RuntimeException failure){return false;}
    }
    private void defer(long now){
        nextAttempt=now+retry;retry=Math.min(MAX_RETRY_MS,retry*2);
    }
    void poll(){
        if(!active||cleanupFailed||OFF.equals(mode))return;
        long now=clock.getAsLong();
        // Do not churn registrations simply because a fix is old/absent.
        // A continuous subscription can wait for satellite or network coverage.
        if(unsubscribe!=null){
            if(available(provider))return;
            stop(); defer(now); return;
        }
        if(now<nextAttempt)return;
        List<String> possible=choices();
        for(int i=0;i<possible.size();i++){
            int choice=(nextChoiceIndex+i)%possible.size();String candidate=possible.get(choice);
            if(!available(candidate))continue;
            final long token=++generation;
            provider=candidate;
            try{
                unsubscribe=Objects.requireNonNull(driver.subscribe(candidate, fix->{
                    if(active&&token==generation&&fix!=null){latest=fix;receiver.accept(fix);}
                }));
            }catch(RuntimeException failure){
                // No active subscription was established. Back off rather
                // than attempting several binder registrations in one pass.
                ++generation;provider=null;nextChoiceIndex=(choice+1)%possible.size();defer(now);return;
            }
            nextAttempt=0;retry=FIRST_RETRY_MS;nextChoiceIndex=0;
            try{
                F cached=driver.cached(candidate);
                if(latest==null&&cached!=null){latest=cached;receiver.accept(cached);}
            }catch(RuntimeException ignored){}
            return;
        }
        defer(now);
    }
    private void stop(){
        ++generation;
        Runnable cleanup=unsubscribe;unsubscribe=null;provider=null;
        if(cleanup!=null)try{cleanup.run();}catch(RuntimeException uncertain){cleanupFailed=true;}
    }
}
