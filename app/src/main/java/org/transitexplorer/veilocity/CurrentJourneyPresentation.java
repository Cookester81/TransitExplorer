package org.transitexplorer.veilocity;

/** Keeps the Journey subtitle accurate while preserving the saved journey name. */
final class CurrentJourneyPresentation {
    private CurrentJourneyPresentation() {}

    private static boolean sameEndpoint(String[] a,String[] b){
        return a==null?b==null:BoardBookmarkMode.matches(a,b);
    }

    private static String endpointLabel(String[] endpoint){
        return endpoint==null||endpoint.length<3||endpoint[2]==null?"":endpoint[2].trim();
    }

    static String subtitle(String savedName,boolean hasSnapshot,String[] savedStart,
                           String[] savedStop,String[] start,String[] stop){
        if(hasSnapshot&&sameEndpoint(savedStart,start)&&sameEndpoint(savedStop,stop)
                &&savedName!=null&&!savedName.trim().isEmpty())return savedName;
        String from=endpointLabel(start),to=endpointLabel(stop);
        if(!from.isEmpty()&&!to.isEmpty())return from+" to "+to;
        if(!from.isEmpty())return "Start: "+from;
        if(!to.isEmpty())return "Stop: "+to;
        return "Unsaved journey";
    }
}
