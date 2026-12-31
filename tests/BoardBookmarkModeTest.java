package org.transitexplorer.veilocity;

public final class BoardBookmarkModeTest {
    private static int checks=0;
    private static void check(boolean ok,String message) {
        checks++;
        if(!ok)throw new AssertionError(message);
    }
    public static void main(String[] args) {
        int start=BoardBookmarkMode.START,stop=BoardBookmarkMode.STOP,gold=BoardBookmarkMode.DEPARTURE;
        String[] boarding={"DRT","1936","Glenanna Southbound @ Kingston"};
        String[] downstream={"DRT","1915","Glenanna Southbound @ The Esplanade"};
        String[] otherProvider={"GO","1936","Different operator"};
        String[] address={"ADDRESS","1.0,2.0","Example address"};
        check(BoardBookmarkMode.defaultRole(false)==start,"No origin: default to green");
        check(BoardBookmarkMode.defaultRole(true)==gold,"Selected origin: default to gold");
        check(BoardBookmarkMode.activeRole(false,stop)==stop,"Explicit red selection overrides automatic default");
        check(BoardBookmarkMode.activeRole(false,start)==start,"Green active");
        check(BoardBookmarkMode.activeRole(false,stop)==stop,"Red active");
        check(BoardBookmarkMode.activeRole(true,start)==gold,"Gold overrides Start");
        check(BoardBookmarkMode.activeRole(true,stop)==gold,"Gold overrides Stop");
        check(BoardBookmarkMode.activeRole(false,0)==start,"Invalid endpoint defaults to Start");
        check(BoardBookmarkMode.isEndpoint(start)&&BoardBookmarkMode.isEndpoint(stop),"Endpoint roles");
        check(!BoardBookmarkMode.isEndpoint(gold)&&!BoardBookmarkMode.isEndpoint(0),"Gold is not an endpoint");
        for(boolean departureSaved:new boolean[]{false,true}) {
            for(String[] assignedStart:new String[][]{null,boarding,downstream,address,otherProvider}) {
                for(String[] assignedStop:new String[][]{null,boarding,downstream,address,otherProvider}) {
                    for(String[] item:new String[][]{boarding,downstream,address,otherProvider}) {
                        check(BoardBookmarkMode.isSaved(start,item,assignedStart,assignedStop,departureSaved)==(item==assignedStart),"Start independent of departure and Stop");
                        check(BoardBookmarkMode.isSaved(stop,item,assignedStart,assignedStop,departureSaved)==(item==assignedStop),"Stop independent of departure and Start");
                        check(BoardBookmarkMode.isSaved(gold,item,assignedStart,assignedStop,departureSaved)==departureSaved,"Gold independent of endpoints");
                    }
                }
            }
        }
        check(BoardBookmarkMode.matches(boarding,new String[]{"DRT","1936","Updated label"}),"Stable feed and stop ID");
        check(!BoardBookmarkMode.matches(boarding,otherProvider),"Provider IDs must not collide");
        check(!BoardBookmarkMode.matches(boarding,null),"No selected endpoint");
        check(!BoardBookmarkMode.matches(boarding,new String[]{"DRT"}),"Malformed endpoint");
        check(!BoardBookmarkMode.isSaved(0,boarding,boarding,boarding,true),"Invalid mode cannot bookmark");
        System.out.println("BoardBookmarkMode: "+checks+" checks passed");
    }
}
