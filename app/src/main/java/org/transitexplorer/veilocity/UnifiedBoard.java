package org.transitexplorer.veilocity;

import android.app.*;
import android.content.ClipData;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.location.Location;
import android.os.CancellationSignal;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.*;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import org.json.JSONArray;

/**
 * The single Board screen used for New Journey, nearby/typed stop results,
 * map-selected stops and onward scheduled departure boards. All controls
 * share one compact panel; nearby results and a station's departure rows
 * retain their independent scroll positions.
 */
final class UnifiedBoard extends Dialog {
    private final MainActivity a;
    private final SharedPreferences prefs;
    private final String[] stationStop;
    private final DepartureFavourite favourite;
    private final long incoming;
    private final boolean journeyOrigin;
    private final boolean[] confirmingLeave={false};
    private boolean searchMode, forceNearbySearch, suppressQuery, stationLoaded, stationDirty, searchDirty;
    private int stationScroll, searchScroll;
    private static final String LOCAL_SEARCH_RETRY="No matching routes or stops. Search address";
    private String searchStatus="Nearby stops", lastStartKey="", lastStopKey="";
    private LinearLayout stationBody, resultHost, stationHeaderMarks;
    private Button stationSearchButton;
    private TextView endpointStatus, stationSubtitle;
    private final MainActivity.BoardFilter settings = new MainActivity.BoardFilter();
    private final LinkedHashMap<String, StopEntry> entries = new LinkedHashMap<>();
    private final ArrayList<Result> matches = new ArrayList<>();
    private final ArrayList<RouteResult> routeMatches=new ArrayList<>();
    private final LinkedHashMap<String,RouteEntry> routeEntries=new LinkedHashMap<>();
    private final String[] directions = {"All", "↑ N", "↓ S", "← W", "→ E"};
    private final String[] directionLabels = {"All", "North", "South", "West", "East"};
    private LocalDateTime window = LocalDateTime.now(ZoneId.of("America/Toronto")).withSecond(0).withNano(0);
    private LinearLayout panel, results;
    private MainActivity.ScalingBoardScroll scroll;
    private EditText query;
    private TextView resultHeader, pinnedResultsHeading, regularResultsHeading, directionNotice;
    private final Button[] compassButtons=new Button[5];
    private static final int DEPARTURE_FLAG=BoardBookmarkMode.DEPARTURE;
    private Button green, gold, red, date, interval;
    private boolean departureBookmarkMode;
    private Set<String> savedDepartureMarks=Collections.emptySet();
    private Map<String,Set<String>> indexedBookmarkKeys=Collections.emptyMap();
    private volatile int bookmarkGeneration;
    private final Object directionWorkKey=new Object(), bookmarkWorkKey=new Object(), searchWorkKey=new Object();
    private final Runnable lookupParentBookmarks=this::loadParentBookmarks;
    private final SharedPreferences.OnSharedPreferenceChangeListener departureMarkListener=(preferences,key)->{
        if("departureMarks".equals(key)&&!this.disposed){
            savedDepartureMarks=currentDepartureMarks();
            refreshStackedIndicators();
            for(RouteEntry entry:routeEntries.values())entry.filter.refreshExplorationRows();
            requestParentBookmarks();
        }else if("chartedJourney".equals(key)&&!this.disposed){
            refreshDepartureBookmarkRows();
        }
    };
    private int endpoint = 9, generation = 0;
    private boolean disposed, onlineResults, followLocation;
    private CancellationSignal directionSignal, stopSearchSignal;
    private final Runnable lookup = this::searchStops;
    private final Runnable gpsTick = new Runnable() {
        @Override public void run() {
            if (disposed || !followLocation) return;
            if (isShowing() && panel.hasWindowFocus()) a.refreshVisibleGpsRows(searchMode?results:stationBody);
            a.handler.postDelayed(this, 30000);
        }
    };

    UnifiedBoard(MainActivity activity,String[] stop,long incomingTime,boolean fromJourney,
                 boolean browsing,boolean live,String heading,boolean autoBookmark) {
        this(activity,stop,incomingTime,fromJourney,browsing,live,heading,autoBookmark,null);
    }

    UnifiedBoard(MainActivity activity,String[] stop,long incomingTime,boolean fromJourney,
                 boolean browsing,boolean live,String heading,boolean autoBookmark,DepartureFavourite favourite) {
        super(activity, R.style.TransitTheme);
        this.favourite=favourite;
        a = activity;
        prefs = a.getPreferences(0);
        savedDepartureMarks=a.visibleDepartureMarks();
        stationStop=stop==null?null:stop.clone();
        if(stationStop!=null&&(stationStop[2]==null||stationStop[2].trim().isEmpty())){
            stationStop[2]=a.chartName(stationStop[0],stationStop[1]);
            if(stationStop[2]==null||stationStop[2].isEmpty())stationStop[2]="Stop "+stationStop[1];
        }
        incoming=incomingTime;
        journeyOrigin=fromJourney;
        searchMode=stationStop==null;
        settings.owner=this;
        settings.endpointDrop=(role,item)->{if(!disposed)setEndpoint(role,item,false);};
        settings.bookmarkRole=()->BoardBookmarkMode.activeRole(departureBookmarkMode,endpoint);
        settings.endpointToggle=(role,item)->{if(!disposed)toggleEndpoint(role,item);};
        settings.selectDepartureBookmark=()->{if(!disposed)selectDepartureBookmark();};
        settings.direction=heading==null?"All":heading;
        settings.live=live;
        settings.browsing=browsing;
        settings.autoBookmark=autoBookmark;
        if(favourite!=null&&!favourite.isStation()){
            settings.routeId=favourite.routeId;
            settings.routeHead=favourite.head;
            settings.routePlatforms=Collections.singletonList(stationStop);
            settings.favourite=true;
        }
        if(incoming!=Long.MIN_VALUE)
            window=LocalDate.ofEpochDay(Math.floorDiv(incoming,86400)).atStartOfDay()
                    .plusSeconds(Math.floorMod(incoming,86400)).withSecond(0).withNano(0);
        settings.nearbySubway = prefs.getBoolean("nearbySubway", true);
        settings.futureFallback = prefs.getBoolean("futureFallback", true);
        settings.expiredFallback = prefs.getBoolean("expiredFallback", true);
    }

