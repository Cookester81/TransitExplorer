package org.transitexplorer.veilocity;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
public final class ResourceExecutorTest {
    static void require(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    public static void main(String[] args)throws Exception{
        AtomicInteger rejected=new AtomicInteger();
        ResourceExecutor executor=new ResourceExecutor("test",2,rejected::incrementAndGet);
        CountDownLatch started=new CountDownLatch(1), release=new CountDownLatch(1);
        List<Integer> ran=Collections.synchronizedList(new ArrayList<>());
        executor.execute(()->{started.countDown();try{release.await();}catch(InterruptedException e){Thread.currentThread().interrupt();}});
        try {
            require(started.await(3,TimeUnit.SECONDS),"worker started");
            executor.executeLatest("map",()->ran.add(1));
            executor.executeLatest("map",()->ran.add(2));
            executor.execute(()->ran.add(3));
            executor.execute(()->ran.add(4));
            require(executor.getQueue().size()==2&&rejected.get()==1,"bounded queue and explicit rejection");
            executor.cancelPending("map");
            executor.executeLatest("map",()->ran.add(5));
        }finally{release.countDown();executor.shutdown();}
        require(executor.awaitTermination(3,TimeUnit.SECONDS),"termination");
        require(ran.equals(List.of(3,5)),"obsolete work never executes, FIFO preserved");
        System.out.println("ResourceExecutorTest passed");
    }
}
