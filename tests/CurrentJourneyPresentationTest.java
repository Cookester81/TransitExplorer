package org.transitexplorer.veilocity;

public final class CurrentJourneyPresentationTest {
    private static int checks;
    private static void check(String actual,String expected){
        checks++;
        if(!actual.equals(expected))throw new AssertionError("Expected "+expected+", got "+actual);
    }
    public static void main(String[] args){
        String[] oldStart={"GO","1","Kingston Road"};
        String[] oldStop={"ADDRESS","1.0,2.0","Vaughan"};
        String[] newStart={"DRT","93192","Fieldlight"};
        String[] newStop={"DRT","1936","Liverpool"};
        check(CurrentJourneyPresentation.subtitle("Work commute",true,oldStart,oldStop,oldStart,oldStop),"Work commute");
        check(CurrentJourneyPresentation.subtitle("Kingston Road to Vaughan",true,oldStart,oldStop,newStart,newStop),"Fieldlight to Liverpool");
        check(CurrentJourneyPresentation.subtitle("Work commute",true,oldStart,oldStop,newStart,oldStop),"Fieldlight to Vaughan");
        check(CurrentJourneyPresentation.subtitle("Work commute",true,oldStart,oldStop,oldStart,newStop),"Kingston Road to Liverpool");
        check(CurrentJourneyPresentation.subtitle("Work commute",true,oldStart,oldStop,newStart,null),"Start: Fieldlight");
        check(CurrentJourneyPresentation.subtitle("Work commute",true,oldStart,oldStop,null,newStop),"Stop: Liverpool");
        check(CurrentJourneyPresentation.subtitle("Work commute",true,oldStart,oldStop,null,null),"Unsaved journey");
        check(CurrentJourneyPresentation.subtitle("Stale title",false,null,null,newStart,newStop),"Fieldlight to Liverpool");
        check(CurrentJourneyPresentation.subtitle("",true,newStart,newStop,newStart,newStop),"Fieldlight to Liverpool");
        check(CurrentJourneyPresentation.subtitle(null,false,null,null,null,null),"Unsaved journey");
        check(CurrentJourneyPresentation.subtitle("Custom name",true,newStart,null,newStart,null),"Custom name");
        check(CurrentJourneyPresentation.subtitle("Custom name",true,newStart,newStop,new String[]{"DRT","93192","Improved name"},newStop),"Custom name");
        check(CurrentJourneyPresentation.subtitle("Custom name",true,newStart,newStop,new String[]{"GO","93192","Different operator"},newStop),"Different operator to Liverpool");
        System.out.println("CurrentJourneyPresentation: "+checks+" checks passed");
    }
}
