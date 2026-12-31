package org.transitexplorer.veilocity;

import java.util.concurrent.*;
import java.util.Objects;

/** Bounded serial executor; replace only queued work with the same explicit key. */
final class ResourceExecutor extends ThreadPoolExecutor {
    private final Runnable rejected;
    private static final class Keyed implements Runnable {
        final Object key; final Runnable task;
        Keyed(Object key,Runnable task){this.key=key;this.task=task;}
        @Override public void run(){task.run();}
    }
    ResourceExecutor(String name,int capacity,Runnable rejected){
        super(1,1,15,TimeUnit.SECONDS,new ArrayBlockingQueue<>(capacity),r->new Thread(r,name));
        this.rejected=rejected;
        allowCoreThreadTimeOut(true);
    }
    synchronized boolean offer(Runnable task){
        try{super.execute(task);return true;}
        catch(RejectedExecutionException busy){return false;}
    }
    @Override public void execute(Runnable task){
        if(!offer(task)&&!isShutdown())rejected.run();
    }
    synchronized boolean offerLatest(Object key,Runnable task){
        cancelPending(key);
        return offer(new Keyed(key,task));
    }
    void executeLatest(Object key,Runnable task){
        if(!offerLatest(key,task)&&!isShutdown())rejected.run();
    }
    synchronized void cancelReplaceable(){getQueue().removeIf(task->task instanceof Keyed);}
    synchronized void cancelPending(Object key){
        getQueue().removeIf(task->task instanceof Keyed&&Objects.equals(((Keyed)task).key,key));
    }
}
