package org.transitexplorer.veilocity;

import java.util.*;

/** Independent checks of the shared stop/departure transport policy. */
public final class BoardTransportModeTest {
    private static int checks;
    private static void check(boolean pass,String message){
        checks++;
        if(!pass)throw new AssertionError(message);
    }
    public static void main(String[] args){
        int rail=BoardTransportMode.RAIL, subway=BoardTransportMode.SUBWAY,
            bus=BoardTransportMode.BUS, unknown=BoardTransportMode.UNKNOWN;
        String[] categories={"Train","Subway","Bus","Unknown transport"};
        int[] bits={rail,subway,bus,unknown};
        Object[][] routes={
            {"3","GO","92",rail},{"3","GO","94",rail},{"2","GO","LE",rail},{"700","GO","94",rail},{"200","GO","41",rail},
            {"2","UP","UP",rail},{"1","TTC","1",subway},{"402","TTC","2",subway},
            {"3","DRT","900",bus},{"3","YRT","165",bus},{"3","TTC","112",bus},
            {"0","TTC","504",bus},{"900","TTC","504",bus},{"702","YRT","165",bus},
            {"","GO","94",rail},{"","GO","92A",rail},{"","GO","LE",rail},{"","DRT","121",bus},
            {"","TTC","1",subway},{"","TTC","504",bus},
            {null,"OTHER",null,unknown},{"4","OTHER","F",0}
        };
        for(Object[] r:routes)check(BoardTransportMode.routeBit((String)r[0],(String)r[1],(String)r[2])==(int)r[3],
                "classification "+Arrays.toString(r));
        for(Object[] r:routes){
            String type=(String)r[0],network=(String)r[1],route=(String)r[2];
            int expected=(int)r[3];
            String expectedGlyph=expected==rail?"Train":expected==subway?"Subway":expected==bus?"Bus":"Unknown transport";
            if("GO".equals(network)&&("92".equals(route)||"94".equals(route)||"41".equals(route)||"92A".equals(route)))expectedGlyph="GO Bus";
            check(BoardTransportMode.routeGlyphCategory(type,network,route).equals(expectedGlyph),
                  "correct vehicle glyph, independent of filter "+Arrays.toString(r));
        }
        check(BoardTransportMode.routeGlyphCategory("2","GO","94").equals("Train"),"explicit rail type takes precedence over route name");
        check(BoardTransportMode.routeGlyphCategory("3","GO","LE").equals("GO Bus"),"explicit bus type takes precedence over route name");
        check(BoardTransportMode.categoryLabel("Train").equals("GO Bus / Rail"),"rail filter label");
        check(BoardTransportMode.categoryLabel("Bus").equals("Bus / Streetcar"),"bus filter label");
        check(BoardTransportMode.categoryLabel("Subway").equals("Subway"),"subway filter label");
        check(BoardTransportMode.routeDescription("3","GO","94").equals("GO Bus; GO Bus / Rail filter"),"actual GO bus accessibility");
        check(BoardTransportMode.routeDescription("0","TTC","504").equals("Streetcar; Bus / Streetcar filter"),"actual streetcar accessibility");
        check(BoardTransportMode.routeDescription("1","TTC","1").equals("Subway"),"subway accessibility");
        for(int selected=0;selected<16;selected++){
            Set<String> names=new HashSet<>();
            for(int i=0;i<4;i++)if((selected&bits[i])!=0)names.add(categories[i]);
            check(BoardTransportMode.selectedMask(names)==selected,"selected mask "+selected);
            for(int served=0;served<16;served++){
                boolean expected=(selected&served)!=0;
                check(BoardTransportMode.matches(selected,served)==expected,"departure match "+selected+" "+served);
                check(BoardTransportMode.visible("DRT",selected,served)==expected,"stop match "+selected+" "+served);
            }
            check(!BoardTransportMode.visible("GO",selected,BoardTransportMode.PENDING),"pending stop must not flash on screen");
            check(BoardTransportMode.visible("ADDRESS",selected,0),"addresses independent of transport");
            check(BoardTransportMode.visible("PDF",selected,0)==((selected&rail)!=0),"GO PDF fallback");
        }
        check(!BoardTransportMode.visible("DRT",rail|unknown,bus),"local-only stop hidden while GO/rail enabled");
        check(BoardTransportMode.visible("GO",rail|unknown,rail),"GO bus/rail stop visible");
        check(BoardTransportMode.visible("TTC",subway,subway|bus),"mixed-mode station visible");
        check(!BoardTransportMode.visible("GO",unknown,rail),"all three main icons off excludes known GO service");
        System.out.println("BoardTransportMode: "+checks+" checks passed");
    }
}