    private int dp(int n) { return a.dp46(n); }
    private LinearLayout column() {
        LinearLayout view = new LinearLayout(a);
        view.setOrientation(LinearLayout.VERTICAL);
        return view;
    }
    private LinearLayout row(LinearLayout host) {
        LinearLayout view = new LinearLayout(a);
        view.setGravity(Gravity.CENTER_VERTICAL);
        host.addView(view, new LinearLayout.LayoutParams(-1, -2));
        return view;
    }
    private Button weighted(LinearLayout host, String label, Runnable click) {
        Button b = a.roundedButton();
        b.setText(label);
        b.setMinWidth(0); b.setMinimumWidth(0);
        b.setMinHeight(dp(48)); b.setMinimumHeight(dp(48));
        b.setTextSize(14);
        b.setPadding(dp(5),0,dp(5),0);
        b.setOnClickListener(v -> click.run());
        host.addView(b, new LinearLayout.LayoutParams(0, -2, 1));
        return b;
    }
    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) a.getSystemService(MainActivity.INPUT_METHOD_SERVICE);
        View focused = getCurrentFocus();
        if (imm != null && focused != null) imm.hideSoftInputFromWindow(focused.getWindowToken(), 0);
    }
    void open() {
        setCanceledOnTouchOutside(false);
        panel = column();
        panel.setPadding(dp(12), dp(8), dp(12), dp(8));
        panel.setBackground(a.goldPanel(0xff303236, 20));
        panel.setFocusableInTouchMode(true);

        LinearLayout title = row(panel);
        LinearLayout titles=column();
        TextView boardHeading=a.digitalBoardLabel(stationStop==null?"DEPARTURE BOARD":stationStop[2],a.screenTitleColor(),23);
        boardHeading.setAccessibilityHeading(true);
        titles.addView(boardHeading);
        title.addView(titles,new LinearLayout.LayoutParams(0,-2,1));
        if(stationStop!=null){
            stationHeaderMarks=new LinearLayout(a);stationHeaderMarks.setGravity(Gravity.CENTER_VERTICAL);
            title.addView(stationHeaderMarks,new LinearLayout.LayoutParams(-2,-2));
            a.installBoardEndpointDrop(title,()->stationStop,settings.endpointDrop);
        }
        Button close = a.roundedButton();
        close.setText("×"); close.setTextSize(24); close.setPadding(0,0,0,0);
        close.setMinWidth(0); close.setMinimumWidth(0);
        close.setContentDescription("Close boards");
        title.addView(close, new LinearLayout.LayoutParams(dp(48),dp(48)));
        close.setOnClickListener(v -> leaveBoards(journeyOrigin));
        // Keep the full-station star separate from the existing journey
        // map/bookmark header controls to preserve room for long station names.
        if(stationStop!=null){
            LinearLayout status=row(panel);
            stationSubtitle=a.boardLabel("",0xffcccccc,13);
            status.addView(stationSubtitle,new LinearLayout.LayoutParams(0,-2,1));
            a.addStationFavouriteIcon(status,stationStop);
            updateExplorationStatus();
        }

        // One genuine vertical layout, with no hidden or translated page.
        // Vertical scrolling is only needed if the panel is resized or the
        // keyboard/small screen reduces the space available.
        ScrollView controlsViewport = new ScrollView(a);
        controlsViewport.setVerticalScrollBarEnabled(false);
        LinearLayout controls=column();
        controlsViewport.addView(controls,new ScrollView.LayoutParams(-1,-2));
        LinearLayout.LayoutParams controlsParams = new LinearLayout.LayoutParams(-1,0);
        controlsParams.topMargin = dp(8);
        panel.addView(controlsViewport,controlsParams);
        makeCompassControls(controls);
        makeBoardControls(controls);
        makeStationToggle(controls);
        makeJourneySearch(controls);
        if(!prefs.contains("unifiedBoardControlsFraction")){
            prefs.edit().putFloat("unifiedBoardControlsFraction",prefs.getFloat("plannerControlsFraction",1f))
                .putFloat("unifiedBoardControlsLastFraction",prefs.getFloat("plannerControlsLastFraction",1f)).apply();
        }
        a.installResizableControls(panel,controlsViewport,controls,
                "unifiedBoardControlsFraction","unifiedBoardControlsLastFraction","Departure board controls");

        LinearLayout flags = row(panel);
        flags.setGravity(Gravity.CENTER);
        green = flag(flags, 9, 0xff71ad79);
        gold = flag(flags, DEPARTURE_FLAG, 0xffe6c454);
        red = flag(flags, 8, 0xffe98080);
        Button clear = a.roundedButton();
        clear.setText("");clear.setMinWidth(0);clear.setMinimumWidth(0);
        clear.setMinHeight(0);clear.setMinimumHeight(0);
        clear.setPadding(dp(12),dp(12),dp(12),dp(12));clear.setGravity(Gravity.CENTER);
        clear.setBackgroundColor(0x00000000);clear.setBackgroundTintList(null);
        android.graphics.drawable.Drawable clearIcon=a.clearAllBookmarksIcon();
        clearIcon.setBounds(0,0,dp(24),dp(24));
        clear.setCompoundDrawables(null,clearIcon,null,null);clear.setCompoundDrawablePadding(0);
        clear.setContentDescription("Clear all bookmarks");
        clear.setTooltipText("Clear all bookmarks");
        flags.addView(clear, new LinearLayout.LayoutParams(dp(48),dp(48)));
        clear.setOnClickListener(v -> confirmClearAllBookmarks());
        ImageButton journey=a.resultMapButton("Journey",()->{hideKeyboard();leaveBoards(true,true);});
        journey.setImageResource(R.drawable.ic_journey_route);
        journey.setContentDescription("Keep explored legs and open Journey");
        journey.setTooltipText("Keep explored legs and open Journey");
        flags.addView(journey,new LinearLayout.LayoutParams(dp(48),dp(48)));
        endpointStatus=a.boardLabel("",0xffe6dda3,12);
        panel.addView(endpointStatus,new LinearLayout.LayoutParams(-1,-2));
        resultHeader = a.boardLabel("Nearby stops", 0xffe6dda3, 14);
        resultHeader.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
        panel.addView(resultHeader);
        scroll = a.new ScalingBoardScroll(resultHeader, false);
        scroll.setVerticalScrollBarEnabled(false);
        panel.addView(scroll, new LinearLayout.LayoutParams(-1,0,1));
        resultHost=column();
        stationBody=column();results=column();
        resultHost.addView(stationBody,new LinearLayout.LayoutParams(-1,-2));
        resultHost.addView(results,new LinearLayout.LayoutParams(-1,-2));
        scroll.addView(resultHost,new ScrollView.LayoutParams(-1,-2));
        stationBody.setVisibility(searchMode?View.GONE:View.VISIBLE);
        results.setVisibility(searchMode?View.VISIBLE:View.GONE);
        scroll.setDepartureHeader(!searchMode);
        rememberEndpoints();
        selectDefaultBookmarkMode();
        updateSearchButton();
        panel.requestFocus();
        setContentView(panel);
        setOnDismissListener(d -> {
            disposed = true; generation++;
            cancelStopSearch();cancelDirections();
            bookmarkGeneration++;a.stopDirectionWorker.cancelPending(bookmarkWorkKey);
            a.handler.removeCallbacks(lookupParentBookmarks);
            prefs.unregisterOnSharedPreferenceChangeListener(departureMarkListener);
            a.handler.removeCallbacks(lookup);
            pauseFollow();
            stationBody.setTag(null);settings.collapseRows.clear();settings.bookmarkRows.clear();
            for (StopEntry entry : entries.values()) entry.invalidate();
            for(RouteEntry entry:routeEntries.values())entry.invalidate();
            a.activeDepartureBoards.remove(this);
            a.discardExplorationBookmark(this);
            if(a.activeDepartureBoards.isEmpty()&&!a.isDestroyed()&&!a.isFinishing()&&!a.worker.isShutdown())
                a.fitJourneyOnClose();
        });
        show();
        prefs.registerOnSharedPreferenceChangeListener(departureMarkListener);
        a.activeDepartureBoards.add(this);
        panel.getViewTreeObserver().addOnWindowFocusChangeListener(focused->{
            if(focused&&!disposed){syncExternalEndpoints();syncEstimatePreferences();}
        });
        Window win = getWindow();
        if (win != null) {
            win.setLayout(-1,-1);
            win.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                    | WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        }
        if (a.stationGps != null) a.stationGps.start();
        a.askLocation();
        if(searchMode)searchStops();else loadStation();
    }

    @Override public void onBackPressed(){
        if(stationStop!=null&&searchMode){restoreStation();return;}
        if(a.activeDepartureBoards.indexOf(this)>0){a.discardExplorationBookmark(this);dismiss();return;}
        leaveBoards(journeyOrigin);
    }
    private void leaveBoards(boolean toJourney){leaveBoards(toJourney,false);}
    private void leaveBoards(boolean toJourney,boolean keepExplored){
        a.confirmBoardLeave(this,confirmingLeave,keepExplored,()->{
            if(!keepExplored||a.commitExplorationBookmarks())a.exitDepartureBoards(toJourney);
        });
    }
    private Set<String> currentDepartureMarks(){return a.visibleDepartureMarks();}
    private void updateExplorationStatus(){
        if(stationSubtitle==null)return;
        boolean selected=a.explorationBookmarks.containsScope(this);
        stationSubtitle.setText(selected?"Selected stop • Back to undo":favourite!=null&&!favourite.isStation()?
                "Favourite • "+a.operatorName(favourite.feed)+" "+favourite.route+
                    (favourite.head.isEmpty()?"":" • "+favourite.head):
                settings.browsing?"Explore Area • Scheduled departures":"Scheduled departures");
        android.graphics.drawable.Drawable icon=selected?a.bookmarkIcon(true,0xffe6c454):null;
        if(icon!=null)icon.setBounds(0,0,dp(16),dp(16));
        stationSubtitle.setCompoundDrawablesRelative(icon,null,null,null);
        stationSubtitle.setCompoundDrawablePadding(dp(4));
    }
    void refreshExplorationBookmarks(){
        if(disposed)return;
        updateExplorationStatus();
        savedDepartureMarks=a.visibleDepartureMarks();
        refreshStackedIndicators();
        settings.refreshExplorationRows();
        for(StopEntry entry:entries.values())entry.filter.refreshExplorationRows();
        for(RouteEntry entry:routeEntries.values())entry.filter.refreshExplorationRows();
        requestParentBookmarks();
    }
    void pauseFollow(){
        followLocation=false;a.handler.removeCallbacks(gpsTick);
    }

    private void makeCompassControls(LinearLayout controls) {
        LinearLayout line=row(controls);
        for(int i=1;i<directions.length;i++){
            final int index=i;
            Button tile=weighted(line,"",()->setDirection(CompassFilter.toggle(settings.direction,directions[index])));
            compassButtons[index]=tile;
            installCompassStyle(tile);
            tile.setSingleLine(true);
            tile.setTextSize(17);
            tile.setText(a.digitalText(directions[index]));
            tile.setContentDescription(directionLabels[index]);
            tile.setTooltipText(directionLabels[index]);
        }
        final boolean[] fullLabels={false};
        line.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->{
            float widthDp=(r-l)/a.getResources().getDisplayMetrics().density;
            boolean full=BoardControlLayout.fullCompassLabels(widthDp,a.getResources().getConfiguration().fontScale);
            if(full==fullLabels[0])return;
            fullLabels[0]=full;
            for(int i=1;i<directions.length;i++){
                compassButtons[i].setText(a.digitalText(full?
                    directions[i].substring(0,1)+"  "+directionLabels[i].toUpperCase(Locale.ROOT):directions[i]));
            }
        });
    }

    private void makeJourneySearch(LinearLayout controls) {
        query = new EditText(a);
        query.setSingleLine(true); query.setTextSize(17);query.setMinimumHeight(dp(48));
        query.setHint("Route, stop, station or address");
        query.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        // Keep the explicit address lookup inside the search row. Typing
        // continues to search the imported transit stops below.
        LinearLayout searchLine=row(controls);
        searchLine.addView(query,new LinearLayout.LayoutParams(0,-2,1));
        ImageButton searchIcon=a.resultMapButton("Search routes and stops",()->{hideKeyboard();searchStops();});
        searchIcon.setImageResource(R.drawable.ic_search_address);
        searchLine.addView(searchIcon,new LinearLayout.LayoutParams(dp(48),dp(48)));
        Button address=a.roundedButton();address.setText("Address");address.setTextSize(12);address.setMinWidth(0);address.setMinimumWidth(0);address.setPadding(dp(6),0,dp(6),0);address.setContentDescription("Look up street address online");address.setOnClickListener(v->searchAddress());searchLine.addView(address,new LinearLayout.LayoutParams(-2,dp(48)));
        query.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s,int start,int count,int after) {}
            public void onTextChanged(CharSequence s,int start,int before,int count) {
                if(suppressQuery)return;
                if(!routeMatches.isEmpty()){routeMatches.clear();renderMatches();}
                generation++; cancelStopSearch();cancelDirections();
                a.handler.removeCallbacks(lookup);
                if(stationStop!=null&&s.toString().trim().isEmpty()&&!forceNearbySearch){restoreStation();return;}
                if(!s.toString().trim().isEmpty())forceNearbySearch=false;
                // A previous query's retry prompt must not describe new text.
                setSearchStatus("");
                setSearchMode(true);
                a.handler.postDelayed(lookup,350);
            }
            public void afterTextChanged(Editable e) {}
        });
        query.setOnKeyListener((v,keyCode,event)->handleSearchEnter(event));
        query.setOnEditorActionListener((v,action,event)->{
            if(handleSearchEnter(event))return true;
            if(action==EditorInfo.IME_ACTION_SEARCH || action==EditorInfo.IME_ACTION_GO ||
                    action==EditorInfo.IME_ACTION_DONE) {
                hideKeyboard();searchStops(); return true;
            }
            return false;
        });
    }

    private void makeStationToggle(LinearLayout controls){
        if(stationStop!=null){
            LinearLayout actions=row(controls);
            stationSearchButton=weighted(actions,"Nearby stops",()->{
                if(searchMode)restoreStation();else enterNearbySearch();
            });
        }
    }

    private boolean handleSearchEnter(KeyEvent event){
        if(event==null || (event.getKeyCode()!=KeyEvent.KEYCODE_ENTER &&
                event.getKeyCode()!=KeyEvent.KEYCODE_NUMPAD_ENTER))return false;
        // Consume both key phases and ignore held-key repeats, so a single
        // physical Enter press produces one local transit search.
        if(event.getAction()==KeyEvent.ACTION_DOWN && event.getRepeatCount()==0){hideKeyboard();searchStops();}
        return true;
    }

    private void makeBoardControls(LinearLayout controls) {
        if(incoming!=Long.MIN_VALUE)controls.addView(a.boardLabel("Previous service scheduled at "+a.clock(incoming),0xffe6dda3,13));
        LinearLayout dateRow = row(controls);
        date = weighted(dateRow,"",()-> {
            LocalDate d=window.toLocalDate();
            new DatePickerDialog(a,(picker,y,m,day)->{
                window=LocalDate.of(y,m+1,day).atTime(window.toLocalTime()); reloadOpenBoards();
            },d.getYear(),d.getMonthValue()-1,d.getDayOfMonth()).show();
        });
        weighted(dateRow,"Refresh",()->{if(searchMode&&!onlineResults)searchStops();reloadOpenBoards();});
        LinearLayout navigation=row(controls);
        Button previous=weighted(navigation,"−2h",()->{window=window.minusHours(2);reloadOpenBoards();});
        interval=weighted(navigation,"",()->new TimePickerDialog(a,(picker,h,m)->{
            window=window.toLocalDate().atTime(h,m);reloadOpenBoards();
        },window.getHour(),window.getMinute(),true).show());
        Button next=weighted(navigation,"+2h",()->{window=window.plusHours(2);reloadOpenBoards();});
        // Retain the board's vertical two-hour shortcut. The surrounding
        // controls otherwise use standard vertical scrolling.
        final float[] timeDown={0,0};
        interval.setOnTouchListener((v,e)->{
            switch(e.getActionMasked()){
                case MotionEvent.ACTION_DOWN:
                    timeDown[0]=e.getRawX();timeDown[1]=e.getRawY();
                    v.getParent().requestDisallowInterceptTouchEvent(true);return true;
                case MotionEvent.ACTION_UP:
                    v.getParent().requestDisallowInterceptTouchEvent(false);
                    float dx=e.getRawX()-timeDown[0],dy=e.getRawY()-timeDown[1];
                    if(Math.abs(dy)>dp(30)&&Math.abs(dy)>Math.abs(dx)){
                        window=window.plusHours(dy<0?2:-2);reloadOpenBoards();
                    }else if(Math.abs(dx)<dp(24)&&Math.abs(dy)<dp(24))v.performClick();
                    return true;
                case MotionEvent.ACTION_CANCEL:
                    v.getParent().requestDisallowInterceptTouchEvent(false);return true;
                default:return true;
            }
        });
        previous.setLayoutParams(new LinearLayout.LayoutParams(0,-2,.6f));
        interval.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1.8f));
        next.setLayoutParams(new LinearLayout.LayoutParams(0,-2,.6f));
        LinearLayout modes=row(controls);
        for(String mode:new String[]{"Train","Subway","Bus"}) {
            Button b=weighted(modes,"",()->{});
            a.paintTransport(b,mode,settings.modes.contains(mode));
            b.setOnClickListener(v->{
                if(!settings.modes.add(mode))settings.modes.remove(mode);
                a.paintTransport(b,mode,settings.modes.contains(mode));transportModesChanged();
            });
        }
        Button filters=weighted(modes,"☷ Filters",this::filterDialog);
        filters.setContentDescription("Departure board filters");
        filters.setTextSize(13);
        filters.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1.2f));
        updateDateLabels();
    }
    private void updateDateLabels() {
        date.setText(window.toLocalDate().toString());
        DateTimeFormatter format=DateTimeFormatter.ofPattern("HH:mm");
        interval.setText(window.format(format)+" – "+window.plusHours(2).format(format)
                +(window.toLocalDate().equals(window.plusHours(2).toLocalDate())?"":" (+1d)"));
        updateCompassButtons();
    }
    private void syncEstimatePreferences(){
        boolean future=prefs.getBoolean("futureFallback",true),expired=prefs.getBoolean("expiredFallback",true);
        if(future!=settings.futureFallback||expired!=settings.expiredFallback){settings.futureFallback=future;settings.expiredFallback=expired;reloadOpenBoards();}
    }
    private void filterDialog() {
        syncEstimatePreferences();
        String[] labels={"Nearby subway (500 m)","Future timetable estimates","Expired timetable estimates",
                "Highlighted departures only","Follow current location","All Transport"};
        boolean[] values={settings.nearbySubway,settings.futureFallback,settings.expiredFallback,
                settings.only,followLocation,settings.modes.contains("Unknown transport")};
        new AlertDialog.Builder(a).setTitle("Departure board filters")
            .setMultiChoiceItems(labels,values,(d,i,on)->values[i]=on)
            .setPositiveButton("Apply",(d,w)->{
                settings.nearbySubway=values[0];settings.futureFallback=values[1];settings.expiredFallback=values[2];
                settings.only=values[3];followLocation=values[4];
                boolean transportChanged=values[5]!=settings.modes.contains("Unknown transport");
                if(values[5])settings.modes.add("Unknown transport");else settings.modes.remove("Unknown transport");
                prefs.edit().putBoolean("nearbySubway",values[0]).putBoolean("futureFallback",values[1])
                        .putBoolean("expiredFallback",values[2]).apply();
                a.handler.removeCallbacks(gpsTick);if(followLocation)a.handler.post(gpsTick);
                if(transportChanged)transportModesChanged();else reloadOpenBoards();requestParentBookmarks();
            })
            .setNeutralButton("Clear highlights",(d,w)->new AlertDialog.Builder(a)
                .setTitle("Clear all highlighted departures?")
                .setPositiveButton("Clear",(confirm,n)->{
                    a.clearExplorationBookmarks();a.autoGpsMark="";prefs.edit().remove("departureMarks").apply();
                    a.saveChart(new JSONArray());reloadOpenBoards();
                }).setNegativeButton("Cancel",null).show())
            .setNegativeButton("Cancel",null).show();
    }

    private void setSearchStatus(String status){
        searchStatus=status;
        updateSearchHeader();
    }
    private void updateSearchHeader(){
        if(searchMode&&resultHeader!=null){
            boolean retry=LOCAL_SEARCH_RETRY.equals(searchStatus);
            configureSearchHeaderAction(retry);
            boolean showStatus=!searchStatus.isEmpty();
            resultHeader.setVisibility(showStatus?View.VISIBLE:View.GONE);
            if(retry){
                // Reuse the actual address-search vector, immediately after
                // the prompt rather than presenting a second distant button.
                android.graphics.drawable.Drawable icon=a.getDrawable(R.drawable.ic_search_address);
                icon.setBounds(0,0,dp(24),dp(24));
                android.text.SpannableStringBuilder label=new android.text.SpannableStringBuilder(LOCAL_SEARCH_RETRY);
                label.append("\u00a0\ufffc");
                label.setSpan(new android.text.style.ImageSpan(icon,android.text.style.DynamicDrawableSpan.ALIGN_CENTER),
                        label.length()-1,label.length(),android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                resultHeader.setText(label);
            }else resultHeader.setText(showStatus?searchStatus+(CompassFilter.ALL.equals(settings.direction)?"":" · "+settings.direction):"");
        }
    }
    private void configureSearchHeaderAction(boolean retry){
        // The entire prompt is a generous, accessible touch target.
        resultHeader.setOnClickListener(retry?v->searchAddress():null);
        resultHeader.setClickable(retry);
        resultHeader.setFocusable(retry);
        resultHeader.setMinimumHeight(retry?dp(48):0);
        resultHeader.setContentDescription(retry?"No matching routes or stops. Search address":null);
        resultHeader.setTooltipText(retry?"Search address":null);
    }
    private void updateSearchButton(){
        if(stationSearchButton!=null)stationSearchButton.setText(searchMode?"Board stop":"Nearby stops");
    }
    private void setSearchMode(boolean search){
        if(stationStop==null)search=true;
        if(searchMode==search)return;
        if(searchMode)searchScroll=scroll.getScrollY();else stationScroll=scroll.getScrollY();
        searchMode=search;
        results.setVisibility(search?View.VISIBLE:View.GONE);
        stationBody.setVisibility(search?View.GONE:View.VISIBLE);
        scroll.setDepartureHeader(!search);
        if(search){updateSearchHeader();applyDirectionVisibility();}
        else {configureSearchHeaderAction(false);resultHeader.setVisibility(View.VISIBLE);}
        updateSearchButton();updateEndpointPresentation();
        final boolean mode=search;
        scroll.post(()->{
            if(disposed||searchMode!=mode)return;
            scroll.scrollTo(0,mode?searchScroll:stationScroll);
            if(!mode&&(!stationLoaded||stationDirty))loadStation();
        });
    }
    private void enterNearbySearch(){
        forceNearbySearch=true;
        suppressQuery=true;query.setText("");suppressQuery=false;
        setSearchMode(true);searchStops();
    }
    private void restoreStation(){
        if(stationStop==null)return;
        forceNearbySearch=false;
        generation++;cancelStopSearch();cancelDirections();a.handler.removeCallbacks(lookup);
        suppressQuery=true;query.setText("");suppressQuery=false;
        hideKeyboard();setSearchMode(false);
    }
    private void loadStation(){
        if(disposed||stationStop==null||searchMode)return;
        settings.periodic=stationLoaded;
        stationLoaded=true;stationDirty=false;
        a.explorerDepartures(stationStop,stationBody,window,7200,settings);
    }
    private String endpointKey(String[] item){return item==null?"":item[0]+"|"+item[1];}
    private void rememberEndpoints(){lastStartKey=endpointKey(a.start);lastStopKey=endpointKey(a.destination);}
    private void updateEndpointPresentation(){
        if(stationHeaderMarks!=null){
            stationHeaderMarks.removeAllViews();
            a.stylePickerBookmark(stationHeaderMarks,stationStop,(item,role)->handleStopBookmark(item,role,null),this,()->settings.direction,!departureBookmarkMode,endpoint);
            stationHeaderMarks.setBackgroundColor(0x00000000);
        }
        if(endpointStatus!=null){
            android.text.SpannableStringBuilder summary=new android.text.SpannableStringBuilder();
            if(a.start!=null){
                summary.append("Start: ");summary.setSpan(new android.text.style.ForegroundColorSpan(0xff71ad79),0,6,android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);summary.append(a.start[2]);
            }
            if(a.destination!=null){
                if(summary.length()>0)summary.append("  →  ");
                int offset=summary.length();summary.append("Stop: ");summary.setSpan(new android.text.style.ForegroundColorSpan(0xffe98080),offset,offset+5,android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);summary.append(a.destination[2]);
            }
            endpointStatus.setText(summary);
            boolean guided=a.start!=null&&a.destination!=null&&!settings.browsing;
            endpointStatus.setVisibility((!searchMode||guided)&&summary.length()>0?View.VISIBLE:View.GONE);
        }
        if(green!=null)green.setContentDescription("Start flag; tap or drag onto result"+(a.start==null?"":"; "+a.start[2]));
        if(red!=null)red.setContentDescription("Stop flag; tap or drag onto result"+(a.destination==null?"":"; "+a.destination[2]));
    }
    private void syncExternalEndpoints(){
        boolean startAvailabilityChanged=lastStartKey.isEmpty()!=(a.start==null);
        boolean startChanged=!lastStartKey.equals(endpointKey(a.start));
        boolean endChanged=!lastStopKey.equals(endpointKey(a.destination));
        if(!startChanged&&!endChanged)return;
        rememberEndpoints();
        selectDefaultBookmarkMode();
        if(searchMode)renderMatches();
        if(endChanged||startAvailabilityChanged)reloadOpenBoards();
        if(startChanged&&searchMode&&!onlineResults&&RouteSearch.parse(query.getText().toString())!=null)searchStops();
    }

    // Successful endpoint assignments (including drag/drop) advance back
    // to departure mode; explicit flag selection remains available.
    private void selectDefaultBookmarkMode(){
        int role=BoardBookmarkMode.defaultRole(a.start!=null);
        departureBookmarkMode=role==DEPARTURE_FLAG;
        if(!departureBookmarkMode)endpoint=role;
        updateFlagSelection();
        refreshBookmarkMode();
    }

    private void selectEndpoint(int role) {
        if(role!=8&&role!=9)return;
        boolean changed=departureBookmarkMode||endpoint!=role;
        endpoint=role;
        departureBookmarkMode=false;
        updateFlagSelection();
        if(changed)refreshBookmarkMode();
    }
    private void selectDepartureBookmark(){
        boolean wasGold=departureBookmarkMode;
        departureBookmarkMode=true;
        updateFlagSelection();
        if(!wasGold)refreshBookmarkMode();
    }
    private void updateFlagSelection(){
        boolean startSelected=!departureBookmarkMode&&endpoint==9;
        boolean stopSelected=!departureBookmarkMode&&endpoint==8;
        green.setBackgroundColor(startSelected?0xff50451b:0x00000000);
        gold.setBackgroundColor(departureBookmarkMode?0xff50451b:0x00000000);
        red.setBackgroundColor(stopSelected?0xff50451b:0x00000000);
        green.setSelected(startSelected);
        gold.setSelected(departureBookmarkMode);
        red.setSelected(stopSelected);
        gold.setContentDescription("Gold departure bookmark; select or drag onto a scheduled departure"
                +(departureBookmarkMode?"; selected":""));
        query.setHint(departureBookmarkMode?"Route, stop or station":
                endpoint==9?"Start: route, stop or station":"Stop: route, stop or station");
    }
    private void refreshBookmarkMode(){
        updateEndpointPresentation();
        for(StopEntry entry:entries.values())entry.updateMark();
        refreshDepartureBookmarkRows();
        requestParentBookmarks();
    }
    private void refreshDepartureBookmarkRows(){
        settings.refreshBookmarkRows();
        for(StopEntry entry:entries.values())entry.filter.refreshBookmarkRows();
        for(RouteEntry entry:routeEntries.values())entry.filter.refreshBookmarkRows();
    }
    private void refreshStackedIndicators(){
        if(!departureBookmarkMode)return;
        for(StopEntry entry:entries.values())entry.refreshStackedIndicator();
    }
    private void requestParentBookmarks(){
        bookmarkGeneration++;
        a.handler.removeCallbacks(lookupParentBookmarks);
        if(disposed||!departureBookmarkMode)return;
        if(savedDepartureMarks.isEmpty()){
            indexedBookmarkKeys=Collections.emptyMap();refreshStackedIndicators();return;
        }
        a.handler.postDelayed(lookupParentBookmarks,100);
    }
    private void loadParentBookmarks(){
        if(disposed||!departureBookmarkMode||a.stopDirectionWorker.isShutdown())return;
        final int token=bookmarkGeneration;
        Set<String> marks=new HashSet<>(savedDepartureMarks);
        List<String[]> targets=new ArrayList<>();
        for(StopEntry entry:entries.values())if(entry.isTransit())targets.add(entry.data.stop.clone());
        if(targets.isEmpty()){indexedBookmarkKeys=Collections.emptyMap();return;}
        boolean nearby=settings.nearbySubway;
        a.stopDirectionWorker.executeLatest(bookmarkWorkKey,()->{if(disposed||token!=bookmarkGeneration)return;
            Map<String,Set<String>> found=a.parentBookmarkKeys(targets,marks,nearby,()->token!=bookmarkGeneration);
            if(token!=bookmarkGeneration)return;
            a.runOnUiThread(()->{
                if(disposed||!departureBookmarkMode||token!=bookmarkGeneration)return;
                indexedBookmarkKeys=found;refreshStackedIndicators();
            });
        });
    }
    private void handleStopBookmark(String[] item,int role,StopEntry entry){
        if(role!=0){setEndpoint(role,item,true);return;}
        if(!departureBookmarkMode){toggleEndpoint(endpoint,item);return;}
        if(entry!=null&&entry.isTransit()){entry.expand(true);return;}
        resultHeader.setText(entry!=null&&entry.isAddress()?"Select Start or Stop to bookmark an address":
                "Gold bookmarks apply to individual departures");
    }
    private Button flag(LinearLayout host,int role,int color) {
        Button b=a.roundedButton();
        b.setText("");b.setMinWidth(0);b.setMinimumWidth(0);b.setMinHeight(0);b.setMinimumHeight(0);
        b.setPadding(dp(12),dp(12),dp(12),dp(12));b.setGravity(Gravity.CENTER);
        b.setContentDescription(role==DEPARTURE_FLAG?"Gold departure bookmark; tap or drag onto departure":
                role==9?"Start flag; tap or drag onto result":"Stop flag; tap or drag onto result");
        android.graphics.drawable.Drawable icon=a.bookmarkIcon(true,color);
        icon.setBounds(0,0,dp(24),dp(24));
        b.setCompoundDrawables(null,icon,null,null);b.setCompoundDrawablePadding(0);
        host.addView(b,new LinearLayout.LayoutParams(dp(48),dp(48)));
        b.setOnClickListener(v->{if(role==DEPARTURE_FLAG)selectDepartureBookmark();else selectEndpoint(role);});
        final float[] down={0,0};
        final boolean[] dragging={false};
        java.util.function.BooleanSupplier begin=()->{
            if(dragging[0])return true;
            boolean departure=role==DEPARTURE_FLAG;
            Object payload=departure?MainActivity.DEPARTURE_BOOKMARK_DRAG:Integer.valueOf(role);
            dragging[0]=b.startDragAndDrop(ClipData.newPlainText("Journey bookmark",
                            departure?"Departure":role==9?"Start":"Stop"),
                    new View.DragShadowBuilder(b),payload,0);
            if(dragging[0])b.setPressed(false);
            return dragging[0];
        };
        b.setOnLongClickListener(v->begin.getAsBoolean());
        b.setOnTouchListener((v,e)->{
            switch(e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    down[0]=e.getRawX();down[1]=e.getRawY();dragging[0]=false;
                    v.getParent().requestDisallowInterceptTouchEvent(true);return false;
                case MotionEvent.ACTION_MOVE:
                    if(!dragging[0]&&Math.hypot(e.getRawX()-down[0],e.getRawY()-down[1])>ViewConfiguration.get(a).getScaledTouchSlop()
                            &&begin.getAsBoolean()) {
                        MotionEvent cancel=MotionEvent.obtain(e);cancel.setAction(MotionEvent.ACTION_CANCEL);
                        v.onTouchEvent(cancel);cancel.recycle();return true;
                    }
                    return dragging[0];
                case MotionEvent.ACTION_UP:case MotionEvent.ACTION_CANCEL:
                    v.getParent().requestDisallowInterceptTouchEvent(false);return dragging[0];
                default:return false;
            }
        });
        return b;
    }
    private void toggleEndpoint(int role,String[] item){
        if(!BoardBookmarkMode.isEndpoint(role)||item==null)return;
        setEndpoint(role,item,BoardBookmarkMode.isSaved(role,item,a.start,a.destination,false));
    }
    private void setEndpoint(int role,String[] item,boolean remove) {
        if(role!=8&&role!=9)return;
        boolean hadStart=a.start!=null;
        String[] value=remove?null:item.clone();
        if(remove)a.clearEndpointMarkersNow();
        if(role==9){a.start=value;a.updateStart();}else{a.destination=value;a.updateDestination();}
        SharedPreferences.Editor edit=prefs.edit();
        String key=role==9?"start":"destination";
        if(value==null)edit.remove(key);else edit.putString(key,new JSONArray(Arrays.asList(value)).toString());
        edit.apply();
        a.mapWaypoints.clear();a.lastStop=null;a.updateLast();a.refreshStationMap();
        rememberEndpoints();
        selectDefaultBookmarkMode();
        if(searchMode){renderMatches();scroll.post(()->scroll.scrollTo(0,0));}
        if(role==8||hadStart!=(a.start!=null))reloadOpenBoards();
        if(role==9&&searchMode&&RouteSearch.parse(query.getText().toString())!=null&&!onlineResults)searchStops();
    }
    private void confirmClearAllBookmarks(){
        new AlertDialog.Builder(a).setTitle("Clear all bookmarks?")
            .setMessage("Clear Start, Stop, all gold departure bookmarks and charted legs in the current journey? Saved journeys and imported transit data will remain available.")
            .setPositiveButton("Clear all",(dialog,which)->clearAllBookmarks())
            .setNegativeButton("Cancel",null).show();
    }

    private void clearAllBookmarks(){
        if(disposed)return;
        // Stop any pending automatic bookmark on the shared board stack from
        // recreating a mark after the user's explicit clear operation.
        for(Dialog board:new ArrayList<>(a.activeDepartureBoards)){
            if(board instanceof UnifiedBoard)((UnifiedBoard)board).cancelPendingAutoBookmark();
        }
        a.clearExplorationBookmarks();
        a.autoGpsMark="";
        a.clearEndpointMarkersNow();
        a.start=null;a.destination=null;a.mapWaypoints.clear();a.lastStop=null;
        a.updateStart();a.updateDestination();a.updateLast();
        // Apply the existing active-journey bookmark/leg reset in a single
        // preference transaction. Never edit savedJourneys or feed storage.
        prefs.edit().remove("start").remove("destination").remove("departureMarks")
            .putString("chartedJourney","[]").apply();
        savedDepartureMarks=Collections.emptySet();
        indexedBookmarkKeys=Collections.emptyMap();
        rememberEndpoints();
        selectDefaultBookmarkMode();
        if(searchMode)renderMatches();
        reloadOpenBoards();
        a.refreshStationMap();
    }
    private void cancelPendingAutoBookmark(){
        settings.autoBookmark=false;
        for(StopEntry entry:entries.values())entry.filter.autoBookmark=false;
    }

    private static final class Result {
        final String[] stop;
        final double distance;
        int transportMask=BoardTransportMode.PENDING;
        Result(String[] stop,double distance){this.stop=stop;this.distance=distance;}
        String key(){return stop[0]+"|"+stop[1];}
    }
    private static final class RouteResult {
        final String feed,id,number,name,type,head,qualifier,anchorName;
        final List<RouteSearch.Platform> platforms;
        RouteResult(String feed,String id,String number,String name,String type,String head,String qualifier,String anchorName,List<RouteSearch.Platform> platforms){
            this.feed=feed;this.id=id;this.number=number;this.name=name;this.type=type;this.head=head;this.qualifier=qualifier;this.anchorName=anchorName;this.platforms=platforms;
        }
        String key(){return feed+"|"+id+"|"+head;}
        double distance(){return platforms.isEmpty()?Double.POSITIVE_INFINITY:platforms.get(0).distance;}
    }
    private static final class RouteHead {
        final List<RouteSearch.Platform> platforms=new ArrayList<>();
        boolean stopMatch;
    }
    private List<RouteResult> findRoutes(RouteSearch.Query q,int selectedModes,String[] anchor,double[] gps,CancellationSignal signal){
        double[] anchorPoint=anchor==null?null:a.coords(anchor);
        boolean anchored=JourneyConnections.validPosition(anchorPoint);
        double[] point=anchored?anchorPoint:gps;
        String anchorName=anchored?anchor[2]:"current location";
        ArrayList<RouteResult> found=new ArrayList<>();
        try(Cursor route=a.feed.getReadableDatabase().rawQuery(RouteSearch.ROUTES_SQL,new String[]{q.number+"%"},signal)){
            while(route.moveToNext()){
                signal.throwIfCanceled();
                String net=route.getString(0),id=route.getString(1),number=route.getString(2),name=route.getString(3),type=route.getString(4);
                if(!a.enabled(net)||!q.matchesNumber(number)||!BoardTransportMode.matches(selectedModes,BoardTransportMode.routeBit(type,net,number)))continue;
                Map<String,RouteHead> heads=new TreeMap<>();
                try(Cursor calls=a.feed.getReadableDatabase().rawQuery(RouteSearch.CALLS_SQL,new String[]{net,id},signal)){
                    while(calls.moveToNext()){
                        signal.throwIfCanceled();
                        String head=calls.getString(0)==null?"":calls.getString(0),stopName=calls.getString(2);
                        RouteHead group=heads.computeIfAbsent(head,k->new RouteHead());
                        group.stopMatch|=RouteSearch.matches(stopName,q.qualifier);
                        if(calls.getInt(5)!=1||!JourneyConnections.validPosition(point))continue;
                        try{
                            double[] xy={Double.parseDouble(calls.getString(3)),Double.parseDouble(calls.getString(4))};
                            if(JourneyConnections.validPosition(xy))group.platforms.add(new RouteSearch.Platform(net,calls.getString(1),stopName,a.metres(point,xy)));
                        }catch(RuntimeException invalid){}
                    }
                }
                boolean nameMatch=RouteSearch.matches(name,q.qualifier);
                for(Map.Entry<String,RouteHead> entry:heads.entrySet()){
                    String head=entry.getKey();RouteHead group=entry.getValue();
                    boolean headMatch=RouteSearch.matches(head,q.qualifier);
                    if(!nameMatch&&!headMatch&&!group.stopMatch)continue;
                    found.add(new RouteResult(net,id,number,name,type,head,nameMatch||headMatch?"":q.qualifier,anchorName,RouteSearch.nearby(group.platforms)));
                }
            }
        }
        found.sort(Comparator.comparingDouble(RouteResult::distance).thenComparing(r->r.feed).thenComparing(r->r.number).thenComparing(r->r.head));
        return found.size()>30?new ArrayList<>(found.subList(0,30)):found;
    }
    private void renderRouteResults(){
        if(routeMatches.isEmpty())return;
        results.addView(a.boardLabel("TRANSIT ROUTES",RouteSearch.TEXT,14));
        for(RouteResult result:routeMatches){
            RouteEntry entry=routeEntries.get(result.key());
            // Replace only when search anchor, direction group or platforms actually changed.
            String signature=result.qualifier+"|"+result.anchorName+"|"+Math.round(result.distance())+"|"+result.platforms.stream().map(p->p.stop[1]).collect(java.util.stream.Collectors.joining(","));
            if(entry==null||!entry.signature.equals(signature)){
                if(entry!=null)entry.invalidate();
                entry=new RouteEntry(result,signature);routeEntries.put(result.key(),entry);
            }
            results.addView(entry.view,new LinearLayout.LayoutParams(-1,-2));
        }
    }
    private final class RouteEntry {
        final RouteResult route;final String signature;
        final LinearLayout view=column(),details=column();
        final TextView plus=a.boardExpansionButton("route departures");
        final MainActivity.BoardFilter filter=new MainActivity.BoardFilter();
        boolean expanded,loaded;
        RouteEntry(RouteResult route,String signature){
            this.route=route;this.signature=signature;
            LinearLayout line=row(view);line.setMinimumHeight(dp(64));line.setPadding(0,dp(6),dp(6),dp(6));
            line.setBackground(a.supportShape(0xff23483e,0xff477c6a,10));
            line.addView(plus,new LinearLayout.LayoutParams(dp(40),dp(48)));
            View vehicle=a.transportView(route.type,route.feed,route.number);line.addView(vehicle,a.departureGlyphLayout(vehicle,false));
            LinearLayout labels=column();line.addView(labels,new LinearLayout.LayoutParams(0,-2,1));
            String mode=BoardTransportMode.modeName(route.type,route.feed,route.number);
            TextView badge=a.boardLabel(mode.toUpperCase(Locale.ROOT)+" "+route.number+" · "+MainActivity.operatorName(route.feed),RouteSearch.TEXT,14);
            labels.addView(badge);labels.addView(a.boardLabel(route.head.isEmpty()?route.name:route.head,0xffffffff,16));
            String nearest=route.platforms.isEmpty()?"Select Start or enable location to find boarding stops":
                "From "+route.platforms.get(0).stop[2]+" · "+a.remainingDistance(route.distance())+" from "+route.anchorName;
            labels.addView(a.boardLabel(nearest,0xffc5efdc,12));
            view.addView(details,new LinearLayout.LayoutParams(-1,-2));details.setVisibility(View.GONE);
            View divider=new View(a);divider.setBackgroundColor(0xff444444);view.addView(divider,new LinearLayout.LayoutParams(-1,dp(4)));
            View.OnClickListener toggle=v->{expanded=!expanded;details.setVisibility(expanded?View.VISIBLE:View.GONE);a.setBoardExpansion(plus,expanded,"route departures");if(expanded&&!loaded)load();};
            plus.setOnClickListener(toggle);line.setOnClickListener(toggle);line.setContentDescription(mode+" route "+route.number+" "+route.head+"; expand departures");
            line.setFocusable(true);
        }
        void load(){
            if(route.platforms.isEmpty()){details.removeAllViews();details.addView(a.boardLabel("No boarding location available. Select Start or enable location.",0xffdddddd,14));loaded=true;return;}
            filter.owner=UnifiedBoard.this;filter.endpointDrop=settings.endpointDrop;filter.bookmarkRole=settings.bookmarkRole;
            filter.endpointToggle=settings.endpointToggle;filter.selectDepartureBookmark=settings.selectDepartureBookmark;
            filter.browsing=settings.browsing;filter.periodic=loaded;filter.modes.clear();filter.modes.addAll(settings.modes);
            filter.direction=settings.direction;filter.only=settings.only;filter.nearbySubway=settings.nearbySubway;
            filter.futureFallback=settings.futureFallback;filter.expiredFallback=settings.expiredFallback;
            filter.routeId=route.id;filter.routeHead=route.head;filter.routeQualifier=route.qualifier;
            ArrayList<String[]> platforms=new ArrayList<>();for(RouteSearch.Platform p:route.platforms)platforms.add(p.stop);
            filter.routePlatforms=platforms;loaded=true;
            a.explorerDepartures(platforms.get(0),details,window,7200,filter);
        }
        void reset(){expanded=false;loaded=false;details.setVisibility(View.GONE);a.setBoardExpansion(plus,false,"route departures");invalidate();}
        void invalidate(){loaded=false;details.setTag(null);details.removeAllViews();filter.collapseRows.clear();filter.bookmarkRows.clear();filter.expanded.clear();}
    }

    private void cancelStopSearch(){
        a.worker.cancelPending(searchWorkKey);
        if(stopSearchSignal!=null)stopSearchSignal.cancel();
        stopSearchSignal=null;
    }
    private void cancelDirections() {
        a.stopDirectionWorker.cancelPending(directionWorkKey);
        if(directionSignal!=null)directionSignal.cancel();
        directionSignal=null;
    }
    private double[] here() {
        Location fix=a.stationGps==null?null:a.stationGps.fix;
        return fix==null?null:new double[]{fix.getLatitude(),fix.getLongitude()};
    }
    private void searchStops() {
        a.handler.removeCallbacks(lookup);
        if(disposed||!isShowing()||!searchMode)return;
        if(!a.gpsForeground&&query.getText().toString().trim().isEmpty()){a.handler.postDelayed(lookup,15000);return;}
        cancelStopSearch();cancelDirections();
        onlineResults=false;
        final int token=++generation;
        final String term=query.getText().toString().trim();
        final boolean nearby=term.isEmpty();
        final int selectedModes=BoardTransportMode.selectedMask(settings.modes);
        final double[] location=here();
        if(nearby&&location==null){
            setSearchStatus(a.locationModeOff()?"Location off • search for a stop":a.locationGranted()?"Waiting for current location…":"Enable location or search for a stop");
            matches.clear();routeMatches.clear();renderMatches();
            if(!a.locationModeOff())a.handler.postDelayed(lookup,15000);return;
        }
        setSearchStatus(nearby?"Searching nearby stops…":"Searching routes and stops…");
        final String[] anchor=stationStop!=null?stationStop:a.start;
        final CancellationSignal searchSignal=new CancellationSignal();stopSearchSignal=searchSignal;
        a.worker.executeLatest(searchWorkKey,()->{
            if(searchSignal.isCanceled())return;
            ArrayList<Result> rows=new ArrayList<>();
            ArrayList<RouteResult> routes=new ArrayList<>();
            String error=null;
            boolean modeExcluded=false;
            try{
                RouteSearch.Query routeQuery=RouteSearch.parse(term);
                if(routeQuery!=null)routes.addAll(findRoutes(routeQuery,selectedModes,anchor,location,searchSignal));
                String geo="";
                String[] args=new String[0];
                if(nearby){
                    double pad=5.0/111.0,lonPad=pad/Math.max(.1,Math.cos(Math.toRadians(location[0])));
                    geo=" AND CAST(c AS REAL) BETWEEN ? AND ? AND CAST(e AS REAL) BETWEEN ? AND ?";
                    args=new String[]{""+(location[0]-pad),""+(location[0]+pad),""+(location[1]-lonPad),""+(location[1]+lonPad)};
                }
                try(Cursor c=a.feed.getReadableDatabase().rawQuery("SELECT feed,a,b,c,e FROM data WHERE kind='stops'"+geo,args,searchSignal)){
                    while(c.moveToNext()){
                        searchSignal.throwIfCanceled();
                        String net=c.getString(0),id=c.getString(1),name=c.getString(2);
                        if(!a.enabled(net)||!Arrays.asList(MainActivity.NETWORKS).contains(net)||!MainActivity.stopMatches(name,id,term))continue;
                        double distance=Double.POSITIVE_INFINITY;
                        try{distance=a.metres(location,new double[]{Double.parseDouble(c.getString(3)),Double.parseDouble(c.getString(4))});}
                        catch(Exception ignored){}
                        if(nearby&&distance>5000)continue;
                        rows.add(new Result(new String[]{net,id,name},distance));
                    }
                }
                if(nearby)rows.sort(Comparator.comparingDouble(x->x.distance));
                else rows.sort(Comparator.<Result>comparingInt(x->MainActivity.journeyMatchRank(x.stop[2],x.stop[1],term))
                    .thenComparingDouble(x->x.distance).thenComparing(x->x.stop[2],String.CASE_INSENSITIVE_ORDER));
                // Apply service eligibility before the result cap, so nearby
                // disabled local bus stops cannot crowd out GO/rail stops.
                ArrayList<Result> eligible=new ArrayList<>();
                int limit=nearby?20:100;
                for(Result result:rows){
                    searchSignal.throwIfCanceled();
                    if(eligible.size()>=limit)break;
                    if(selectedModes==0){modeExcluded=true;break;}
                    result.transportMask=a.feed.stopTransportMask(result.stop[0],result.stop[1],searchSignal);
                    if(BoardTransportMode.visible(result.stop[0],selectedModes,result.transportMask))eligible.add(result);
                    else modeExcluded=true;
                }
                rows.clear();rows.addAll(eligible);
                if(nearby)rows.sort(Comparator.comparing(x->x.stop[2],String.CASE_INSENSITIVE_ORDER));
                else{
                    if(BoardTransportMode.matches(selectedModes,BoardTransportMode.RAIL)&&a.enabled("GO")&&a.feed.count("GO")==0){
                        Set<String> names=new TreeSet<>();
                        for(int k=0;k<a.trips.length();k++){
                            org.json.JSONObject trip=a.trips.optJSONObject(k);
                            if(trip==null||trip.optJSONObject("times")==null)continue;
                            Iterator<String> it=trip.optJSONObject("times").keys();while(it.hasNext())names.add(it.next());
                        }
                        for(String name:names)if(MainActivity.stopMatches(name,name,term))
                            rows.add(new Result(new String[]{"PDF",name,name},Double.POSITIVE_INFINITY));
                    }
                }
            }catch(Exception e){error=e.getMessage();}
            if(searchSignal.isCanceled())return;
            final String failure=error;
            final boolean excluded=modeExcluded;
            a.runOnUiThread(()->{
                if(disposed||token!=generation||!searchMode||searchSignal.isCanceled())return;
                if(stopSearchSignal==searchSignal)stopSearchSignal=null;
                matches.clear();matches.addAll(rows);routeMatches.clear();routeMatches.addAll(routes);
                setSearchStatus(failure!=null?"Transit search failed":rows.isEmpty()&&routes.isEmpty()?(nearby?(excluded?"No nearby stops match the selected transport modes":""):LOCAL_SEARCH_RETRY):
                        nearby?"Nearby stops":routes.isEmpty()?"Stop search results":"Transit search results");
                renderMatches();
            });
        });
    }
    private void searchAddress() {
        String term=query.getText().toString().trim();
        if(term.isEmpty()){if(stationStop!=null)enterNearbySearch();else searchStops();return;}
        setSearchMode(true);
        hideKeyboard();cancelStopSearch();cancelDirections();a.handler.removeCallbacks(lookup);
        final int token=++generation;
        onlineResults=true;
        if(!routeMatches.isEmpty()){routeMatches.clear();renderMatches();}
        setSearchStatus("Looking up address…");
        a.address(endpoint,term,found->{
            if(disposed||token!=generation||!searchMode)return;
            matches.clear();routeMatches.clear();
            for(String[] stop:found)matches.add(new Result(stop,Double.POSITIVE_INFINITY));
            setSearchStatus(found.isEmpty()?"No matching addresses":"Address results");
            renderMatches();
        });
    }
    private void transportModesChanged(){
        if(disposed)return;
        // Do not leave results from a previous mode visible while a new lookup runs.
        for(StopEntry entry:entries.values()){
            if(!entry.matchesTransport())entry.resetExpansion();
            else entry.invalidateDepartureContent();
        }
        for(RouteEntry entry:routeEntries.values())entry.reset();
        if(stationStop!=null)stationLoaded=false;
        applyDirectionVisibility();
        if(searchMode&&!onlineResults)searchStops();
        reloadOpenBoards();
    }

    private void setDirection(String direction){
        if(disposed||Objects.equals(settings.direction,direction))return;
        boolean clearing=CompassFilter.cleared(settings.direction,direction);
        settings.direction=direction;
        updateCompassButtons();
        updateSearchHeader();
        // Turning the selected direction off returns to a clean, collapsed list.
        // Do not modify bookmarks, endpoints, search text or other filters.
        if(clearing)collapseExpandedResults();
        applyDirectionVisibility();
        // The same selection is also used by each expanded departure board.
        reloadOpenBoards();
    }

    private android.graphics.drawable.GradientDrawable compassTile(boolean active){
        android.graphics.drawable.GradientDrawable bg=new android.graphics.drawable.GradientDrawable();
        bg.setColor(active?0xffffe49a:0xff30343a);
        bg.setStroke(dp(1),active?0xffd9bb65:0xff51545a);
        bg.setCornerRadius(dp(16));
        return bg;
    }

    private void installCompassStyle(Button tile){
        // The platform's button tint can override a custom background on some
        // devices. Use an explicit selected-state drawable and remove that tint.
        int[] selected={android.R.attr.state_selected};
        int[] normal={};
        android.graphics.drawable.StateListDrawable colors=new android.graphics.drawable.StateListDrawable();
        colors.addState(selected,compassTile(true));
        colors.addState(normal,compassTile(false));
        tile.setBackground(new android.graphics.drawable.RippleDrawable(
                android.content.res.ColorStateList.valueOf(0x33888888),colors,null));
        tile.setBackgroundTintList(null);
        tile.setTextColor(new android.content.res.ColorStateList(
                new int[][]{selected,normal},new int[]{0xff614a0e,0xfff2e7bf}));
    }

    private void updateCompassButtons(){
        for(int i=1;i<compassButtons.length;i++){
            Button tile=compassButtons[i];if(tile==null)continue;
            boolean active=directions[i].equals(settings.direction);
            tile.setSelected(active);
            tile.refreshDrawableState();
            tile.setContentDescription(directionLabels[i]+(active?", selected; tap again for all directions":", filter results"));
        }
    }

    private void collapseExpandedResults(){
        // Clear station departure expansion state as well as visible/hidden
        // search rows and each row's nested departure expansion keys.
        settings.collapseExpanded();
        for(StopEntry entry:entries.values())entry.resetExpansion();
        for(RouteEntry entry:routeEntries.values())entry.reset();
    }

    private void loadDirections() {
        cancelDirections();
        ArrayList<StopEntry> snapshot=new ArrayList<>();
        for(StopEntry entry:entries.values())
            if(entry.isTransit()&&(entry.directionMask==CompassFilter.PENDING||entry.data.transportMask==BoardTransportMode.PENDING))snapshot.add(entry);
        if(snapshot.isEmpty()||disposed||!searchMode)return;
        CancellationSignal signal=new CancellationSignal();directionSignal=signal;
        a.stopDirectionWorker.executeLatest(directionWorkKey,()->{if(signal.isCanceled())return;
            for(StopEntry entry:snapshot){
                if(signal.isCanceled())break;
                String[] stop=entry.data.stop.clone();
                String key=stop[0]+"|"+stop[1];
                int modes=entry.data.transportMask;
                if(modes==BoardTransportMode.PENDING){
                    try{modes=a.feed.stopTransportMask(stop[0],stop[1],signal);}
                    catch(Exception ignored){modes=0;}
                }
                if(signal.isCanceled())break;
                final int modeMask=modes;
                int mask=entry.directionMask==CompassFilter.PENDING?a.stopDirectionMask(stop,signal):entry.directionMask;
                if(signal.isCanceled())break;
                a.runOnUiThread(()->{
                    if(disposed||signal.isCanceled()||entries.get(key)!=entry)return;
                    entry.data.transportMask=modeMask;
                    entry.setDirectionMask(mask);
                    applyDirectionVisibility();
                });
            }
            a.runOnUiThread(()->{if(directionSignal==signal)directionSignal=null;});
        });
    }

    private void applyDirectionVisibility(){
        boolean pinnedVisible=false,regularVisible=false,pending=false,transportVisible=false;
        for(StopEntry entry:entries.values()){
            // Addresses are endpoints rather than transit departures. Keep
            // them usable even if a compass direction is selected.
            boolean modeMatch=entry.matchesTransport();
            transportVisible|=modeMatch;
            boolean visible=entry.isAddress()||(modeMatch&&CompassFilter.matches(settings.direction,entry.directionMask));
            int visibility=visible?View.VISIBLE:View.GONE;
            if(entry.entry.getVisibility()!=visibility)entry.entry.setVisibility(visibility);
            boolean pinned=a.pickerSame(entry.data.stop,a.start)||a.pickerSame(entry.data.stop,a.destination);
            if(visible){if(pinned)pinnedVisible=true;else regularVisible=true;}
            if(entry.directionMask==CompassFilter.PENDING&&entry.matchesTransport())pending=true;
        }
        if(pinnedResultsHeading!=null)pinnedResultsHeading.setVisibility(pinnedVisible?View.VISIBLE:View.GONE);
        if(regularResultsHeading!=null)regularResultsHeading.setVisibility(regularVisible?View.VISIBLE:View.GONE);
        if(directionNotice!=null){
            boolean empty=routeMatches.isEmpty()&&!CompassFilter.ALL.equals(settings.direction)&&transportVisible&&!pinnedVisible&&!regularVisible;
            directionNotice.setVisibility(empty?View.VISIBLE:View.GONE);
            if(empty)directionNotice.setText(pending?"Checking stop directions…":"No stops match "+settings.direction+" in these results");
        }
    }

    private void renderMatches() {
        if(disposed)return;
        LinkedHashMap<String,Result> ordered=new LinkedHashMap<>();
        // Pin both endpoints, even when outside the current search.
        for(String[] endpointStop:new String[][]{a.start,a.destination}){
            if(endpointStop==null)continue;
            Result found=null;
            for(Result result:matches)if(a.pickerSame(result.stop,endpointStop)){found=result;break;}
            if(found==null)found=new Result(endpointStop,a.metres(here(),a.coords(endpointStop)));
            ordered.put(found.key(),found);
        }
        for(Result result:matches)ordered.putIfAbsent(result.key(),result);
        for(String key:new ArrayList<>(entries.keySet())){
            if(!ordered.containsKey(key)){StopEntry entry=entries.remove(key);entry.invalidate();}
        }
        results.removeAllViews();
        LinkedHashSet<String> routeKeys=new LinkedHashSet<>();
        for(RouteResult route:routeMatches)routeKeys.add(route.key());
        for(String key:new ArrayList<>(routeEntries.keySet()))if(!routeKeys.contains(key))routeEntries.remove(key).invalidate();
        pinnedResultsHeading=null;regularResultsHeading=null;
        renderRouteResults();
        boolean pinnedHeading=false,regularHeading=false;
        for(Result result:ordered.values()){
            boolean pinned=a.pickerSame(result.stop,a.start)||a.pickerSame(result.stop,a.destination);
            if(pinned&&!pinnedHeading){pinnedResultsHeading=a.boardLabel("BOOKMARKED RESULTS",0xffffae50,14);results.addView(pinnedResultsHeading);pinnedHeading=true;}
            if(!pinned&&!regularHeading){regularResultsHeading=a.boardLabel("STOPS / ADDRESSES",0xffcccccc,14);results.addView(regularResultsHeading);regularHeading=true;}
            StopEntry entry=entries.get(result.key());
            if(entry==null){entry=new StopEntry(result);entries.put(result.key(),entry);}
            else entry.updateData(result);
            entry.updateMark();
            results.addView(entry.entry,new LinearLayout.LayoutParams(-1,-2));
        }
        directionNotice=a.boardLabel("",0xffcccccc,14);
        results.addView(directionNotice);
        applyDirectionVisibility();
        if(searchDirty&&searchMode){searchDirty=false;refreshSearchBoards();}
        loadDirections();
        requestParentBookmarks();
    }
    private void reloadOpenBoards() {
        if(disposed)return;
        updateDateLabels();
        if(stationStop!=null){stationDirty=true;if(!searchMode)loadStation();}
        if(searchMode)refreshSearchBoards();else searchDirty=true;
    }
    private void refreshSearchBoards(){
        for(StopEntry entry:entries.values()){
            if(entry.expanded&&entry.matchesTransport())entry.load();
            else entry.invalidateDepartureContent();
        }
        for(RouteEntry entry:routeEntries.values())if(entry.expanded)entry.load();else entry.invalidate();
    }

    private final class StopEntry {
        Result data;
        final LinearLayout entry=column();
        final LinearLayout line=new LinearLayout(a);
        final LinearLayout marks=new LinearLayout(a);
        final LinearLayout markLine=new LinearLayout(a);
        ImageView stackIndicator;
        Set<String> renderedDepartureKeys=Collections.emptySet();
        final LinearLayout details=column();
        final LinearLayout body=column();
        final TextView plus=a.boardExpansionButton("departures");
        final TextView compass=a.digitalBoardLabel("✥ MULTI",0xffe5b52c,13);
        final TextView name=a.boardLabel("",0xffe6dda3,16);
        final MainActivity.BoardFilter filter=new MainActivity.BoardFilter();
        boolean expanded,loaded,dragOver;
        int directionMask=CompassFilter.PENDING;

        StopEntry(Result result) {
            data=result;
            line.setGravity(Gravity.CENTER_VERTICAL);
            line.setMinimumHeight(dp(48));
            line.setPadding(0,dp(6),0,dp(6));
            entry.addView(line,new LinearLayout.LayoutParams(-1,-2));
            line.addView(plus,new LinearLayout.LayoutParams(dp(40),dp(48)));
            compass.setGravity(Gravity.CENTER);
            line.addView(compass,new LinearLayout.LayoutParams(dp(56),-2));
            line.addView(name,new LinearLayout.LayoutParams(0,-2,1));
            marks.setGravity(Gravity.CENTER_VERTICAL);
            line.addView(marks,new LinearLayout.LayoutParams(-2,-2));
            markLine.setGravity(Gravity.END|Gravity.CENTER_VERTICAL);
            markLine.setVisibility(View.GONE);
            entry.addView(markLine,new LinearLayout.LayoutParams(-1,-2));
            entry.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->entry.post(this::reflowMarks));
            details.setVisibility(View.GONE);
            details.setPadding(dp(8),0,dp(4),dp(6));
            entry.addView(details,new LinearLayout.LayoutParams(-1,-2));
            details.addView(body,new LinearLayout.LayoutParams(-1,-2));
            View divider=new View(a);divider.setBackgroundColor(0xff444444);
            entry.addView(divider,new LinearLayout.LayoutParams(-1,1));
            View.OnClickListener toggle=v->{
                if(isTransit())expand(!expanded);
                else if("PDF".equals(data.stop[0]))resultHeader.setText("Import GO GTFS to view departure boards");
                else handleStopBookmark(data.stop,0,this);
            };
            plus.setOnClickListener(toggle);name.setOnClickListener(toggle);line.setOnClickListener(toggle);
            line.setOnDragListener((v,event)->{
                Object state=event.getLocalState();
                switch(event.getAction()){
                    case DragEvent.ACTION_DRAG_STARTED:return state instanceof Integer&&((Integer)state==8||(Integer)state==9);
                    case DragEvent.ACTION_DRAG_ENTERED:dragOver=true;paint();return true;
                    case DragEvent.ACTION_DRAG_LOCATION:return true;
                    case DragEvent.ACTION_DRAG_EXITED:case DragEvent.ACTION_DRAG_ENDED:dragOver=false;paint();return true;
                    case DragEvent.ACTION_DROP:
                        if(!(state instanceof Integer))return false;
                        int role=(Integer)state;if(role!=8&&role!=9)return false;
                        String[] selected=data.stop.clone();
                        dragOver=false;paint();a.handler.post(()->{if(!disposed)setEndpoint(role,selected,false);});return true;
                    default:return true;
                }
            });
            updateData(result);
            int named=isTransit()?CompassFilter.namedMask(data.stop[2]):CompassFilter.UNKNOWN;
            setDirectionMask(!isTransit()?CompassFilter.UNKNOWN:named==CompassFilter.UNKNOWN?CompassFilter.PENDING:named);
        }
        boolean isAddress(){return "ADDRESS".equals(data.stop[0]);}
        boolean isTransit(){return !isAddress()&&!"PDF".equals(data.stop[0]);}
        void setDirectionMask(int mask){
            directionMask=mask;
            String label=CompassFilter.label(mask);
            compass.setText(a.digitalText(label));
            compass.setContentDescription(mask==CompassFilter.PENDING?"Checking stop direction":label);
        }
        boolean matchesTransport(){
            return BoardTransportMode.visible(data.stop[0],BoardTransportMode.selectedMask(settings.modes),data.transportMask);
        }
        void updateData(Result result){
            if(data!=null&&data.key().equals(result.key())&&result.transportMask==BoardTransportMode.PENDING)
                result.transportMask=data.transportMask;
            data=result;
            String detail="ADDRESS".equals(data.stop[0])?"Address · endpoint only":
                "PDF".equals(data.stop[0])?"PDF timetable · import GO GTFS for departures":
                MainActivity.operatorName(data.stop[0])+" · Stop "+data.stop[1];
            android.text.SpannableStringBuilder text=new android.text.SpannableStringBuilder(
                    a.digitalText(data.stop[2].toUpperCase(Locale.ROOT)));
            int offset=text.length();text.append(a.distanceLabel(data.distance)).append("\n").append(detail);
            text.setSpan(new android.text.style.RelativeSizeSpan(.82f),offset,text.length(),0);
            text.setSpan(new android.text.style.ForegroundColorSpan(0xffbdbdbd),offset,text.length(),0);
            name.setText(text);
            plus.setVisibility(isTransit()?View.VISIBLE:View.INVISIBLE);
            compass.setVisibility(isTransit()?View.VISIBLE:View.GONE);
        }
        void reflowMarks(){
            int width=entry.getWidth();
            if(width<=0)return;
            // Three or more 48dp actions must not squeeze a station name
            // into a few characters on compact phones or large font settings.
            boolean below=isTransit()&&(width-dp(40+56+48*marks.getChildCount())<dp(128)||a.boardScale()>1.2f||a.getResources().getConfiguration().fontScale>1.25f);
            LinearLayout target=below?markLine:line;
            if(marks.getParent()!=target){
                ((ViewGroup)marks.getParent()).removeView(marks);
                target.addView(marks,new LinearLayout.LayoutParams(-2,-2));
            }
            markLine.setVisibility(below?View.VISIBLE:View.GONE);
        }
        void paint(){
            boolean marked=a.pickerSame(data.stop,a.start)||a.pickerSame(data.stop,a.destination);
            int color=dragOver?0xff596b39:marked?0xff50451b:0xff303236;
            line.setBackgroundColor(color);markLine.setBackgroundColor(color);
        }
        void updateMark(){
            marks.removeAllViews();marks.setBackgroundColor(0x00000000);stackIndicator=null;
            a.stylePickerBookmark(marks,data.stop,(item,role)->handleStopBookmark(item,role,this),UnifiedBoard.this,()->settings.direction,!departureBookmarkMode,endpoint);
            if(departureBookmarkMode&&isTransit()){
                stackIndicator=new ImageView(a);
                stackIndicator.setPadding(dp(12),dp(12),dp(12),dp(12));
                stackIndicator.setScaleType(ImageView.ScaleType.FIT_CENTER);
                stackIndicator.setOnClickListener(v->expand(true));
                marks.addView(stackIndicator,new LinearLayout.LayoutParams(dp(48),dp(48)));
                refreshStackedIndicator();
            }
            if(isTransit())a.addStationFavouriteIcon(marks,data.stop);
            marks.setBackgroundColor(0x00000000);paint();
            entry.post(this::reflowMarks);
        }
        void refreshStackedIndicator(){
            if(stackIndicator==null)return;
            boolean contains=DepartureBookmarkKey.containsSaved(savedDepartureMarks,renderedDepartureKeys)
                    ||DepartureBookmarkKey.containsSaved(savedDepartureMarks,indexedBookmarkKeys.get(data.key()));
            if(!Boolean.valueOf(contains).equals(stackIndicator.getTag())){
                stackIndicator.setTag(contains);
                stackIndicator.setImageDrawable(a.stackedBookmarkIcon(contains));
                stackIndicator.setContentDescription(contains?"Contains bookmarked departures; show departures":
                        "Departures available to bookmark; show departures");
            }
        }
        void expand(boolean open){
            if(!isTransit()||(open&&!matchesTransport()))return;
            expanded=open;details.setVisibility(open?View.VISIBLE:View.GONE);
            a.setBoardExpansion(plus,open,"departures");
            if(open&&!loaded)load();
        }
        void load(){
            filter.owner=UnifiedBoard.this;
            filter.endpointDrop=settings.endpointDrop;
            filter.bookmarkRole=settings.bookmarkRole;
            filter.endpointToggle=settings.endpointToggle;
            filter.selectDepartureBookmark=settings.selectDepartureBookmark;
            filter.departureKeys=keys->{renderedDepartureKeys=keys;refreshStackedIndicator();};
            filter.browsing=settings.browsing;
            filter.periodic=loaded;
            filter.modes.clear();filter.modes.addAll(settings.modes);
            filter.direction=settings.direction;filter.query=settings.query;
            filter.only=settings.only;filter.nearbySubway=settings.nearbySubway;
            filter.futureFallback=settings.futureFallback;filter.expiredFallback=settings.expiredFallback;
            loaded=true;
            // Reuse the full departure renderer, including expandable trip rows,
            // GPS estimates, gold bookmarks and followStop() navigation.
            a.explorerDepartures(data.stop,body,window,7200,filter);
        }
        void invalidateDepartureContent(){
            loaded=false;body.setTag(null);body.removeAllViews();
            filter.collapseRows.clear();filter.bookmarkRows.clear();
        }
        void resetExpansion(){
            filter.collapseExpanded();
            expand(false);
            loaded=false;
            // Cancel any outstanding departure/subsequent-stop UI callback.
            body.setTag(null);
            body.removeAllViews();
            filter.collapseRows.clear();filter.bookmarkRows.clear();
        }
        void invalidate(){body.setTag(null);filter.collapseRows.clear();filter.bookmarkRows.clear();}
    }
}
