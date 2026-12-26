package org.transitexplorer.veilocity;

import java.util.*;

/** Transient selections owned by the onward board they opened.
 *  No preference writes until the user explicitly opens Journey.
 */
final class ExplorationBookmarks<T> {
    private static final class Entry<T> {
        final String key;
        final T value;
        Entry(String key,T value){this.key=key;this.value=value;}
    }
    private final LinkedHashMap<Object,Entry<T>> entries=new LinkedHashMap<>();

    static boolean eligible(boolean browsing,boolean canAlight,long departure,long arrival,boolean hasBoarding){
        return !browsing&&canAlight&&hasBoarding&&departure!=Long.MIN_VALUE&&arrival!=Long.MIN_VALUE&&arrival>=departure;
    }
    synchronized void add(Object scope,String key,T value){
        Objects.requireNonNull(scope);Objects.requireNonNull(key);Objects.requireNonNull(value);
        entries.remove(scope);
        entries.put(scope,new Entry<>(key,value));
    }
    synchronized boolean containsScope(Object scope){return entries.containsKey(scope);}
    synchronized boolean removeScope(Object scope){return entries.remove(scope)!=null;}
    synchronized boolean removeKey(String key){return entries.values().removeIf(entry->entry.key.equals(key));}
    synchronized boolean clear(){boolean changed=!entries.isEmpty();entries.clear();return changed;}
    synchronized boolean isEmpty(){return entries.isEmpty();}
    synchronized boolean contains(String key){
        for(Entry<T> entry:entries.values())if(entry.key.equals(key))return true;
        return false;
    }
    synchronized T get(String key){
        T value=null;
        for(Entry<T> entry:entries.values())if(entry.key.equals(key))value=entry.value;
        return value;
    }
    synchronized Map<String,T> latest(){
        LinkedHashMap<String,T> result=new LinkedHashMap<>();
        for(Entry<T> entry:entries.values())result.put(entry.key,entry.value);
        return result;
    }
    synchronized Set<String> keys(){return new LinkedHashSet<>(latest().keySet());}
}
