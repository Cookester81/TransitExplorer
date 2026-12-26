package org.transitexplorer.veilocity;

import java.util.*;

public final class ExplorationBookmarksTest {
    private static int checks=0;
    private static void check(boolean result,String message){checks++;if(!result)throw new AssertionError(message);}
    public static void main(String[] args){
        ExplorationBookmarks<String> preview=new ExplorationBookmarks<>();
        Object a=new Object(),b=new Object(),c=new Object();
        Map<String,String> saved=new LinkedHashMap<>();
        saved.put("existing","Previously saved stop");
        check(preview.isEmpty(),"New board has no provisional leg");
        preview.add(a,"existing","Alternate alighting stop");
        check(preview.containsScope(a)&&preview.contains("existing"),"Child owns its selection");
        check("Alternate alighting stop".equals(preview.get("existing")),"Temporary replacement is visible");
        check("Previously saved stop".equals(saved.get("existing")),"Stored leg untouched");
        preview.add(b,"second","Next interchange");
        preview.add(c,"existing","Later alighting stop");
        check(preview.latest().size()==2,"Repeated trip uses latest selected alighting");
        check("Later alighting stop".equals(preview.get("existing")),"Deepest replacement wins");
        check(preview.removeScope(c),"Back removes one child");
        check("Alternate alighting stop".equals(preview.get("existing")),"Back reveals earlier provisional stop");
        check(preview.contains("second"),"Other selections retained");
        check(!preview.removeScope(c),"Repeated cleanup is harmless");
        check(preview.removeScope(b)&&!preview.contains("second"),"Back removes second leg only");
        check(preview.removeScope(a)&&preview.isEmpty(),"Back to root clears transient chain");
        check("Previously saved stop".equals(saved.get("existing")),"Existing manual chart restored");
        preview.add(a,"first","A");preview.add(b,"second","B");
        check(new ArrayList<>(preview.keys()).equals(Arrays.asList("first","second")),"Commit preserves selection order");
        saved.putAll(preview.latest());preview.clear();
        check(saved.size()==3&&"A".equals(saved.get("first"))&&"B".equals(saved.get("second")),"Commit keeps existing plus new legs");
        check(!preview.removeScope(b)&&saved.containsKey("second"),"Dismiss after commit cannot undo it");
        preview.add(a,"first","A2");preview.add(b,"first","A3");
        check(preview.removeKey("first")&&preview.isEmpty(),"Explicit unbookmark removes all provisional occurrences");
        preview.add(a,"second","B2");
        check(preview.clear()&&preview.isEmpty()&&!preview.removeScope(a),"Clear cannot later restore a preview");
        check(ExplorationBookmarks.eligible(false,true,100,100,true),"Valid equal scheduled minute");
        check(ExplorationBookmarks.eligible(false,true,100,120,true),"Valid later stop");
        check(!ExplorationBookmarks.eligible(false,false,100,120,true),"No alighting or boarding row");
        check(!ExplorationBookmarks.eligible(true,true,100,120,true),"Explore map browsing is read only");
        check(!ExplorationBookmarks.eligible(false,true,100,99,true),"No backward time");
        check(!ExplorationBookmarks.eligible(false,true,Long.MIN_VALUE,120,true),"No missing departure");
        check(!ExplorationBookmarks.eligible(false,true,100,Long.MIN_VALUE,true),"No missing arrival");
        check(!ExplorationBookmarks.eligible(false,true,100,120,false),"No missing boarding stop");
        System.out.println("ExplorationBookmarks: "+checks+" checks passed");
    }
}
