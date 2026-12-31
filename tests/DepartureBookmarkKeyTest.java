package org.transitexplorer.veilocity;
import java.util.*;

public final class DepartureBookmarkKeyTest {
    private static int checks;
    private static void check(boolean condition){
        checks++;if(!condition)throw new AssertionError("Bookmark key check "+checks+" failed");
    }
    public static void main(String[] args){
        String first="DRT|trip112|2026-12-24|10";
        String other="DRT|trip118|2026-12-24|20";
        check(Arrays.equals(DepartureBookmarkKey.parts(first),new String[]{"DRT","trip112","2026-12-24","10"}));
        check(Arrays.equals(DepartureBookmarkKey.parts("GO|trip|with|pipes|2026-12-24|3"),
                new String[]{"GO","trip|with|pipes","2026-12-24","3"}));
        for(String invalid:new String[]{null,"","DRT|trip","DRT||2026-12-24|10","|trip|2026-12-24|10",
                "DRT|trip|not-a-date|10","DRT|trip|2026-12-24|","DRT|trip||10"})
            check(DepartureBookmarkKey.parts(invalid)==null);
        Set<String> marks=new HashSet<>();
        Set<String> departures=new HashSet<>(Arrays.asList(first,other));
        check(!DepartureBookmarkKey.containsSaved(marks,departures));
        marks.add(first);check(DepartureBookmarkKey.containsSaved(marks,departures));
        marks.add(other);marks.remove(first);check(DepartureBookmarkKey.containsSaved(marks,departures));
        marks.remove(other);check(!DepartureBookmarkKey.containsSaved(marks,departures));
        marks.add("DRT|unrelated|2026-12-24|30");check(!DepartureBookmarkKey.containsSaved(marks,departures));
        check(!DepartureBookmarkKey.containsSaved(marks,null));
        check(!DepartureBookmarkKey.containsSaved(marks,Collections.emptySet()));
        System.out.println("DepartureBookmarkKey: "+checks+" checks passed");
    }
}
