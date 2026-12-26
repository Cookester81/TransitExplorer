package org.transitexplorer.veilocity;

public final class GuidedExplorationTest {
    private static void require(boolean ok,String why){if(!ok)throw new AssertionError(why);}
    public static void main(String[] args){
        double[] origin={43.8,-79.1}, goal={43.8,-79.55};
        double initial=GuidedExploration.remaining(origin,goal);
        double west=GuidedExploration.remaining(new double[]{43.8,-79.4},goal);
        double east=GuidedExploration.remaining(new double[]{43.8,-79.05},goal);
        require(initial>35000&&initial<37000,"Distance measured in metres");
        require(GuidedExploration.meaningful(initial,west),"Meaningful westward progress");
        require(!GuidedExploration.meaningful(initial,east),"Wrong-way stop not suggested");
        require(!GuidedExploration.meaningful(initial,initial-50),"Trivial progress ignored");
        require(!GuidedExploration.meaningful(450,0),"Already inside destination area");
        require(!GuidedExploration.meaningful(initial,GuidedExploration.remaining(null,goal)),"Unknown coordinates ignored");
        require(Double.isInfinite(GuidedExploration.remaining(new double[]{91,-79},goal)),"Invalid coordinates ignored");
        require(GuidedExploration.interchange("Yorkdale Bus Terminal","0"),"Named terminal");
        require(GuidedExploration.interchange("Hub","1"),"GTFS station");
        require(!GuidedExploration.interchange("Kingston Rd. @ Whites","0"),"Ordinary road stop");
        GuidedExploration.Suggestions hints=new GuidedExploration.Suggestions(36000);
        hints.consider(1,36500,true,"Wrong way");
        hints.consider(2,22000,true,"Scarborough Centre Bus Terminal");
        hints.consider(3,12500,true,"York Mills Bus Terminal");
        hints.consider(4,12000,true,"York Mills Bus Terminal");
        hints.consider(5,18000,true,"Scarborough Centre Bus Terminal");
        hints.consider(6,9000,false,"Ordinary closest stop");
        require(hints.closest==6&&hints.nearest==9000,"Closest stop found regardless of hub");
        require(hints.firstHub==4&&hints.secondHub==5,"Two distinct closest hubs");
        require(!hints.suggested(1)&&!hints.suggested(2)&&!hints.suggested(3),"No conflicting duplicate hints");
        require(hints.suggested(4)&&hints.suggested(5)&&hints.suggested(6),"At most three hints");
        hints.consider(7,8000,true,"Scarborough Centre Bus Terminal");
        require(hints.firstHub==7&&hints.secondHub==4&&hints.closest==7,"Later repeated hub improves candidate");
        System.out.println("GuidedExplorationTest passed.");
    }
}
