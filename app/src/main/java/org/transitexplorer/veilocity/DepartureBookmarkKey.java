package org.transitexplorer.veilocity;

import java.util.*;

final class DepartureBookmarkKey {
    private DepartureBookmarkKey() {}

    /** Existing saved mark format: feed | trip | service date | stop sequence. */
    static String[] parts(String key){
        if(key==null)return null;
        int first=key.indexOf('|'),last=key.lastIndexOf('|');
        if(first<=0||last<=first||last==key.length()-1)return null;
        int date=key.lastIndexOf('|',last-1);
        if(date<=first+1||date==last-1)return null;
        try{java.time.LocalDate.parse(key.substring(date+1,last));}
        catch(java.time.DateTimeException invalid){return null;}
        return new String[]{key.substring(0,first),key.substring(first+1,date),
                key.substring(date+1,last),key.substring(last+1)};
    }
    static boolean containsSaved(Set<String> saved,Collection<String> candidates){
        if(candidates==null||saved.isEmpty())return false;
        for(String candidate:candidates)if(saved.contains(candidate))return true;
        return false;
    }
}
