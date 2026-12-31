package org.transitexplorer.veilocity;
import org.maplibre.android.MapLibre;import org.maplibre.android.maps.*;import org.maplibre.android.geometry.*;import org.maplibre.android.annotations.*;import org.maplibre.android.camera.*;import android.app.*;import android.os.*;import android.widget.*;import android.view.*;import android.database.Cursor;import org.json.*;import java.util.*;import java.time.*;
public class MainActivity extends Activity {
 // Shared screen chrome: retain the Journey palette without recolouring
 // functional highlights, route directions, bookmark flags or map markers.
 int screenTitleColor(){return getColor(R.color.screen_title_color);}
 static final int SCREEN_BORDER_COLOR=0xffe5b52c;
 static final int MAP_CORNER_RADIUS_DP=20;
 // Reserve modal feedback for actions that cannot be completed; routine
 // acknowledgements use their existing UI state instead of transient overlays.
 void showActionProblem(String title,String message){
  if(isFinishing()||isDestroyed())return;
  new AlertDialog.Builder(this).setTitle(title).setMessage(message).setPositiveButton("OK",null).show();
 }
 // A single lightweight draggable view per visible marker information window.
 void installMovableInfoWindows(MapLibreMap map, FrameLayout frame){
  map.setInfoWindowAdapter(marker->{
   final int tip=dp46(9);
   final float[] pinned={Float.NaN,Float.NaN};
   TextView label=new TextView(this){
    final android.graphics.Paint bubblePaint=new android.graphics.Paint(3);
    @Override protected void onDraw(android.graphics.Canvas c){
     float w=getWidth(),h=getHeight()-tip,mid=w/2f,edge=Math.max(1,dp46(1))/2f;
     android.graphics.Path outline=new android.graphics.Path();outline.moveTo(edge,edge);outline.lineTo(w-edge,edge);outline.lineTo(w-edge,h);outline.lineTo(mid+tip,h);outline.lineTo(mid,getHeight()-edge);outline.lineTo(mid-tip,h);outline.lineTo(edge,h);outline.close();
     bubblePaint.setStyle(android.graphics.Paint.Style.FILL);bubblePaint.setColor(0xffffffff);c.drawPath(outline,bubblePaint);bubblePaint.setStyle(android.graphics.Paint.Style.STROKE);bubblePaint.setStrokeWidth(edge*2);bubblePaint.setColor(0xffbcbcbc);c.drawPath(outline,bubblePaint);super.onDraw(c);
    }
   };label.setTextColor(0xff111111);label.setTextSize(16);label.setPadding(dp46(16),dp46(12),dp46(16),dp46(12)+tip);
   String title=marker.getTitle(),snippet=marker.getSnippet();android.text.SpannableStringBuilder text=new android.text.SpannableStringBuilder(title==null?"":title);if(text.length()>0)text.setSpan(new android.text.style.StyleSpan(android.graphics.Typeface.BOLD),0,text.length(),android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);if(snippet!=null&&!snippet.isEmpty())text.append("\n").append(snippet);label.setText(text);
   label.setMaxWidth(Math.max(dp46(120),Math.min(dp46(340),frame.getWidth()-dp46(24))));
   final class Tether extends android.graphics.drawable.Drawable {
    final android.graphics.Paint paint=new android.graphics.Paint(3);float x,y,tx,ty;boolean ready;
    @Override public void draw(android.graphics.Canvas c){if(!ready)return;paint.setColor(0xff888888);paint.setStrokeWidth(Math.max(1,dp46(1)));paint.setStrokeCap(android.graphics.Paint.Cap.ROUND);c.drawLine(x,y,tx,ty,paint);}
    @Override public void setAlpha(int a){} @Override public void setColorFilter(android.graphics.ColorFilter f){} @Override public int getOpacity(){return android.graphics.PixelFormat.TRANSLUCENT;}
    void update(){if(!label.isShown()||!frame.isShown())return;int[] l=new int[2],f=new int[2];label.getLocationOnScreen(l);frame.getLocationOnScreen(f);android.graphics.PointF point=map.getProjection().toScreenLocation(marker.getPosition());float nx=l[0]-f[0]+label.getWidth()/2f,ny=l[1]-f[1]+label.getHeight()-1,ntx=point.x,nty=point.y;if(!ready||nx!=x||ny!=y||ntx!=tx||nty!=ty||getBounds().width()!=frame.getWidth()||getBounds().height()!=frame.getHeight()){x=nx;y=ny;tx=ntx;ty=nty;ready=true;setBounds(0,0,frame.getWidth(),frame.getHeight());invalidateSelf();}}
   }
   Tether tether=new Tether();ViewTreeObserver.OnPreDrawListener track=()->{
    if(!Float.isNaN(pinned[0])&&label.isShown()&&frame.isShown()&&label.getWidth()>0){
     int[] l=new int[2],f=new int[2];label.getLocationOnScreen(l);frame.getLocationOnScreen(f);
     float targetX=Math.max(0,Math.min(pinned[0],frame.getWidth()-label.getWidth()));
     float targetY=Math.max(0,Math.min(pinned[1],frame.getHeight()-label.getHeight()));
     float dx=targetX-(l[0]-f[0]),dy=targetY-(l[1]-f[1]);
     if(Math.abs(dx)>=1)label.setTranslationX(label.getTranslationX()+dx);
     if(Math.abs(dy)>=1)label.setTranslationY(label.getTranslationY()+dy);
    }
    tether.update();return true;
   };
   label.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener(){public void onViewAttachedToWindow(View v){frame.getOverlay().add(tether);frame.getViewTreeObserver().addOnPreDrawListener(track);}public void onViewDetachedFromWindow(View v){if(frame.getViewTreeObserver().isAlive())frame.getViewTreeObserver().removeOnPreDrawListener(track);frame.getOverlay().remove(tether);}});
   label.setOnTouchListener(new View.OnTouchListener(){float downX,downY,lastX,lastY;boolean dragging;final int slop=ViewConfiguration.get(MainActivity.this).getScaledTouchSlop();
    public boolean onTouch(View v,MotionEvent e){switch(e.getActionMasked()){
     case MotionEvent.ACTION_DOWN:downX=lastX=e.getRawX();downY=lastY=e.getRawY();dragging=false;v.getParent().requestDisallowInterceptTouchEvent(true);return true;
     case MotionEvent.ACTION_MOVE:float x=e.getRawX(),y=e.getRawY();if(!dragging&&Math.hypot(x-downX,y-downY)>slop)dragging=true;if(dragging){int[] pos=new int[2],bounds=new int[2];v.getLocationOnScreen(pos);frame.getLocationOnScreen(bounds);float dx=Math.max(bounds[0]-pos[0],Math.min(x-lastX,bounds[0]+frame.getWidth()-pos[0]-v.getWidth()));float dy=Math.max(bounds[1]-pos[1],Math.min(y-lastY,bounds[1]+frame.getHeight()-pos[1]-v.getHeight()));v.setTranslationX(v.getTranslationX()+dx);v.setTranslationY(v.getTranslationY()+dy);pinned[0]=pos[0]-bounds[0]+dx;pinned[1]=pos[1]-bounds[1]+dy;}lastX=x;lastY=y;return true;
     case MotionEvent.ACTION_UP:v.getParent().requestDisallowInterceptTouchEvent(false);if(!dragging)v.performClick();return true;
     case MotionEvent.ACTION_CANCEL:v.getParent().requestDisallowInterceptTouchEvent(false);return true;
     default:return true;}}
   });return label;
  });
 }

 final ArrayDeque<String> diagnosticLines=new ArrayDeque<>(); volatile boolean diagnosticEnabled=false;
 synchronized void diag(String message){if(!diagnosticEnabled)return;String line=java.time.Instant.now()+" "+message;diagnosticLines.addLast(line);while(diagnosticLines.size()>6000)diagnosticLines.removeFirst();android.util.Log.i("TransitExplorer",message);}
 // Query the installed package rather than trusting a hard-coded source
 // version. This identifies the APK actually running on the device.
 String installedVersionName(){
  try{
   String name=getPackageManager().getPackageInfo(getPackageName(),0).versionName;
   return name==null||name.isEmpty()?"unknown":name;
  }catch(android.content.pm.PackageManager.NameNotFoundException e){return "unknown";}
 }
 synchronized String diagnosticText(){return "Transit Explorer GTA "+installedVersionName()+"\n"+String.join("\n",diagnosticLines);}
 String stopKey(String[] x){return x==null?"none":x[0].equals("ADDRESS")?"ADDRESS (redacted)":x[0]+":"+x[1]+" "+x[2];}
 void diagnostics(){settingsChoices("Diagnostics","Inspect application status and diagnostic logging.",new String[]{diagnosticEnabled?"Disable logging":"Enable logging","View logs","Export logs","Clear logs","Network statistics","Resource status"},null,i->{if(i==0){diagnosticEnabled=!diagnosticEnabled;diag("Logging enabled");if(diagnosticEnabled)networkStats();}else if(i==1){TextView t=new TextView(this);t.setTextIsSelectable(true);t.setText(diagnosticText());ScrollView sc=new ScrollView(this);sc.setVerticalScrollBarEnabled(false);sc.setHorizontalScrollBarEnabled(false);sc.addView(t);new AlertDialog.Builder(this).setTitle("Diagnostic logs").setView(sc).setPositiveButton("Close",null).show();}else if(i==2){android.content.Intent intent=new android.content.Intent(android.content.Intent.ACTION_CREATE_DOCUMENT);intent.setType("text/plain");intent.addCategory(android.content.Intent.CATEGORY_OPENABLE);intent.putExtra(android.content.Intent.EXTRA_TITLE,"TransitExplorer_Diagnostics.txt");startActivityForResult(intent,52);}else if(i==3){synchronized(this){diagnosticLines.clear();}}else if(i==4)networkStats();else resourceStatus();},true);}
 void resourceStatus(){
  Runtime runtime=Runtime.getRuntime();long mib=1024L*1024L;
  android.os.Debug.MemoryInfo info=new android.os.Debug.MemoryInfo();android.os.Debug.getMemoryInfo(info);
  String provider=sharedLocation==null?null:sharedLocation.provider();
  String report="Location mode: "+getPreferences(0).getString("locationProviderMode",LocationCoordinator.AUTOMATIC)
    +"\nActive provider: "+(provider==null?"none":provider)
    +"\nLocation display sessions: "+gpsSessions.size()
    +"\nMap instances: "+((stationMap==null?0:1)+journeyMaps.size())
    +"\nJava heap: "+((runtime.totalMemory()-runtime.freeMemory())/mib)+" / "+(runtime.maxMemory()/mib)+" MiB"
    +"\nProcess PSS: "+(info.getTotalPss()/1024)+" MiB"
    +"\nPending work: "+(worker.getQueue().size()+exploreWorker.getQueue().size()+finderWorker.getQueue().size()+addressWorker.getQueue().size()+stopDirectionWorker.getQueue().size()+importWorker.getQueue().size()+imageryWorker.getQueue().size());
  diag("RESOURCES "+report.replace('\n',';'));
  new AlertDialog.Builder(this).setTitle("Resource status").setMessage(report).setPositiveButton("Close",null).show();
 }
 void networkStats(){worker.execute(()->{StringBuilder b=new StringBuilder();try(Cursor c=feed.getReadableDatabase().rawQuery("SELECT feed,kind,count(*),min(CASE WHEN kind='calendar' THEN b WHEN kind='calendar_dates' THEN b END),max(CASE WHEN kind='calendar' THEN c WHEN kind='calendar_dates' THEN b END) FROM data WHERE kind IN ('stops','routes','trips','calendar','calendar_dates') GROUP BY feed,kind",null)){while(c.moveToNext())b.append(c.getString(0)).append(" ").append(c.getString(1)).append(" count=").append(c.getLong(2)).append(" dates=").append(c.getString(3)).append("..").append(c.getString(4)).append("\n");}catch(Exception e){b.append(e.getClass().getSimpleName());}for(String n:NETWORKS)b.append(n).append(" enabled=").append(enabled(n)).append("\n");String report=b.toString();for(String line:report.split("\n"))diag("NETWORK "+line);runOnUiThread(()->{if(!isDestroyed())new AlertDialog.Builder(this).setTitle("Network statistics").setMessage(report).setPositiveButton("OK",null).show();});});}
 Feed feed; EditText search; Spinner day; TextView status,results; ListView list; JSONArray trips; Handler handler=new Handler();
 long workloadBusyAt=-10000;
 void workloadBusy(){if(Looper.myLooper()!=Looper.getMainLooper()){handler.post(this::workloadBusy);return;}long now=SystemClock.elapsedRealtime();if(!releasingResources&&now-workloadBusyAt>=5000){workloadBusyAt=now;diag("WORK queue capacity reached");showActionProblem("Transit Explorer is busy","Too many pending lookups. Wait a moment and retry the action.");}}
 final ResourceExecutor worker=new ResourceExecutor("transit-data",64,this::workloadBusy);
 final ResourceExecutor importWorker=new ResourceExecutor("transit-import",2,this::workloadBusy);
 final ResourceExecutor imageryWorker=new ResourceExecutor("transit-imagery",4,this::workloadBusy);

 final ArrayList<String[]> choices=new ArrayList<>(); int generation=0; String[] selected; boolean showing=false;
 boolean departureSessionJourney,departureSessionFavourites;
 final java.util.ArrayList<Dialog> activeDepartureBoards=new java.util.ArrayList<>();
 final ExplorationBookmarks<JSONObject> explorationBookmarks=new ExplorationBookmarks<>();
 void exitDepartureBoards(){ exitDepartureBoards(true); }
 void exitDepartureBoards(boolean journey){
  boolean returnToFavourites=departureSessionFavourites&&!journey;
  closeDepartureBoards();
  if(journey&&!isDestroyed()&&!isFinishing()&&(currentJourneyDialog==null||!currentJourneyDialog.isShowing()))showChart();
  else if(returnToFavourites)handler.post(()->{if(activeDepartureBoards.isEmpty()&&!isDestroyed()&&!isFinishing())showFavouriteDepartureBoards();});
 }
 Dialog currentJourneyDialog;
 void closeDepartureBoards(){
  departureSessionFavourites=false;
  clearExplorationBookmarks();
  java.util.ArrayList<Dialog> boards=new java.util.ArrayList<>(activeDepartureBoards);
  for(int i=boards.size()-1;i>=0;i--){Dialog board=boards.get(i);board.dismiss();}
 }
 void confirmBoardLeave(Dialog board,boolean[] confirming,boolean keepExplored,Runnable leave){
  if(confirming[0]||!board.isShowing()||isFinishing()||isDestroyed())return;
  confirming[0]=true;
  Dialog prompt=new Dialog(this);prompt.requestWindowFeature(Window.FEATURE_NO_TITLE);
  int padding=dp46(16),gap=dp46(8);
  int availableWidth=Math.max(1,getResources().getDisplayMetrics().widthPixels-dp46(24));
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(LinearLayout.VERTICAL);panel.setPadding(padding,dp46(14),padding,dp46(14));panel.setBackground(goldPanel(0xff202226,24));
  boolean hasExplored=!explorationBookmarks.isEmpty();
  TextView title=supportText(hasExplored?(keepExplored?"Keep explored legs?":"Discard explored legs?"):"Return",0xfffafafa,20,true);title.setGravity(Gravity.CENTER);
  supportAdd(panel,title,0);
  Button cancel=supportButton("CANCEL",false),accept=supportButton(hasExplored?(keepExplored?"KEEP":"DISCARD"):"RETURN",true);
  int natural=View.MeasureSpec.makeMeasureSpec(0,View.MeasureSpec.UNSPECIFIED);
  cancel.measure(natural,natural);accept.measure(natural,natural);
  int buttonWidth=Math.max(dp46(88),Math.max(cancel.getMeasuredWidth(),accept.getMeasuredWidth()));
  boolean stacked=BoardControlLayout.stackReturnActions(availableWidth,buttonWidth,padding,gap);
  int dialogWidth=BoardControlLayout.returnPromptWidth(availableWidth,buttonWidth,padding,gap,dp46(256));
  LinearLayout actions=new LinearLayout(this);actions.setOrientation(stacked?LinearLayout.VERTICAL:LinearLayout.HORIZONTAL);actions.setGravity(Gravity.CENTER);supportAdd(panel,actions,10);
  LinearLayout.LayoutParams cp=stacked?new LinearLayout.LayoutParams(-1,-2):new LinearLayout.LayoutParams(0,-2,1f);
  LinearLayout.LayoutParams ap=stacked?new LinearLayout.LayoutParams(-1,-2):new LinearLayout.LayoutParams(0,-2,1f);
  if(stacked)ap.topMargin=gap;else ap.leftMargin=gap;
  actions.addView(cancel,cp);actions.addView(accept,ap);
  cancel.setOnClickListener(v->prompt.dismiss());accept.setOnClickListener(v->{prompt.dismiss();if(board.isShowing())leave.run();});
  prompt.setContentView(panel);prompt.setOnDismissListener(d->confirming[0]=false);prompt.show();
  Window window=prompt.getWindow();if(window!=null){window.setBackgroundDrawableResource(android.R.color.transparent);window.setGravity(Gravity.CENTER);window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);window.setDimAmount(0.60f);window.setLayout(dialogWidth,WindowManager.LayoutParams.WRAP_CONTENT);}
 }
 @Override public void onBackPressed(){
  // Use the same return path as the map toolbar, including a changed preview stop.
  if(boardExploreReturn!=null){returnFromBoardMap();return;}
  if(exploreMode&&stationExploreButton!=null){stationExploreButton.performClick();return;}
  new AlertDialog.Builder(this).setTitle("Exit Transit Explorer GTA?").setMessage("Are you sure you want to exit the app?").setNegativeButton("Cancel",(d,w)->d.dismiss()).setPositiveButton("Exit App",(d,w)->finish()).show();
 }
 public void onCreate(Bundle b){setTheme(R.style.TransitTheme);super.onCreate(b);startupGpsAllowed=locationGranted();feed=new Feed(getApplicationContext());try(java.io.InputStream bundled=getAssets().open("trips.json")){trips=new JSONArray(new String(bundled.readAllBytes(),java.nio.charset.StandardCharsets.UTF_8));}catch(Exception e){trips=new JSONArray();}
 LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setBackground(goldPanel(0xff15171a,20));root.setPadding(dp46(20),dp46(12),dp46(20),dp46(16));setContentView(root);root.post(()->askLocation());
 LinearLayout titleBar=new LinearLayout(this);titleBar.setGravity(Gravity.CENTER_VERTICAL);LinearLayout.LayoutParams headerParams=new LinearLayout.LayoutParams(-1,-2);headerParams.bottomMargin=dp46(6);root.addView(titleBar,headerParams);
 android.widget.ImageView brandIcon=new android.widget.ImageView(this);brandIcon.setImageResource(R.drawable.gta_header_icon);brandIcon.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);brandIcon.setContentDescription("Transit Explorer GTA app icon");titleBar.addView(brandIcon,new LinearLayout.LayoutParams(dp46(53),dp46(53)));
 android.view.View title=new android.view.View(this){final android.graphics.Paint ink=new android.graphics.Paint(3);@Override protected void onDraw(android.graphics.Canvas canvas){super.onDraw(canvas);String brand="TRANSIT EXPLORER GTA";ink.setTypeface(android.graphics.Typeface.create("sans-serif-condensed",android.graphics.Typeface.BOLD_ITALIC));ink.setTextSize(dp46(26));float bw=ink.measureText(brand);float scale=Math.min(1f,Math.max(0f,(getWidth()-dp46(12))/(bw+dp46(8))));canvas.save();canvas.translate(dp46(5),getHeight()/2f);canvas.scale(scale,scale*1.30f);ink.setColor(screenTitleColor());ink.setTextSize(dp46(26));android.graphics.Rect brandBounds=new android.graphics.Rect();ink.getTextBounds(brand,0,brand.length(),brandBounds);float baseline=-(brandBounds.top+brandBounds.bottom)/2f;canvas.drawText(brand,0,baseline,ink);ink.setColor(0xff15171a);ink.setStrokeWidth(dp46(1));for(int n=0;n<3;n++){float y=baseline-dp46(5+n*4);canvas.drawLine(-dp46(3),y,bw-dp46(n*8),y,ink);}canvas.restore();}};title.setContentDescription("Transit Explorer GTA");LinearLayout.LayoutParams titleParams=new LinearLayout.LayoutParams(0,dp46(53),1);titleParams.gravity=Gravity.CENTER_VERTICAL;titleBar.addView(title,titleParams);
 addHeaderIcon(titleBar,R.drawable.ic_coffee,"Buy me a coffee",()->openDonation());addHeaderIcon(titleBar,R.drawable.ic_settings,"Settings",()->openSettings());
 addHeaderIcon(titleBar,R.drawable.ic_map_close,"Back to departures",()->returnFromBoardMap());boardMapClose=titleBar.getChildAt(titleBar.getChildCount()-1);boardMapClose.setVisibility(View.GONE);
 startButton=roundedButton();startButton.setAllCaps(false);try{JSONArray j=new JSONArray(getPreferences(0).getString("start",""));start=new String[]{j.getString(0),j.getString(1),j.getString(2)};}catch(Exception ignored){}updateStart();startButton.setOnClickListener(v->pick(9));
 destinationButton=roundedButton();destinationButton.setAllCaps(false);try{JSONArray j=new JSONArray(getPreferences(0).getString("destination",""));destination=new String[]{j.getString(0),j.getString(1),j.getString(2)};}catch(Exception ignored){}updateDestination();destinationButton.setOnClickListener(v->pick(8));
 Button reset=roundedButton();reset.setText("Reset journey");root.addView(reset);reset.setVisibility(View.GONE);reset.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Clear all boards?").setMessage("Start and destination will be retained.").setPositiveButton("Reset",(d,w)->clearJourney()).setNegativeButton("Cancel",null).show());

 LinearLayout homeActions=new LinearLayout(this);homeActions.setOrientation(LinearLayout.HORIZONTAL);root.addView(homeActions,new LinearLayout.LayoutParams(-1,-2));
 Button departureBoard=roundedButton();departureBoard.setText("Departure Board");departureBoard.setOnClickListener(v->openNearbyBoard(false));
 Button journey=roundedButton();journey.setText("Journey");journey.setOnClickListener(v->showChart());
 // Match the Explore split control exactly, including proportional shortcut
 // width on unfolded screens. Both rows use the same column spacing.
 LinearLayout departureGroup=homeSplitGroup();
 homeActions.addView(departureGroup,homeControlParams());
 configureHomeSplitLabel(departureBoard);
 departureGroup.addView(departureBoard,homeSplitLabelParams());
 ImageButton favourites=favouriteStarButton("Favourites",()->showFavouriteDepartureBoards());
 favourites.setImageDrawable(favouriteStarIcon(true,screenTitleColor()));favourites.setBackground(new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(0x33888888),supportShape(0xff25272a,0xffb79842,12),null));
 configureHomeShortcut(favourites);
 departureGroup.addView(favourites,homeShortcutParams());
 configureHomePlainButton(journey);
 homeActions.addView(journey,homeControlParams());
 corridorKm=getPreferences(0).getInt("corridorKm",5);setupStationMap(root,b);
 areaButton=roundedButton();Button area=areaButton;area.setText("Search boundary: "+corridorKm+" km");root.addView(area);area.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Padding around start and destination").setItems(new String[]{"2 km","5 km","10 km","20 km"},(d,k)->{corridorKm=new int[]{2,5,10,20}[k];getPreferences(0).edit().putInt("corridorKm",corridorKm).apply();area.setText("Search boundary: "+corridorKm+" km");refreshStationMap();buildExplorer();}).show());
 dashboard=new LinearLayout(this);dashboard.setOrientation(1);root.addView(dashboard,new LinearLayout.LayoutParams(-1,0,0));dashboard.setVisibility(View.GONE);
 destinationRadius=getPreferences(0).getInt("destinationRadius",1000);buildExplorer();handler.postDelayed(()->startupTransitSetup(),1200);}



 volatile int corridorKm=5; boolean directChain=false;
 double[] corridor(double[] x,double[] y,int km){double dy=km/111.0,dx=dy/Math.max(.1,Math.cos(Math.toRadians((x[0]+y[0])/2)));return new double[]{Math.min(x[0],y[0])-dy,Math.max(x[0],y[0])+dy,Math.min(x[1],y[1])-dx,Math.max(x[1],y[1])+dx};}
 final Set<MapView> journeyMaps=new HashSet<>();
 final Set<MapView> startedJourneyMaps=new HashSet<>(),resumedJourneyMaps=new HashSet<>();
 boolean activityStarted=false;
 void startJourneyMap(MapView map){if(startedJourneyMaps.add(map))map.onStart();}
 void resumeJourneyMap(MapView map){if(resumedJourneyMaps.add(map))map.onResume();}
 void pauseJourneyMap(MapView map){if(resumedJourneyMaps.remove(map))map.onPause();}
 void stopJourneyMap(MapView map){pauseJourneyMap(map);if(startedJourneyMaps.remove(map))map.onStop();}
 void disposeJourneyMap(MapView map){if(journeyMaps.remove(map)){stopJourneyMap(map);map.onDestroy();}}
 GpsSession stationGps; MapView stationMap; MapLibreMap stationMapEngine; volatile int mapGeneration=0; boolean mapReady=false; TextView mapHint;
 final ArrayList<Marker> buildingMarkers=new ArrayList<>();
 final ArrayList<Polyline> buildingLines=new ArrayList<>();
 final ArrayList<String[]> buildingStops=new ArrayList<>();
 final Map<String,Icon> buildingIcons=new HashMap<>();
 Icon buildingIcon(String net,String name){String n=name.toLowerCase(Locale.ROOT);String type=n.contains("airport")||net.equalsIgnoreCase("UP")?"airport":n.contains("terminal")||n.contains("bus loop")?"bus":net.equalsIgnoreCase("GO")?"rail":net.equalsIgnoreCase("TTC")?"subway":"hub";Icon cached=buildingIcons.get(type);if(cached!=null)return cached;int size=Math.round(42*getResources().getDisplayMetrics().density);android.graphics.Bitmap bm=android.graphics.Bitmap.createBitmap(size,size,android.graphics.Bitmap.Config.ARGB_8888);android.graphics.Canvas c=new android.graphics.Canvas(bm);c.scale(size/48f,size/48f);android.graphics.Paint p=new android.graphics.Paint(3);int color=type.equals("rail")?0xff176b49:type.equals("subway")?0xffb23a3a:type.equals("bus")?0xffd49a35:type.equals("airport")?0xff7354a0:0xff416a96;p.setColor(0x33000000);c.drawOval(3,40,45,47,p);p.setColor(0xfff5f1df);c.drawRoundRect(5,18,43,43,3,3,p);p.setColor(color);android.graphics.Path roof=new android.graphics.Path();roof.moveTo(2,19);roof.lineTo(24,type.equals("bus")?10:3);roof.lineTo(46,19);roof.close();c.drawPath(roof,p);// Front-facing silhouettes, drawn inside the original station roof.
 if(type.equals("rail")){
 p.setColor(0xfff5f7ef);c.drawRoundRect(12,17,36,42,5,5,p);
 p.setColor(color);c.drawRect(12,29,36,41,p);
 p.setColor(0xff243e49);c.drawRoundRect(15,20,33,28,2,2,p);
 p.setColor(0xffd5efff);c.drawRect(16,21,23,27,p);c.drawRect(25,21,32,27,p);
 p.setColor(0xffffe9a3);c.drawCircle(24,18,1.4f,p);c.drawCircle(16,35,2,p);c.drawCircle(32,35,2,p);
 p.setColor(0xff475569);c.drawRect(20,40,28,44,p);
 }else if(type.equals("subway")){
 p.setColor(0xffaebbc5);c.drawRoundRect(11,17,37,42,8,8,p);
 p.setColor(0xff263743);c.drawRoundRect(14,20,34,32,3,3,p);
 p.setColor(0xffc9e7f5);c.drawRect(16,22,23,29,p);c.drawRect(25,22,32,29,p);
 p.setColor(0xffb23a3a);c.drawRect(12,33,36,36,p);
 p.setColor(0xfffff4cf);c.drawCircle(16,38,1.8f,p);c.drawCircle(32,38,1.8f,p);
 }else if(type.equals("airport")){
 android.graphics.Path nose=new android.graphics.Path();nose.moveTo(12,39);nose.lineTo(15,23);nose.quadTo(24,12,33,23);nose.lineTo(36,39);nose.quadTo(24,45,12,39);nose.close();p.setColor(0xffe7e5d9);c.drawPath(nose,p);
 p.setColor(0xff314d49);c.drawRoundRect(17,22,31,31,4,4,p);c.drawRect(15,34,33,38,p);
 p.setColor(0xffffe9a3);c.drawCircle(17,39,1.7f,p);c.drawCircle(31,39,1.7f,p);
 }else if(type.equals("hub")){
 // Two front-facing vehicles under one shared blue interchange roof.
 p.setColor(0xff416a96);c.drawRoundRect(4,19,23,41,2,2,p);
 p.setColor(0xff293b49);c.drawRect(7,21,20,24,p);
 p.setColor(0xfff5d675);c.drawRect(10,22,17,23,p);
 p.setColor(0xffd5efff);c.drawRect(7,26,12,33,p);c.drawRect(14,26,20,33,p);
 p.setColor(0xff475569);c.drawRoundRect(6,39,10,44,1,1,p);c.drawRoundRect(17,39,21,44,1,1,p);
 p.setColor(0xffffe9a3);c.drawRect(7,36,10,38,p);c.drawRect(17,36,20,38,p);
 p.setColor(0xffaebbc5);c.drawRoundRect(25,18,44,42,5,5,p);
 p.setColor(0xff263743);c.drawRoundRect(28,21,41,32,2,2,p);
 p.setColor(0xffc9e7f5);c.drawRect(29,23,34,30,p);c.drawRect(36,23,40,30,p);
 p.setColor(0xffb23a3a);c.drawRect(26,33,43,36,p);
 p.setColor(0xfffff4cf);c.drawCircle(29,39,1.5f,p);c.drawCircle(40,39,1.5f,p);
 p.setColor(0xff475569);c.drawRect(29,42,31,45,p);c.drawRect(38,42,40,45,p);
 }else{
 p.setColor(color);c.drawRoundRect(10,19,38,42,3,3,p);
 p.setColor(0xff293b49);c.drawRoundRect(14,21,34,25,1,1,p);c.drawRoundRect(14,27,34,35,2,2,p);
 p.setColor(0xfff5d675);c.drawRect(19,22,29,24,p);
 p.setColor(0xffd5efff);c.drawRect(15,28,23,34,p);c.drawRect(25,28,33,34,p);
 p.setColor(0xff475569);c.drawRect(7,27,10,32,p);c.drawRect(38,27,41,32,p);c.drawRoundRect(12,39,17,45,1,1,p);c.drawRoundRect(31,39,36,45,1,1,p);
 p.setColor(0xffffe9a3);c.drawRect(13,37,18,39,p);c.drawRect(30,37,35,39,p);
 }
 Icon icon=IconFactory.getInstance(this).fromBitmap(bm);buildingIcons.put(type,icon);return icon;}
 void layoutBuildings(){if(!exploreMode||!mapReady||stationMapEngine==null||stationMap.getWidth()==0)return;for(Marker m:buildingMarkers){markerStops.remove(m.getId());stationMapEngine.removeMarker(m);}for(Polyline l:buildingLines)stationMapEngine.removePolyline(l);buildingMarkers.clear();buildingLines.clear();float d=getResources().getDisplayMetrics().density;ArrayList<android.graphics.PointF> used=new ArrayList<>();for(String[] z:buildingStops){LatLng anchor=new LatLng(Double.parseDouble(z[3]),Double.parseDouble(z[4]));android.graphics.PointF a=stationMapEngine.getProjection().toScreenLocation(anchor);if(exploreMode&&!insideExplore(z,44))continue;if(a.x<0||a.y<0||a.x>stationMap.getWidth()||a.y>stationMap.getHeight())continue;android.graphics.PointF chosen=null;for(int ring=0;ring<=(exploreMode?0:3)&&chosen==null;ring++){int count=ring==0?1:8;for(int k=0;k<count;k++){double angle=k*Math.PI/4;float x=a.x+(float)Math.cos(angle)*ring*48*d,y=a.y+(float)Math.sin(angle)*ring*48*d; if(x<22*d||y<42*d||x>stationMap.getWidth()-22*d||y>stationMap.getHeight()-5*d)continue;boolean free=true;for(android.graphics.PointF q:used)if(Math.abs(q.x-x)<44*d&&Math.abs(q.y-y)<44*d){free=false;break;}if(free){chosen=new android.graphics.PointF(x,y);break;}}}if(chosen==null)continue;used.add(chosen);LatLng display=stationMapEngine.getProjection().fromScreenLocation(chosen);if(Math.hypot(chosen.x-a.x,chosen.y-a.y)>2){buildingLines.add(stationMapEngine.addPolyline(new PolylineOptions().add(anchor,display).color(0xff64748b).width(1)));Marker dot=stationMapEngine.addMarker(new MarkerOptions().position(anchor).icon(journeyPin(0xff64748b)).title(z[2]));buildingMarkers.add(dot);markerStops.put(dot.getId(),new String[]{z[0],z[1],z[2]});}Marker m=stationMapEngine.addMarker(new MarkerOptions().position(display).icon(buildingIcon(z[0],z[2])).title(z[2]));buildingMarkers.add(m);markerStops.put(m.getId(),new String[]{z[0],z[1],z[2]});}}
 final Map<Long,String[]> markerStops=new HashMap<>(); final ArrayList<String[]> mapWaypoints=new ArrayList<>();

 final String[] discoveryNames={"Station","Train","Subway","Bus"};
 // One transport artwork source for filter buttons, departure rows and journey summaries.
 private final android.util.LruCache<String,android.graphics.Bitmap> transportGlyphCache=new android.util.LruCache<>(48);
 // Combined filter-only artwork. Keep the two individual vehicle glyphs
 // unchanged for departure rows and Journey legs.
 private static final String GO_FILTER_GLYPH="GO Bus / Rail";
 private void drawGoFilterGlyph(android.graphics.Canvas c,int color){
  c.save();c.translate(-5,-2);drawTransportGlyph(c,"Train",color);c.restore();
  android.graphics.Paint divider=new android.graphics.Paint(3);
  divider.setColor(color);divider.setStrokeWidth(1.5f);
  divider.setStrokeCap(android.graphics.Paint.Cap.ROUND);
  c.drawLine(37,10,37,32,divider);
  c.save();c.translate(39,0);drawTransportGlyph(c,"GO Bus",color);c.restore();
 }
 void drawTransportGlyph(android.graphics.Canvas c,String mode,int color){if(GO_FILTER_GLYPH.equals(mode)){drawGoFilterGlyph(c,color);return;}android.graphics.Paint p=new android.graphics.Paint(3);p.setColor(color);p.setStrokeWidth(2.2f);p.setStyle(android.graphics.Paint.Style.STROKE);p.setStrokeJoin(android.graphics.Paint.Join.ROUND);if(mode.equals("GO Bus")){drawGoCoachGlyph(c,p);}else if(mode.equals("Bus")){c.save();c.translate(0,9);c.scale(.48f,.48f);drawFinderBus(c,color);c.restore();}else if(mode.equals("Unknown transport")){p.setStyle(android.graphics.Paint.Style.FILL);p.setTextSize(27);c.drawText("?",12,30,p);}else{if(mode.equals("Station")){c.drawLine(3,15,24,3,p);c.drawLine(24,3,45,15,p);c.drawLine(5,15,5,38,p);c.drawLine(43,15,43,38,p);}if(mode.equals("Subway"))c.drawArc(4,2,44,42,180,180,false,p);if(mode.equals("Streetcar")){c.drawLine(16,7,32,7,p);c.drawLine(24,7,24,13,p);}c.drawRoundRect(12,13,36,34,5,5,p);c.drawRect(16,17,32,24,p);c.drawCircle(18,29,2,p);c.drawCircle(30,29,2,p);c.drawLine(17,34,12,39,p);c.drawLine(31,34,36,39,p);if(mode.equals("Train"))c.drawLine(16,10,32,10,p);}}
 // Side-on double-decker coach, facing right. The two window decks and
 // wheel outlines remain readable in compact and wide departure rows.
 private void drawGoCoachGlyph(android.graphics.Canvas c,android.graphics.Paint p){
  p.setStrokeCap(android.graphics.Paint.Cap.ROUND);
  android.graphics.Path body=new android.graphics.Path();
  body.moveTo(8,32);body.lineTo(5,32);body.quadTo(3,32,3,30);
  body.lineTo(3,9);body.quadTo(3,6,6,6);body.lineTo(39,6);
  body.quadTo(45,6,45,12);body.lineTo(45,29);
  body.quadTo(45,32,42,32);body.lineTo(40,32);
  body.moveTo(16,32);body.lineTo(32,32);c.drawPath(body,p);
  c.drawCircle(12,32,3.6f,p);c.drawCircle(36,32,3.6f,p);
  p.setStrokeWidth(1.8f);
  c.drawRoundRect(7,10,41,17,1,1,p);
  c.drawLine(18,10,18,17,p);c.drawLine(29,10,29,17,p);
  c.drawRoundRect(7,21,30,27,1,1,p);c.drawLine(18,21,18,27,p);
  c.drawRoundRect(35,21,41,27,1,1,p);
 }
 android.graphics.drawable.Drawable transportGlyphDrawable(String mode,int color,int widthDp,int heightDp,boolean tight){
  String glyph=mode;
  if(!("Train".equals(glyph)||"Subway".equals(glyph)||"Bus".equals(glyph)||"Station".equals(glyph)||"Streetcar".equals(glyph)||"GO Bus".equals(glyph)||GO_FILTER_GLYPH.equals(glyph)))glyph="Unknown transport";
  int w=Math.max(1,dp46(widthDp)),h=Math.max(1,dp46(heightDp));
  String key=glyph+"|"+color+"|"+w+"|"+h+"|"+tight+"|"+getResources().getDisplayMetrics().densityDpi;
  android.graphics.Bitmap bitmap=transportGlyphCache.get(key);
  if(bitmap==null){
   bitmap=android.graphics.Bitmap.createBitmap(w,h,android.graphics.Bitmap.Config.ARGB_8888);
   bitmap.setDensity(getResources().getDisplayMetrics().densityDpi);
   android.graphics.Canvas c=new android.graphics.Canvas(bitmap);
   if(!tight)c.scale(w/(GO_FILTER_GLYPH.equals(glyph)?88f:48f),h/42f);
   else{
    // Use the same path, but trim its empty margins for small row icons.
    float left=0,top=0,right=48,bottom=42;
    if("Train".equals(glyph)||"Streetcar".equals(glyph)){left=8;right=40;top=4;}
    if("Bus".equals(glyph)){top=9;bottom=33;}
    if("GO Bus".equals(glyph)){top=4;bottom=38;}
    if("Unknown transport".equals(glyph)){left=7;right=40;top=5;bottom=36;}
    float scale=Math.min(w/(right-left),h/(bottom-top));
    c.translate((w-(right-left)*scale)/2f,(h-(bottom-top)*scale)/2f);
    c.scale(scale,scale);c.translate(-left,-top);
   }
   drawTransportGlyph(c,glyph,color);transportGlyphCache.put(key,bitmap);
  }
  // A composite remains centred at its intended size, shrinking only when
  // a narrow window has insufficient space. Its cached pixels are reused.
  if(GO_FILTER_GLYPH.equals(glyph)){
   final android.graphics.Bitmap artwork=bitmap;
   return new android.graphics.drawable.Drawable(){
    final android.graphics.Paint paint=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG|android.graphics.Paint.FILTER_BITMAP_FLAG);
    final android.graphics.RectF dest=new android.graphics.RectF();
    @Override protected void onBoundsChange(android.graphics.Rect bounds){
     float scale=Math.max(0f,Math.min(1f,Math.min(bounds.width()/(float)w,bounds.height()/(float)h)));
     float width=w*scale,height=h*scale;
     dest.set(bounds.exactCenterX()-width/2,bounds.exactCenterY()-height/2,bounds.exactCenterX()+width/2,bounds.exactCenterY()+height/2);
    }
    @Override public void draw(android.graphics.Canvas canvas){canvas.drawBitmap(artwork,null,dest,paint);}
    @Override public int getIntrinsicWidth(){return w;}
    @Override public int getIntrinsicHeight(){return h;}
    @Override public void setAlpha(int alpha){paint.setAlpha(alpha);invalidateSelf();}
    @Override public void setColorFilter(android.graphics.ColorFilter filter){paint.setColorFilter(filter);invalidateSelf();}
    @Override public int getOpacity(){return android.graphics.PixelFormat.TRANSLUCENT;}
   };
  }
  android.graphics.drawable.BitmapDrawable drawable=new android.graphics.drawable.BitmapDrawable(getResources(),bitmap);
  drawable.setGravity(Gravity.CENTER);drawable.setFilterBitmap(true);return drawable;
 }
 void paintTransport(Button b,String mode,boolean on){int color=on?0xff88650e:0xffe5b52c;android.graphics.drawable.GradientDrawable bg=new android.graphics.drawable.GradientDrawable();bg.setColor(on?0xffffe49a:0xff30343a);bg.setCornerRadius(dp46(12));bg.setStroke(dp46(1),0xff51545a);b.setBackground(bg);b.setText("");b.setPadding(0,0,0,0);b.setMinWidth(0);b.setMinimumWidth(0);String label=BoardTransportMode.categoryLabel(mode);b.setTooltipText(label);b.setContentDescription(label+(on?": on":": off"));boolean go="Train".equals(mode);if(go)b.setForegroundGravity(Gravity.FILL);b.setForeground(transportGlyphDrawable(go?GO_FILTER_GLYPH:mode,color,go?66:36,32,false));}
 static String discoveryCategory(String mode,String net){return BoardTransportMode.discoveryCategory(mode,net);}
 // Shared geometry for the top and bottom home rows: identical column margins,
 // split-control insets, 70/30 width allocation, and shortcut button height.
 LinearLayout.LayoutParams homeControlParams(){
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-1,1);
  lp.setMargins(dp46(2),dp46(2),dp46(2),dp46(2));
  return lp;
 }
 LinearLayout homeSplitGroup(){
  LinearLayout group=new LinearLayout(this);group.setGravity(Gravity.CENTER_VERTICAL);
  group.setPadding(dp46(6),dp46(5),dp46(8),dp46(5));group.setMinimumHeight(dp46(54));
  group.setBackground(supportShape(0xff30343a,0xff51545a,16));
  return group;
 }
 LinearLayout.LayoutParams homeSplitLabelParams(){return new LinearLayout.LayoutParams(0,-2,7);}
 LinearLayout.LayoutParams homeShortcutParams(){
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp46(44),3);
  lp.leftMargin=dp46(6);
  return lp;
 }
 void configureHomeSplitLabel(Button label){
  label.setMinWidth(0);label.setMinimumWidth(0);label.setSingleLine(false);label.setTextSize(14);
  label.setMinHeight(dp46(44));label.setMinimumHeight(dp46(44));
  label.setPadding(dp46(4),dp46(2),dp46(4),dp46(2));label.setBackgroundColor(android.graphics.Color.TRANSPARENT);
  label.setStateListAnimator(null);label.setElevation(0);
 }
 void configureHomePlainButton(Button button){
  button.setMinWidth(0);button.setMinimumWidth(0);button.setSingleLine(false);
  button.setMinHeight(dp46(54));button.setMinimumHeight(dp46(54));
  button.setPadding(dp46(8),button.getPaddingTop(),dp46(8),button.getPaddingBottom());
 }
 void configureHomeShortcut(ImageButton button){
  button.setMinimumWidth(dp46(48));button.setElevation(0);button.setStateListAnimator(null);
  // Both 24dp glyphs share the same centred drawable area.
  button.setScaleType(ImageView.ScaleType.FIT_CENTER);
  button.setPadding(dp46(10),dp46(10),dp46(10),dp46(10));
 }
 void setupStationMap(LinearLayout root,Bundle state){MapLibre.getInstance(this);LinearLayout bar=new LinearLayout(this);root.addView(bar);bar.setGravity(Gravity.CENTER_VERTICAL);Button toggle=roundedButton();toggle.setText("Hide map");bar.addView(toggle,new LinearLayout.LayoutParams(0,-2,1));Button reload=roundedButton();stationReloadButton=reload;reload.setText("Refresh stations");configureHomePlainButton(reload);Button clear=roundedButton();stationExploreButton=clear;clear.setText("Explore");LinearLayout exploreGroup=homeSplitGroup();bar.addView(exploreGroup,homeControlParams());configureHomeSplitLabel(clear);exploreGroup.addView(clear,homeSplitLabelParams());bar.addView(reload,homeControlParams());mapHint=new TextView(this);mapHint.setText("Tap a station to view departures");alignMapCaption(mapHint);root.addView(mapHint);stationMap=new MapView(this);FrameLayout stationFrame=new FrameLayout(this);softMapFrame(stationFrame);root.addView(stationFrame,new LinearLayout.LayoutParams(-1,0,1));stationFrame.addView(stationMap,new FrameLayout.LayoutParams(-1,-1));exploreOverlay=new ExploreOverlay();stationFrame.addView(exploreOverlay,new FrameLayout.LayoutParams(-1,-1));finderButton=new ImageButton(this);finderButton.setImageResource(R.drawable.ic_home_plus);finderButton.setContentDescription("Local Bus Stop Finder");finderButton.setTooltipText("Local bus stops (excluding GO)");exploreGroup.addView(finderButton,homeShortcutParams());finderButton.setVisibility(View.VISIBLE);styleFinderButton(-1);finderButton.setOnClickListener(v->{if(!mapReady)return;if(!exploreMode){toggleExplore(clear);reload.setText("Filters");}finderActive=!finderActive;if(finderActive){finderX=(exploreOverlay.l+exploreOverlay.r)/2;finderY=exploreOverlay.t;}styleFinderButton(-1);exploreOverlay.invalidate();if(finderActive)refreshFinder();else clearFinder();});exploreOverlay.setVisibility(View.GONE);TextView stationGpsStatus=boardLabel("GPS off",0xff9acbff,14);alignMapCaption(stationGpsStatus);root.addView(stationGpsStatus);Button stationGpsToggle=new Button(this);CheckBox stationFollow=new CheckBox(this);toggle.setVisibility(View.GONE);stationMap.onCreate(state);toggle.setOnClickListener(v->{boolean show=stationMap.getVisibility()!=View.VISIBLE;stationMap.setVisibility(show?View.VISIBLE:View.GONE);toggle.setText(show?"Hide map":"Show map");});reload.setOnClickListener(v->{if(exploreMode){new AlertDialog.Builder(this).setTitle("Filters").setItems(new String[]{"Major stations only","Major stations + GO Bus stops","Centre on GPS"},(d,i)->{if(i==2){if(stationGps!=null&&stationGps.fix!=null)stationMapEngine.animateCamera(CameraUpdateFactory.newLatLng(new LatLng(stationGps.fix.getLatitude(),stationGps.fix.getLongitude())));else mapHint.setText("Enable GPS and wait for a location fix");}else{exploreStopMode=i;getPreferences(0).edit().putInt("exploreStopMode",i).apply();refreshExplore();}}).show();}else refreshStationMap();});clear.setOnClickListener(v->{toggleExplore(clear);reload.setText(exploreMode?"Filters":"Refresh stations");});stationMap.getMapAsync(m->{if(releasingResources||isDestroyed())return;stationMapEngine=m;startPin=null;destinationPin=null;markerStops.clear();installMovableInfoWindows(m,stationFrame);m.addOnCameraMoveListener(()->{exploreOverlay.invalidate();positionFinderButton();});m.addOnCameraMoveStartedListener(reason->{if(reason==1)startupGpsDone=true;if(exploreMode)clearExplorePins();});m.addOnCameraIdleListener(()->{if(exploreMode)refreshExplore();});m.addOnMapClickListener(point->tapEndpointPin(point)||tapFinder(point)||tapExploreDot(point));m.setOnMarkerClickListener(marker->{if(boardPreviewMarker!=null&&marker.getId()==boardPreviewMarker.getId()){m.selectMarker(marker);return true;}String[] stop=markerStops.get(marker.getId());if(stop==null)return false;if(boardExploreReturn!=null)choosePreviewStop(stop);else if(exploreMode)openExploreBoard(stop,Long.MIN_VALUE);else openStationBoard(stop);return true;});m.setStyle("https://tiles.openfreemap.org/styles/liberty",style->{if(releasingResources||isDestroyed())return;stationTheme=new SoftMapTheme(style);stationTheme.apply(true);applyMapAppearance(stationTheme);mapReady=true;stationGps=new GpsSession(m,stationGpsStatus,stationGpsToggle,stationFollow,new ArrayList<>(),new HashSet<>(),new HashMap<>());gpsSessions.add(stationGps);attachGpsControl(stationFrame,stationGps);m.setCameraPosition(new CameraPosition.Builder().target(new LatLng(43.83,-79.15)).zoom(16).build());refreshStationMap();scheduleStartupGps();});});}
 Marker startPin,destinationPin;
 boolean isEndpointPin(Marker m){return false;}
 void clearNonEndpointAnnotations(){for(Marker m:new ArrayList<>(stationMapEngine.getMarkers()))if(!isEndpointPin(m)){stationMapEngine.removeMarker(m);markerStops.remove(m.getId());}for(Polyline l:new ArrayList<>(stationMapEngine.getPolylines()))stationMapEngine.removePolyline(l);for(org.maplibre.android.annotations.Polygon p:new ArrayList<>(stationMapEngine.getPolygons()))stationMapEngine.removePolygon(p);}
 void renderEndpointPins(){
  Style style=stationMapEngine.getStyle();if(style==null)return;
  ArrayList<org.maplibre.geojson.Feature> features=new ArrayList<>();
  String[][] endpoints={start,destination};String[] icons={"endpoint-start-pin","endpoint-stop-pin"};
  for(int i=0;i<2;i++){double[] xy=coords(endpoints[i]);if(xy==null)continue;org.maplibre.geojson.Feature f=org.maplibre.geojson.Feature.fromGeometry(org.maplibre.geojson.Point.fromLngLat(xy[1],xy[0]));f.addStringProperty("pinIcon",icons[i]);features.add(f);}
  org.maplibre.geojson.FeatureCollection collection=org.maplibre.geojson.FeatureCollection.fromFeatures(features);
  org.maplibre.android.style.sources.GeoJsonSource source=style.getSourceAs("journey-endpoints");
  if(source==null){style.addImage(icons[0],journeyPinBitmap(0xff319b58));style.addImage(icons[1],journeyPinBitmap(0xffdf4545));source=new org.maplibre.android.style.sources.GeoJsonSource("journey-endpoints",collection);style.addSource(source);style.addLayer(new org.maplibre.android.style.layers.SymbolLayer("journey-endpoint-pins","journey-endpoints").withProperties(org.maplibre.android.style.layers.PropertyFactory.iconImage(org.maplibre.android.style.expressions.Expression.get("pinIcon")),org.maplibre.android.style.layers.PropertyFactory.iconAnchor("bottom"),org.maplibre.android.style.layers.PropertyFactory.iconAllowOverlap(true),org.maplibre.android.style.layers.PropertyFactory.iconIgnorePlacement(true)));}else source.setGeoJson(collection);
 }
 boolean tapEndpointPin(LatLng point){android.graphics.PointF p=stationMapEngine.getProjection().toScreenLocation(point);for(String[] endpoint:new String[][]{destination,start}){double[] xy=coords(endpoint);if(xy==null)continue;android.graphics.PointF q=stationMapEngine.getProjection().toScreenLocation(new LatLng(xy[0],xy[1]));if(Math.abs(p.x-q.x)<=dp46(16)&&p.y>=q.y-dp46(38)&&p.y<=q.y+dp46(5)){if(boardExploreReturn!=null)choosePreviewStop(endpoint);else if(exploreMode)openExploreBoard(endpoint,Long.MIN_VALUE);else openStationBoard(endpoint);return true;}}return false;}

 void refreshStationMap(){if(!mapReady)return;if(exploreMode){refreshExplore();return;}clearExplorePins();renderEndpointPins();if(!getPreferences(0).getString("activeJourneyId","").isEmpty())drawChart();mapHint.setText("Explore an area to reveal transit stops");}

 final ResourceExecutor exploreWorker=new ResourceExecutor("transit-exploreWorker",2,this::workloadBusy);
 boolean exploreMode=false; int exploreStopMode=1; ExploreOverlay exploreOverlay;
 final ArrayList<String[]> exploreDots=new ArrayList<>();
 android.graphics.Bitmap goBusMarker(int color){
  int size=dp46(24); android.graphics.Bitmap b=android.graphics.Bitmap.createBitmap(size,size,android.graphics.Bitmap.Config.ARGB_8888);b.setDensity(getResources().getDisplayMetrics().densityDpi);android.graphics.Canvas c=new android.graphics.Canvas(b);c.scale(size/64f,size/64f);android.graphics.Paint p=new android.graphics.Paint(3);p.setColor(color);c.drawCircle(32,32,29,p);p.setColor(0xffffffff);p.setStyle(android.graphics.Paint.Style.STROKE);p.setStrokeWidth(2.5f);c.drawCircle(32,32,28,p);p.setStrokeWidth(3f);p.setStrokeCap(android.graphics.Paint.Cap.ROUND);c.drawRoundRect(19,14,45,46,5,5,p);c.drawRoundRect(23,19,41,32,2,2,p);c.drawLine(23,46,23,50,p);c.drawLine(41,46,41,50,p);p.setStyle(android.graphics.Paint.Style.FILL);c.drawCircle(25,39,2.5f,p);c.drawCircle(39,39,2.5f,p);return b;
 }
 void renderExploreDots(ArrayList<String[]> dots){
  Style style=stationMapEngine.getStyle();if(style==null)return;
  ArrayList<org.maplibre.geojson.Feature> features=new ArrayList<>();
  if(exploreMode)dots.removeIf(z->!insideExplore(z,16));for(int i=0;i<dots.size();i++){String[] z=dots.get(i);org.maplibre.geojson.Feature f=org.maplibre.geojson.Feature.fromGeometry(org.maplibre.geojson.Point.fromLngLat(Double.parseDouble(z[4]),Double.parseDouble(z[3])));f.addNumberProperty("stopIndex",i);f.addStringProperty("busIcon",z[0].equals("GO")?"explore-go-bus":"explore-local-bus");features.add(f);}
  org.maplibre.geojson.FeatureCollection collection=org.maplibre.geojson.FeatureCollection.fromFeatures(features);
  org.maplibre.android.style.sources.GeoJsonSource source=style.getSourceAs("explore-stops");
  if(source==null){source=new org.maplibre.android.style.sources.GeoJsonSource("explore-stops",collection);style.addSource(source);style.addImage("explore-go-bus",goBusMarker(0xff167648));style.addImage("explore-local-bus",goBusMarker(0xffbd6414));style.addLayer(new org.maplibre.android.style.layers.SymbolLayer("explore-stop-dots","explore-stops").withProperties(org.maplibre.android.style.layers.PropertyFactory.iconImage(org.maplibre.android.style.expressions.Expression.get("busIcon")),org.maplibre.android.style.layers.PropertyFactory.iconAllowOverlap(true),org.maplibre.android.style.layers.PropertyFactory.iconIgnorePlacement(true)));}else source.setGeoJson(collection);
  exploreDots.clear();exploreDots.addAll(dots);
 }
 boolean tapExploreDot(LatLng point){if(!exploreMode||exploreDots.isEmpty())return false;android.graphics.PointF p=stationMapEngine.getProjection().toScreenLocation(point);float radius=dp46(22);java.util.List<org.maplibre.geojson.Feature> hits=stationMapEngine.queryRenderedFeatures(new android.graphics.RectF(p.x-radius,p.y-radius,p.x+radius,p.y+radius),"explore-stop-dots");if(hits.isEmpty())return false;int best=-1;double distance=Double.MAX_VALUE;for(org.maplibre.geojson.Feature f:hits){Number index=f.getNumberProperty("stopIndex");if(index==null)continue;int i=index.intValue();if(i<0||i>=exploreDots.size())continue;String[] z=exploreDots.get(i);android.graphics.PointF q=stationMapEngine.getProjection().toScreenLocation(new LatLng(Double.parseDouble(z[3]),Double.parseDouble(z[4])));double d=Math.hypot(q.x-p.x,q.y-p.y);if(d<distance){distance=d;best=i;}}if(best<0)return false;if(boardExploreReturn!=null)choosePreviewStop(exploreDots.get(best));else openExploreBoard(exploreDots.get(best),Long.MIN_VALUE);return true;}

 Button stationExploreButton,stationReloadButton;
 View boardMapClose;
 void returnFromBoardMap(){Dialog previous=boardExploreReturn;if(previous==null)return;String[] target=boardExploreTarget;boolean changed=target!=null&&!stopKey(target).equals(boardExploreOriginalKey);boardExploreReturn=null;boardExploreTarget=null;if(boardMapClose!=null)boardMapClose.setVisibility(View.GONE);if(boardMapStartedInExplore&&exploreMode){if(boardPreviewMarker!=null){markerStops.remove(boardPreviewMarker.getId());stationMapEngine.removeMarker(boardPreviewMarker);boardPreviewMarker=null;}finderActive=boardMapFinderBefore;styleFinderButton(-1);stationReloadButton.setText("Filters");refreshExplore();}else{if(exploreMode)toggleExplore(stationExploreButton);stationReloadButton.setText("Refresh stations");}boardMapStartedInExplore=false;if(!isDestroyed()){if(hiddenJourneyForBoardMap!=null&&hiddenJourneyForBoardMap!=previous)hiddenJourneyForBoardMap.show();hiddenJourneyForBoardMap=null;for(Dialog hidden:hiddenBoardsForMap)if(hidden!=previous&&activeDepartureBoards.contains(hidden))hidden.show();hiddenBoardsForMap.clear();previous.show();if(changed)openStationBoard(target,Long.MIN_VALUE,boardExplorePlannerReturn,false,false,boardExploreHeading);}}
 String[] boardExploreTarget;
 String boardExploreOriginalKey="",boardExploreHeading="All";
 void choosePreviewStop(String[] stop){boardExploreTarget=stop.clone();selectBoardPreviewStop();}
 void snapPreviewStop(float x,float y){String[] best=null;double distance=dp46(65);ArrayList<String[]> candidates=new ArrayList<>(exploreDots);candidates.addAll(finderStops);for(String[] z:candidates){double[] xy=coords(z);if(xy==null)continue;android.graphics.PointF q=stationMapEngine.getProjection().toScreenLocation(new LatLng(xy[0],xy[1]));double d=Math.hypot(q.x-x,q.y-y);if(d<distance){distance=d;best=z;}}if(best!=null)choosePreviewStop(best);else selectBoardPreviewStop();}

 Dialog boardExploreReturn; Dialog hiddenJourneyForBoardMap; boolean boardMapStartedInExplore,boardMapFinderBefore; final ArrayList<Dialog> hiddenBoardsForMap=new ArrayList<>();
 
 boolean boardExplorePlannerReturn;
 Marker boardPreviewMarker;
 void selectBoardPreviewStop(){
  if(!exploreMode||boardExploreReturn==null||boardExploreTarget==null||stationMapEngine==null)return;
  double[] xy=coords(boardExploreTarget);if(xy==null)return;
  if(boardPreviewMarker!=null){markerStops.remove(boardPreviewMarker.getId());stationMapEngine.removeMarker(boardPreviewMarker);}
  boardPreviewMarker=stationMapEngine.addMarker(new MarkerOptions().position(new LatLng(xy[0],xy[1])).title(boardExploreTarget[2]).snippet("Selected departure stop • "+boardExploreTarget[0]+" "+boardExploreTarget[1]).icon(journeyPin(0xffd84343)));
  exploreOverlay.invalidate();
 }
 void exploreCurrentBoardOnMap(String[] stop,Dialog board,String heading){
  double[] xy=coords(stop);if(!mapReady||xy==null||stationExploreButton==null||stationReloadButton==null){showActionProblem("Map unavailable","Stop map is not ready");return;}
  exploreOverlay.popupDX=0;exploreOverlay.popupDY=-dp46(76);boardExploreTarget=stop.clone();boardExploreOriginalKey=stopKey(stop);boardExploreHeading=heading;boardMapStartedInExplore=exploreMode;boardMapFinderBefore=finderActive;boardExploreReturn=board;hiddenJourneyForBoardMap=currentJourneyDialog!=null&&currentJourneyDialog.isShowing()?currentJourneyDialog:null;if(hiddenJourneyForBoardMap!=null&&hiddenJourneyForBoardMap!=board)hiddenJourneyForBoardMap.hide();hiddenBoardsForMap.clear();for(Dialog active:new ArrayList<>(activeDepartureBoards))if(active.isShowing()){hiddenBoardsForMap.add(active);active.hide();}board.hide();
  if(!exploreMode)toggleExplore(stationExploreButton);
  stationExploreButton.setText("Explore");if(boardMapClose!=null)boardMapClose.setVisibility(View.VISIBLE);
  stationReloadButton.setText("Filters");
  if(stationGps!=null)stationGps.follow.setChecked(false);
  exploreOverlay.l=.12f;exploreOverlay.t=.22f;exploreOverlay.r=.88f;exploreOverlay.b=.78f;
  finderActive=true;finderX=(exploreOverlay.l+exploreOverlay.r)/2;finderY=exploreOverlay.t;styleFinderButton(-1);exploreOverlay.invalidate();
  stationMapEngine.setCameraPosition(new CameraPosition.Builder().target(new LatLng(xy[0],xy[1])).zoom(15).build());
  exploreOverlay.post(()->{if(exploreMode&&finderActive){refreshExplore();selectBoardPreviewStop();}});
 }
 void toggleExplore(Button button){if(!mapReady)return;exploreMode=!exploreMode;if(!exploreMode){++exploreEntryGeneration;if(boardExploreReturn==null)boardExploreTarget=null;}finderActive=false;clearFinder();styleFinderButton(-1);finderButton.setVisibility(View.VISIBLE);if(!exploreMode&&exploreCancel!=null)exploreCancel.cancel();button.setText(exploreMode?"Explore":"Explore");exploreOverlay.setVisibility(exploreMode?View.VISIBLE:View.GONE);if(exploreMode){if(stationGps!=null)stationGps.follow.setChecked(false);if(boardExploreReturn==null){float w=exploreOverlay.r-exploreOverlay.l,h=exploreOverlay.b-exploreOverlay.t;exploreOverlay.l=.5f-w/2;exploreOverlay.r=.5f+w/2;exploreOverlay.t=.5f-h/2;exploreOverlay.b=.5f+h/2;finderX=(exploreOverlay.l+exploreOverlay.r)/2;finderY=exploreOverlay.t;if(start==null&&destination==null&&stationGps!=null&&stationGps.fix!=null&&locationGranted())stationMapEngine.moveCamera(CameraUpdateFactory.newLatLng(new LatLng(stationGps.fix.getLatitude(),stationGps.fix.getLongitude())));}exploreStopMode=Math.max(0,Math.min(1,getPreferences(0).getInt("exploreStopMode",1)));scheduleExploreEntryRefresh();}else{renderExploreDots(new ArrayList<>());refreshStationMap();}}
 // A previously GONE overlay must be measured before projecting its finder position.
 int exploreEntryGeneration;
 void scheduleExploreEntryRefresh(){
  final int entry=++exploreEntryGeneration;
  final Runnable refresh=()->{if(!isDestroyed()&&exploreMode&&entry==exploreEntryGeneration&&mapReady)refreshExplore();};
  if(exploreOverlay.isLayoutRequested()||exploreOverlay.getWidth()==0||exploreOverlay.getHeight()==0){
   exploreOverlay.addOnLayoutChangeListener(new View.OnLayoutChangeListener(){
    @Override public void onLayoutChange(View v,int l,int t,int r,int b,int ol,int ot,int or,int ob){
     v.removeOnLayoutChangeListener(this);v.post(refresh);
    }
   });
  }else exploreOverlay.post(refresh);
 }
 void exploreActions(String[] stop){double[] c=coords(stop);String distance=stationGps!=null&&stationGps.fix!=null?distanceLabel(metres(c,new double[]{stationGps.fix.getLatitude(),stationGps.fix.getLongitude()})):"";new AlertDialog.Builder(this).setTitle(stop[2]+" • "+stop[0]+distance).setItems(new String[]{"View departures","Set as start","Set as destination"},(d,i)->{if(i==0)openStationBoard(stop);else saveEndpoint(i==1?9:8,stop);}).setNegativeButton("Close",null).show();}
 void clearExplorePins(){clearFinder();++mapGeneration;exploreWorker.cancelPending("explore");if(exploreTimeout!=null){handler.removeCallbacks(exploreTimeout);exploreTimeout=null;}if(exploreCancel!=null)exploreCancel.cancel();clearNonEndpointAnnotations();boardPreviewMarker=null;buildingMarkers.clear();buildingLines.clear();buildingStops.clear();renderExploreDots(new ArrayList<>());if(stationGps!=null)stationGps.renderFix();if(exploreMode)renderEndpointPins();}
 boolean insideExplore(String[] z,int margin){android.graphics.PointF p=stationMapEngine.getProjection().toScreenLocation(new LatLng(Double.parseDouble(z[3]),Double.parseDouble(z[4])));android.graphics.RectF r=exploreOverlay.rect();r.inset(dp46(margin),dp46(margin));return r.contains(p.x,p.y);}
 void refreshExplore(){if(!mapReady||!exploreMode||exploreOverlay.getWidth()==0)return;clearExplorePins();final int gen=++mapGeneration;android.graphics.RectF r=exploreOverlay.rect();double south=90,north=-90,west=180,east=-180;for(float x:new float[]{r.left,r.right})for(float y:new float[]{r.top,r.bottom}){LatLng ll=stationMapEngine.getProjection().fromScreenLocation(new android.graphics.PointF(x,y));south=Math.min(south,ll.getLatitude());north=Math.max(north,ll.getLatitude());west=Math.min(west,ll.getLongitude());east=Math.max(east,ll.getLongitude());}final double a=south,b=north,c=west,d=east;if(finderActive)refreshFinder();final int stopMode=exploreStopMode;if(exploreCancel!=null)exploreCancel.cancel();final android.os.CancellationSignal cancel=new android.os.CancellationSignal();exploreCancel=cancel;mapHint.setText("Finding stations…");
 exploreTimeout=()->{if(exploreMode&&gen==mapGeneration&&!cancel.isCanceled()&&exploreCancel==cancel){cancel.cancel();mapHint.setText("Explore lookup timed out • refresh to retry");}};handler.postDelayed(exploreTimeout,120000);
 exploreWorker.executeLatest("explore",()->{if(cancel.isCanceled()||gen!=mapGeneration)return;ArrayList<String[]> hubs=new ArrayList<>(),dots=new ArrayList<>(),candidates=new ArrayList<>();HashSet<String> seen=new HashSet<>();try(Cursor cur=feed.stops(a,b,c,d,cancel)){while(cur.moveToNext()){cancel.throwIfCanceled();String net=cur.getString(0),name=cur.getString(2);if(!enabled(net))continue;String[] z={net,cur.getString(1),name,cur.getString(3),cur.getString(4)};try{Double.parseDouble(z[3]);Double.parseDouble(z[4]);}catch(Exception ex){continue;}if(majorName(name)){if(seen.add(net+":"+stationKey(name)))hubs.add(z);}else if(stopMode==1&&net.equals("GO"))candidates.add(z);}}catch(Exception ex){runOnUiThread(()->{if(gen==mapGeneration&&!cancel.isCanceled()){exploreCancel=null;mapHint.setText("Station lookup failed: "+ex.getMessage());}});return;}
 runOnUiThread(()->{if(isDestroyed()||!exploreMode||gen!=mapGeneration||cancel.isCanceled())return;clearNonEndpointAnnotations();boardPreviewMarker=null;buildingMarkers.clear();buildingLines.clear();buildingStops.clear();if(stationGps!=null)stationGps.renderFix();renderEndpointPins();hubs.removeIf(z->!insideExplore(z,44));buildingStops.addAll(hubs);layoutBuildings();renderExploreDots(dots);selectBoardPreviewStop();mapHint.setText(hubs.size()+" stations • "+(stopMode!=0?"Finding bus stops…":dots.size()+" street stops"));if(stopMode==0)exploreCancel=null;});
 if(stopMode==0)return;ArrayList<String[]> buses=new ArrayList<>();try{Set<String> ids=feed.goBusIds();for(String[] z:candidates){cancel.throwIfCanceled();if(ids.contains(z[1]))buses.add(z);}
 runOnUiThread(()->{if(isDestroyed()||!exploreMode||gen!=mapGeneration||cancel.isCanceled())return;exploreCancel=null;renderExploreDots(buses);mapHint.setText(hubs.size()+" stations • "+buses.size()+" bus stops");});
 }catch(Exception ex){runOnUiThread(()->{if(gen==mapGeneration&&!cancel.isCanceled()){exploreCancel=null;mapHint.setText(hubs.size()+" stations • GO Bus lookup failed: "+ex.getMessage());}});}
 });}
 Runnable exploreTimeout; android.os.CancellationSignal exploreCancel; 
 void positionFinderButton(){}
 android.graphics.Bitmap finderBusBitmap(int color){int w=dp46(40),h=dp46(20);android.graphics.Bitmap b=android.graphics.Bitmap.createBitmap(w,h,android.graphics.Bitmap.Config.ARGB_8888);android.graphics.Canvas c=new android.graphics.Canvas(b);c.scale(w/100f,h/50f);drawFinderBus(c,color);return b;}
 void drawFinderBus(android.graphics.Canvas c,int color){android.graphics.Paint p=new android.graphics.Paint(3);p.setColor(color);p.setStyle(android.graphics.Paint.Style.STROKE);p.setStrokeWidth(2.4f);p.setStrokeJoin(android.graphics.Paint.Join.ROUND);p.setStrokeCap(android.graphics.Paint.Cap.ROUND);c.drawRoundRect(3,10,43,34,3,3,p);android.graphics.Path front=new android.graphics.Path();front.moveTo(53,34);front.lineTo(53,10);front.lineTo(87,10);front.quadTo(94,10,97,23);front.lineTo(97,34);front.close();c.drawPath(front,p);c.drawRect(43,12,53,33,p);for(int x=46;x<53;x+=3)c.drawLine(x,13,x,32,p);for(int x:new int[]{7,19,56,68})c.drawRoundRect(x,14,x+9,23,1,1,p);c.drawRect(31,14,39,33,p);c.drawRect(80,14,87,33,p);c.drawLine(90,14,94,23,p);for(int x:new int[]{15,62,88}){c.drawCircle(x,37,5,p);c.drawCircle(x,37,1.5f,p);}}
 void styleFinderButton(int count){android.graphics.drawable.GradientDrawable g=new android.graphics.drawable.GradientDrawable();g.setColor(finderActive?0xffb58a20:0xff25272a);g.setStroke(dp46(1),0xffb79842);g.setCornerRadius(dp46(12));finderButton.setBackground(new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(0x33888888),g,null));finderButton.setImageTintList(android.content.res.ColorStateList.valueOf(finderActive?0xfffff4ce:screenTitleColor()));configureHomeShortcut(finderButton);finderButton.setContentDescription("Bus Stop Finder: "+(finderActive?"on":"off")+(finderActive&&count>=0?", "+count+" stops":""));if(stationExploreButton!=null&&stationExploreButton.getParent() instanceof LinearLayout){android.graphics.drawable.GradientDrawable outer=new android.graphics.drawable.GradientDrawable();outer.setColor(exploreMode?0xffffe49a:0xff30343a);outer.setStroke(dp46(1),exploreMode?0xffb79842:0xff51545a);outer.setCornerRadius(dp46(16));((View)stationExploreButton.getParent()).setBackground(outer);stationExploreButton.setTextColor(exploreMode?0xff30280f:screenTitleColor());}positionFinderButton();}
 ImageButton finderButton; boolean finderActive; float finderX=.5f,finderY=.5f; int finderGeneration; android.os.CancellationSignal finderCancel;
 final ResourceExecutor finderWorker=new ResourceExecutor("transit-finderWorker",2,this::workloadBusy);
 final ArrayList<String[]> finderStops=new ArrayList<>();
 void clearFinder(){finderWorker.cancelPending("finder");++finderGeneration;if(finderCancel!=null)finderCancel.cancel();finderStops.clear();if(stationMapEngine==null)return;Style style=stationMapEngine.getStyle();if(style==null)return;org.maplibre.android.style.sources.GeoJsonSource src=style.getSourceAs("finder-stops");if(src!=null)src.setGeoJson(org.maplibre.geojson.FeatureCollection.fromFeatures(new ArrayList<org.maplibre.geojson.Feature>()));}
 void refreshFinder(){clearFinder();if(!exploreMode||!finderActive||!mapReady||exploreOverlay.getWidth()==0)return;final int gen=finderGeneration;final android.os.CancellationSignal cancel=new android.os.CancellationSignal();finderCancel=cancel;final LatLng target=stationMapEngine.getProjection().fromScreenLocation(new android.graphics.PointF(finderX*exploreOverlay.getWidth(),finderY*exploreOverlay.getHeight()));final double lat=target.getLatitude(),lon=target.getLongitude(),dy=1010/111000.0,dx=dy/Math.max(.01,Math.cos(Math.toRadians(lat)));finderWorker.executeLatest("finder",()->{if(cancel.isCanceled())return;ArrayList<String[]> found=new ArrayList<>();try(Cursor c=feed.stops(lat-dy,lat+dy,lon-dx,lon+dx,cancel)){while(c.moveToNext()){cancel.throwIfCanceled();String net=c.getString(0),id=c.getString(1);if(!enabled(net)||net.equals("GO"))continue;String[] z={net,id,c.getString(2),c.getString(3),c.getString(4)};if(metres(new double[]{lat,lon},coords(z))<=1000&&feed.isLocalBusStop(net,id,cancel))found.add(z);}}catch(Exception ex){if(!cancel.isCanceled())diag("Finder: "+ex);return;}runOnUiThread(()->{if(isDestroyed()||!exploreMode||!finderActive||gen!=finderGeneration||cancel.isCanceled())return;renderFinder(found);});});}
 void renderFinder(ArrayList<String[]> found){if(boardExploreTarget!=null){String[] z=boardExploreTarget;double[] xy=coords(z);if(xy!=null){String[] target={z[0],z[1],z[2],Double.toString(xy[0]),Double.toString(xy[1])};boolean present=false;for(String[] item:found)if(item[0].equals(z[0])&&item[1].equals(z[1])){present=true;break;}/* Selected departure remains visible through its separate preview marker; Finder results stay within radius. */}}Style style=stationMapEngine.getStyle();if(style==null)return;ArrayList<org.maplibre.geojson.Feature> features=new ArrayList<>();finderStops.clear();for(String[] z:found){finderStops.add(z);features.add(org.maplibre.geojson.Feature.fromGeometry(org.maplibre.geojson.Point.fromLngLat(Double.parseDouble(z[4]),Double.parseDouble(z[3]))));}org.maplibre.geojson.FeatureCollection fc=org.maplibre.geojson.FeatureCollection.fromFeatures(features);org.maplibre.android.style.sources.GeoJsonSource src=style.getSourceAs("finder-stops");if(src==null){src=new org.maplibre.android.style.sources.GeoJsonSource("finder-stops",fc);style.addSource(src);style.addLayer(new org.maplibre.android.style.layers.CircleLayer("finder-dots","finder-stops").withProperties(org.maplibre.android.style.layers.PropertyFactory.circleRadius(6f),org.maplibre.android.style.layers.PropertyFactory.circleColor(0xffdc862b),org.maplibre.android.style.layers.PropertyFactory.circleStrokeColor(0xffffffff),org.maplibre.android.style.layers.PropertyFactory.circleStrokeWidth(1.5f)));}else src.setGeoJson(fc);styleFinderButton(finderStops.size());exploreOverlay.bringToFront();exploreOverlay.invalidate();}
 boolean tapFinder(LatLng point){if(!exploreMode||!finderActive)return false;android.graphics.PointF p=stationMapEngine.getProjection().toScreenLocation(point);String[] best=null;double distance=dp46(16);for(String[] z:finderStops){android.graphics.PointF q=stationMapEngine.getProjection().toScreenLocation(new LatLng(Double.parseDouble(z[3]),Double.parseDouble(z[4])));double d=Math.hypot(q.x-p.x,q.y-p.y);if(d<distance){distance=d;best=z;}}if(best==null)return false;if(boardExploreReturn!=null)choosePreviewStop(best);else openExploreBoard(best,Long.MIN_VALUE);return true;}
 class ExploreOverlay extends View {
 final android.graphics.Paint paint=new android.graphics.Paint(3);float l=.12f,t=.22f,r=.88f,b=.78f,lastX,lastY,finderGrabX,finderGrabY;int mode;boolean moved;float popupDX=0,popupDY=-dp46(76);final android.graphics.RectF popupRect=new android.graphics.RectF();
 void drawPreview(android.graphics.Canvas c){popupRect.setEmpty();if(boardExploreReturn==null||boardExploreTarget==null||stationMapEngine==null)return;double[] xy=coords(boardExploreTarget);if(xy==null)return;LatLng pos=mode==7&&boardPreviewMarker!=null?boardPreviewMarker.getPosition():new LatLng(xy[0],xy[1]);android.graphics.PointF pin=stationMapEngine.getProjection().toScreenLocation(pos);if(!Float.isFinite(pin.x)||!Float.isFinite(pin.y))return;String name=boardExploreTarget[2],sub="Selected departure stop • "+boardExploreTarget[0]+" "+boardExploreTarget[1];paint.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);paint.setTextSize(dp46(15));float w=paint.measureText(name)+dp46(24);paint.setTypeface(android.graphics.Typeface.DEFAULT);paint.setTextSize(dp46(12));w=Math.min(getWidth()-dp46(16),Math.max(w,paint.measureText(sub)+dp46(24)));if(w<=0)return;float h=dp46(58),cx=Math.max(dp46(8)+w/2,Math.min(getWidth()-dp46(8)-w/2,pin.x+popupDX)),cy=Math.max(dp46(8)+h/2,Math.min(getHeight()-dp46(8)-h/2,pin.y+popupDY));popupRect.set(cx-w/2,cy-h/2,cx+w/2,cy+h/2);float ax=Math.max(popupRect.left,Math.min(popupRect.right,pin.x)),ay=Math.max(popupRect.top,Math.min(popupRect.bottom,pin.y-dp46(20)));paint.setStyle(android.graphics.Paint.Style.STROKE);paint.setColor(0xff9d8c63);paint.setStrokeWidth(dp46(2));c.drawLine(ax,ay,pin.x,pin.y-dp46(20),paint);paint.setStyle(android.graphics.Paint.Style.FILL);paint.setColor(0xfffffbed);c.drawRoundRect(popupRect,dp46(4),dp46(4),paint);paint.setStyle(android.graphics.Paint.Style.STROKE);paint.setColor(0xffb9b5a5);paint.setStrokeWidth(dp46(1));c.drawRoundRect(popupRect,dp46(4),dp46(4),paint);paint.setStyle(android.graphics.Paint.Style.FILL);paint.setColor(0xff222222);paint.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);paint.setTextSize(dp46(15));c.drawText(android.text.TextUtils.ellipsize(name,new android.text.TextPaint(paint),w-dp46(24),android.text.TextUtils.TruncateAt.END).toString(),popupRect.left+dp46(12),popupRect.top+dp46(23),paint);paint.setTypeface(android.graphics.Typeface.DEFAULT);paint.setTextSize(dp46(12));paint.setColor(0xff777777);c.drawText(android.text.TextUtils.ellipsize(sub,new android.text.TextPaint(paint),w-dp46(24),android.text.TextUtils.TruncateAt.END).toString(),popupRect.left+dp46(12),popupRect.top+dp46(43),paint);}

 ExploreOverlay(){super(MainActivity.this);setLayerType(View.LAYER_TYPE_SOFTWARE,null);setWillNotDraw(false);l=getPreferences(0).getFloat("exploreL",l);t=getPreferences(0).getFloat("exploreT",t);r=getPreferences(0).getFloat("exploreR",r);b=getPreferences(0).getFloat("exploreB",b);}
 android.graphics.RectF rect(){return new android.graphics.RectF(l*getWidth(),t*getHeight(),r*getWidth(),b*getHeight());}
 final Runnable finderDragRefresh=()->refreshFinder();
 @Override protected void onDraw(android.graphics.Canvas canvas){super.onDraw(canvas);positionFinderButton();android.graphics.RectF q=rect();paint.setColor(0x18e5b52c);paint.setStyle(android.graphics.Paint.Style.FILL);canvas.drawRect(q,paint);paint.setColor(0xffb98a13);paint.setStyle(android.graphics.Paint.Style.STROKE);paint.setStrokeWidth(dp46(2));canvas.save();if(finderActive){float x=finderX*getWidth(),y=finderY*getHeight();canvas.clipOutRect(x-dp46(52),y-dp46(14),x+dp46(52),y+dp46(19));}canvas.drawRect(q,paint);canvas.restore();paint.setStyle(android.graphics.Paint.Style.FILL);for(float x:new float[]{q.left,q.right})for(float y:new float[]{q.top,q.bottom})canvas.drawCircle(x,y,dp46(7),paint);if(finderActive){canvas.save();canvas.translate(finderX*getWidth()-dp46(54),finderY*getHeight()-dp46(26));canvas.scale(dp46(108)/100f,dp46(54)/50f);drawFinderBus(canvas,0xffb98a13);canvas.restore();}drawPreview(canvas);}
 @Override public boolean onTouchEvent(MotionEvent e){float x=e.getX(),y=e.getY();android.graphics.RectF q=rect();float hit=dp46(22);switch(e.getActionMasked()){case MotionEvent.ACTION_DOWN:mode=0;if(boardExploreReturn!=null&&popupRect.contains(x,y)){mode=8;lastX=x;lastY=y;return true;}if(boardExploreReturn!=null&&boardPreviewMarker!=null){android.graphics.PointF pin=stationMapEngine.getProjection().toScreenLocation(boardPreviewMarker.getPosition());if(Math.hypot(x-pin.x,y-pin.y)<dp46(35)){mode=7;return true;}}if(finderActive&&Math.abs(x-finderX*getWidth())<=dp46(54)&&Math.abs(y-finderY*getHeight())<=dp46(28)){mode=6;finderGrabX=x-finderX*getWidth();finderGrabY=y-finderY*getHeight();clearFinder();return true;}if(Math.abs(x-q.left)<hit&&Math.abs(y-q.top)<hit)mode=1;else if(Math.abs(x-q.right)<hit&&Math.abs(y-q.top)<hit)mode=2;else if(Math.abs(x-q.left)<hit&&Math.abs(y-q.bottom)<hit)mode=3;else if(Math.abs(x-q.right)<hit&&Math.abs(y-q.bottom)<hit)mode=4;else if(x>=q.left-hit&&x<=q.right+hit&&y>=q.top-hit&&y<=q.bottom+hit&&(Math.abs(x-q.left)<hit||Math.abs(x-q.right)<hit||Math.abs(y-q.top)<hit||Math.abs(y-q.bottom)<hit))mode=5;if(mode==0)return false;clearExplorePins();lastX=x;lastY=y;return true;case MotionEvent.ACTION_MOVE:if(mode==8){popupDX+=x-lastX;popupDY+=y-lastY;lastX=x;lastY=y;invalidate();return true;}if(mode==7){if(boardPreviewMarker!=null){stationMapEngine.deselectMarker(boardPreviewMarker);boardPreviewMarker.setPosition(stationMapEngine.getProjection().fromScreenLocation(new android.graphics.PointF(x,y)));}invalidate();return true;}if(mode==6){finderX=Math.max(0f,Math.min(1f,(x-finderGrabX)/getWidth()));finderY=Math.max(0f,Math.min(1f,(y-finderGrabY)/getHeight()));invalidate();removeCallbacks(finderDragRefresh);postDelayed(finderDragRefresh,180);return true;}float dx=(x-lastX)/getWidth(),dy=(y-lastY)/getHeight();lastX=x;lastY=y;if(mode==5){dx=Math.max(-l,Math.min(1-r,dx));dy=Math.max(-t,Math.min(1-b,dy));l+=dx;r+=dx;t+=dy;b+=dy;}else{if(mode==1||mode==3)l=Math.max(0,Math.min(r-.15f,l+dx));else r=Math.min(1,Math.max(l+.15f,r+dx));if(mode==1||mode==2)t=Math.max(0,Math.min(b-.15f,t+dy));else b=Math.min(1,Math.max(t+.15f,b+dy));}invalidate();return true;case MotionEvent.ACTION_UP:case MotionEvent.ACTION_CANCEL:if(mode==8){mode=0;return true;}if(mode==7){mode=0;if(e.getActionMasked()==MotionEvent.ACTION_UP)snapPreviewStop(x,y);else selectBoardPreviewStop();return true;}if(mode==6){mode=0;removeCallbacks(finderDragRefresh);refreshFinder();return true;}getPreferences(0).edit().putFloat("exploreL",l).putFloat("exploreT",t).putFloat("exploreR",r).putFloat("exploreB",b).apply();refreshExplore();return true;default:return true;}}
 }
 int explorerGeneration=0;
 static String stationKey(String name){return name.toLowerCase(Locale.ROOT).replaceAll("\\b(yorkdale)\\b.*","$1").replaceAll("\\b(station|terminal|transit centre|transit center|bus loop)\\b.*","").replaceAll("\\s+go(?:\\s.*)?$","").replaceAll("[^a-z0-9]+"," ").trim();}
 static boolean majorName(String name){String n=name.toLowerCase(Locale.ROOT).trim();return !n.matches(".*(?:\\s(?:at|opposite|near|before|after)\\s| @ | / ).*")&&(n.matches(".*\\b(?:station|terminal|transit centre|transit center|bus loop)(?:\\s*[-–]\\s*(?:northbound|southbound|eastbound|westbound) platform)?$")||n.endsWith(" go"));}
 static String searchKey(String value){return value.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+"," ").replaceAll("\\b(?:rd|road|st|street|ave|avenue|and|at|station|terminal)\\b"," ").trim().replaceAll("\\s+"," ");}
 static boolean stopMatches(String name,String id,String term){if(id.equalsIgnoreCase(term))return true;String key=searchKey(name),query=searchKey(term);if(query.isEmpty())return term.isEmpty()||name.toLowerCase(Locale.ROOT).contains(term.toLowerCase(Locale.ROOT));for(String word:query.split(" "))if(!key.contains(word))return false;return true;}

 void buildExplorer(){refreshStationMap();}
 void addExplorerRow(LinearLayout list,String[] stop){LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);list.addView(row);TextView label=new TextView(this);label.setPadding(8,12,8,12);label.setText(stop.length>=9?stop[2]:stop[2]+" ["+operatorName(stop[0])+"]");row.addView(label,new LinearLayout.LayoutParams(0,-2,1));addResultMapIcon(row,stop,null,()->"All");Button plus=roundedButton();plus.setText("+");row.addView(plus);LinearLayout body=new LinearLayout(this);body.setOrientation(1);body.setVisibility(View.GONE);list.addView(body);plus.setOnClickListener(v->{boolean open=body.getVisibility()!=View.VISIBLE;body.setVisibility(open?View.VISIBLE:View.GONE);plus.setText(open?"−":"+");if(open)explorerDepartures(stop,body);});}
 int dp46(int n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
 TextView boardLabel(String value,int color,int size){TextView t=new TextView(this);t.setText(value);t.setTextColor(color);t.setTextSize(size*1.10f);t.setPadding(6,5,6,5);return t;}
 // Only screen headings use the bundled fonts; departure result typography
 // and route icons are intentionally left on their existing rendering paths.
 TextView screenTitle(String title,int size,int fontId){
  TextView label=boardLabel(title.toUpperCase(Locale.ROOT),screenTitleColor(),size);
  label.setTypeface(getResources().getFont(fontId));
  label.setAccessibilityHeading(true);
  if(fontId==R.font.oxanium_semibold)label.setLetterSpacing(0.025f);
  return label;
 }
 String markKey(Departure d){return d.feed+"|"+d.trip+"|"+d.date+"|"+d.seq;}
 android.graphics.drawable.Drawable bookmarkIcon(boolean saved){return bookmarkIcon(saved,saved?0xffe6c454:0xffaaaaaa);}
 android.graphics.drawable.Drawable bookmarkIcon(boolean saved,int color){return new android.graphics.drawable.Drawable(){final android.graphics.Paint paint=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);public void draw(android.graphics.Canvas canvas){android.graphics.Rect r=getBounds();canvas.save();canvas.translate(r.left,r.top);canvas.scale(r.width()/24f,r.height()/24f);android.graphics.Path path=new android.graphics.Path();path.moveTo(6,3);path.lineTo(18,3);path.lineTo(18,21);path.lineTo(12,16);path.lineTo(6,21);path.close();paint.setColor(color);paint.setStyle(saved?android.graphics.Paint.Style.FILL:android.graphics.Paint.Style.STROKE);paint.setStrokeWidth(1.7f);paint.setStrokeJoin(android.graphics.Paint.Join.ROUND);canvas.drawPath(path,paint);canvas.restore();}public void setAlpha(int alpha){paint.setAlpha(alpha);}public void setColorFilter(android.graphics.ColorFilter f){paint.setColorFilter(f);}public int getOpacity(){return android.graphics.PixelFormat.TRANSLUCENT;}public int getIntrinsicWidth(){return dp46(24);}public int getIntrinsicHeight(){return dp46(24);}};}
 // Compact bookmark with an X; intrinsic dimensions make it visible as a button compound drawable.
 android.graphics.drawable.Drawable clearAllBookmarksIcon(){
  return new android.graphics.drawable.Drawable(){
   final android.graphics.Paint paint=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
   public void draw(android.graphics.Canvas canvas){
    android.graphics.Rect r=getBounds();canvas.save();canvas.translate(r.left,r.top);canvas.scale(r.width()/24f,r.height()/24f);
    paint.setColor(0xffe6dda3);paint.setStrokeWidth(1.7f);paint.setStrokeJoin(android.graphics.Paint.Join.ROUND);paint.setStrokeCap(android.graphics.Paint.Cap.ROUND);paint.setStyle(android.graphics.Paint.Style.STROKE);
    android.graphics.Path path=new android.graphics.Path();path.moveTo(6,3);path.lineTo(18,3);path.lineTo(18,21);path.lineTo(12,16);path.lineTo(6,21);path.close();canvas.drawPath(path,paint);
    canvas.drawLine(9,7,15,13,paint);canvas.drawLine(15,7,9,13,paint);canvas.restore();
   }
   public void setAlpha(int alpha){paint.setAlpha(alpha);}
   public void setColorFilter(android.graphics.ColorFilter filter){paint.setColorFilter(filter);}
   public int getOpacity(){return android.graphics.PixelFormat.TRANSLUCENT;}
   public int getIntrinsicWidth(){return dp46(24);}
   public int getIntrinsicHeight(){return dp46(24);}
  };
 }
 // Stacked bookmarks denote a parent stop's child departures, never an endpoint.
 android.graphics.drawable.Drawable stackedBookmarkIcon(boolean containsSaved){
  return new android.graphics.drawable.Drawable(){
   final android.graphics.Paint paint=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
   public void draw(android.graphics.Canvas canvas){
    android.graphics.Rect r=getBounds();canvas.save();canvas.translate(r.left,r.top);canvas.scale(r.width()/24f,r.height()/24f);
    paint.setColor(containsSaved?0xffe6c454:0xffaaaaaa);paint.setStrokeWidth(1.7f);paint.setStrokeJoin(android.graphics.Paint.Join.ROUND);paint.setStrokeCap(android.graphics.Paint.Cap.ROUND);
    paint.setStyle(android.graphics.Paint.Style.STROKE);
    android.graphics.Path rear=new android.graphics.Path();rear.moveTo(8,3);rear.lineTo(20,3);rear.lineTo(20,18);rear.lineTo(17,15);canvas.drawPath(rear,paint);
    android.graphics.Path front=new android.graphics.Path();front.moveTo(4,7);front.lineTo(15,7);front.lineTo(15,21);front.lineTo(9.5f,17);front.lineTo(4,21);front.close();
    paint.setStyle(containsSaved?android.graphics.Paint.Style.FILL:android.graphics.Paint.Style.STROKE);canvas.drawPath(front,paint);canvas.restore();
   }
   public void setAlpha(int alpha){paint.setAlpha(alpha);}
   public void setColorFilter(android.graphics.ColorFilter filter){paint.setColorFilter(filter);}
   public int getOpacity(){return android.graphics.PixelFormat.TRANSLUCENT;}
   public int getIntrinsicWidth(){return dp46(24);}
   public int getIntrinsicHeight(){return dp46(24);}
  };
 }
 // Resolve stored marks without expanding stops or loading their full timetable.
 // Called only on the existing background enrichment worker.
 Map<String,Set<String>> parentBookmarkKeys(List<String[]> targets,Set<String> saved,boolean nearbySubway,java.util.function.BooleanSupplier cancelled){
  Map<String,Set<String>> byPlatform=new HashMap<>(),result=new HashMap<>();
  Map<String,Set<String>> resolved=new HashMap<>();
  for(String mark:saved){
   if(cancelled.getAsBoolean())return result;
   String[] parts=DepartureBookmarkKey.parts(mark);if(parts==null)continue;
   String tripStop=parts[0]+"|"+parts[1]+"|"+parts[3];
   Set<String> platforms=resolved.get(tripStop);
   if(platforms==null){
    platforms=new HashSet<>();
    try(Cursor c=feed.getReadableDatabase().rawQuery("SELECT b FROM data WHERE kind='stop_times' AND feed=? AND a=? AND e=?",new String[]{parts[0],parts[1],parts[3]})){
     while(c.moveToNext())platforms.add(parts[0]+"|"+c.getString(0));
    }catch(Exception ignored){}
    resolved.put(tripStop,platforms);
   }
   for(String key:platforms)byPlatform.computeIfAbsent(key,unused->new HashSet<>()).add(mark);
  }
  if(byPlatform.isEmpty())return result;
  Map<String,double[]> markedSubwayPoints=new HashMap<>();
  if(nearbySubway&&enabled("TTC")){
   for(String key:byPlatform.keySet())if(key.startsWith("TTC|")){
    double[] xy=coords(new String[]{"TTC",key.substring(4),""});if(xy!=null)markedSubwayPoints.put(key,xy);
   }
  }
  for(String[] stop:targets){
   if(cancelled.getAsBoolean())return result;
   Set<String> found=new HashSet<>();
   try{
    for(String[] platform:boardPlatforms(stop)){
     if(!enabled(platform[0]))continue;
     Set<String> keys=byPlatform.get(platform[0]+"|"+platform[1]);if(keys!=null)found.addAll(keys);
    }
    if(!markedSubwayPoints.isEmpty()){
     double[] center=coords(stop);
     if(center!=null)for(Map.Entry<String,double[]> point:markedSubwayPoints.entrySet())
      if(metres(center,point.getValue())<=500)found.addAll(byPlatform.get(point.getKey()));
    }
   }catch(Exception ignored){}
   if(!found.isEmpty())result.put(stop[0]+"|"+stop[1],found);
  }
  return result;
 }
 // Shared result map action: 24 dp folded-map glyph in a 48 dp touch target.
 ImageButton resultMapButton(String description,Runnable action){
  ImageButton map=new ImageButton(this);map.setImageResource(R.drawable.ic_result_map);map.setScaleType(ImageView.ScaleType.FIT_CENTER);
  map.setBackground(new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(0x33ffffff),null,new android.graphics.drawable.ColorDrawable(0xffffffff)));
  map.setPadding(dp46(12),dp46(12),dp46(12),dp46(12));map.setContentDescription(description);map.setTooltipText(description);
  map.setOnClickListener(v->action.run());return map;
 }
 ImageButton addResultMapIcon(LinearLayout host,String[] stop,Dialog owner,java.util.function.Supplier<String> heading){
  ImageButton icon=resultMapButton("Show on map: "+(stop==null?"stop":stop[2]),()->showResultOnMap(stop,owner,heading.get()));
  if(stop==null||"PDF".equals(stop[0])||stop[1]==null||stop[1].isEmpty()){icon.setEnabled(false);icon.setAlpha(.35f);icon.setContentDescription("Map unavailable for this result");}
  host.addView(icon,new LinearLayout.LayoutParams(dp46(48),dp46(48)));return icon;
 }
 void showResultOnMap(String[] stop,Dialog owner,String heading){
  if(stop==null||coords(stop)==null){showActionProblem("Map unavailable","Map location unavailable for this result");return;}
  if(owner==null){
   if(!mapReady||stationMapEngine==null){showActionProblem("Map unavailable","Map is not ready");return;}
   if(stationGps!=null)stationGps.follow.setChecked(false);
   double[] xy=coords(stop);stationMapEngine.animateCamera(CameraUpdateFactory.newCameraPosition(new CameraPosition.Builder().target(new LatLng(xy[0],xy[1])).zoom(15).build()));return;
  }
  boardExplorePlannerReturn=owner==currentJourneyDialog||(!activeDepartureBoards.isEmpty()&&departureSessionJourney);
  if(owner instanceof UnifiedBoard)((UnifiedBoard)owner).pauseFollow();
  exploreCurrentBoardOnMap(stop,owner,heading);
 }
 // Map and bookmark taps remain independent. Only an actual Start/Stop flag drag is accepted here.
 // A separate payload ensures the gold departure flag can never be mistaken for Start/Stop.
 static final String DEPARTURE_BOOKMARK_DRAG="transitexplorer.departure.bookmark";
 void installBoardEndpointDrop(View target,java.util.function.Supplier<String[]> stop,java.util.function.BiConsumer<Integer,String[]> assign){
  installBoardBookmarkDrop(target,stop,assign,null);
 }
 void installBoardBookmarkDrop(View target,java.util.function.Supplier<String[]> stop,java.util.function.BiConsumer<Integer,String[]> assign,Runnable markDeparture){
  if(assign==null&&markDeparture==null)return;
  final android.graphics.drawable.Drawable[] original={null};final boolean[] highlighted={false};
  Runnable restore=()->{if(highlighted[0]){target.setBackground(original[0]);highlighted[0]=false;}};
  target.setOnDragListener((v,event)->{
   Object state=event.getLocalState();
   boolean departure=markDeparture!=null&&DEPARTURE_BOOKMARK_DRAG.equals(state);
   boolean endpoint=assign!=null&&state instanceof Integer&&BoardBookmarkMode.isEndpoint((Integer)state);
   switch(event.getAction()){
    case DragEvent.ACTION_DRAG_STARTED:return departure||endpoint;
    case DragEvent.ACTION_DRAG_ENTERED:if(!highlighted[0]){original[0]=target.getBackground();highlighted[0]=true;target.setBackgroundColor(departure?0xff78652b:0xff596b39);}return true;
    case DragEvent.ACTION_DRAG_LOCATION:return true;
    case DragEvent.ACTION_DRAG_EXITED:case DragEvent.ACTION_DRAG_ENDED:restore.run();return true;
    case DragEvent.ACTION_DROP:
     restore.run();
     if(departure){handler.post(markDeparture);return true;}
     if(!endpoint)return false;
     String[] selected=stop.get();if(selected==null)return false;
     int role=(Integer)state;handler.post(()->assign.accept(role,selected));return true;
    default:return true;
   }
  });
 }
 // Current selection determines what the single departure-row bookmark does.
 // Endpoint state and the independently saved scheduled departure are never conflated.
 void paintBoardBookmark(ImageButton button,int role,String[] item,boolean departureSaved){
  boolean saved=BoardBookmarkMode.isSaved(role,item,start,destination,departureSaved);
  int color=role==BoardBookmarkMode.START?0xff71ad79:role==BoardBookmarkMode.STOP?0xffe98080:saved?0xffe6c454:0xffaaaaaa;
  button.setImageDrawable(bookmarkIcon(saved,color));
  String label=role==BoardBookmarkMode.START?"Start":role==BoardBookmarkMode.STOP?"Stop":"departure";
  button.setContentDescription((saved?"Remove ":"Bookmark ")+label+(BoardBookmarkMode.isEndpoint(role)?" endpoint":""));
  button.setTooltipText(button.getContentDescription());
 }
 String[] chartBoardingStop(JSONObject leg){
  JSONArray path=leg.optJSONArray("path");JSONObject first=path==null?null:path.optJSONObject(0);
  String id=leg.optString("from");if(id.isEmpty()&&first!=null)id=first.optString("id");
  String name=first!=null?first.optString("name",id):id;
  return new String[]{leg.optString("feed"),id,name};
 }
 Set<String> visibleDepartureMarks(){
  Set<String> marks=new HashSet<>(getPreferences(0).getStringSet("departureMarks",Collections.emptySet()));
  marks.addAll(explorationBookmarks.keys());return marks;
 }
 boolean marked(Departure d){String key=markKey(d);return explorationBookmarks.contains(key)||getPreferences(0).getStringSet("departureMarks",Collections.emptySet()).contains(key);}
 void toggleMark(Departure d){
  String key=markKey(d);boolean provisional=explorationBookmarks.removeKey(key);
  Set<String> marks=new HashSet<>(getPreferences(0).getStringSet("departureMarks",Collections.emptySet()));
  if(!marks.remove(key)&&!provisional)marks.add(key);
  getPreferences(0).edit().putStringSet("departureMarks",marks).apply();
  if(provisional)refreshExplorationBookmarks();
 }
 void refreshExplorationBookmarks(){
  for(Dialog board:new ArrayList<>(activeDepartureBoards))if(board instanceof UnifiedBoard)((UnifiedBoard)board).refreshExplorationBookmarks();
 }
 void discardExplorationBookmark(Dialog board){if(explorationBookmarks.removeScope(board))refreshExplorationBookmarks();}
 void clearExplorationBookmarks(){if(explorationBookmarks.clear())refreshExplorationBookmarks();}
 JSONObject visibleChartLeg(String key){
  JSONObject preview=explorationBookmarks.get(key);if(preview!=null)return preview;
  JSONArray saved=chart();
  for(int i=0;i<saved.length();i++){JSONObject leg=saved.optJSONObject(i);if(leg!=null&&key.equals(leg.optString("key")))return leg;}
  return null;
 }
 void replaceChartLeg(JSONArray chart,JSONObject leg)throws JSONException{
  String key=leg.optString("key");
  for(int i=0;i<chart.length();i++){JSONObject old=chart.optJSONObject(i);if(old!=null&&key.equals(old.optString("key"))){chart.put(i,leg);return;}}
  chart.put(leg);
 }
 boolean commitExplorationBookmarks(){
  Map<String,JSONObject> pending=explorationBookmarks.latest();if(pending.isEmpty())return true;
  try{
   JSONArray saved=chart();Set<String> marks=new HashSet<>(getPreferences(0).getStringSet("departureMarks",Collections.emptySet()));
   for(Map.Entry<String,JSONObject> entry:pending.entrySet()){replaceChartLeg(saved,entry.getValue());marks.add(entry.getKey());}
   explorationBookmarks.clear();autoGpsMark="";
   getPreferences(0).edit().putString("chartedJourney",saved.toString()).putStringSet("departureMarks",marks).apply();
   refreshStationMap();return true;
  }catch(JSONException e){showActionProblem("Journey not saved","Could not save explored journey legs");return false;}
 }

 // Worker-owned cache; invalidate on endpoint identity or imported-feed revision.
 String[] directTargetIdentity=null;
 long directTargetRevision=-1;
 Map<String,Double> directTargetStops=Collections.emptyMap();
 double[] directTargetPoint;
 Map<String,Double> destinationStopDistances(String[] target){
  if(target==null)return Collections.emptyMap();
  long revision=feed.revision;
  if(BoardBookmarkMode.matches(target,directTargetIdentity)&&revision==directTargetRevision)return directTargetStops;
  HashMap<String,Double> matches=new HashMap<>();
  double[] point=coords(target);
  if(JourneyConnections.validPosition(point)){
   double latPad=0.005,lonPad=latPad/Math.max(0.01,Math.cos(Math.toRadians(point[0])));
   try(Cursor c=feed.getReadableDatabase().rawQuery("SELECT feed,a,c,e FROM data WHERE kind='stops' AND CAST(c AS REAL) BETWEEN ? AND ? AND CAST(e AS REAL) BETWEEN ? AND ?",new String[]{""+(point[0]-latPad),""+(point[0]+latPad),""+(point[1]-lonPad),""+(point[1]+lonPad)})){
    while(c.moveToNext()){
     try{
      double[] xy={Double.parseDouble(c.getString(2)),Double.parseDouble(c.getString(3))};
      double distance=metres(point,xy);
      if(distance<=JourneyConnections.WALK_RADIUS_METRES)matches.put(c.getString(0)+"|"+c.getString(1),distance);
     }catch(RuntimeException ignored){}
    }
   }
  }
  if(!"ADDRESS".equals(target[0]))matches.put(target[0]+"|"+target[1],0d);
  directTargetIdentity=target.clone();directTargetRevision=revision;directTargetStops=matches;directTargetPoint=point;
  return matches;
 }
 BoardStop directStop(Departure d,Map<String,Double> target,String[] endpoint,double[] goal,double[] boarding){
  BoardStop best=null;double distance=Double.POSITIVE_INFINITY;boolean exact=false;
  boolean guide=JourneyConnections.validPosition(goal)&&JourneyConnections.validPosition(boarding);
  double initial=guide?GuidedExploration.remaining(boarding,goal):Double.POSITIVE_INFINITY;
  guide=guide&&initial>JourneyConnections.WALK_RADIUS_METRES;
  if(target.isEmpty()&&!guide)return null;
  d.guidePoint=guide?goal:null;d.guideBoarding=guide?boarding:null;
  for(BoardStop st:boardStops(d,guide)){
   if(st.time==Long.MIN_VALUE||st.time<d.minute||!st.canAlight)continue;
   Double m=target.get(d.feed+"|"+st.id);
   boolean match=endpoint!=null&&d.feed.equals(endpoint[0])&&st.id.equals(endpoint[1]);
   if(m!=null&&(best==null||(match&&!exact)||(match==exact&&(m<distance||(m==distance&&st.time<best.time))))){distance=m;best=st;exact=match;}
   if(guide){double remaining=GuidedExploration.remaining(st.position,goal);
    if(GuidedExploration.meaningful(initial,remaining)&&remaining<d.guideRemaining)d.guideRemaining=remaining;
   }
  }
  return best;
 }
 boolean guidedDeparture(Departure d){return d.direct==null&&start!=null&&Double.isFinite(d.guideRemaining)&&BoardBookmarkMode.matches(d.directTarget,destination);}
 String remainingDistance(double metres){return metres<1000?String.format(Locale.CANADA,"%.0f m",metres):String.format(Locale.CANADA,"%.1f km",metres/1000);}
 android.graphics.drawable.Drawable guidedRowBackground(int fill,boolean guide){
  if(!guide)return new android.graphics.drawable.ColorDrawable(fill);
  android.graphics.drawable.LayerDrawable layers=new android.graphics.drawable.LayerDrawable(new android.graphics.drawable.Drawable[]{
    new android.graphics.drawable.ColorDrawable(fill),new android.graphics.drawable.ColorDrawable(GuidedExploration.BLUE)});
  layers.setLayerWidth(1,dp46(3));layers.setLayerGravity(1,Gravity.LEFT|Gravity.FILL_VERTICAL);return layers;
 }
 JSONArray chart(){try{return new JSONArray(getPreferences(0).getString("chartedJourney","[]"));}catch(Exception e){return new JSONArray();}}
 void saveChart(JSONArray a){getPreferences(0).edit().putString("chartedJourney",a.toString()).apply();refreshStationMap();}
 void removeChartKey(String key){JSONArray a=chart();for(int i=a.length()-1;i>=0;i--)if(key.equals(a.optJSONObject(i).optString("key")))a.remove(i);saveChart(a);}
 boolean canExploreLeg(Departure d,BoardStop stop,boolean browsing){
  return ExplorationBookmarks.eligible(browsing,stop.canAlight,d.minute,stop.time,d.boardingId!=null&&!d.boardingId.isEmpty());
 }
 void followStop(Departure d,BoardStop st,boolean browsing,List<BoardStop> stops,int index){
  if(browsing){openExploreBoard(new String[]{d.feed,st.id,st.name},st.time);return;}
  JSONObject preview=null;
  if(canExploreLeg(d,st,false)){
   try{
    // The expanded stop list already contains the boarding occurrence and all
    // subsequent stops. Reuse that prefix rather than querying GTFS again.
    JSONArray path=new JSONArray();
    for(int i=0;i<=index;i++){BoardStop item=stops.get(i);path.put(new JSONObject().put("id",item.id).put("name",item.name).put("time",item.time).put("arrival",item.arrival));}
    preview=createChartLeg(d,st,path);
   }catch(JSONException e){showActionProblem("Journey not saved","Could not prepare explored leg");return;}
  }
  openStationBoard(new String[]{d.feed,st.id,st.name},st.time,false,false,false,"All",false,preview);
 }
 JSONObject createChartLeg(Departure d,BoardStop st,JSONArray path)throws JSONException{
  JSONObject leg=new JSONObject();leg.put("key",markKey(d));leg.put("feed",d.feed);leg.put("route",d.route);leg.put("type",d.type);leg.put("from",d.boardingId);leg.put("to",st.id);leg.put("toName",st.name);leg.put("estimated",d.estimated);leg.put("dep",d.minute);leg.put("arr",st.time);leg.put("path",path);return leg;
 }
 void recordChart(Departure d,BoardStop st){if(!st.canAlight||d.minute==Long.MIN_VALUE||st.time<d.minute)return;try{JSONObject leg=createChartLeg(d,st,journeyPath(d,st));JSONArray saved=chart();replaceChartLeg(saved,leg);saveChart(saved);}catch(Exception e){handler.post(()->showActionProblem("Journey not saved","Could not save journey leg"));}}
 String chartName(String net,String id){try(Cursor c=feed.getReadableDatabase().rawQuery("SELECT b FROM data WHERE kind='stops' AND feed=? AND a=?",new String[]{net,id})){if(c.moveToFirst())return c.getString(0);}return id;}
 void drawChart(){JSONArray a=chart();for(int i=0;i<a.length();i++){JSONObject j=a.optJSONObject(i);String net=j.optString("feed"),from=j.optString("from"),to=j.optString("to");double[] x=coords(new String[]{net,from,""}),y=coords(new String[]{net,to,""});if(x==null||y==null)continue;LatLng p=new LatLng(x[0],x[1]),q=new LatLng(y[0],y[1]);stationMapEngine.addPolyline(new PolylineOptions().add(p,q).color(0xffef9800).width(5));Marker m=stationMapEngine.addMarker(new MarkerOptions().position(p).title((i+1)+". "+chartName(net,from)));markerStops.put(m.getId(),new String[]{net,from,chartName(net,from)});Marker n=stationMapEngine.addMarker(new MarkerOptions().position(q).title((i+2)+". "+j.optString("toName")));markerStops.put(n.getId(),new String[]{net,to,j.optString("toName")});}}

 JSONArray journeyPath(Departure d,BoardStop end){JSONArray path=new JSONArray();try{path.put(new JSONObject().put("id",d.boardingId).put("name",chartName(d.feed,d.boardingId)).put("time",d.minute));for(BoardStop st:boardStops(d)){path.put(new JSONObject().put("id",st.id).put("name",st.name).put("time",st.time).put("arrival",st.arrival));if(st.id.equals(end.id)&&st.time==end.time)break;}}catch(Exception ignored){}return path;}
 String journeyTime(long t){return t==Long.MIN_VALUE?"Time unavailable":clock(t);}
 boolean journeyHub(String name){return majorName(name)||(!name.toLowerCase(Locale.ROOT).matches(".*(?: @ | / | at | opposite | near | before | after ).*")&&name.toLowerCase(Locale.ROOT).matches(".*(?:yorkdale|scarborough centre|scarborough center|\\bgo station\\b|\\binterchange\\b).*"));}
 // Extend only the contextual stop marker, keeping its geographic tip fixed.
 Icon previewWaypointPin(){
  int w=dp46(26),h=dp46(76);android.graphics.Bitmap bitmap=android.graphics.Bitmap.createBitmap(w,h,android.graphics.Bitmap.Config.ARGB_8888);
  android.graphics.Canvas canvas=new android.graphics.Canvas(bitmap);canvas.scale(w/26f,h/76f);
  android.graphics.Paint paint=new android.graphics.Paint(3);paint.setColor(0xff9d8c63);paint.setStrokeWidth(1.8f);canvas.drawLine(13,0,13,42,paint);
  canvas.translate(0,40);android.graphics.Path path=new android.graphics.Path();path.moveTo(13,35);path.cubicTo(9,27,1,19,1,13);path.cubicTo(1,-3,25,-3,25,13);path.cubicTo(25,19,17,27,13,35);path.close();paint.setColor(0xffd84343);canvas.drawPath(path,paint);paint.setStyle(android.graphics.Paint.Style.STROKE);paint.setStrokeWidth(1.4f);paint.setColor(0xff803a20);canvas.drawPath(path,paint);paint.setStyle(android.graphics.Paint.Style.FILL);paint.setColor(0xffffffff);canvas.drawCircle(13,12,4,paint);
  return IconFactory.getInstance(this).fromBitmap(bitmap);
 }
 Icon journeyPin(int color){return IconFactory.getInstance(this).fromBitmap(journeyPinBitmap(color));}
 android.graphics.Bitmap journeyPinBitmap(int color){float density=getResources().getDisplayMetrics().density;int w=Math.max(24,(int)(26*density)),h=Math.max(32,(int)(36*density));android.graphics.Bitmap bitmap=android.graphics.Bitmap.createBitmap(w,h,android.graphics.Bitmap.Config.ARGB_8888);android.graphics.Canvas canvas=new android.graphics.Canvas(bitmap);canvas.scale(w/26f,h/36f);android.graphics.Paint paint=new android.graphics.Paint(3);android.graphics.Path path=new android.graphics.Path();path.moveTo(13,35);path.cubicTo(9,27,1,19,1,13);path.cubicTo(1,-3,25,-3,25,13);path.cubicTo(25,19,17,27,13,35);path.close();paint.setColor(color);canvas.drawPath(path,paint);paint.setStyle(android.graphics.Paint.Style.STROKE);paint.setStrokeWidth(1.4f);paint.setColor(0xff803a20);canvas.drawPath(path,paint);paint.setStyle(android.graphics.Paint.Style.FILL);paint.setColor(0xffffffff);canvas.drawCircle(13,12,4,paint);bitmap.setDensity(getResources().getDisplayMetrics().densityDpi);return bitmap;}

 final ArrayList<GpsSession> gpsSessions=new ArrayList<>();
 boolean gpsForeground=false; boolean locationAsked=false; boolean startupGpsAllowed=false, startupGpsDone=false;

 LocationCoordinator<android.location.Location> sharedLocation;
 volatile boolean releasingResources=false;
 final Runnable locationActivation=()->{
  if(releasingResources||!gpsForeground||sharedLocation==null||!locationGranted()||LocationCoordinator.OFF.equals(getPreferences(0).getString("locationProviderMode",LocationCoordinator.AUTOMATIC)))return;
  boolean wanted=false;for(GpsSession session:gpsSessions)if(session.enabled){wanted=true;break;}
  if(wanted){sharedLocation.setActive(true);updateLocationStatus();handler.removeCallbacks(this.locationPoll);handler.postDelayed(this.locationPoll,LocationCoordinator.CHECK_MS);}
 };
 final Runnable locationPoll=new Runnable(){public void run(){
  if(releasingResources||!gpsForeground||sharedLocation==null||!sharedLocation.active())return;
  sharedLocation.poll();updateLocationStatus();
  handler.postDelayed(this,LocationCoordinator.CHECK_MS);
 }};
 LocationCoordinator<android.location.Location> locationCoordinator(){
  if(sharedLocation!=null)return sharedLocation;
  final android.location.LocationManager manager=(android.location.LocationManager)getSystemService(LOCATION_SERVICE);
  sharedLocation=new LocationCoordinator<>(new LocationCoordinator.Driver<android.location.Location>(){
   public boolean available(String provider){
    if(manager==null||!locationGranted()||!manager.isLocationEnabled())return false;
    if("gps".equals(provider)&&checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION)!=0)return false;
    return manager.isProviderEnabled(provider);
   }
   public Runnable subscribe(String provider,java.util.function.Consumer<android.location.Location> receiver){
    android.location.LocationListener listener=new android.location.LocationListener(){
     public void onLocationChanged(android.location.Location location){receiver.accept(location);}
     public void onProviderEnabled(String name){} public void onProviderDisabled(String name){}
     public void onStatusChanged(String name,int status,Bundle extras){}
    };
    manager.requestLocationUpdates(provider,LocationCoordinator.UPDATE_MS,0,listener,Looper.getMainLooper());
    diag("LOCATION subscribed "+provider+" interval="+LocationCoordinator.UPDATE_MS+"ms");
    return ()->{manager.removeUpdates(listener);diag("LOCATION unsubscribed "+provider);};
   }
   public android.location.Location cached(String provider){return manager.getLastKnownLocation(provider);}
  },fix->{
   for(GpsSession session:new ArrayList<>(gpsSessions))if(session.enabled)session.onLocationChanged(fix);
  },android.os.SystemClock::elapsedRealtime);
  sharedLocation.setMode(getPreferences(0).getString("locationProviderMode",LocationCoordinator.AUTOMATIC));
  return sharedLocation;
 }
 void syncSharedLocation(){
  if(releasingResources)return;
  boolean wanted=false;
  for(GpsSession session:gpsSessions)if(session.enabled){wanted=true;break;}
  boolean active=gpsForeground&&wanted&&locationGranted()&&!LocationCoordinator.OFF.equals(getPreferences(0).getString("locationProviderMode",LocationCoordinator.AUTOMATIC));
  if(!active&&sharedLocation==null){updateLocationStatus();return;}
  LocationCoordinator<android.location.Location> coordinator=locationCoordinator();
  handler.removeCallbacks(locationActivation);
  handler.removeCallbacks(locationPoll);
  if(!active)coordinator.setActive(false);
  else if(coordinator.active())handler.postDelayed(locationPoll,LocationCoordinator.CHECK_MS);
  else handler.postDelayed(locationActivation,750);
  updateLocationStatus();
 }
 void updateLocationStatus(){
  String provider=sharedLocation==null?null:sharedLocation.provider();
  for(GpsSession g:gpsSessions)if(g.enabled){
   if(LocationCoordinator.OFF.equals(getPreferences(0).getString("locationProviderMode",LocationCoordinator.AUTOMATIC)))g.status.setText("Location disabled in settings");
   else if(sharedLocation!=null&&sharedLocation.cleanupFailed())g.status.setText("Location could not be released • restart app");
   else if(!gpsForeground)g.status.setText("Location paused");
   else if(!locationGranted())g.status.setText("Location permission required • tap location button");
   else if(g.fix==null||g.fixAge(g.fix)>30000)
    g.status.setText(provider==null?"Location unavailable • waiting to retry":g.fix==null?"Acquiring "+provider+" location…":"Last known location • "+(g.fixAge(g.fix)/1000)+" s old");
  }
 }
 void setLocationMode(String mode){
  String previous=getPreferences(0).getString("locationProviderMode",LocationCoordinator.AUTOMATIC);
  if(mode.equals(previous))return;
  getPreferences(0).edit().putString("locationProviderMode",mode).apply();
  for(GpsSession g:gpsSessions){g.fix=null;g.lastFix=0;g.renderFix();}
  locationCoordinator().setMode(mode);syncSharedLocation();
 }
 void locationSettings(){
  String mode=getPreferences(0).getString("locationProviderMode",LocationCoordinator.AUTOMATIC);
  settingsChoices("Location provider","Use one shared provider across maps and departure boards. Only active while the app is in the foreground.",
    new String[]{(mode.equals(LocationCoordinator.AUTOMATIC)?"✓ ":"")+"Automatic",(mode.equals(LocationCoordinator.GPS_ONLY)?"✓ ":"")+"GPS only",(mode.equals(LocationCoordinator.NETWORK_ONLY)?"✓ ":"")+"Network only",(mode.equals(LocationCoordinator.OFF)?"✓ ":"")+"Off"},
    new String[]{"Fused location when available, otherwise GPS or network.","Satellite positioning; no app-requested Wi-Fi/network positioning. Works without a SIM.","Wi-Fi or cellular positioning where supported.","No location requests. Map and imported timetables remain usable."},
    i->{setLocationMode(new String[]{LocationCoordinator.AUTOMATIC,LocationCoordinator.GPS_ONLY,LocationCoordinator.NETWORK_ONLY,LocationCoordinator.OFF}[i]);},true);
 }

 void scheduleStartupGps(){if(!startupGpsAllowed||startupGpsDone||stationGps==null||!gpsForeground)return;handler.postDelayed(()->{if(startupGpsDone||!gpsForeground||isFinishing()||isDestroyed()||!locationGranted()||stationGps==null)return;startupGpsDone=true;if(!exploreMode&&stationGps.floating!=null)stationGps.floating.performClick();},700);}
 boolean locationGranted(){return checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION)==0||checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION)==0;}
 boolean locationModeOff(){return LocationCoordinator.OFF.equals(getPreferences(0).getString("locationProviderMode",LocationCoordinator.AUTOMATIC));}
 void askLocation(){if(!locationModeOff()&&!locationGranted()&&!locationAsked){locationAsked=true;requestPermissions(new String[]{android.Manifest.permission.ACCESS_FINE_LOCATION,android.Manifest.permission.ACCESS_COARSE_LOCATION},66);}}
 void wifiPanel(){startActivity(new android.content.Intent(android.provider.Settings.Panel.ACTION_WIFI));}
 void attachGpsControl(FrameLayout frame,GpsSession g){
  View locationOverlay=new View(this){final android.graphics.Paint p=new android.graphics.Paint(3);@Override protected void onDraw(android.graphics.Canvas c){super.onDraw(c);if(!g.enabled||g.fix==null)return;android.location.Location l=g.fix;LatLng pos=new LatLng(l.getLatitude(),l.getLongitude());android.graphics.PointF q=g.map.getProjection().toScreenLocation(pos);if(!Float.isFinite(q.x)||!Float.isFinite(q.y))return;if(l.hasAccuracy()){double delta=l.getAccuracy()/111320.0;android.graphics.PointF edge=g.map.getProjection().toScreenLocation(new LatLng(Math.min(85,l.getLatitude()+delta),l.getLongitude()));float radius=(float)Math.hypot(edge.x-q.x,edge.y-q.y);if(Float.isFinite(radius)){p.setStyle(android.graphics.Paint.Style.FILL);p.setColor(0x182585ed);c.drawCircle(q.x,q.y,radius,p);p.setStyle(android.graphics.Paint.Style.STROKE);p.setStrokeWidth(dp46(1));p.setColor(0x552585ed);c.drawCircle(q.x,q.y,radius,p);}}p.setStyle(android.graphics.Paint.Style.FILL);p.setColor(0xffffffff);c.drawCircle(q.x,q.y,dp46(9),p);p.setColor(0xff2585ed);c.drawCircle(q.x,q.y,dp46(7),p);}};
  locationOverlay.setClickable(false);locationOverlay.setFocusable(false);frame.addView(locationOverlay,new FrameLayout.LayoutParams(-1,-1));g.locationOverlay=locationOverlay;g.map.addOnCameraMoveListener(()->locationOverlay.invalidate());g.map.addOnCameraIdleListener(()->locationOverlay.invalidate());
  View control=new View(this){final android.graphics.Paint p=new android.graphics.Paint(3);@Override protected void onDraw(android.graphics.Canvas c){super.onDraw(c);float x=getWidth()/2f,y=getHeight()/2f,r=dp46(11);p.setColor(g.enabled&&g.follow.isChecked()?0xff2585ed:0xff626970);p.setStyle(android.graphics.Paint.Style.STROKE);p.setStrokeWidth(dp46(2));c.drawCircle(x,y,r,p);for(int i=0;i<4;i++){double a=i*Math.PI/2;c.drawLine(x+(float)Math.cos(a)*r,y+(float)Math.sin(a)*r,x+(float)Math.cos(a)*(r+dp46(5)),y+(float)Math.sin(a)*(r+dp46(5)),p);}p.setStyle(android.graphics.Paint.Style.FILL);if(g.enabled)c.drawCircle(x,y,dp46(4),p);}};
  android.graphics.drawable.GradientDrawable bg=new android.graphics.drawable.GradientDrawable();bg.setColor(0xfffafafa);bg.setCornerRadius(dp46(14));control.setBackground(new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(0x22000000),bg,null));control.setElevation(dp46(5));FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(dp46(52),dp46(52),Gravity.BOTTOM|Gravity.RIGHT);lp.setMargins(dp46(12),dp46(12),dp46(12),dp46(16));frame.addView(control,lp);g.floating=control;control.setFocusable(true);control.setOnClickListener(v->{if(locationModeOff()){locationSettings();return;}if(!locationGranted()){locationAsked=false;askLocation();return;}g.follow.setChecked(true);if(!g.enabled)g.toggle.performClick();else {g.start();if(g.fix!=null&&android.os.SystemClock.elapsedRealtime()-g.lastFix<20000)g.map.moveCamera(CameraUpdateFactory.newLatLng(new LatLng(g.fix.getLatitude(),g.fix.getLongitude())));}g.refreshControl();});control.setOnLongClickListener(v->{new AlertDialog.Builder(this).setTitle("Location settings").setItems(new String[]{"Location provider","Wi-Fi settings","Device location settings","Pause following","Turn location off"},(d,i)->{if(i==0)locationSettings();else if(i==1)wifiPanel();else if(i==2)startActivity(new android.content.Intent(android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS));else if(i==3)g.follow.setChecked(false);else setLocationMode(LocationCoordinator.OFF);}).show();return true;});makeGpsControlMovable(frame,control,g==stationGps?"main":"journey");g.follow.setOnCheckedChangeListener((b,checked)->g.refreshControl());g.map.addOnCameraMoveStartedListener(reason->{if(reason==1&&g.follow.isChecked())g.follow.setChecked(false);});g.refreshControl();g.start();
 }
 // Store normalized screen coordinates so resizing and folding retain the placement.
 void makeGpsControlMovable(FrameLayout frame,View control,String scope){
  final String key="gpsControlPosition."+scope;
  final android.content.SharedPreferences prefs=getPreferences(0);
  final float[] position={prefs.getFloat(key+".x",1f),prefs.getFloat(key+".y",1f)};
  final float[] down={0,0,0,0}; final boolean[] dragging={false};
  final int slop=android.view.ViewConfiguration.get(this).getScaledTouchSlop();
  Runnable place=()->{int w=frame.getWidth(),h=frame.getHeight();if(w<=0||h<=0||control.getWidth()==0)return;float mx=Math.max(0,w-control.getWidth()),my=Math.max(0,h-control.getHeight());float insetX=Math.min(dp46(12),mx/2),insetY=Math.min(dp46(12),my/2);control.setX(insetX+position[0]*(mx-2*insetX));control.setY(insetY+position[1]*(my-2*insetY));};
  frame.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->place.run());
  control.post(place);
  control.setOnTouchListener((v,e)->{switch(e.getActionMasked()){
   case android.view.MotionEvent.ACTION_DOWN: down[0]=e.getRawX();down[1]=e.getRawY();down[2]=v.getX();down[3]=v.getY();dragging[0]=false;v.getParent().requestDisallowInterceptTouchEvent(true);return false;
   case android.view.MotionEvent.ACTION_MOVE: float dx=e.getRawX()-down[0],dy=e.getRawY()-down[1];if(!dragging[0]&&Math.hypot(dx,dy)>slop){dragging[0]=true;v.cancelLongPress();v.setPressed(false);android.view.MotionEvent cancel=android.view.MotionEvent.obtain(e);cancel.setAction(android.view.MotionEvent.ACTION_CANCEL);v.onTouchEvent(cancel);cancel.recycle();}if(!dragging[0])return false;float mx=Math.max(0,frame.getWidth()-v.getWidth()),my=Math.max(0,frame.getHeight()-v.getHeight());float ix=Math.min(dp46(12),mx/2),iy=Math.min(dp46(12),my/2);if(mx>2*ix)position[0]=Math.max(0,Math.min(1,(down[2]+dx-ix)/(mx-2*ix)));if(my>2*iy)position[1]=Math.max(0,Math.min(1,(down[3]+dy-iy)/(my-2*iy)));place.run();return true;
   case android.view.MotionEvent.ACTION_UP: case android.view.MotionEvent.ACTION_CANCEL: v.getParent().requestDisallowInterceptTouchEvent(false);if(dragging[0]){prefs.edit().putFloat(key+".x",position[0]).putFloat(key+".y",position[1]).apply();dragging[0]=false;return true;}return false;
   default:return dragging[0];}});
 }
 class GpsSession {
  final MapLibreMap map; final TextView status; final Button toggle; final CheckBox follow; final ArrayList<Marker> route; final Set<Long> confirmed; final Map<Long,Long> times;
  View floating, locationOverlay; boolean enabled=true; int reached=-1; long lastFix=0; android.location.Location fix;
  long fixAge(android.location.Location l){return Math.max(0,(android.os.SystemClock.elapsedRealtimeNanos()-l.getElapsedRealtimeNanos())/1000000L);}
  GpsSession(MapLibreMap m,TextView t,Button b,CheckBox f,ArrayList<Marker> r,Set<Long> c,Map<Long,Long> ts){map=m;status=t;toggle=b;follow=f;route=r;confirmed=c;times=ts;toggle.setEnabled(true);toggle.setOnClickListener(v->{if(enabled)disable();else{enabled=true;toggle.setText("GPS off");start();refreshControl();}});}
  void start(){
   if(!enabled||releasingResources)return;
   syncSharedLocation();
   if(gpsForeground&&sharedLocation!=null&&sharedLocation.latest()!=null&&fix==null&&!LocationCoordinator.OFF.equals(getPreferences(0).getString("locationProviderMode",LocationCoordinator.AUTOMATIC)))
    onLocationChanged(sharedLocation.latest());
  }
  void disable(){enabled=false;syncSharedLocation();toggle.setText("GPS on");status.setText("GPS off");refreshControl();renderFix();}
  void refreshControl(){if(floating!=null){floating.invalidate();floating.setContentDescription(!enabled?"Enable GPS and follow location":follow.isChecked()?"Following location; tap to recenter":"Resume following location");}}
  void close(){if(!gpsSessions.remove(this))return;disable();}
  public void onLocationChanged(android.location.Location l){if(!enabled||!gpsForeground)return;long age=android.os.SystemClock.elapsedRealtimeNanos()-l.getElapsedRealtimeNanos();if(age>20000000000L){if(fix==null||l.getElapsedRealtimeNanos()>fix.getElapsedRealtimeNanos()){fix=l;lastFix=l.getElapsedRealtimeNanos()/1000000L;renderFix();if(follow.isChecked()&&floating!=null&&floating.isShown()&&floating.hasWindowFocus()&&!(this==stationGps&&exploreMode))map.moveCamera(CameraUpdateFactory.newLatLng(new LatLng(l.getLatitude(),l.getLongitude())));status.setText("Last known location • "+(fixAge(l)/1000)+" s old");}return;}if(fix!=null&&l.getElapsedRealtimeNanos()<fix.getElapsedRealtimeNanos())return;if(fix!=null&&age<10000000000L&&l.hasAccuracy()&&fix.hasAccuracy()&&l.getAccuracy()>fix.getAccuracy()*2&&l.getElapsedRealtimeNanos()-fix.getElapsedRealtimeNanos()<10000000000L)return;fix=l;lastFix=l.getElapsedRealtimeNanos()/1000000L;LatLng pos=new LatLng(l.getLatitude(),l.getLongitude());renderFix();if(follow.isChecked()&&floating!=null&&floating.isShown()&&floating.hasWindowFocus()&&!(this==stationGps&&exploreMode))map.moveCamera(CameraUpdateFactory.newLatLng(pos));String text=("gps".equals(l.getProvider())?"GPS":"network".equals(l.getProvider())?"Network location (Wi-Fi / mobile)":"Location ("+l.getProvider()+")")+" • "+(l.hasAccuracy()?String.format(Locale.ROOT,"±%.0f m",l.getAccuracy()):"accuracy unknown")+(l.hasSpeed()?String.format(Locale.ROOT," • %.0f km/h",l.getSpeed()*3.6):"")+(l.hasBearing()?" • "+new String[]{"N","NE","E","SE","S","SW","W","NW"}[Math.round(l.getBearing()/45)%8]:"");int nearest=-1;float best=Float.MAX_VALUE;for(int i=Math.max(0,reached+1);i<route.size();i++){Marker mk=route.get(i);if(!confirmed.contains(mk.getId()))continue;float d=distance(l,mk);if(d<best){best=d;nearest=i;}}if(nearest>=0&&l.hasAccuracy()&&l.getAccuracy()<=50&&best<=Math.max(35,l.getAccuracy())){reached=nearest;long scheduled=times.getOrDefault(route.get(nearest).getId(),Long.MIN_VALUE);text+="\nNear "+route.get(nearest).getTitle();if(scheduled!=Long.MIN_VALUE){java.time.ZonedDateTime now=java.time.ZonedDateTime.now(java.time.ZoneId.of("America/Toronto"));long actual=now.toLocalDate().toEpochDay()*86400+now.toLocalTime().toSecondOfDay();long delta=(actual-scheduled)/60;if(Math.abs(delta)<720)text+=" • "+Math.abs(delta)+" min "+(delta<0?"early":"late");}}int next=reached+1;while(next<route.size()&&!confirmed.contains(route.get(next).getId()))next++;if(next<route.size()){Marker mk=route.get(next);text+=String.format(Locale.ROOT,"\nNext: %s • %.2f km straight-line",mk.getTitle(),distance(l,mk)/1000.0);}else if(reached>=0)text+="\nFinal charted stop reached (GPS estimate)";if(!confirmed.isEmpty())text+=" • "+(reached+1)+" / "+confirmed.size()+" stops (estimated)";status.setText(text);}
  void renderFix(){if(locationOverlay!=null)locationOverlay.invalidate();}

  float distance(android.location.Location l,Marker m){float[] d=new float[1];android.location.Location.distanceBetween(l.getLatitude(),l.getLongitude(),m.getPosition().getLatitude(),m.getPosition().getLongitude(),d);return d[0];}
 }
 @Override public void onRequestPermissionsResult(int request,String[] permissions,int[] grants){super.onRequestPermissionsResult(request,permissions,grants);if(request==66)for(GpsSession g:new ArrayList<>(gpsSessions)){if(checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION)==android.content.pm.PackageManager.PERMISSION_GRANTED||checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION)==android.content.pm.PackageManager.PERMISSION_GRANTED)g.start();else {g.status.setText("Location permission denied • tap location button to retry");g.refreshControl();}}}

 
 Button journeyMapArrow(boolean down){
  Button arrow=new Button(this){@Override public boolean onTouchEvent(android.view.MotionEvent event){return false;}@Override protected void onDraw(android.graphics.Canvas canvas){android.graphics.Paint paint=new android.graphics.Paint(3);paint.setColor(isEnabled()?0xbfe5b52c:0x33e5b52c);paint.setStyle(android.graphics.Paint.Style.FILL);float x=getWidth()/2f,y=getHeight()/2f,w=dp46(16),h=dp46(12),r=dp46(2);for(int i=-5;i<=5;i++){float t=Math.abs(i)/5f;float dy=h*(1-2*t)*(down?1:-1);canvas.drawCircle(x+w*i/5f,y+dy,r,paint);}}};
  arrow.setBackgroundColor(android.graphics.Color.TRANSPARENT);arrow.setPadding(0,0,0,0);arrow.setMinWidth(0);arrow.setMinimumWidth(0);return arrow;
 }
 void buildJourneyMap(JSONArray legs,String[] current,Departure preview,Dialog owner,LinearLayout host,ScrollView journeyList,java.util.function.BiConsumer<String,Integer> selection,Runnable[] cleanup){
 final boolean embedded=true;
 Dialog dialog=owner;LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setBackgroundColor(android.graphics.Color.TRANSPARENT);panel.setPadding(dp46(20),dp46(12),dp46(20),dp46(16));Button back=roundedButton();back.setText("Back");LinearLayout.LayoutParams backParams=new LinearLayout.LayoutParams(-2,-2);backParams.gravity=Gravity.START;LinearLayout nav=new LinearLayout(this);nav.setGravity(Gravity.CENTER_VERTICAL);Button prev=journeyMapArrow(false),next=journeyMapArrow(true);prev.setText("↑");next.setText("↓");prev.setContentDescription("Previous journey stop");next.setContentDescription("Next journey stop");prev.setEnabled(false);next.setEnabled(false);TextView navLabel=boardLabel("Select a waypoint",0xffe6dda3,14);nav.addView(navLabel,new LinearLayout.LayoutParams(0,-2,1));LinearLayout gpsBar=new LinearLayout(this);Button gpsButton=roundedButton();gpsButton.setText("GPS on");gpsButton.setEnabled(false);gpsBar.addView(gpsButton,new LinearLayout.LayoutParams(0,-2,1));CheckBox gpsFollow=new CheckBox(this);gpsFollow.setText("Follow me");gpsBar.addView(gpsFollow);TextView gpsStatus=embedded?new TextView(this){@Override public void setText(CharSequence value,TextView.BufferType type){String full=value==null?"":value.toString();setTag(full);String compact=full; if(full.contains("±")||full.contains("accuracy unknown")){java.util.ArrayList<String> parts=new java.util.ArrayList<>();java.util.regex.Matcher m=java.util.regex.Pattern.compile("±[0-9]+ m|accuracy unknown|[0-9]+ km/h|[0-9]+[.][0-9]+ km straight-line|[0-9]+ / [0-9]+ stops").matcher(full);while(m.find())parts.add(m.group().replace(" straight-line","").replace(" / ","/"));if(!parts.isEmpty())compact="GPS • "+android.text.TextUtils.join(" • ",parts);}super.setText(compact,type);setContentDescription(full+". Tap for details.");}}:boardLabel("GPS off",0xff9acbff,14);if(embedded){gpsStatus.setTextColor(0xff9acbff);gpsStatus.setTextSize(12);gpsStatus.setPadding(dp46(2),dp46(2),dp46(2),dp46(4));gpsStatus.setText("GPS off");gpsStatus.setOnClickListener(v->new android.app.AlertDialog.Builder(this).setTitle("Location diagnostics").setMessage(String.valueOf(gpsStatus.getTag())).setPositiveButton("Close",null).show());}panel.addView(gpsStatus);final GpsSession[] gps={null};MapView map=new MapView(this);FrameLayout journeyFrame=new FrameLayout(this){
  Button edge; float downX,downY; long downTime;
  final int slop=android.view.ViewConfiguration.get(MainActivity.this).getScaledTouchSlop();
  @Override public boolean dispatchTouchEvent(android.view.MotionEvent e){
   int action=e.getActionMasked();
   if(action==android.view.MotionEvent.ACTION_DOWN){
    downX=e.getX();downY=e.getY();downTime=e.getEventTime();edge=null;if(downX<dp46(56))edge=prev;else if(downX>=getWidth()-dp46(56))edge=next;
    if(edge!=null&&!edge.isEnabled())edge=null;
    // Leave floating GPS controls and other interactive overlays alone.
    for(int i=getChildCount()-1;edge!=null&&i>=0;i--){View child=getChildAt(i);if(child==map||child==prev||child==next||child.getVisibility()!=View.VISIBLE||!child.isClickable())continue;if(downX>=child.getLeft()&&downX<child.getRight()&&downY>=child.getTop()&&downY<child.getBottom())edge=null;}
   }else if(action==android.view.MotionEvent.ACTION_POINTER_DOWN||action==android.view.MotionEvent.ACTION_CANCEL||e.getPointerCount()>1||Math.hypot(e.getX()-downX,e.getY()-downY)>slop){edge=null;}
   if(action==android.view.MotionEvent.ACTION_UP){Button target=edge;edge=null;if(target!=null&&target.isEnabled()&&e.getEventTime()-downTime<android.view.ViewConfiguration.getLongPressTimeout()){
    android.view.MotionEvent cancel=android.view.MotionEvent.obtain(e);cancel.setAction(android.view.MotionEvent.ACTION_CANCEL);super.dispatchTouchEvent(cancel);cancel.recycle();target.performClick();return true;
   }}
   return super.dispatchTouchEvent(e);
  }
 };softMapFrame(journeyFrame);panel.addView(journeyFrame,new LinearLayout.LayoutParams(-1,0,1));journeyFrame.addView(map,new FrameLayout.LayoutParams(-1,-1));journeyFrame.addView(prev,new FrameLayout.LayoutParams(dp46(56),dp46(100),Gravity.LEFT|Gravity.CENTER_VERTICAL));journeyFrame.addView(next,new FrameLayout.LayoutParams(dp46(56),dp46(100),Gravity.RIGHT|Gravity.CENTER_VERTICAL));ScrollView timeline=new ScrollView(this);timeline.setVerticalScrollBarEnabled(false);timeline.setHorizontalScrollBarEnabled(false);LinearLayout timelineRows=new LinearLayout(this);timelineRows.setOrientation(1);timeline.addView(timelineRows);
 TextView grip=new TextView(this);grip.setGravity(Gravity.CENTER);grip.setTextColor(0xffe5b52c);grip.setTextSize(16);grip.setContentDescription("Drag to resize map and stop timeline; tap to collapse or restore");android.graphics.drawable.GradientDrawable gripBg=new android.graphics.drawable.GradientDrawable();gripBg.setColor(0xff25282c);gripBg.setCornerRadius(dp46(10));grip.setBackground(gripBg);host.addView(panel,host.indexOfChild(journeyList),new LinearLayout.LayoutParams(-1,0,1));LinearLayout gripRow=new LinearLayout(this);gripRow.setGravity(Gravity.CENTER_VERTICAL);gripRow.addView(grip,new LinearLayout.LayoutParams(0,dp46(36),1));Button fullscreen=roundedButton();fullscreen.setText("⛶");fullscreen.setContentDescription("Open full screen journey map");LinearLayout.LayoutParams fullParams=new LinearLayout.LayoutParams(dp46(48),dp46(36));fullParams.leftMargin=dp46(4);gripRow.addView(fullscreen,fullParams);host.addView(gripRow,host.indexOfChild(journeyList),new LinearLayout.LayoutParams(-1,dp46(36)));
 final java.util.ArrayList<View> journeyHeaderDetails=new java.util.ArrayList<>();for(int i=1;i<host.indexOfChild(panel);i++)journeyHeaderDetails.add(host.getChildAt(i));final float[] share={embedded?.55f:0f},restore={.5f},down={0f,0f};final boolean[] dragging={false},fullMap={false};Runnable resize=()->{if(fullMap[0])return;if(embedded){boolean compact=share[0]>=1.15f;for(View detail:journeyHeaderDetails)detail.setVisibility(compact?View.GONE:View.VISIBLE);panel.setLayoutParams(new LinearLayout.LayoutParams(-1,0,Math.max(0f,1f-share[0])));panel.setVisibility(share[0]>=1f?View.GONE:View.VISIBLE);journeyList.setLayoutParams(new LinearLayout.LayoutParams(-1,0,Math.min(1f,share[0])));journeyList.setVisibility(share[0]==0?View.GONE:View.VISIBLE);grip.setText(share[0]>=1f?"━━━━━  ⌄":"━━━━━  ⌃");return;}journeyFrame.setLayoutParams(new LinearLayout.LayoutParams(-1,0,1f-share[0]));timeline.setLayoutParams(new LinearLayout.LayoutParams(-1,0,share[0]));timeline.setVisibility(share[0]==0?View.GONE:View.VISIBLE);grip.setText(share[0]==0?"━━━━━  ⌃":"━━━━━  ⌄");};resize.run();grip.setOnClickListener(v->{if(embedded){if(share[0]<1f){restore[0]=share[0];share[0]=1f;}else if(share[0]<1.15f){share[0]=1.15f;}else share[0]=restore[0];}else if(share[0]>0){restore[0]=share[0];share[0]=0;}else share[0]=restore[0];resize.run();});grip.setOnTouchListener((v,e)->{switch(e.getActionMasked()){case MotionEvent.ACTION_DOWN:down[0]=e.getRawY();down[1]=share[0];dragging[0]=false;return true;case MotionEvent.ACTION_MOVE:float delta=down[0]-e.getRawY();if(Math.abs(delta)>ViewConfiguration.get(this).getScaledTouchSlop())dragging[0]=true;if(dragging[0]){int h=Math.max(1,embedded?host.getHeight():journeyFrame.getHeight()+timeline.getHeight()*(timeline.getVisibility()==View.VISIBLE?1:0));share[0]=Math.max(embedded?.15f:0f,Math.min(embedded?1.15f:.85f,down[1]+delta/h));resize.run();}return true;case MotionEvent.ACTION_UP:if(!dragging[0])v.performClick();else if(share[0]>.02f&&share[0]<1f)restore[0]=share[0];return true;case MotionEvent.ACTION_CANCEL:return true;default:return true;}});
 Button closeFull=new Button(this);closeFull.setText("×");closeFull.setTextColor(0xffe5b52c);closeFull.setTextSize(30);closeFull.setGravity(Gravity.CENTER);closeFull.setPadding(0,0,0,0);closeFull.setMinWidth(0);closeFull.setMinimumWidth(0);closeFull.setMinHeight(0);closeFull.setMinimumHeight(0);closeFull.setBackgroundColor(android.graphics.Color.TRANSPARENT);closeFull.setStateListAnimator(null);closeFull.setContentDescription("Return to Journey");FrameLayout.LayoutParams closeParams=new FrameLayout.LayoutParams(dp46(48),dp46(48),Gravity.TOP|Gravity.RIGHT);closeParams.setMargins(0,dp46(4),dp46(56),0);journeyFrame.addView(closeFull,closeParams);closeFull.setVisibility(View.GONE);
 java.util.IdentityHashMap<View,Integer> savedVisibility=new java.util.IdentityHashMap<>();final int[] oldSize={0,0};final android.graphics.drawable.Drawable[] oldFullBackground={null,null};final int[] oldPadding={host.getPaddingLeft(),host.getPaddingTop(),host.getPaddingRight(),host.getPaddingBottom()};Runnable exitFull=()->{if(!fullMap[0])return;fullMap[0]=false;closeFull.setVisibility(View.GONE);for(java.util.Map.Entry<View,Integer> entry:savedVisibility.entrySet())entry.getKey().setVisibility(entry.getValue());savedVisibility.clear();host.setPadding(oldPadding[0],oldPadding[1],oldPadding[2],oldPadding[3]);panel.setPadding(dp46(20),dp46(12),dp46(20),dp46(16));gpsStatus.setVisibility(View.VISIBLE);host.setBackground(oldFullBackground[0]);if(dialog.getWindow()!=null){dialog.getWindow().setBackgroundDrawable(oldFullBackground[1]);dialog.getWindow().setLayout(oldSize[0],oldSize[1]);}resize.run();};
 fullscreen.setOnClickListener(v->{if(fullMap[0])return;fullMap[0]=true;oldFullBackground[0]=host.getBackground();host.setBackgroundColor(0xff15171a);if(dialog.getWindow()!=null){oldFullBackground[1]=dialog.getWindow().getDecorView().getBackground();dialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(0xff15171a));}for(int i=0;i<host.getChildCount();i++){View child=host.getChildAt(i);savedVisibility.put(child,child.getVisibility());if(child!=panel)child.setVisibility(View.GONE);}host.setPadding(0,0,0,0);panel.setPadding(0,0,0,0);gpsStatus.setVisibility(View.GONE);panel.setVisibility(View.VISIBLE);panel.setLayoutParams(new LinearLayout.LayoutParams(-1,0,1));closeFull.setVisibility(View.VISIBLE);closeFull.bringToFront();if(dialog.getWindow()!=null){oldSize[0]=dialog.getWindow().getAttributes().width;oldSize[1]=dialog.getWindow().getAttributes().height;dialog.getWindow().setLayout(-1,-1);}});closeFull.setOnClickListener(v->exitFull.run());dialog.setOnKeyListener((d,key,event)->{if(fullMap[0]&&key==android.view.KeyEvent.KEYCODE_BACK){if(event.getAction()==android.view.KeyEvent.ACTION_UP)exitFull.run();return true;}return false;});
 map.onCreate(null);journeyMaps.add(map);if(activityStarted)startJourneyMap(map);if(gpsForeground)resumeJourneyMap(map);back.setOnClickListener(v->dialog.dismiss());Runnable dispose=()->{if(gps[0]!=null)gps[0].close();disposeJourneyMap(map);};cleanup[0]=dispose;
 worker.execute(()->{JSONArray paths=new JSONArray();try{for(int i=0;i<legs.length();i++){JSONObject leg=legs.getJSONObject(i);JSONArray path=leg.optJSONArray("path");if(path==null||path.length()==0){path=new JSONArray();path.put(new JSONObject().put("id",leg.optString("from")).put("name",chartName(leg.optString("feed"),leg.optString("from"))).put("time",leg.optLong("dep")));path.put(new JSONObject().put("id",leg.optString("to")).put("name",leg.optString("toName")).put("time",leg.optLong("arr")));}paths.put(new JSONObject().put("key",leg.optString("key")).put("feed",leg.optString("feed")).put("route",leg.optString("route")).put("type",leg.optString("type")).put("path",path).put("estimated",leg.optBoolean("estimated")).put("color",0xffe5b52c));}if(preview!=null&&preview.direct!=null&&!marked(preview))paths.put(new JSONObject().put("feed",preview.feed).put("route",preview.route).put("type",preview.type).put("path",journeyPath(preview,preview.direct)).put("estimated",preview.estimated).put("color",0xffef9800));}catch(Exception ignored){}runOnUiThread(()->{if(releasingResources||!journeyMaps.contains(map)||!dialog.isShowing())return;map.getMapAsync(m->{if(releasingResources||!journeyMaps.contains(map)||!dialog.isShowing())return;installMovableInfoWindows(m,journeyFrame);m.setStyle("https://tiles.openfreemap.org/styles/liberty",style->{if(releasingResources||!journeyMaps.contains(map)||!dialog.isShowing())return;SoftMapTheme journeyTheme=new SoftMapTheme(style);journeyTheme.apply(true);applyMapAppearance(journeyTheme);HashMap<Long,String[]> stops=new HashMap<>();HashMap<Long,Long> times=new HashMap<>();HashMap<Long,String> markerKeys=new HashMap<>();HashMap<Long,Integer> markerStops=new HashMap<>();ArrayList<LatLng> bounds=new ArrayList<>();int number=0;HashMap<Long,TextView> rowByMarker=new HashMap<>();final TextView[] selectedRow={null};ArrayList<Marker> orderedMarkers=new ArrayList<>();Set<Long> confirmedGps=new HashSet<>();final int[] selectedIndex={-1};Icon redPin=journeyPin(0xffd84343),orangePin=journeyPin(0xffef9800);Button retreat=prev,advance=next;retreat.setContentDescription("Previous journey stop");advance.setContentDescription("Next journey stop");java.util.function.IntConsumer selectIndex=index->{if(index<0||index>=orderedMarkers.size())return;selectedIndex[0]=index;Marker mk=orderedMarkers.get(index);if(selection!=null)selection.accept(markerKeys.get(mk.getId()),markerStops.getOrDefault(mk.getId(),-1));TextView row=rowByMarker.get(mk.getId());if(selectedRow[0]!=null)selectedRow[0].setBackgroundColor(0x00000000);selectedRow[0]=row;if(row!=null){row.setBackgroundColor(0xff50451b);if(timeline.getVisibility()==View.VISIBLE&&row.isShown())timeline.post(()->{android.graphics.Rect r=new android.graphics.Rect();row.getDrawingRect(r);timelineRows.offsetDescendantRectToMyCoords(row,r);timeline.smoothScrollTo(0,r.top);});}navLabel.setText((index+1)+" / "+orderedMarkers.size()+" • "+mk.getTitle()+"\n"+mk.getSnippet());retreat.setEnabled(index>0);advance.setEnabled(index+1<orderedMarkers.size());m.animateCamera(CameraUpdateFactory.newLatLngZoom(mk.getPosition(),Math.max(15,m.getCameraPosition().zoom)));m.selectMarker(mk);};long previousArrival=Long.MIN_VALUE,firstDeparture=Long.MIN_VALUE,lastArrival=Long.MIN_VALUE;for(int i=0;i<paths.length();i++){JSONObject leg=paths.optJSONObject(i);JSONArray path=leg.optJSONArray("path");ArrayList<LatLng> points=new ArrayList<>();boolean potential=leg.optInt("color")==0xffef9800;ArrayList<View> intermediateRows=new ArrayList<>();ArrayList<Button> expandButtons=new ArrayList<>();final boolean[] expanded={false};View.OnClickListener toggleStops=v->{expanded[0]=!expanded[0];for(View child:intermediateRows)child.setVisibility(expanded[0]?View.VISIBLE:View.GONE);for(Button button:expandButtons){button.setText(expanded[0]?"−":"+");button.setContentDescription(expanded[0]?"Collapse intermediate stops":"Expand intermediate stops");}};int legColor=leg.optBoolean("estimated")?0xffffae50:leg.optInt("color");android.text.SpannableStringBuilder legHeading=new android.text.SpannableStringBuilder(potential?"Potential connection: ":"Journey leg "+(i+1)+": ");appendBoardTransportGlyph(legHeading,leg.optString("type"),leg.optString("feed"),leg.optString("route"),legColor,24);legHeading.append(" ").append(operatorName(leg.optString("feed"))).append(" ").append(leg.optString("route")).append(leg.optBoolean("estimated")?" • ESTIMATED — verify timetable":"");TextView legTitle=boardLabel("",legColor,16);legTitle.setText(legHeading);timelineRows.addView(legTitle);for(int j=0;j<path.length();j++){JSONObject item=path.optJSONObject(j);String[] stop={leg.optString("feed"),item.optString("id"),item.optString("name")};long time=item.optLong("time",Long.MIN_VALUE);if(j==0){if(firstDeparture==Long.MIN_VALUE)firstDeparture=time;if(previousArrival!=Long.MIN_VALUE&&time!=Long.MIN_VALUE){long wait=(time-previousArrival)/60;timelineRows.addView(boardLabel(wait>=0?"Scheduled transfer gap: "+wait+" min":"Warning: connection departs before previous arrival",0xffcccccc,13));}}if(j==path.length()-1){previousArrival=time;lastArrival=time;}String label=(++number)+". "+stop[2]+"\n"+operatorName(stop[0]);String timing=(j==0?"Dep ":item.has("arrival")&&!item.optBoolean("arrival")?"Dep (arrival unavailable) ":"Arr / scheduled ")+(leg.optBoolean("estimated")?"~":"")+journeyTime(time);TextView row=boardLabel(label+"\n"+timing+(j==0?" • Board":j==path.length()-1?" • Alight":""),j==0||j==path.length()-1?leg.optInt("color"):0xffdddddd,15);row.setPadding(12,10,12,10);ImageButton timelineMap=resultMapButton("Show on map: "+stop[2],()->{if(embedded&&share[0]>=1f){share[0]=restore[0];resize.run();}row.performClick();});timelineMap.setEnabled(false);timelineMap.setAlpha(.35f);if(j==0||j==path.length()-1){LinearLayout endpoint=new LinearLayout(this);endpoint.setGravity(Gravity.CENTER_VERTICAL);if(path.length()>2){Button expand=roundedButton();expand.setText("+");expand.setContentDescription("Expand intermediate stops");expand.setOnClickListener(toggleStops);expandButtons.add(expand);endpoint.addView(expand,new LinearLayout.LayoutParams(-2,-2));}endpoint.addView(row,new LinearLayout.LayoutParams(0,-2,1));endpoint.addView(timelineMap,new LinearLayout.LayoutParams(dp46(48),dp46(48)));timelineRows.addView(endpoint);}else{LinearLayout intermediate=new LinearLayout(this);intermediate.setGravity(Gravity.CENTER_VERTICAL);intermediate.addView(row,new LinearLayout.LayoutParams(0,-2,1));intermediate.addView(timelineMap,new LinearLayout.LayoutParams(dp46(48),dp46(48)));timelineRows.addView(intermediate);intermediateRows.add(intermediate);intermediate.setVisibility(View.GONE);}double[] xy=coords(stop);if(xy==null||!Double.isFinite(xy[0])||!Double.isFinite(xy[1])||Math.abs(xy[0])>85||Math.abs(xy[1])>180||(xy[0]==0&&xy[1]==0))continue;LatLng point=new LatLng(xy[0],xy[1]);points.add(point);bounds.add(point);Marker marker=m.addMarker(new MarkerOptions().position(point).title(label).snippet(timing).icon(journeyHub(stop[2])?buildingIcon(stop[0],stop[2]):orangePin));orderedMarkers.add(marker);markerKeys.put(marker.getId(),leg.optString("key"));markerStops.put(marker.getId(),j);if(!potential)confirmedGps.add(marker.getId());stops.put(marker.getId(),stop);times.put(marker.getId(),time);rowByMarker.put(marker.getId(),row);row.setOnClickListener(v->selectIndex.accept(orderedMarkers.indexOf(marker)));timelineMap.setEnabled(true);timelineMap.setAlpha(1f);}if(points.size()>1)m.addPolyline(new PolylineOptions().addAll(points).color(leg.optInt("color")).width(5));}if(firstDeparture!=Long.MIN_VALUE&&lastArrival>=firstDeparture)timelineRows.addView(boardLabel("Scheduled duration (including displayed preview): "+((lastArrival-firstDeparture)/60)+" min",0xffe6dda3,16));for(int endpointIndex=0;endpointIndex<2;endpointIndex++){String[] stop=endpointIndex==0?current:destination;double[] xy=coords(stop);if(xy==null||!Double.isFinite(xy[0])||!Double.isFinite(xy[1])||Math.abs(xy[0])>85||Math.abs(xy[1])>180||(xy[0]==0&&xy[1]==0))continue;LatLng point=new LatLng(xy[0],xy[1]);bounds.add(point);Marker marker=m.addMarker(new MarkerOptions().position(point).title((endpointIndex==0?"Start: ":"Stop: ")+stop[2]).icon(endpointIndex==0?journeyPin(0xff36934d):redPin));stops.put(marker.getId(),stop);}gps[0]=new GpsSession(m,gpsStatus,gpsButton,gpsFollow,orderedMarkers,confirmedGps,times);gpsSessions.add(gps[0]);attachGpsControl(journeyFrame,gps[0]);retreat.setOnClickListener(v->selectIndex.accept(selectedIndex[0]-1));advance.setOnClickListener(v->selectIndex.accept(selectedIndex[0]+1));advance.setEnabled(!orderedMarkers.isEmpty());navLabel.setText(orderedMarkers.isEmpty()?"No charted waypoints":"0 / "+orderedMarkers.size()+" • Select next stop");m.setOnMarkerClickListener(marker->{int index=orderedMarkers.indexOf(marker);if(index>=0){selectIndex.accept(index);return true;}String[] stop=stops.get(marker.getId());if(stop==null)return false;TextView row=rowByMarker.get(marker.getId());if(row!=null){if(selectedRow[0]!=null)selectedRow[0].setBackgroundColor(0x00000000);selectedRow[0]=row;row.setBackgroundColor(0xff50451b);if(share[0]==0){share[0]=restore[0];resize.run();}timeline.post(()->timeline.smoothScrollTo(0,row.getTop()));}return false;});m.setOnInfoWindowClickListener(marker->{String[] stop=stops.get(marker.getId());if(stop==null)return false;openStationBoard(stop,times.getOrDefault(marker.getId(),Long.MIN_VALUE),true);return true;});final android.location.Location initialFix=gps[0].fix!=null?gps[0].fix:stationGps==null?null:stationGps.fix;
 LatLng fallback=initialFix!=null?new LatLng(initialFix.getLatitude(),initialFix.getLongitude()):stationMapEngine!=null?stationMapEngine.getCameraPosition().target:new LatLng(43.6532,-79.3832);
 m.setCameraPosition(new CameraPosition.Builder().target(bounds.isEmpty()?fallback:bounds.get(0)).zoom(14).build());
 if(bounds.isEmpty()){gps[0].follow.setChecked(true);}else{final Runnable fit=()->{if(!dialog.isShowing())return;LatLng first=bounds.get(0);LatLngBounds.Builder builder=new LatLngBounds.Builder();boolean spread=false;for(LatLng point:bounds){builder.include(point);if(Math.abs(point.getLatitude()-first.getLatitude())+Math.abs(point.getLongitude()-first.getLongitude())>0.0001)spread=true;}int padding=Math.min(dp46(32),Math.min(map.getWidth(),map.getHeight())/5);if(spread&&padding>0)m.moveCamera(CameraUpdateFactory.newLatLngBounds(builder.build(),padding));else m.setCameraPosition(new CameraPosition.Builder().target(first).zoom(15).build());};if(map.getWidth()>0&&map.getHeight()>0)fit.run();else map.addOnLayoutChangeListener(new View.OnLayoutChangeListener(){public void onLayoutChange(View v,int l,int t,int r,int b,int ol,int ot,int or,int ob){if(r>l&&b>t){v.removeOnLayoutChangeListener(this);fit.run();}}});}});});});});
 }
 
 JSONObject activeSnapshot(){JSONObject j=new JSONObject();try{j.put("chart",chart());j.put("marks",new JSONArray(new TreeSet<>(getPreferences(0).getStringSet("departureMarks",Collections.emptySet()))));j.put("start",start==null?JSONObject.NULL:new JSONArray(Arrays.asList(start)));j.put("destination",destination==null?JSONObject.NULL:new JSONArray(Arrays.asList(destination)));j.put("corridor",corridorKm);j.put("radius",destinationRadius);}catch(JSONException e){throw new IllegalStateException(e);}return j;}
 JSONArray savedLibrary(){try{return new JSONArray(getPreferences(0).getString("savedJourneys","[]"));}catch(Exception e){return new JSONArray();}}
 void writeLibrary(JSONArray a){getPreferences(0).edit().putString("savedJourneys",a.toString()).apply();}
 int savedIndex(JSONArray a,String id){for(int i=0;i<a.length();i++)if(id.equals(a.optJSONObject(i).optString("id")))return i;return -1;}
 void nameDialog(String title,String initial,java.util.function.Consumer<String> done){EditText input=new EditText(this);input.setSingleLine(true);input.setText(initial);AlertDialog d=new AlertDialog.Builder(this).setTitle(title).setView(input).setPositiveButton("Save",null).setNegativeButton("Cancel",null).create();d.setOnShowListener(v->d.getButton(-1).setOnClickListener(b->{String n=input.getText().toString().trim();if(n.isEmpty()){input.setError("Enter a name");return;}d.dismiss();done.accept(n);}));d.show();}
 void saveNamedJourney(Runnable after){String id=getPreferences(0).getString("activeJourneyId","");String name=getPreferences(0).getString("activeJourneyName",start!=null&&destination!=null?start[2]+" to "+destination[2]:"Journey");nameDialog("Save journey",name,n->{JSONArray a=savedLibrary();int i=savedIndex(a,id);String key=i<0?UUID.randomUUID().toString():id;try{JSONObject j=new JSONObject().put("id",key).put("name",n).put("snapshot",activeSnapshot());if(i<0)a.put(j);else a.put(i,j);writeLibrary(a);getPreferences(0).edit().putString("activeJourneyId",key).putString("activeJourneyName",n).apply();after.run();}catch(JSONException e){showActionProblem("Save failed","Could not save journey");}});}
 void renameActiveJourney(){String id=getPreferences(0).getString("activeJourneyId","");JSONArray a=savedLibrary();int i=savedIndex(a,id);if(i<0){saveNamedJourney(()->showChart());return;}renameSaved(id,()->showChart());}
 void renameSaved(String id,Runnable after){JSONArray a=savedLibrary();int i=savedIndex(a,id);if(i<0)return;nameDialog("Rename journey",a.optJSONObject(i).optString("name"),n->{try{a.optJSONObject(i).put("name",n);writeLibrary(a);if(id.equals(getPreferences(0).getString("activeJourneyId","")))getPreferences(0).edit().putString("activeJourneyName",n).apply();after.run();}catch(JSONException e){showActionProblem("Rename failed","Could not rename journey");}});}
 void confirmJourneyChange(Runnable action){JSONObject current=activeSnapshot();JSONArray a=savedLibrary();int i=savedIndex(a,getPreferences(0).getString("activeJourneyId",""));boolean empty=chart().length()==0&&current.optJSONArray("marks").length()==0&&start==null&&destination==null;if(empty||(i>=0&&current.toString().equals(a.optJSONObject(i).optJSONObject("snapshot").toString()))){action.run();return;}new AlertDialog.Builder(this).setTitle("Save current journey first?").setMessage("Your active journey and bookmarks will be replaced. Saved journeys remain available.").setPositiveButton("Save & continue",(d,w)->saveNamedJourney(action)).setNeutralButton("Continue without saving",(d,w)->action.run()).setNegativeButton("Cancel",null).show();}
 String[] snapshotEndpoint(JSONObject j,String key){JSONArray a=j.optJSONArray(key);return a==null||a.length()<3?null:new String[]{a.optString(0),a.optString(1),a.optString(2)};}
 void restoreSnapshot(JSONObject j,String id,String name){clearExplorationBookmarks();autoGpsMark="";start=snapshotEndpoint(j,"start");destination=snapshotEndpoint(j,"destination");corridorKm=j.optInt("corridor",5);destinationRadius=j.optInt("radius",1000);Set<String> marks=new HashSet<>();JSONArray m=j.optJSONArray("marks");if(m!=null)for(int i=0;i<m.length();i++)marks.add(m.optString(i));JSONArray c=j.optJSONArray("chart");android.content.SharedPreferences.Editor e=getPreferences(0).edit().putString("chartedJourney",c==null?"[]":c.toString()).putStringSet("departureMarks",marks).putInt("corridorKm",corridorKm).putInt("destinationRadius",destinationRadius);for(String key:new String[]{"start","destination"}){JSONArray ep=j.optJSONArray(key);if(ep==null)e.remove(key);else e.putString(key,ep.toString());}if(id.isEmpty())e.remove("activeJourneyId").remove("activeJourneyName");else e.putString("activeJourneyId",id).putString("activeJourneyName",name);for(int i=0;i<8;i++)e.remove("board:"+i);e.apply();resetFrom(0);Arrays.fill(stations,null);mapWaypoints.clear();lastStop=null;updateLast();updateStart();updateDestination();if(areaButton!=null)areaButton.setText("Search boundary: "+corridorKm+" km");refreshStationMap();}
 void clearActiveJourney(){restoreSnapshot(new JSONObject(),"","");}
 void savedJourneyLibrary(){JSONArray a=savedLibrary();AlertDialog.Builder b=new AlertDialog.Builder(this).setTitle("Load Journey").setNegativeButton("Close",null);if(a.length()==0){b.setMessage("No saved journeys yet.").show();return;}LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp46(12),dp46(6),dp46(8),dp46(8));ScrollView scroll=new ScrollView(this);scroll.setVerticalScrollBarEnabled(false);scroll.setHorizontalScrollBarEnabled(false);scroll.addView(panel);AlertDialog dialog=b.setView(scroll).create();for(int i=0;i<a.length();i++){JSONObject j=a.optJSONObject(i);String id=j.optString("id");JSONObject snap=j.optJSONObject("snapshot");LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);panel.addView(row,new LinearLayout.LayoutParams(-1,-2));Button name=roundedButton();name.setAllCaps(false);String journeyName=j.optString("name");String journeyMeta=snap.optJSONArray("chart").length()+" legs • "+snap.optJSONArray("marks").length()+" bookmarks";android.text.SpannableString journeyText=new android.text.SpannableString(journeyName+"\n"+journeyMeta);int metaStart=journeyName.length()+1;journeyText.setSpan(new android.text.style.RelativeSizeSpan(0.85f),metaStart,journeyText.length(),android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);journeyText.setSpan(new android.text.style.ForegroundColorSpan(0xffb8b8b8),metaStart,journeyText.length(),android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);name.setText(journeyText);name.setSingleLine(false);name.setMaxLines(Integer.MAX_VALUE);name.setEllipsize(null);name.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);name.setPadding(dp46(14),dp46(12),dp46(14),dp46(12));LinearLayout.LayoutParams nameParams=new LinearLayout.LayoutParams(0,-2,1);nameParams.setMargins(0,dp46(3),0,dp46(3));row.addView(name,nameParams);name.setOnClickListener(v->{dialog.dismiss();confirmJourneyChange(()->{restoreSnapshot(j.optJSONObject("snapshot"),id,j.optString("name"));showChart();});});name.setOnLongClickListener(v->{dialog.dismiss();savedJourneyActions(id);return true;});ImageButton edit=new ImageButton(this);edit.setImageResource(R.drawable.ic_journey_edit);edit.setBackgroundColor(android.graphics.Color.TRANSPARENT);edit.setContentDescription("Rename "+j.optString("name"));edit.setPadding(dp46(12),dp46(12),dp46(12),dp46(12));row.addView(edit,new LinearLayout.LayoutParams(dp46(48),dp46(48)));edit.setOnClickListener(v->{dialog.dismiss();renameSaved(id,()->savedJourneyLibrary());});}panel.addView(boardLabel("Hold a journey name for more options.",0xffdddddd,13));dialog.show();}

 void savedJourneyActions(String id){JSONArray a=savedLibrary();int i=savedIndex(a,id);if(i<0)return;JSONObject j=a.optJSONObject(i);new AlertDialog.Builder(this).setTitle(j.optString("name")).setItems(new String[]{"Load journey","Open in Journey","Rename","Duplicate","Delete"},(d,k)->{if(k==0||k==1)confirmJourneyChange(()->{restoreSnapshot(j.optJSONObject("snapshot"),id,j.optString("name"));showChart();});else if(k==2)renameSaved(id,()->savedJourneyLibrary());else if(k==3)nameDialog("Duplicate journey",j.optString("name")+" (copy)",n->{try{a.put(new JSONObject().put("id",UUID.randomUUID().toString()).put("name",n).put("snapshot",j.optJSONObject("snapshot")));writeLibrary(a);savedJourneyLibrary();}catch(JSONException ignored){}});else new AlertDialog.Builder(this).setTitle("Delete saved journey?").setMessage(j.optString("name")).setPositiveButton("Delete",(dd,w)->{a.remove(i);writeLibrary(a);if(id.equals(getPreferences(0).getString("activeJourneyId","")))getPreferences(0).edit().remove("activeJourneyId").remove("activeJourneyName").apply();savedJourneyLibrary();}).setNegativeButton("Cancel",null).show();}).setNegativeButton("Back",(d,w)->savedJourneyLibrary()).show();}

 Button areaButton;
 void showChart(){showCurrentJourney();}
 static class UnifiedLeg {String alternative="";JSONObject data; ArrayList<double[]> positions=new ArrayList<>(); ArrayList<TextView> dots=new ArrayList<>(); LinearLayout details; UnifiedLeg(JSONObject j){data=j;}}
 JourneyConnections.Stop connectionStop(String[] item){
  return item==null?null:new JourneyConnections.Stop(item[0],item[1],coords(item));
 }
 JourneyConnections.Leg connectionLeg(UnifiedLeg leg){
  JSONObject j=leg.data;JSONArray path=j.optJSONArray("path");JSONObject first=path==null?null:path.optJSONObject(0),last=path==null?null:path.optJSONObject(path.length()-1);
  return new JourneyConnections.Leg(j.optString("key"),
    new JourneyConnections.Stop(j.optString("feed"),j.optString("from"),leg.positions.isEmpty()||first==null||!j.optString("from").equals(first.optString("id"))?null:leg.positions.get(0)),
    new JourneyConnections.Stop(j.optString("feed"),j.optString("to"),leg.positions.isEmpty()||last==null||!j.optString("to").equals(last.optString("id"))?null:leg.positions.get(leg.positions.size()-1)),
    j.optLong("dep",Long.MIN_VALUE),j.optLong("arr",Long.MIN_VALUE),j.optBoolean("estimated"));
 }
 void resolveLegPositions(UnifiedLeg leg){
  JSONArray path=leg.data.optJSONArray("path");
  if(path!=null)for(int k=0;k<path.length();k++){
   JSONObject stop=path.optJSONObject(k);
   leg.positions.add(stop==null?null:coords(new String[]{leg.data.optString("feed"),stop.optString("id"),""}));
  }
 }
 JSONObject resolveJourneyMark(String key){try{String[] k=DepartureBookmarkKey.parts(key);if(k==null)return null;LocalDate date=LocalDate.parse(k[2]);try(Cursor c=feed.getReadableDatabase().rawQuery("SELECT s.c,r.b,t.e,s.b FROM data s JOIN data t ON t.kind='trips' AND t.feed=s.feed AND t.a=s.a LEFT JOIN data r ON r.kind='routes' AND r.feed=t.feed AND r.a=t.b WHERE s.kind='stop_times' AND s.feed=? AND s.a=? AND s.e=?",new String[]{k[0],k[1],k[3]})){if(c.moveToFirst()){Departure d=new Departure(k[1],k[3],c.getString(0),c.getString(1),c.getString(2),k[0],date);d.boardingId=c.getString(3);JSONArray path=new JSONArray().put(new JSONObject().put("id",d.boardingId).put("name",chartName(d.feed,d.boardingId)).put("time",d.minute));for(BoardStop st:boardStops(d))path.put(new JSONObject().put("id",st.id).put("name",st.name).put("time",st.time));return new JSONObject().put("key",key).put("feed",d.feed).put("route",d.route).put("dep",d.minute).put("toName",d.head).put("path",path).put("unverified",true);}}}catch(Exception ignored){}return null;}
 void addEndpointBookmark(LinearLayout rows,String[] endpoint,boolean first,Dialog dialog){
  if(endpoint==null)return;
  final String role=first?"Start":"Stop";
  final int accent=first?0xff71ad79:0xffe98080;
  // Give the endpoint its own compact card, with padding inside the
  // coloured border and a separate role label above the location.
  LinearLayout line=new LinearLayout(this);
  line.setGravity(Gravity.CENTER_VERTICAL);
  line.setBackground(supportShape(first?0xff303c36:0xff3d3336,accent,12));
  line.setPadding(dp46(16),dp46(10),dp46(8),dp46(10));
  line.setMinimumHeight(dp46(68));
  LinearLayout.LayoutParams card=new LinearLayout.LayoutParams(-1,-2);
  card.topMargin=dp46(5);card.bottomMargin=dp46(5);
  rows.addView(line,card);
  LinearLayout labels=new LinearLayout(this);
  labels.setOrientation(LinearLayout.VERTICAL);
  labels.setPadding(0,0,dp46(8),0);
  line.addView(labels,new LinearLayout.LayoutParams(0,-2,1));
  TextView roleLabel=boardLabel(role.toUpperCase(Locale.ROOT),accent,12);
  roleLabel.setTypeface(android.graphics.Typeface.DEFAULT,android.graphics.Typeface.BOLD);
  roleLabel.setPadding(0,0,0,dp46(4));
  labels.addView(roleLabel,new LinearLayout.LayoutParams(-1,-2));
  TextView name=boardLabel(endpoint[2],0xffe6dda3,15);
  name.setPadding(0,0,0,0);
  labels.addView(name,new LinearLayout.LayoutParams(-1,-2));
  labels.setContentDescription(role+": "+endpoint[2]);
  labels.setOnClickListener(v->{dialog.dismiss();openNearbyBoard();});
  labels.setFocusable(true);
  addResultMapIcon(line,endpoint,dialog,()->"All");
  ImageButton mark=resultMapButton("Clear "+role+" bookmark",()->{
    saveEndpoint(first?9:8,null);dialog.dismiss();showChart();
  });
  mark.setImageDrawable(bookmarkIcon(true,accent));
  line.addView(mark,new LinearLayout.LayoutParams(dp46(48),dp46(48)));
 }
 String currentJourneySubtitle(){
  String id=getPreferences(0).getString("activeJourneyId","");
  JSONArray library=savedLibrary();
  int index=id.isEmpty()?-1:savedIndex(library,id);
  JSONObject saved=index<0?null:library.optJSONObject(index);
  JSONObject snapshot=saved==null?null:saved.optJSONObject("snapshot");
  // Do not display a saved journey's old endpoint description for a
  // different current selection. Keep its ID and saved name unchanged.
  return CurrentJourneyPresentation.subtitle(saved==null?null:saved.optString("name"),
    snapshot!=null,snapshot==null?null:snapshotEndpoint(snapshot,"start"),
    snapshot==null?null:snapshotEndpoint(snapshot,"destination"),start,destination);
 }
 // Automatic charting is explicitly requested by the user; no recurring route search.
 CancellationSignal automaticChartCancel;
 void showAutomaticChartOptions(Dialog owner){
  if(start==null||destination==null){showActionProblem("Journey endpoints required","Select a green Start and a red Stop before charting.");return;}
  if(downloading||planning){showActionProblem("Transit data busy","Wait for the current transit operation to finish.");return;}
  final LocalDateTime[] requested={ZonedDateTime.now(ZoneId.of("America/Toronto")).toLocalDateTime().plusMinutes(1).withSecond(0).withNano(0)};
  final int padding=Math.max(10,corridorKm);
  LinearLayout settings=new LinearLayout(this);settings.setOrientation(1);settings.setPadding(dp46(20),dp46(8),dp46(20),dp46(8));
  settings.addView(boardLabel("Depart no earlier than (Toronto time)",0xffe6dda3,14));
  LinearLayout dateTime=new LinearLayout(this);settings.addView(dateTime);
  Button dateButton=roundedButton(),timeButton=roundedButton();
  dateButton.setText(requested[0].toLocalDate().toString());timeButton.setText(requested[0].toLocalTime().toString());
  dateTime.addView(dateButton,new LinearLayout.LayoutParams(0,-2,1));dateTime.addView(timeButton,new LinearLayout.LayoutParams(0,-2,1));
  dateButton.setOnClickListener(clickedView->{LocalDate selected=requested[0].toLocalDate();new DatePickerDialog(this,(picker,year,month,day)->{
   requested[0]=LocalDateTime.of(LocalDate.of(year,month+1,day),requested[0].toLocalTime());dateButton.setText(requested[0].toLocalDate().toString());
  },selected.getYear(),selected.getMonthValue()-1,selected.getDayOfMonth()).show();});
  timeButton.setOnClickListener(clickedView->{LocalTime selected=requested[0].toLocalTime();new TimePickerDialog(this,(picker,hour,minute)->{
   requested[0]=LocalDateTime.of(requested[0].toLocalDate(),LocalTime.of(hour,minute));timeButton.setText(requested[0].toLocalTime().toString());
  },selected.getHour(),selected.getMinute(),true).show();});
  CheckBox futureEstimates=new CheckBox(this);futureEstimates.setText("Future timetable estimates");futureEstimates.setChecked(getPreferences(0).getBoolean("futureFallback",true));settings.addView(futureEstimates);
  CheckBox expiredEstimates=new CheckBox(this);expiredEstimates.setText("Expired timetable estimates");expiredEstimates.setChecked(getPreferences(0).getBoolean("expiredFallback",true));settings.addView(expiredEstimates);
  settings.addView(boardLabel("Shared with Departure Board. Estimated services must be verified, especially on holidays.",0xffe5b52c,13));
  settings.addView(boardLabel("Search up to 6 hours • 6 vehicle legs • "+padding+" km corridor padding. Local imported timetables only. Transfers and walking distances are approximate.",0xffdddddd,13));
  if(chart().length()>0)settings.addView(boardLabel("A successful chart replaces the current leg selections. Previous departure bookmarks and saved journeys are retained. Save your current journey first if needed.",0xffe5b52c,13));
  new AlertDialog.Builder(this).setTitle("Chart journey").setView(settings).setNegativeButton("Cancel",null)
   .setPositiveButton("Chart",(optionsDialog,which)->{boolean future=futureEstimates.isChecked(),expired=expiredEstimates.isChecked();getPreferences(0).edit().putBoolean("futureFallback",future).putBoolean("expiredFallback",expired).apply();startAutomaticChart(owner,requested[0],padding,future,expired);}).show();
 }
 void startAutomaticChart(Dialog owner,LocalDateTime requested,int padding,boolean futureEstimates,boolean expiredEstimates){
  if(start==null||destination==null||downloading||planning||!owner.isShowing())return;
  final String[] origin=start,goal=destination;
  final long revision=feed.revision;
  final Set<String> networks=new LinkedHashSet<>();for(String network:NETWORKS)if(enabled(network))networks.add(network);
  final CancellationSignal signal=new CancellationSignal();automaticChartCancel=signal;
  final boolean[] timedOut={false};
  final Runnable timeout=()->{timedOut[0]=true;signal.cancel();};
  LinearLayout content=new LinearLayout(this);content.setPadding(dp46(20),dp46(12),dp46(20),dp46(12));content.setGravity(Gravity.CENTER_VERTICAL);
  ProgressBar spinner=new ProgressBar(this);content.addView(spinner,new LinearLayout.LayoutParams(dp46(40),dp46(40)));
  TextView progressLabel=boardLabel("Preparing timetable search…",0xffdddddd,14);LinearLayout.LayoutParams progressLayout=new LinearLayout.LayoutParams(0,-2,1);progressLayout.leftMargin=dp46(16);content.addView(progressLabel,progressLayout);
  AlertDialog progressDialog=new AlertDialog.Builder(this).setTitle("Charting journey").setView(content).setNegativeButton("Cancel",(cancelDialog,which)->signal.cancel()).create();
  progressDialog.setOnDismissListener(dismissed->{handler.removeCallbacks(timeout);signal.cancel();if(automaticChartCancel==signal)automaticChartCancel=null;});
  progressDialog.show();handler.postDelayed(timeout,60000);
  if(!worker.offer(()->{
   AutomaticJourneyData.Prepared prepared=null;String failure=null;
   try{prepared=AutomaticJourneyData.search(this,origin,goal,requested,networks,padding,futureEstimates,expiredEstimates,signal,
    message->runOnUiThread(()->{if(progressDialog.isShowing())progressLabel.setText(message);}));
    signal.throwIfCanceled();
   }catch(Exception error){failure=error.getMessage()==null?"The timetable search could not finish.":error.getMessage();diag("AUTO CHART "+error.getClass().getSimpleName()+": "+failure);}
   final AutomaticJourneyData.Prepared result=prepared;final String problem=failure;
   runOnUiThread(()->{
    if(!progressDialog.isShowing()||isDestroyed())return;
    boolean cancelled=signal.isCanceled();progressDialog.dismiss();
    if(!owner.isShowing()||isFinishing())return;
    if(timedOut[0]){showActionProblem("Chart search timed out","No changes made. Try another time, or a shorter journey.");return;}
    if(cancelled)return;
    if(revision!=feed.revision||start!=origin||destination!=goal){showActionProblem("Journey changed","The endpoints or transit data changed during the search. Try again.");return;}
    if(problem!=null){showActionProblem("Unable to chart journey",problem);return;}
    if(result==null||result.chart==null){showActionProblem("No connected journey",result==null?"No route found.":result.message);return;}
    Set<String> marks=new HashSet<>(getPreferences(0).getStringSet("departureMarks",Collections.emptySet()));
    for(int i=0;i<result.chart.length();i++)marks.add(result.chart.optJSONObject(i).optString("key"));
    // Replace only the active draft; do not overwrite a named snapshot.
    clearExplorationBookmarks();
    getPreferences(0).edit().putString("chartedJourney",result.chart.toString()).putStringSet("departureMarks",marks)
      .remove("activeJourneyId").remove("activeJourneyName").apply();
    autoGpsMark="";owner.dismiss();refreshStationMap();showChart();
   });
  })){progressDialog.dismiss();workloadBusy();}
 }
 void showCurrentJourney(){
  Dialog dialog=new Dialog(this,R.style.TransitJourneyDialogTheme);currentJourneyDialog=dialog;LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setBackground(goldPanel(0xff303236,24));panel.setPadding(dp46(12),dp46(12),dp46(12),dp46(12));
  LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);panel.addView(header);header.addView(screenTitle("Journey",26,R.font.caveat_bold),new LinearLayout.LayoutParams(0,-2,1));
  Button close=roundedButton();close.setText("");close.setPadding(0,0,0,0);close.setMinWidth(0);close.setMinimumWidth(0);close.setMinHeight(0);close.setMinimumHeight(0);close.setGravity(Gravity.CENTER);android.graphics.drawable.Drawable closeIcon=new android.graphics.drawable.Drawable(){final android.graphics.Paint paint=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);@Override public void draw(android.graphics.Canvas canvas){android.graphics.Rect b=getBounds();float x=b.exactCenterX(),y=b.exactCenterY(),r=dp46(5);paint.setColor(0xfff2e7bf);paint.setStrokeWidth(dp46(2));paint.setStrokeCap(android.graphics.Paint.Cap.ROUND);canvas.drawLine(x-r,y-r,x+r,y+r,paint);canvas.drawLine(x-r,y+r,x+r,y-r,paint);}@Override public void setAlpha(int a){paint.setAlpha(a);}@Override public void setColorFilter(android.graphics.ColorFilter f){paint.setColorFilter(f);}@Override public int getOpacity(){return android.graphics.PixelFormat.TRANSLUCENT;}};close.setForeground(closeIcon);close.setContentDescription("Close Journey");header.addView(close,new LinearLayout.LayoutParams(dp46(48),dp46(48)));close.setOnClickListener(v->dialog.dismiss());
  TextView journeySubtitle=boardLabel(currentJourneySubtitle(),0xffe6dda3,14);supportAdd(panel,journeySubtitle,8);LinearLayout actions=new LinearLayout(this);supportAdd(panel,actions,8);String[] actionLabels={"New","Chart","Save","Load"};Runnable[] journeyActions={()->openNearbyBoard(),()->showAutomaticChartOptions(dialog),()->saveNamedJourney(()->showChart()),()->savedJourneyLibrary()};for(int i=0;i<actionLabels.length;i++){final Runnable action=journeyActions[i];final boolean chartAction=i==1;Button button=roundedButton();button.setText(actionLabels[i]);button.setContentDescription(actionLabels[i]+" journey");button.setAllCaps(false);button.setTextSize(12);button.setMinWidth(0);if(chartAction){button.setBackground(supportShape(0xffffe59a,0xffdfb642,16));button.setTextColor(0xff493910);}actions.addView(button,new LinearLayout.LayoutParams(0,-2,1));button.setOnClickListener(v->{if(!chartAction)dialog.dismiss();action.run();});}
  TextView status=boardLabel("Position estimated, not live vehicle tracking",0xff9acbff,14);panel.addView(status);LinearLayout options=new LinearLayout(this);panel.addView(options);CheckBox follow=new CheckBox(this);follow.setText("Follow current location");follow.setChecked(true);options.addView(follow,new LinearLayout.LayoutParams(0,-2,1));ScrollView scroll=new ScrollView(this);scroll.setVerticalScrollBarEnabled(false);scroll.setHorizontalScrollBarEnabled(false);LinearLayout rows=new LinearLayout(this);rows.setOrientation(1);scroll.setBackgroundColor(0xff303236);scroll.setPadding(dp46(8),dp46(8),dp46(8),dp46(8));scroll.addView(rows);panel.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
  LinearLayout footer=new LinearLayout(this);panel.addView(footer);Button clear=roundedButton();clear.setText("Clear");clear.setContentDescription("Clear current journey");footer.addView(clear,new LinearLayout.LayoutParams(0,-2,1));clear.setOnClickListener(v->{dialog.dismiss();confirmJourneyChange(()->{clearActiveJourney();showChart();});});
  ArrayList<UnifiedLeg> legs=new ArrayList<>(),alternatives=new ArrayList<>();final String[] connectionSummary={""};final String[] initialStart=start,initialDestination=destination;Set<String> marks=new HashSet<>(getPreferences(0).getStringSet("departureMarks",Collections.emptySet()));JSONArray saved=chart();Set<String> expanded=new HashSet<>();final UnifiedLeg[] last={null};
  Runnable render=()->{journeySubtitle.setText(currentJourneySubtitle());rows.removeAllViews();addEndpointBookmark(rows,start,true,dialog);ArrayList<UnifiedLeg> display=new ArrayList<>(legs);display.addAll(alternatives);for(int i=0;i<display.size();i++){UnifiedLeg leg=display.get(i);boolean alternative=i>=legs.size();if(i==legs.size()){if(!connectionSummary[0].isEmpty())rows.addView(boardLabel(connectionSummary[0],0xffe6dda3,14));addEndpointBookmark(rows,destination,false,dialog);rows.addView(boardLabel("OTHER BOOKMARKS",0xffaaaaaa,14));}JSONObject j=leg.data;String key=j.optString("key");LinearLayout controls=new LinearLayout(this);controls.setGravity(Gravity.CENTER_VERTICAL);rows.addView(controls);controls.addView(boardLabel((alternative?"Bookmark":"Leg "+(i+1)+" / "+legs.size())+(j.optLong("dep",Long.MIN_VALUE)==Long.MIN_VALUE?"":" · "+LocalDate.ofEpochDay(Math.floorDiv(j.optLong("dep"),86400)).toString()),0xffaaaaaa,12),new LinearLayout.LayoutParams(0,-2,1));LinearLayout line=new LinearLayout(this);line.setGravity(Gravity.CENTER_VERTICAL);line.setBackground(supportShape(0xff50451b,0xff51545a,10));rows.addView(line);TextView label=boardLabel("",0xffe6dda3,15);label.setText(journeyLegLabel(j,expanded.contains(key)));line.addView(label,new LinearLayout.LayoutParams(0,-2,1));addResultMapIcon(line,chartBoardingStop(j),dialog,()->"All");ImageButton mark=new ImageButton(this);mark.setImageDrawable(bookmarkIcon(true));mark.setBackgroundColor(0);mark.setContentDescription("Remove bookmark");line.addView(mark,new LinearLayout.LayoutParams(dp46(48),dp46(48)));mark.setOnClickListener(v->{Set<String> m=new HashSet<>(getPreferences(0).getStringSet("departureMarks",Collections.emptySet()));m.remove(key);getPreferences(0).edit().putStringSet("departureMarks",m).apply();removeChartKey(key);dialog.dismiss();showChart();});if(alternative&&!leg.alternative.isEmpty())rows.addView(boardLabel(leg.alternative,0xffe5b52c,12));if(j.optBoolean("estimated"))rows.addView(boardLabel("Verify timetable • estimated service",0xffe5b52c,12));leg.details=new LinearLayout(this);leg.details.setOrientation(1);rows.addView(leg.details);leg.dots.clear();JSONArray path=j.optJSONArray("path");if(path!=null)for(int k=0;k<path.length();k++){JSONObject st=path.optJSONObject(k);LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);TextView dot=boardLabel("○",0xff777777,18);leg.dots.add(dot);row.addView(dot,new LinearLayout.LayoutParams(dp46(32),-2));row.addView(boardLabel(st.optString("name"),0xffdddddd,15),new LinearLayout.LayoutParams(0,-2,1));row.addView(boardLabel(clock(st.optLong("time")),0xffe6dda3,14));addResultMapIcon(row,new String[]{j.optString("feed"),st.optString("id"),st.optString("name")},dialog,()->"All");leg.details.addView(row);row.setOnClickListener(v->{openStationBoard(new String[]{j.optString("feed"),st.optString("id"),st.optString("name")},st.optLong("time"),true);});}leg.details.setVisibility(expanded.contains(key)?View.VISIBLE:View.GONE);label.setOnClickListener(v->{boolean open=leg.details.getVisibility()!=View.VISIBLE;leg.details.setVisibility(open?View.VISIBLE:View.GONE);if(open)expanded.add(key);else expanded.remove(key);label.setText(journeyLegLabel(j,open));});}if(display.isEmpty()&&start==null&&destination==null)rows.addView(boardLabel("Bookmark a departure and select its alighting stop to chart it here.",0xffdddddd,15));if(alternatives.isEmpty()){if(!connectionSummary[0].isEmpty())rows.addView(boardLabel(connectionSummary[0],0xffe6dda3,14));addEndpointBookmark(rows,destination,false,dialog);}};
  Runnable tick=new Runnable(){public void run(){if(isDestroyed())return;if(!dialog.isShowing()){if(boardExploreReturn==dialog||hiddenJourneyForBoardMap==dialog)handler.postDelayed(this,gpsForeground?10000:30000);return;}android.location.Location fix=stationGps==null?null:stationGps.fix;if(gpsForeground&&fix!=null&&fix.hasAccuracy()&&fix.getAccuracy()<=100&&android.os.SystemClock.elapsedRealtimeNanos()-fix.getElapsedRealtimeNanos()<20000000000L){double[] here={fix.getLatitude(),fix.getLongitude()};double best=1500;UnifiedLeg nearest=null;for(UnifiedLeg leg:legs){int idx=-1;double dist=1500;for(int k=0;k<leg.positions.size();k++){double[] pos=leg.positions.get(k);if(pos==null)continue;double m=metres(here,pos);if(m<dist){dist=m;idx=k;}}for(int k=0;k<leg.dots.size();k++){TextView dot=leg.dots.get(k);dot.setText(k==idx?"●":"○");dot.setTextColor(k==idx?gpsBulletColor(fix):0xff777777);}if(dist<best){best=dist;nearest=leg;}}status.setText(nearest==null?"GPS away from journey stops":String.format(Locale.ROOT,"Nearest stop • %.0f m away • GPS ±%.0f m",best,fix.getAccuracy()));if(follow.isChecked()&&nearest!=null&&nearest!=last[0]){nearest.details.setVisibility(View.VISIBLE);expanded.add(nearest.data.optString("key"));last[0]=nearest;}}handler.postDelayed(this,gpsForeground?10000:30000);}};
  final Runnable[] mapCleanup={null};final String initialChart=saved.toString();panel.getViewTreeObserver().addOnWindowFocusChangeListener(focused->{if(focused&&dialog.isShowing()&&!isDestroyed()&&activeDepartureBoards.isEmpty()&&(!initialChart.equals(chart().toString())||!marks.equals(getPreferences(0).getStringSet("departureMarks",Collections.emptySet()))||initialStart!=start||initialDestination!=destination)){dialog.dismiss();showChart();}});dialog.setContentView(panel);dialog.setOnDismissListener(v->{handler.removeCallbacks(tick);if(mapCleanup[0]!=null)mapCleanup[0].run();if(currentJourneyDialog==dialog)currentJourneyDialog=null;});dialog.show();android.view.Window window=dialog.getWindow();if(window!=null){window.addFlags(android.view.WindowManager.LayoutParams.FLAG_DIM_BEHIND);window.setDimAmount(0.60f);window.setGravity(Gravity.CENTER);android.graphics.Rect available=getWindowManager().getCurrentWindowMetrics().getBounds();android.graphics.Insets insets=getWindowManager().getCurrentWindowMetrics().getWindowInsets().getInsetsIgnoringVisibility(android.view.WindowInsets.Type.systemBars()|android.view.WindowInsets.Type.displayCutout());int width=available.width()-insets.left-insets.right;int height=available.height()-insets.top-insets.bottom;window.setLayout(Math.max(dp46(1),width-dp46(16)),Math.max(dp46(1),height-dp46(16)));}if(stationGps!=null){stationGps.enabled=true;stationGps.start();}askLocation();worker.execute(()->{LinkedHashMap<String,UnifiedLeg> charted=new LinkedHashMap<>();Set<String> remaining=new TreeSet<>(marks);
   ArrayList<JourneyConnections.Leg> candidates=new ArrayList<>();
   for(int i=0;i<saved.length();i++){JSONObject j=saved.optJSONObject(i);if(j!=null&&remaining.remove(j.optString("key"))){UnifiedLeg leg=new UnifiedLeg(j);resolveLegPositions(leg);charted.put(j.optString("key"),leg);candidates.add(connectionLeg(leg));}}
   JourneyConnections.Result validation=JourneyConnections.connect(candidates,connectionStop(initialStart),connectionStop(initialDestination));
   ArrayList<UnifiedLeg> result=new ArrayList<>(),otherBookmarks=new ArrayList<>();
   for(JourneyConnections.Leg leg:validation.connected)result.add(charted.get(leg.key));
   for(Map.Entry<String,String> rejected:validation.alternatives.entrySet()){UnifiedLeg leg=charted.get(rejected.getKey());leg.alternative=rejected.getValue();otherBookmarks.add(leg);}
   int unresolved=0;
   for(String key:remaining){JSONObject j=resolveJourneyMark(key);if(j!=null){UnifiedLeg leg=new UnifiedLeg(j);leg.alternative="Uncharted bookmark • select an alighting stop";otherBookmarks.add(leg);}else unresolved++;}
   String message=result.isEmpty()?"No connected charted legs":initialStart==null?"Start not selected • origin not checked":initialDestination==null?"Destination not selected":validation.complete?"Chart reaches destination area"+(validation.finalDistance>0?" • "+Math.round(validation.finalDistance)+" m straight-line walk":" • at destination stop"):"Journey incomplete • continue charting to destination";
   if(validation.estimated)message+=" • verify estimated timetable";
   if(unresolved>0)message+=" • "+unresolved+" bookmark(s) unavailable in current transit data";
   final String validationMessage=message;runOnUiThread(()->{if(!dialog.isShowing()||isDestroyed())return;legs.addAll(result);alternatives.addAll(otherBookmarks);connectionSummary[0]=validationMessage;if(!legs.isEmpty())expanded.add(legs.get(0).data.optString("key"));render.run();JSONArray mapLegs=new JSONArray();for(UnifiedLeg leg:legs)mapLegs.put(leg.data);if(!legs.isEmpty()||start!=null||destination!=null)buildJourneyMap(mapLegs,start,null,dialog,panel,scroll,(key,index)->{for(UnifiedLeg leg:legs){if(!leg.data.optString("key").equals(key)||index<0||index>=leg.details.getChildCount())continue;expanded.add(key);leg.details.setVisibility(View.VISIBLE);for(UnifiedLeg displayedLeg:legs)for(int k=0;k<displayedLeg.details.getChildCount();k++)displayedLeg.details.getChildAt(k).setBackgroundColor(0);View selected=leg.details.getChildAt(index);selected.setBackgroundColor(0xff50451b);scroll.post(()->{android.graphics.Rect r=new android.graphics.Rect();selected.getDrawingRect(r);rows.offsetDescendantRectToMyCoords(selected,r);scroll.smoothScrollTo(0,r.top);});break;}},mapCleanup);handler.post(tick);});});
 }
 // GPS discovery is independent of map overlays and does not modify the chart.
 void fitJourneyOnClose(){
  if(!mapReady||stationMapEngine==null||stationMap==null||start==null||destination==null)return;
  final String[] origin=start,goal=destination;final JSONArray legs=chart();
  worker.execute(()->{double[] a=coords(origin),b=coords(goal);if(a==null||b==null)return;
   ArrayList<LatLng> points=new ArrayList<>();points.add(new LatLng(a[0],a[1]));points.add(new LatLng(b[0],b[1]));
   for(int i=0;i<legs.length();i++){JSONObject leg=legs.optJSONObject(i);if(leg==null)continue;String net=leg.optString("feed");JSONArray path=leg.optJSONArray("path");LinkedHashSet<String> ids=new LinkedHashSet<>();ids.add(leg.optString("from"));ids.add(leg.optString("to"));if(path!=null)for(int j=0;j<path.length();j++){JSONObject stop=path.optJSONObject(j);if(stop!=null)ids.add(stop.optString("id"));}for(String id:ids){if(id.isEmpty())continue;double[] xy=coords(new String[]{net,id,""});if(xy!=null)points.add(new LatLng(xy[0],xy[1]));}}
   runOnUiThread(()->{if(isDestroyed()||!mapReady||start!=origin||destination!=goal||stationMap.getWidth()==0||stationMap.getHeight()==0)return;
    int pad=Math.min(dp46(48),Math.min(stationMap.getWidth(),stationMap.getHeight())/5);boolean outside=false;LatLngBounds.Builder bounds=new LatLngBounds.Builder();LatLng first=points.get(0);boolean spread=false;
    for(LatLng point:points){bounds.include(point);android.graphics.PointF screen=stationMapEngine.getProjection().toScreenLocation(point);if(screen.x<pad||screen.y<pad||screen.x>stationMap.getWidth()-pad||screen.y>stationMap.getHeight()-pad)outside=true;if(Math.abs(point.getLatitude()-first.getLatitude())+Math.abs(point.getLongitude()-first.getLongitude())>0.0001)spread=true;}
    if(stationGps!=null){stationGps.follow.setChecked(false);stationGps.refreshControl();}if(!outside)return;
    if(spread)stationMapEngine.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds.build(),pad));else stationMapEngine.animateCamera(CameraUpdateFactory.newLatLng(first));
   });
  });
 }
 // A favourite describes a whole stop board or recurring service, never a dated trip.
 static final String DEPARTURE_FAVOURITES="departureFavourites";
 ArrayList<DepartureFavourite> departureFavourites(){
  ArrayList<DepartureFavourite> result=new ArrayList<>();
  try{JSONArray values=new JSONArray(getPreferences(0).getString(DEPARTURE_FAVOURITES,"[]"));
   for(int i=0;i<values.length();i++){
    JSONObject j=values.optJSONObject(i);if(j==null)continue;
    // v0.72.00 service entries had no kind; preserve those favourites.
    String kind=j.optString("kind","service");
    DepartureFavourite item;
    if("station".equals(kind))item=DepartureFavourite.station(j.optString("feed"),j.optString("stop"),j.optString("stopName"));
    else if("service".equals(kind))item=new DepartureFavourite(j.optString("feed"),j.optString("stop"),j.optString("routeId"),j.optString("head"),j.optString("route"),j.optString("stopName"));
    else continue;
    if(item.valid()&&!result.contains(item))result.add(item);
   }
  }catch(JSONException|ClassCastException ignored){}
  return result;
 }
 void writeDepartureFavourites(List<DepartureFavourite> items){
  JSONArray values=new JSONArray();
  try{for(DepartureFavourite item:items)values.put(new JSONObject().put("kind",item.isStation()?"station":"service").put("feed",item.feed).put("stop",item.stop).put("routeId",item.routeId).put("head",item.head).put("route",item.route).put("stopName",item.stopName));}
  catch(JSONException e){throw new IllegalStateException(e);}
  getPreferences(0).edit().putString(DEPARTURE_FAVOURITES,values.toString()).apply();
 }
 void toggleDepartureFavourite(DepartureFavourite item,String stopName){
  if(!item.valid())return;
  ArrayList<DepartureFavourite> favourites=departureFavourites();
  DepartureFavourite.toggle(favourites,item.withStopName(stopName));
  writeDepartureFavourites(favourites);
 }
 android.graphics.drawable.Drawable favouriteStarIcon(boolean saved){
  return favouriteStarIcon(saved,saved?0xffe6c454:screenTitleColor());
 }
 // The home shortcut is always filled, but uses the normal plus icon colour.
 android.graphics.drawable.Drawable favouriteStarIcon(boolean saved,int color){
  return new android.graphics.drawable.Drawable(){
   final android.graphics.Paint paint=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
   @Override public void draw(android.graphics.Canvas canvas){
    android.graphics.Rect bounds=getBounds();float scale=Math.min(bounds.width(),bounds.height())/24f;
    canvas.save();canvas.translate(bounds.exactCenterX()-12*scale,bounds.exactCenterY()-12*scale);canvas.scale(scale,scale);
    android.graphics.Path star=new android.graphics.Path();
    for(int i=0;i<10;i++){double angle=-Math.PI/2+i*Math.PI/5;float radius=i%2==0?10:4.6f;float x=12+(float)Math.cos(angle)*radius,y=12+(float)Math.sin(angle)*radius;if(i==0)star.moveTo(x,y);else star.lineTo(x,y);}
    star.close();paint.setColor(color);paint.setStyle(saved?android.graphics.Paint.Style.FILL_AND_STROKE:android.graphics.Paint.Style.STROKE);paint.setStrokeJoin(android.graphics.Paint.Join.ROUND);paint.setStrokeWidth(1.6f);canvas.drawPath(star,paint);canvas.restore();
   }
   @Override public void setAlpha(int value){paint.setAlpha(value);}
   @Override public void setColorFilter(android.graphics.ColorFilter filter){paint.setColorFilter(filter);}
   @Override public int getOpacity(){return android.graphics.PixelFormat.TRANSLUCENT;}
   @Override public int getIntrinsicWidth(){return dp46(24);}
   @Override public int getIntrinsicHeight(){return dp46(24);}
  };
 }
 ImageButton favouriteStarButton(String description,Runnable action){
  ImageButton button=resultMapButton(description,action);button.setImageDrawable(favouriteStarIcon(false));return button;
 }
 void paintDepartureFavourite(ImageButton button,DepartureFavourite service){
  boolean saved=departureFavourites().contains(service);
  button.setImageDrawable(favouriteStarIcon(saved));button.setSelected(saved);
  String label=service.isStation()?
   (saved?"Remove favourite stop or station: ":"Save favourite stop or station: ")+service.boardingStop()[2]+" ("+operatorName(service.feed)+")":
   (saved?"Remove from favourite departures: ":"Add to favourite departures: ")+operatorName(service.feed)+" "+service.route+" "+service.head;
  if(!service.valid())label="Favourite unavailable";
  button.setContentDescription(label);button.setTooltipText(label);
 }
 // Stop/station stars share the service-star store and update in every
 // attached board, without changing journey roles or expanding the result.
 ImageButton addStationFavouriteIcon(LinearLayout host,String[] stop){
  if(stop==null||stop.length<3)return null;
  DepartureFavourite item=DepartureFavourite.station(stop[0],stop[1],stop[2]);
  if(!item.valid())return null;
  ImageButton button=favouriteStarButton("Save favourite stop or station",()->toggleDepartureFavourite(item,item.stopName));
  android.content.SharedPreferences prefs=getPreferences(0);
  Runnable paint=()->paintDepartureFavourite(button,item);
  android.content.SharedPreferences.OnSharedPreferenceChangeListener listener=(preferences,key)->{
   if(DEPARTURE_FAVOURITES.equals(key))paint.run();
  };
  button.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener(){
   @Override public void onViewAttachedToWindow(View v){prefs.registerOnSharedPreferenceChangeListener(listener);paint.run();}
   @Override public void onViewDetachedFromWindow(View v){prefs.unregisterOnSharedPreferenceChangeListener(listener);}
  });
  paint.run();
  host.addView(button,new LinearLayout.LayoutParams(dp46(48),dp46(48)));
  return button;
 }
 void openFavouriteDeparture(DepartureFavourite favourite){
  if(!favourite.valid()||isDestroyed()||isFinishing()||downloading||!activeDepartureBoards.isEmpty())return;
  if(!enabled(favourite.feed)){showActionProblem("Network disabled",operatorName(favourite.feed)+" must be enabled in Transit Data & Backup to open this favourite.");return;}
  departureSessionJourney=false;
  // Reuse the ordinary board for stations (including its platform grouping).
  // Service favourites alone restrict route ID/headsign/exact boarding platform.
  new UnifiedBoard(this,favourite.boardingStop(),Long.MIN_VALUE,false,false,false,"All",false,favourite).open();
  departureSessionFavourites=true;
 }
 void showFavouriteDepartureBoards(){
  if(isDestroyed()||isFinishing()||downloading||!activeDepartureBoards.isEmpty())return;
  Dialog dialog=new Dialog(this,R.style.TransitJourneyDialogTheme);
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(LinearLayout.VERTICAL);panel.setBackground(goldPanel(0xff303236,24));panel.setPadding(dp46(12),dp46(12),dp46(12),dp46(12));
  LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);panel.addView(header);
  header.addView(screenTitle("Favourites",26,R.font.caveat_bold),new LinearLayout.LayoutParams(0,-2,1));
  Button close=roundedButton();close.setText("×");close.setTextSize(24);close.setPadding(0,0,0,0);close.setMinimumWidth(0);close.setMinWidth(0);close.setContentDescription("Close Favourites");header.addView(close,new LinearLayout.LayoutParams(dp46(48),dp46(48)));close.setOnClickListener(v->dialog.dismiss());
  TextView count=boardLabel("",0xffe6dda3,14);supportAdd(panel,count,6);
  ScrollView scroll=new ScrollView(this);scroll.setVerticalScrollBarEnabled(false);scroll.setFillViewport(false);
  LinearLayout rows=new LinearLayout(this);rows.setOrientation(LinearLayout.VERTICAL);scroll.addView(rows);panel.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
  Runnable render=()->{
   ArrayList<DepartureFavourite> items=departureFavourites();rows.removeAllViews();count.setText(items.size()==1?"1 favourite board":items.size()+" favourite boards");
   if(items.isEmpty()){supportAdd(rows,boardLabel("Tap the star beside a stop, station or departure to save its board here.",0xffcccccc,15),12);return;}
   // Stable grouping keeps a whole station distinct from a service at that station.
   items.sort(Comparator.comparingInt(item->item.isStation()?0:1));
   Boolean previousStation=null;
   for(DepartureFavourite item:items){
    if(previousStation==null||previousStation!=item.isStation()){
     supportAdd(rows,boardLabel(item.isStation()?"STOPS & STATIONS":"SERVICES",0xffe6dda3,13),10);
     previousStation=item.isStation();
    }
    LinearLayout card=new LinearLayout(this);card.setGravity(Gravity.CENTER_VERTICAL);card.setPadding(dp46(10),dp46(8),dp46(4),dp46(8));card.setBackground(supportShape(0xff50451b,0xffb79842,12));supportAdd(rows,card,8);
    LinearLayout labels=new LinearLayout(this);labels.setOrientation(LinearLayout.VERTICAL);
    String routeName=operatorName(item.feed)+(item.route.isEmpty()?"":" "+item.route);
    String favouriteName=item.isStation()?item.boardingStop()[2]:routeName+" "+item.head;
    labels.addView(supportText(routeName,0xffe6c454,13,true));
    if(item.isStation()){
     labels.addView(digitalBoardLabel(item.boardingStop()[2],0xfff2e7bf,16));
     labels.addView(boardLabel("All scheduled departures · Stop "+item.stop,0xffbbbbbb,12));
    }else{
     labels.addView(digitalBoardLabel(item.head.isEmpty()?"Scheduled departures":item.head,0xfff2e7bf,16));
     labels.addView(boardLabel(item.boardingStop()[2],0xffdddddd,14));
     labels.addView(boardLabel("Stop "+item.stop,0xffbbbbbb,12));
    }
    card.addView(labels,new LinearLayout.LayoutParams(0,-2,1));
    Runnable open=()->{if(!enabled(item.feed)){showActionProblem("Network disabled",operatorName(item.feed)+" must be enabled in Transit Data & Backup.");return;}dialog.dismiss();openFavouriteDeparture(item);};
    labels.setOnClickListener(v->open.run());labels.setFocusable(true);labels.setContentDescription("Open favourite departure board: "+favouriteName+(item.isStation()?"":" from "+item.boardingStop()[2]));card.setOnClickListener(v->open.run());
    ImageButton star=favouriteStarButton("Remove favourite: "+favouriteName,()->{ArrayList<DepartureFavourite> updated=departureFavourites();updated.remove(item);writeDepartureFavourites(updated);});
    star.setImageDrawable(favouriteStarIcon(true));card.addView(star,new LinearLayout.LayoutParams(dp46(48),dp46(48)));
   }
  };
  android.content.SharedPreferences prefs=getPreferences(0);android.content.SharedPreferences.OnSharedPreferenceChangeListener listener=(preferences,key)->{if(DEPARTURE_FAVOURITES.equals(key)&&dialog.isShowing())render.run();};
  Button browse=roundedButton();browse.setText("Departure Board");browse.setOnClickListener(v->{dialog.dismiss();openNearbyBoard(false);});supportAdd(panel,browse,8);
  dialog.setContentView(panel);dialog.setOnDismissListener(v->prefs.unregisterOnSharedPreferenceChangeListener(listener));dialog.show();
  prefs.registerOnSharedPreferenceChangeListener(listener);render.run();
  Window window=dialog.getWindow();if(window!=null){window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);window.setDimAmount(.60f);window.setGravity(Gravity.CENTER);
   android.graphics.Rect bounds=getWindowManager().getCurrentWindowMetrics().getBounds();android.graphics.Insets insets=getWindowManager().getCurrentWindowMetrics().getWindowInsets().getInsetsIgnoringVisibility(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
   window.setLayout(Math.max(dp46(1),bounds.width()-insets.left-insets.right-dp46(16)),Math.max(dp46(1),bounds.height()-insets.top-insets.bottom-dp46(16)));
  }
 }
 // Home and Journey share the nearby board, but return to their own entry point.
 void openNearbyBoard(){openNearbyBoard(true);}
 void openNearbyBoard(boolean fromJourney){
  if(isDestroyed()||isFinishing()||downloading)return;
  if(!activeDepartureBoards.isEmpty())return;
  departureSessionJourney=fromJourney;departureSessionFavourites=false;
  new UnifiedBoard(this,null,Long.MIN_VALUE,fromJourney,false,false,"All",false).open();
 }
 android.location.Location motionAnchor; long motionLastFix=-1,motionLastMoving=-1;
 int gpsBulletColor(android.location.Location fix){long now=android.os.SystemClock.elapsedRealtime();if(fix==null||!fix.hasAccuracy()||fix.getAccuracy()>100||now-fix.getElapsedRealtimeNanos()/1000000L>20000)return 0xff8b2020;long stamp=fix.getElapsedRealtimeNanos();if(stamp!=motionLastFix){motionLastFix=stamp;if(motionAnchor==null)motionAnchor=fix;boolean moving=fix.hasSpeed()&&fix.getSpeed()>=0.8333f;float threshold=Math.max(10f,Math.max(fix.getAccuracy(),motionAnchor.getAccuracy()));if(fix.distanceTo(motionAnchor)>=threshold){moving=true;motionAnchor=fix;}if(moving)motionLastMoving=now;}return motionLastMoving>=0&&now-motionLastMoving<10000?0xffff4141:0xff8b2020;}
 static class BoardFilter {Dialog owner;java.util.function.BiConsumer<Integer,String[]> endpointDrop;java.util.function.IntSupplier bookmarkRole=()->BoardBookmarkMode.DEPARTURE;java.util.function.BiConsumer<Integer,String[]> endpointToggle;Runnable selectDepartureBookmark;final ArrayList<Runnable> bookmarkRows=new ArrayList<>();void refreshBookmarkRows(){for(Runnable refresh:bookmarkRows)refresh.run();}Runnable reorderBookmarks=()->{};void refreshExplorationRows(){refreshBookmarkRows();reorderBookmarks.run();}java.util.function.Consumer<Set<String>> departureKeys;final Set<String> modes=new HashSet<>(Arrays.asList("Bus","Train","Subway","Unknown transport"));final Set<String> expanded=new HashSet<>();final ArrayList<Runnable> collapseRows=new ArrayList<>();void collapseExpanded(){expanded.clear();for(Runnable collapse:collapseRows)collapse.run();} String routeId=null,routeHead="",routeQualifier="";List<String[]> routePlatforms=null;boolean favourite=false;boolean periodic=false;boolean autoBookmark=false;boolean live=false;boolean browsing=false;String query="";String direction="All";boolean only=false;boolean nearbySubway=true;boolean futureFallback=true;boolean expiredFallback=true;Departure preview;}
 String boardDirection(Departure d,double[] first){
  if(first==null)return "·";
  try(Cursor c=feed.getReadableDatabase().rawQuery("SELECT p.c,p.e FROM data s JOIN data p ON p.kind='stops' AND p.feed=s.feed AND p.a=s.b WHERE s.kind='stop_times' AND s.feed=? AND s.a=? AND CAST(s.e AS INTEGER)>CAST(? AS INTEGER) ORDER BY CAST(s.e AS INTEGER) DESC LIMIT 1",new String[]{d.feed,d.trip,d.seq})){
   if(c.moveToFirst()){double lat=Double.parseDouble(c.getString(0)),lon=Double.parseDouble(c.getString(1));double dy=lat-first[0],dx=(lon-first[1])*Math.cos(Math.toRadians((lat+first[0])/2));if(!Double.isFinite(dx)||!Double.isFinite(dy)||Math.hypot(dx,dy)<0.00027)return "·";return Math.abs(dx)>Math.abs(dy)?(dx<0?"← W":"→ E"):(dy<0?"↓ S":"↑ N");}
  }catch(Exception ignored){}return "·";
 }
 String boardNormalize(String value){return value==null?"":value.toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N}]+"," ").trim();}
 boolean boardContains(String value,String query){String normalized=boardNormalize(value);for(String word:boardNormalize(query).split(" +"))if(!normalized.contains(word))return false;return true;}
 static class BoardStop {String name,id;long time;boolean arrival;boolean canAlight=false;double[] position;String locationType;BoardStop(String n,long t,boolean a,String id){name=n;time=t;arrival=a;this.id=id;}}
 ArrayList<BoardStop> boardStops(Departure d){return boardStops(d,false);}
 ArrayList<BoardStop> boardStops(Departure d,boolean positions){ArrayList<BoardStop> result=new ArrayList<>();try(Cursor c=feed.getReadableDatabase().rawQuery("SELECT COALESCE(p.b,s.b),s.c,s.f,s.b,s.h"+(positions?",p.c,p.e,p.f":"")+" FROM data s LEFT JOIN data p ON p.kind='stops' AND p.feed=s.feed AND p.a=s.b WHERE s.kind='stop_times' AND s.feed=? AND s.a=? AND CAST(s.e AS INTEGER)>CAST(? AS INTEGER) ORDER BY CAST(s.e AS INTEGER)",new String[]{d.feed,d.trip,d.seq})){while(c.moveToNext()){long arrival=absolute(d.date,c.getString(2));boolean actual=arrival!=Long.MIN_VALUE;BoardStop stop=new BoardStop(c.getString(0),actual?arrival:absolute(d.date,c.getString(1)),actual,c.getString(3));String drop=c.getString(4);stop.canAlight=drop==null||drop.trim().isEmpty()||"0".equals(drop.trim());if(positions){
   try{double[] point={Double.parseDouble(c.getString(5)),Double.parseDouble(c.getString(6))};if(JourneyConnections.validPosition(point))stop.position=point;}catch(RuntimeException ignored){}
   stop.locationType=c.getString(7);
  }result.add(stop);}}return result;}
 boolean matchesRouteAlighting(Departure d,String qualifier){for(BoardStop st:boardStops(d))if(st.canAlight&&st.time>=d.minute&&RouteSearch.matches(st.name,qualifier))return true;return false;}
 boolean matchesBoard(Departure d,String query){if(query.isEmpty()||boardContains(d.feed+" "+d.route+" "+d.head,query))return true;for(BoardStop stop:boardStops(d))if(boardContains(stop.name,query))return true;return false;}
 // Retain matches by scheduled departure, including across board redraws.
 static class RetainedStopMatch {int index=-1;long fixNanos=Long.MIN_VALUE;}
 final LinkedHashMap<String,RetainedStopMatch> retainedBoardMatches=new LinkedHashMap<String,RetainedStopMatch>(32,.75f,true){@Override protected boolean removeEldestEntry(Map.Entry<String,RetainedStopMatch> e){return size()>256;}};
 String autoGpsMark="";
 boolean autoGpsAllowed(){return explorationBookmarks.isEmpty()&&chart().length()==0&&getPreferences(0).getString("activeJourneyId","").isEmpty();}
 void autoBookmarkGps(Departure d){if(!autoGpsAllowed()||d.estimated)return;String key=markKey(d);if(key.equals(autoGpsMark)||marked(d))return;Set<String> marks=new HashSet<>(getPreferences(0).getStringSet("departureMarks",Collections.emptySet()));if(!autoGpsMark.isEmpty())marks.remove(autoGpsMark);marks.add(key);autoGpsMark=key;getPreferences(0).edit().putStringSet("departureMarks",marks).apply();}
 // Refresh only attached GPS row controllers; never rebuild the timetable or its scroll container.
 final java.util.WeakHashMap<LinearLayout,Runnable> gpsRowTicks=new java.util.WeakHashMap<>();
 void restartGpsRow(LinearLayout details){Runnable tick=gpsRowTicks.get(details);if(tick!=null){handler.removeCallbacks(tick);handler.post(tick);}}
 void refreshVisibleGpsRows(LinearLayout body){
  for(LinearLayout details:new ArrayList<>(gpsRowTicks.keySet())){
   if(details==null||!details.isShown()||!details.hasWindowFocus())continue;
   android.view.ViewParent parent=details.getParent();while(parent!=null&&parent!=body)parent=parent.getParent();
   if(parent!=body)continue;
   Runnable tick=gpsRowTicks.get(details);if(tick!=null){handler.removeCallbacks(tick);tick.run();}
  }
 }
 void expandBoardStops(Departure d,LinearLayout details,String query,Object request,LinearLayout body,boolean browsing,boolean live,Runnable updateMark,boolean autoCandidate,BoardFilter filter){details.removeAllViews();details.addView(boardLabel("Loading stops…",0xffdddddd,14));worker.executeLatest(details,()->{if(releasingResources)return;ArrayList<BoardStop> stops=new ArrayList<>();String error=null;try{stops=boardStops(d,true);}catch(Exception e){error=e.toString();}final ArrayList<BoardStop> result=stops;final ArrayList<double[]> positions=new ArrayList<>();
 final double[] goal=d.guidePoint;
 final GuidedExploration.Suggestions hints=new GuidedExploration.Suggestions(GuidedExploration.remaining(d.guideBoarding,goal));
 if(error==null){if(d.boardingId!=null){BoardStop boarding=new BoardStop(chartName(d.feed,d.boardingId),d.minute,false,d.boardingId);boarding.position=d.guideBoarding!=null?d.guideBoarding:coords(new String[]{d.feed,d.boardingId,boarding.name});result.add(0,boarding);}
 for(int stopIndex=0;stopIndex<result.size();stopIndex++){BoardStop st=result.get(stopIndex);positions.add(st.position);if(d.direct==null&&goal!=null&&st.canAlight&&st.time!=Long.MIN_VALUE&&st.time>=d.minute){double remaining=GuidedExploration.remaining(st.position,goal);if(GuidedExploration.meaningful(hints.initial,remaining))hints.consider(stopIndex,remaining,GuidedExploration.interchange(st.name,st.locationType),st.name);}}}
 final String err=error;runOnUiThread(()->{if(isDestroyed()||body.getTag()!=request)return;details.removeAllViews();if(err!=null)details.addView(boardLabel(err,0xffffaaaa,14));else if(result.isEmpty())details.addView(boardLabel("No subsequent stops",0xffdddddd,14));else {details.addView(boardLabel(d.estimated?"Subsequent stops • arr / dep (estimated — verify timetable)":"Subsequent stops • arr / dep (scheduled)",0xffaaaaaa,12));ArrayList<TextView> dots=new ArrayList<>();ArrayList<java.util.function.Consumer<JSONObject>> stopMarkPainters=new ArrayList<>();for(int stopIndex=0;stopIndex<result.size();stopIndex++){BoardStop stop=result.get(stopIndex);final int selectedIndex=stopIndex;final boolean directHint=d.direct!=null&&BoardBookmarkMode.matches(d.directTarget,destination)&&stop.canAlight&&stop.id.equals(d.direct.id)&&stop.time==d.direct.time;final boolean suggestedHint=d.direct==null&&start!=null&&BoardBookmarkMode.matches(d.directTarget,destination)&&hints.suggested(stopIndex);final boolean hubHint=suggestedHint&&hints.hub(stopIndex);final int hintBackground=directHint?0xff503019:suggestedHint?GuidedExploration.BLUE_BACKGROUND:0x00000000;LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);row.setBackgroundColor(hintBackground);{TextView dot=boardLabel("○",0xff777777,18);row.addView(dot,new LinearLayout.LayoutParams(dp46(28),-2));dots.add(dot);}boolean match=!query.isEmpty()&&boardContains(stop.name,query);TextView name=boardLabel(stop.name,match?0xfff4cf56:0xffdddddd,14);
 if(directHint||suggestedHint){LinearLayout labels=new LinearLayout(this);labels.setOrientation(1);row.addView(labels,new LinearLayout.LayoutParams(0,-2,1));labels.addView(name,new LinearLayout.LayoutParams(-1,-2));double remaining=GuidedExploration.remaining(stop.position,goal);String hint=directHint?"Destination area":hubHint?"Potential interchange • explore departures":"Closer stop";if(Double.isFinite(remaining))hint+=" • "+remainingDistance(remaining)+" straight-line to Stop";labels.addView(boardLabel(hint,directHint?0xffffae50:GuidedExploration.BLUE,12),new LinearLayout.LayoutParams(-1,-2));}
 else row.addView(name,new LinearLayout.LayoutParams(0,-2,1));String time=stop.time==Long.MIN_VALUE?"—":(d.estimated?"~":"")+clock(stop.time)+(stop.arrival?" arr":" dep");row.addView(boardLabel(time,d.estimated?0xffffae50:0xffe6dda3,13));String[] stopItem={d.feed,stop.id,stop.name};
addResultMapIcon(row,stopItem,filter.owner,()->filter.direction);
final boolean chartable=canExploreLeg(d,stop,browsing);
Runnable explore=()->{if(chartable&&filter.selectDepartureBookmark!=null)filter.selectDepartureBookmark.run();followStop(d,stop,browsing,result,selectedIndex);};
if(filter.endpointToggle!=null){
 ImageButton endpointMark=resultMapButton("Bookmark stop",()->{
  int role=filter.bookmarkRole.getAsInt();
  if(BoardBookmarkMode.isEndpoint(role))filter.endpointToggle.accept(role,stopItem);
  else if(chartable)explore.run();
 });
 row.addView(endpointMark,new LinearLayout.LayoutParams(dp46(48),dp46(48)));
 stopMarkPainters.add(leg->{
  int role=filter.bookmarkRole.getAsInt();boolean endpointRole=BoardBookmarkMode.isEndpoint(role);
  boolean selected=chartable&&leg!=null&&stop.id.equals(leg.optString("to"))&&stop.time==leg.optLong("arr",Long.MIN_VALUE);
  endpointMark.setVisibility(endpointRole||chartable?View.VISIBLE:View.GONE);
  if(endpointRole)paintBoardBookmark(endpointMark,role,stopItem,false);
  else if(chartable){
   endpointMark.setImageDrawable(bookmarkIcon(selected,0xffe6c454));
   endpointMark.setContentDescription((selected?"Selected alighting stop: ":"Explore via ")+stop.name);
   endpointMark.setTooltipText(endpointMark.getContentDescription());
  }
  boolean saved=selected||BoardBookmarkMode.matches(stopItem,start)||BoardBookmarkMode.matches(stopItem,destination);
  row.setBackgroundColor(saved?0xff50451b:hintBackground);
 });
}
if(!stop.canAlight&&!stop.id.equals(d.boardingId))name.setText(stop.name+" • alighting unavailable / conditional");
row.addView(boardLabel(" ›",0xffe6dda3,18));row.setOnClickListener(v->explore.run());installBoardEndpointDrop(row,()->stopItem,filter.endpointDrop);details.addView(row);
}
Runnable refreshStopMarks=()->{
 JSONObject selected=marked(d)?visibleChartLeg(markKey(d)):null;
 for(java.util.function.Consumer<JSONObject> paint:stopMarkPainters)paint.accept(selected);
};
filter.bookmarkRows.add(refreshStopMarks);refreshStopMarks.run();
{String matchKey=d.feed+"|"+d.trip+"|"+d.date+"|"+d.seq+"|"+d.boardingId;RetainedStopMatch retained=retainedBoardMatches.get(matchKey);if(retained==null){retained=new RetainedStopMatch();retainedBoardMatches.put(matchKey,retained);}final RetainedStopMatch matchState=retained;TextView gpsStatus=boardLabel("Waiting for GPS position",0xffaaaaaa,12);details.addView(gpsStatus,1);Runnable tick=new Runnable(){public void run(){if(isDestroyed()||body.getTag()!=request||!body.isAttachedToWindow())return;if(!marked(d)){gpsStatus.setVisibility(View.GONE);for(TextView dot:dots){dot.setText("○");dot.setTextColor(0xff777777);}return;}gpsStatus.setVisibility(View.VISIBLE);if(!details.isShown()||!details.hasWindowFocus()){handler.postDelayed(this,gpsForeground?10000:30000);return;}int nearest=-1;double best=1500;android.location.Location fix=stationGps==null?null:stationGps.fix;boolean fresh=details.isShown()&&details.hasWindowFocus()&&gpsForeground&&fix!=null&&fix.hasAccuracy()&&fix.getAccuracy()<=100&&android.os.SystemClock.elapsedRealtimeNanos()-fix.getElapsedRealtimeNanos()<=20000000000L;if(fresh&&fix.getElapsedRealtimeNanos()>matchState.fixNanos){double[] here={fix.getLatitude(),fix.getLongitude()};for(int i=0;i<positions.size();i++){double[] pos=positions.get(i);if(pos==null)continue;double dist=metres(here,pos);if(dist<best){best=dist;nearest=i;}}if(nearest>=0){matchState.index=nearest;matchState.fixNanos=fix.getElapsedRealtimeNanos();}}nearest=matchState.index;gpsStatus.setText(nearest<0||nearest>=result.size()?"Waiting for GPS position":(fresh&&fix.getElapsedRealtimeNanos()==matchState.fixNanos?"GPS • nearest stop estimate: ":"GPS • last known stop retained: ")+result.get(nearest).name);for(int i=0;i<dots.size();i++){dots.get(i).setText(i==nearest?"●":"○");dots.get(i).setTextColor(i==nearest?gpsBulletColor(fix):0xff777777);}handler.postDelayed(this,gpsForeground?10000:30000);}};gpsRowTicks.put(details,tick);details.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener(){public void onViewAttachedToWindow(View v){gpsRowTicks.put(details,tick);restartGpsRow(details);}public void onViewDetachedFromWindow(View v){handler.removeCallbacks(tick);if(gpsRowTicks.get(details)==tick)gpsRowTicks.remove(details);}});handler.post(tick);}}});});}
 android.graphics.drawable.GradientDrawable goldPanel(int color,int radius){android.graphics.drawable.GradientDrawable g=supportShape(color,SCREEN_BORDER_COLOR,radius);g.setStroke(dp46(2),SCREEN_BORDER_COLOR);return g;}
 android.graphics.drawable.GradientDrawable supportShape(int color,int stroke,int radius){android.graphics.drawable.GradientDrawable g=new android.graphics.drawable.GradientDrawable();g.setColor(color);g.setCornerRadius(dp46(radius));if(stroke!=0)g.setStroke(dp46(1),stroke);return g;}
 TextView supportText(String value,int color,int size,boolean bold){TextView t=new TextView(this);t.setText(value);t.setTextColor(color);t.setTextSize(size);if(bold)t.setTypeface(null,android.graphics.Typeface.BOLD);return t;}
 void supportAdd(LinearLayout panel,View v,int top){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp46(top);panel.addView(v,lp);}
 Button supportButton(String label,boolean primary){Button b=new Button(this);b.setText(label);b.setAllCaps(false);b.setTextSize(16);b.setTextColor(primary?0xff171717:0xfff2e7bf);b.setMinHeight(dp46(48));b.setBackground(new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(0x33888888),supportShape(primary?0xffe5b52c:0xff30343a,primary?0:0xff51545a,12),null));return b;}
 void addHeaderIcon(LinearLayout bar,int drawable,String label,Runnable action){
  ImageButton button=new ImageButton(this);button.setImageResource(drawable);button.setScaleType(ImageView.ScaleType.CENTER_INSIDE);button.setPadding(dp46(10),dp46(10),dp46(10),dp46(10));button.setBackground(new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(0x44e5b52c),supportShape(0xff30343a,0xff51545a,16),null));button.setContentDescription(label);button.setTooltipText(label);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp46(48),dp46(48));lp.leftMargin=dp46(8);bar.addView(button,lp);button.setOnClickListener(v->action.run());
 }
 void importGtfsFromSettings(){android.content.Intent i=new android.content.Intent(android.content.Intent.ACTION_OPEN_DOCUMENT);i.setType("*/*");i.addCategory(android.content.Intent.CATEGORY_OPENABLE);startActivityForResult(i,51);}

 SoftMapTheme stationTheme;
 boolean satelliteEnabled(){return getPreferences(0).getBoolean("satelliteMap",false);}
 void applyMapAppearance(SoftMapTheme theme){
  if(!satelliteEnabled()){theme.satellite(false);return;}
  imageryWorker.executeLatest(theme,()->{boolean available=SoftMapTheme.imageryAvailable();runOnUiThread(()->{if(releasingResources||isDestroyed()||!satelliteEnabled())return;if(!available||!theme.satellite(true)){theme.satellite(false);if(theme==stationTheme&&mapHint!=null)mapHint.setText("Satellite unavailable — using Soft Material");diag("Satellite unavailable — using Soft Material");}});});
 }
 void mapAppearance(){settingsChoices("Map Appearance","Choose your preferred map style.",new String[]{(satelliteEnabled()?"":"✓ ")+"Soft Material (default)",(satelliteEnabled()?"✓ ":"")+"Satellite (experimental)"},new String[]{"Light street map.","Satellite imagery when available."},i->{getPreferences(0).edit().putBoolean("satelliteMap",i==1).apply();if(stationTheme!=null)applyMapAppearance(stationTheme);},true);}
 void softMapFrame(FrameLayout frame){frame.setBackground(supportShape(0xff15171a,0,MAP_CORNER_RADIUS_DP));frame.setClipToOutline(true);}
 // Align map captions with the tangent of the rounded map corners,
 // rather than the extreme left/right of the frame.
 void alignMapCaption(TextView caption){int inset=dp46(MAP_CORNER_RADIUS_DP);caption.setPaddingRelative(inset,caption.getPaddingTop(),inset,caption.getPaddingBottom());}
 void settingsChoices(String title,String intro,String[] labels,String[] descriptions,java.util.function.IntConsumer action,boolean back){
  Dialog dialog=new Dialog(this);dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp46(24),dp46(18),dp46(24),dp46(20));panel.setBackground(goldPanel(0xff202226,24));
  LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);panel.addView(header);
  TextView heading=supportText(title,0xffe5b52c,22,true);header.addView(heading,new LinearLayout.LayoutParams(0,-2,1));
  Button x=supportButton("×",false);x.setMinWidth(0);x.setMinimumWidth(0);x.setContentDescription("Close");header.addView(x,new LinearLayout.LayoutParams(dp46(48),dp46(48)));x.setOnClickListener(v->dialog.dismiss());
  if(!intro.isEmpty())supportAdd(panel,supportText(intro,0xffb5bac3,14,false),8);
  for(int i=0;i<labels.length;i++){final int index=i;Button b=supportButton(labels[i],false);supportAdd(panel,b,14);if(descriptions!=null&&!descriptions[i].isEmpty())supportAdd(panel,supportText(descriptions[i],0xffb5bac3,13,false),4);b.setOnClickListener(v->{dialog.dismiss();action.accept(index);});}
  if(back){Button b=supportButton("‹ Back to Settings",true);supportAdd(panel,b,20);b.setOnClickListener(v->{dialog.dismiss();openSettings();});}
  ScrollView sc=new ScrollView(this);sc.setVerticalScrollBarEnabled(false);sc.setHorizontalScrollBarEnabled(false);sc.addView(panel);dialog.setContentView(sc);dialog.show();Window w=dialog.getWindow();if(w!=null){w.setBackgroundDrawableResource(android.R.color.transparent);w.setLayout(Math.min(dp46(460),getResources().getDisplayMetrics().widthPixels-dp46(32)),WindowManager.LayoutParams.WRAP_CONTENT);}
 }
 void openSettings(){
  Dialog dialog=new Dialog(this);dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);LinearLayout panel=new LinearLayout(this);panel.setOrientation(LinearLayout.VERTICAL);panel.setPadding(dp46(24),dp46(22),dp46(24),dp46(20));panel.setBackground(goldPanel(0xff202226,24));
  ImageView emblem=new ImageView(this);emblem.setImageResource(R.drawable.ic_settings);LinearLayout.LayoutParams ep=new LinearLayout.LayoutParams(dp46(36),dp46(36));ep.gravity=Gravity.CENTER;panel.addView(emblem,ep);TextView heading=supportText("Settings",0xffe5b52c,23,true);heading.setGravity(Gravity.CENTER);supportAdd(panel,heading,8);
  TextView installed=supportText("Installed version: v"+installedVersionName(),0xffb5bac3,13,false);installed.setGravity(Gravity.CENTER);supportAdd(panel,installed,4);
  String[] labels={"Transit Data & Backup","Diagnostics","Map Appearance","Location provider"};String[] descriptions={"Download, import, manage networks, back up or restore transit data.","Inspect transit data and application status.","Choose your preferred map style.","Choose Automatic, GPS only or Network only."};Runnable[] actions={()->networkManager(),()->diagnostics(),()->mapAppearance(),()->locationSettings()};
  for(int j=0;j<labels.length;j++){final int index=j;Button item=supportButton(labels[j]+"  ›",false);supportAdd(panel,item,14);supportAdd(panel,supportText(descriptions[j],0xffb5bac3,13,false),4);item.setOnClickListener(v->{dialog.dismiss();actions[index].run();});}
  Button close=supportButton("Close",true);supportAdd(panel,close,20);close.setOnClickListener(v->dialog.dismiss());ScrollView scroll=new ScrollView(this);scroll.setVerticalScrollBarEnabled(false);scroll.setHorizontalScrollBarEnabled(false);scroll.addView(panel);dialog.setContentView(scroll);dialog.show();Window window=dialog.getWindow();if(window!=null){window.setBackgroundDrawableResource(android.R.color.transparent);window.setLayout(Math.min(dp46(460),getResources().getDisplayMetrics().widthPixels-dp46(32)),WindowManager.LayoutParams.WRAP_CONTENT);}
 }
 boolean backupFull=true,backupCompressed=false;
 void launchBackupChoice(int i){backupFull=true;backupCompressed=false;boolean restore=i==3;android.content.Intent intent=new android.content.Intent(restore?android.content.Intent.ACTION_OPEN_DOCUMENT:android.content.Intent.ACTION_CREATE_DOCUMENT);intent.setType(restore?"*/*":"application/zip");intent.addCategory(android.content.Intent.CATEGORY_OPENABLE);if(!restore)intent.putExtra(android.content.Intent.EXTRA_TITLE,"TransitExplorer_"+LocalDate.now()+".zip");startActivityForResult(intent,restore?54:53);}

 void backupOperation(android.net.Uri uri,boolean restore){
  if(downloading)return;downloading=true;final boolean full=backupFull,compressed=backupCompressed;
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp46(20),dp46(12),dp46(20),dp46(12));
  TextView stage=new TextView(this),detail=new TextView(this),percent=new TextView(this);stage.setText("Waiting for data worker…");percent.setTextColor(0xffe5b52c);percent.setTextSize(26);panel.addView(stage);panel.addView(percent);
  ProgressBar bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(1000);bar.setIndeterminate(true);bar.setProgressTintList(android.content.res.ColorStateList.valueOf(0xffe5b52c));bar.setIndeterminateTintList(android.content.res.ColorStateList.valueOf(0xffe5b52c));panel.addView(bar,new LinearLayout.LayoutParams(-1,dp46(12)));panel.addView(detail);
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle(restore?"Restoring backup":"Exporting backup").setView(panel).setNegativeButton("Cancel",null).setCancelable(false).create();dialog.show();dialog.getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
  final long begin=SystemClock.elapsedRealtime();TransitBackup.Progress progress=new TransitBackup.Progress((name,done,total,bytes,started,cancellable)->runOnUiThread(()->{if(isDestroyed())return;stage.setText(name);boolean known=total>0;double fraction=known?Math.min(.999,(double)done/total):0;bar.setIndeterminate(!known);if(known)bar.setProgress((int)(fraction*1000));percent.setText(known?String.format(Locale.ROOT,"%.1f%%",fraction*100):"Working…");double seconds=Math.max(.001,(SystemClock.elapsedRealtime()-started)/1000.0);String units=name.equals("Compressing transit rows")?" rows":" bytes";String counts=known?String.format(Locale.ROOT,"%,d / %,d%s\n",done,total,units):"";String eta=known&&done>0&&seconds>=2?String.format(Locale.ROOT," · ETA ~%.0f s",(total-done)*seconds/done):"";detail.setText(counts+String.format(Locale.ROOT,"%.2f MiB processed · %.2f MiB/s\nElapsed: %d s",bytes/1048576.0,bytes/1048576.0/seconds,(SystemClock.elapsedRealtime()-begin)/1000)+eta);dialog.getButton(-2).setEnabled(cancellable); }));
  dialog.getButton(-2).setOnClickListener(v->{if(progress.cancel()){dialog.getButton(-2).setEnabled(false);stage.setText("Cancelling…");}});
  if(!importWorker.offer(()->{String error=null;try{if(restore)TransitBackup.restore(this,uri,progress);else TransitBackup.exportData(this,uri,full,compressed,progress);}catch(Exception e){error=e.toString();if(!restore){try{android.provider.DocumentsContract.deleteDocument(getContentResolver(),uri);}catch(Exception ignored){}}}final String failure=error;runOnUiThread(()->{if(isDestroyed())return;dialog.dismiss();downloading=false;if(failure!=null)new AlertDialog.Builder(this).setTitle(progress.cancelled?"Operation cancelled":"Backup operation failed").setMessage(failure+(!restore?"\nIf an incomplete ZIP remains, delete it.":" ")).setPositiveButton("OK",null).show();else if(restore){new AlertDialog.Builder(this).setTitle("Backup restored — 100% complete").setMessage("Reload Transit Explorer to apply restored settings.").setCancelable(false).setPositiveButton("Reload",(d,w)->recreate()).show();}else new AlertDialog.Builder(this).setTitle("Backup exported — 100% complete").setPositiveButton("OK",null).show();});})){downloading=false;dialog.dismiss();workloadBusy();}
 }
 void openDonation(){
  final String email="stevecooke.c@gmail.com";
  final String btc="bc1qr5n4feh27pktff0cmu3m4n2zd70s466tsrxzk3";
  Dialog dialog=new Dialog(this);dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(LinearLayout.VERTICAL);panel.setPadding(dp46(24),dp46(22),dp46(24),dp46(20));panel.setBackground(goldPanel(0xff202226,24));
  ImageView emblem=new ImageView(this);emblem.setImageResource(R.drawable.ic_coffee);LinearLayout.LayoutParams ep=new LinearLayout.LayoutParams(dp46(42),dp46(42));ep.gravity=Gravity.CENTER;panel.addView(emblem,ep);
  TextView heading=supportText("Buy me a coffee",0xfffafafa,23,true);heading.setGravity(Gravity.CENTER);supportAdd(panel,heading,8);
  TextView intro=supportText("Help support independent development. Voluntary contributions are always appreciated.",0xffd1d5db,16,false);intro.setGravity(Gravity.CENTER);supportAdd(panel,intro,12);
  LinearLayout recipient=new LinearLayout(this);recipient.setOrientation(LinearLayout.VERTICAL);recipient.setPadding(dp46(14),dp46(14),dp46(14),dp46(14));recipient.setBackground(supportShape(0xff15171a,0xff51545a,12));supportAdd(panel,recipient,20);
  supportAdd(recipient,supportText("PAYPAL EMAIL ADDRESS",0xffe5b52c,12,true),0);TextView address=supportText(email,0xfffafafa,17,true);address.setTextIsSelectable(true);supportAdd(recipient,address,7);
  Button copy=supportButton("Copy email address",true);supportAdd(panel,copy,14);copy.setOnClickListener(v->{android.content.ClipboardManager clipboard=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);if(clipboard!=null){clipboard.setPrimaryClip(android.content.ClipData.newPlainText("PayPal email",email));copy.setText("✓ Email copied");}});
  Button paypal=supportButton("Open PayPal ↗",false);supportAdd(panel,paypal,10);paypal.setOnClickListener(v->{try{startActivity(new android.content.Intent(android.content.Intent.ACTION_VIEW,android.net.Uri.parse("https://www.paypal.com/")));}catch(android.content.ActivityNotFoundException e){showActionProblem("Cannot open website","No browser available");}});
  LinearLayout bitcoin=new LinearLayout(this);bitcoin.setOrientation(LinearLayout.VERTICAL);bitcoin.setPadding(dp46(14),dp46(14),dp46(14),dp46(14));bitcoin.setBackground(supportShape(0xff15171a,0xff51545a,12));supportAdd(panel,bitcoin,20);
  supportAdd(bitcoin,supportText("₿  BITCOIN (BTC)",0xffe5b52c,12,true),0);
  TextView btcAddress=supportText(btc,0xfffafafa,15,false);btcAddress.setTypeface(android.graphics.Typeface.MONOSPACE);btcAddress.setTextIsSelectable(true);supportAdd(bitcoin,btcAddress,8);
  supportAdd(bitcoin,supportText("Bitcoin mainnet only. Verify the address before sending.",0xffb5bac3,13,false),8);
  Button copyBtc=supportButton("Copy BTC address",true);supportAdd(panel,copyBtc,12);copyBtc.setOnClickListener(v->{android.content.ClipboardManager clipboard=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);if(clipboard!=null){clipboard.setPrimaryClip(android.content.ClipData.newPlainText("Bitcoin address",btc));copyBtc.setText("✓ BTC address copied");}});
  TextView fundraiser=supportText("GOFUNDME — PERSONAL FUNDRAISER",0xffe5b52c,12,true);fundraiser.setGravity(Gravity.CENTER);supportAdd(panel,fundraiser,20);
  TextView fundraiserMessage=supportText("Empowering Ideas Through Independent Development",0xffb5bac3,13,false);fundraiserMessage.setGravity(Gravity.CENTER);supportAdd(panel,fundraiserMessage,8);
  Button gofundme=supportButton("Support My Path Forward ↗",false);supportAdd(panel,gofundme,8);gofundme.setOnClickListener(v->{try{startActivity(new android.content.Intent(android.content.Intent.ACTION_VIEW,android.net.Uri.parse("https://gofund.me/5f748fc23")));}catch(android.content.ActivityNotFoundException e){showActionProblem("Cannot open website","No browser available");}});
  TextView note=supportText("All features remain free to use. Verify the recipient before sending a payment.",0xffb5bac3,13,false);note.setGravity(Gravity.CENTER);supportAdd(panel,note,16);
  TextView otherProjects=supportText("MY OTHER PROJECTS",0xffe5b52c,12,true);otherProjects.setGravity(Gravity.CENTER);supportAdd(panel,otherProjects,20);
  Button arkhive=supportButton("Arkhive ↗",false);supportAdd(panel,arkhive,8);arkhive.setOnClickListener(v->{try{startActivity(new android.content.Intent(android.content.Intent.ACTION_VIEW,android.net.Uri.parse("https://truthunbent.github.io/veilocity/index.html")));}catch(android.content.ActivityNotFoundException e){showActionProblem("Cannot open website","No browser available");}});
  Button close=supportButton("Close",false);supportAdd(panel,close,12);close.setOnClickListener(v->dialog.dismiss());
  ScrollView scroll=new ScrollView(this);scroll.setVerticalScrollBarEnabled(false);scroll.setHorizontalScrollBarEnabled(false);scroll.setFillViewport(false);scroll.addView(panel);dialog.setContentView(scroll);dialog.show();Window window=dialog.getWindow();if(window!=null){window.setBackgroundDrawableResource(android.R.color.transparent);window.setLayout(Math.min(dp46(460),getResources().getDisplayMetrics().widthPixels-dp46(32)),WindowManager.LayoutParams.WRAP_CONTENT);window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);WindowManager.LayoutParams attrs=window.getAttributes();attrs.dimAmount=0.65f;window.setAttributes(attrs);}
 }

 void orientWaypoint(Button button,LatLng from,LatLng to,double rotation){if(to==null){button.setRotation(0);return;}double a=Math.toRadians(from.getLatitude()),b=Math.toRadians(to.getLatitude()),dl=Math.toRadians(to.getLongitude()-from.getLongitude());double y=Math.sin(dl)*Math.cos(b),x=Math.cos(a)*Math.sin(b)-Math.sin(a)*Math.cos(b)*Math.cos(dl);button.setRotation((float)(Math.toDegrees(Math.atan2(y,x))-rotation));}
 void openStationBoard(String[] stop){openStationBoard(stop,Long.MIN_VALUE);}
 void openStationBoard(String[] stop,long incoming){openStationBoard(stop,incoming,false);}
 void openExploreBoard(String[] stop,long incoming){openStationBoard(stop,incoming,false,true);}
 void openStationBoard(String[] stop,long incoming,boolean fromJourney){openStationBoard(stop,incoming,fromJourney,false);}
 void openStationBoard(String[] stop,long incoming,boolean fromJourney,boolean browsing){openStationBoard(stop,incoming,fromJourney,browsing,false);}
 void openStationBoard(String[] stop,long incoming,boolean fromJourney,boolean browsing,boolean live){openStationBoard(stop,incoming,fromJourney,browsing,live,"All");}
 void openStationBoard(String[] stop,long incoming,boolean fromJourney,boolean browsing,boolean live,String heading){
 openStationBoard(stop,incoming,fromJourney,browsing,live,heading,false);
 }
 void openStationBoard(String[] stop,long incoming,boolean fromJourney,boolean browsing,boolean live,String heading,boolean autoBookmark){
  openStationBoard(stop,incoming,fromJourney,browsing,live,heading,autoBookmark,null);
 }
 void openStationBoard(String[] stop,long incoming,boolean fromJourney,boolean browsing,boolean live,String heading,boolean autoBookmark,JSONObject previewLeg){
  if(stop==null||isDestroyed()||isFinishing()||downloading)return;
  boolean origin=activeDepartureBoards.isEmpty()?(fromJourney||live||autoBookmark||(currentJourneyDialog!=null&&currentJourneyDialog.isShowing())):departureSessionJourney;
  if(activeDepartureBoards.isEmpty()){departureSessionJourney=origin;departureSessionFavourites=false;}
  else {Dialog parent=activeDepartureBoards.get(activeDepartureBoards.size()-1);if(parent instanceof UnifiedBoard)((UnifiedBoard)parent).pauseFollow();}
  UnifiedBoard board=new UnifiedBoard(this,stop,incoming,origin,browsing,live,heading,autoBookmark);
  if(previewLeg!=null)explorationBookmarks.add(board,previewLeg.optString("key"),previewLeg);
  try{board.open();}catch(RuntimeException e){discardExplorationBookmark(board);throw e;}
  if(previewLeg!=null)refreshExplorationBookmarks();
 }

 // The control area has its own viewport; the departure list keeps its independent weight.
 void installResizableControls(LinearLayout panel,ScrollView viewport,LinearLayout controls,String key,String lastKey,String description){
  final float[] fraction={Math.max(0f,Math.min(1f,getPreferences(0).getFloat(key,1f)))};
  final float[] last={Math.max(.05f,Math.min(1f,getPreferences(0).getFloat(lastKey,1f)))};
  final int[] maximum={0};
  TextView grip=new TextView(this);grip.setGravity(Gravity.CENTER);grip.setTextColor(0xffe5b52c);grip.setTextSize(16);grip.setText("━━━━━  ⌃");grip.setContentDescription(description+". Drag to resize or tap to collapse or restore.");
  android.graphics.drawable.GradientDrawable bg=new android.graphics.drawable.GradientDrawable();bg.setColor(0xff25282c);bg.setCornerRadius(dp46(10));grip.setBackground(bg);panel.addView(grip,new LinearLayout.LayoutParams(-1,dp46(36)));
  Runnable apply=()->{int h=Math.round(maximum[0]*fraction[0]);android.view.ViewGroup.LayoutParams lp=viewport.getLayoutParams();if(lp.height!=h){lp.height=h;viewport.setLayoutParams(lp);}viewport.setVisibility(h==0?View.GONE:View.VISIBLE);grip.setText(fraction[0]==0?"━━━━━  ⌄":"━━━━━  ⌃");};
  Runnable persist=()->getPreferences(0).edit().putFloat(key,fraction[0]).putFloat(lastKey,last[0]).apply();
  Runnable toggle=()->{if(fraction[0]>0){last[0]=fraction[0];fraction[0]=0;}else fraction[0]=last[0];apply.run();persist.run();};
  panel.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->{int width=panel.getWidth()-panel.getPaddingLeft()-panel.getPaddingRight();if(width<=0)return;controls.measure(View.MeasureSpec.makeMeasureSpec(width,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(0,View.MeasureSpec.UNSPECIFIED));int fixed=panel.getPaddingTop()+panel.getPaddingBottom()+dp46(36)+dp46(100);for(int i=0;i<panel.getChildCount();i++){View child=panel.getChildAt(i);if(child.getVisibility()==View.GONE||child==viewport||child==grip||child instanceof ScrollView||child instanceof ListView)continue;fixed+=child.getMeasuredHeight();}int cap=Math.max(key.equals("plannerControlsFraction")?0:dp46(48),panel.getHeight()-fixed);int m=Math.min(controls.getMeasuredHeight(),cap);if(m!=maximum[0]){maximum[0]=m;apply.run();}});
  grip.setOnClickListener(v->toggle.run());
  GestureDetector detector=new GestureDetector(this,new GestureDetector.SimpleOnGestureListener(){public boolean onDown(MotionEvent e){return true;}public boolean onSingleTapConfirmed(MotionEvent e){grip.performClick();return true;}public boolean onDoubleTap(MotionEvent e){toggle.run();return true;}});
  final float[] down={0,0};final boolean[] dragging={false};int slop=ViewConfiguration.get(this).getScaledTouchSlop();
  grip.setOnTouchListener((v,e)->{switch(e.getActionMasked()){case MotionEvent.ACTION_DOWN:down[0]=e.getRawY();down[1]=fraction[0];dragging[0]=false;detector.onTouchEvent(e);return true;case MotionEvent.ACTION_MOVE:float delta=e.getRawY()-down[0];if(!dragging[0]&&Math.abs(delta)>slop){dragging[0]=true;MotionEvent cancel=MotionEvent.obtain(e);cancel.setAction(MotionEvent.ACTION_CANCEL);detector.onTouchEvent(cancel);cancel.recycle();}if(dragging[0]&&maximum[0]>0){fraction[0]=Math.max(0f,Math.min(1f,down[1]+delta/maximum[0]));apply.run();}else detector.onTouchEvent(e);return true;case MotionEvent.ACTION_UP:case MotionEvent.ACTION_CANCEL:if(dragging[0]){if(fraction[0]>.02f)last[0]=fraction[0];else{fraction[0]=0;if(down[1]>.02f)last[0]=down[1];}apply.run();persist.run();}else detector.onTouchEvent(e);return true;default:return true;}});
 }
 LocalDate lastServiceDate(String network){try(Cursor c=feed.getReadableDatabase().rawQuery("SELECT max(CASE WHEN kind='calendar' THEN c ELSE b END) FROM data WHERE feed=? AND (kind='calendar' OR (kind='calendar_dates' AND c='1'))",new String[]{network})){if(c.moveToFirst()&&!c.isNull(0))return LocalDate.parse(c.getString(0),java.time.format.DateTimeFormatter.BASIC_ISO_DATE);}return null;}
 LocalDate firstServiceDate(String network){try(Cursor c=feed.getReadableDatabase().rawQuery("SELECT min(b) FROM data WHERE feed=? AND (kind='calendar' OR (kind='calendar_dates' AND c='1'))",new String[]{network})){if(c.moveToFirst()&&!c.isNull(0))return LocalDate.parse(c.getString(0),java.time.format.DateTimeFormatter.BASIC_ISO_DATE);}return null;}
 float boardScale(){return Math.max(.75f,Math.min(1.6f,getPreferences(0).getFloat("departureBoardScale",1f)));}
 class ScalingBoardScroll extends ScrollView {
  final java.util.WeakHashMap<TextView,Float> original=new java.util.WeakHashMap<>();
  final ScaleGestureDetector detector; boolean multi=false; float scale=boardScale(); final TextView header; boolean departureHeader;
  ScalingBoardScroll(TextView h){this(h,true);}
  ScalingBoardScroll(TextView h,boolean departureHeader){super(MainActivity.this);header=h;this.departureHeader=departureHeader;detector=new ScaleGestureDetector(MainActivity.this,new ScaleGestureDetector.SimpleOnScaleGestureListener(){@Override public boolean onScale(ScaleGestureDetector d){setBoardScale(scale*d.getScaleFactor());return true;}});detector.setQuickScaleEnabled(false);getViewTreeObserver().addOnGlobalLayoutListener(()->{scale=boardScale();applySizes();});}
  void setDepartureHeader(boolean active){departureHeader=active;if(active)applySizes();}
  void setBoardScale(float value){scale=Math.max(.75f,Math.min(1.6f,value));getPreferences(0).edit().putFloat("departureBoardScale",scale).apply();applySizes();requestLayout();}
  void resizeText(View v){if(v instanceof TextView){TextView t=(TextView)v;Float base=original.get(t);if(base==null){base=t.getTextSize();original.put(t,base);}float px=base*scale;if(Math.abs(t.getTextSize()-px)>.1f)t.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX,px);}if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++)resizeText(g.getChildAt(i));}}
  void applySizes(){resizeText(header);if(getChildCount()>0)resizeText(getChildAt(0));String label=compactDepartureBoard(header.getWidth())?"TIME / ROUTE / DIRECTION  •  DESTINATION BELOW":"TIME          ROUTE          DIR       DESTINATION";if(departureHeader&&!label.contentEquals(header.getText()))header.setText(label);}
  @Override public boolean dispatchTouchEvent(MotionEvent e){int action=e.getActionMasked();if(action==MotionEvent.ACTION_DOWN)multi=false;if(e.getPointerCount()>1&&!multi){multi=true;MotionEvent cancel=MotionEvent.obtain(e);cancel.setAction(MotionEvent.ACTION_CANCEL);super.dispatchTouchEvent(cancel);cancel.recycle();}detector.onTouchEvent(e);if(multi){if(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_CANCEL)multi=false;return true;}return super.dispatchTouchEvent(e);}
 }
 boolean compactDepartureBoard(int width){return width<dp46(540)||boardScale()>1.02f||getResources().getConfiguration().fontScale>1.25f;}

 CharSequence digitalText(CharSequence value){android.text.SpannableString out=new android.text.SpannableString(value);String keys="ABCDEFGHIJKLMNOPQRSTUVWXYZ←→↑↓@0123456789";String[] glyphs={"01110/10001/10001/11111/10001/10001/10001","11110/10001/10001/11110/10001/10001/11110","01111/10000/10000/10000/10000/10000/01111","11110/10001/10001/10001/10001/10001/11110","11111/10000/10000/11110/10000/10000/11111","11111/10000/10000/11110/10000/10000/10000","01110/10001/10000/10111/10001/10001/01110","10001/10001/10001/11111/10001/10001/10001","111/010/010/010/010/010/111","00111/00010/00010/00010/10010/10010/01100","10001/10010/10100/11000/10100/10010/10001","10000/10000/10000/10000/10000/10000/11111","10001/11011/10101/10101/10001/10001/10001","10001/11001/10101/10011/10001/10001/10001","01110/10001/10001/10001/10001/10001/01110","11110/10001/10001/11110/10000/10000/10000","01110/10001/10001/10001/10101/10010/01101","11110/10001/10001/11110/10100/10010/10001","01111/10000/10000/01110/00001/00001/11110","11111/00100/00100/00100/00100/00100/00100","10001/10001/10001/10001/10001/10001/01110","10001/10001/10001/10001/10001/01010/00100","10001/10001/10001/10101/10101/11011/10001","10001/10001/01010/00100/01010/10001/10001","10001/10001/01010/00100/00100/00100/00100","11111/00001/00010/00100/01000/10000/11111","00000/00100/01000/11111/01000/00100/00000","00000/00100/00010/11111/00010/00100/00000","00100/01110/10101/00100/00100/00100/00100","00100/00100/00100/00100/10101/01110/00100","0111110/1000001/1011101/1010101/1011110/1000000/0111110","01110/10001/10011/10101/11001/10001/01110","00100/01100/00100/00100/00100/00100/01110","01110/10001/00001/00010/00100/01000/11111","11110/00001/00001/01110/00001/00001/11110","00010/00110/01010/10010/11111/00010/00010","11111/10000/10000/11110/00001/00001/11110","01110/10000/10000/11110/10001/10001/01110","11111/00001/00010/00100/01000/01000/01000","01110/10001/10001/01110/10001/10001/01110","01110/10001/10001/01111/00001/00001/01110"};for(int i=0;i<value.length();i++){int k=keys.indexOf(Character.toUpperCase(value.charAt(i)));if(k<0)continue;final String[] rows=glyphs[k].split("/");out.setSpan(new android.text.style.ReplacementSpan(){public int getSize(android.graphics.Paint p,CharSequence t,int a,int b,android.graphics.Paint.FontMetricsInt fm){return (int)Math.ceil(p.getTextSize()/8f*(rows[0].length()+1));}public void draw(android.graphics.Canvas c,CharSequence t,int a,int b,float x,int top,int y,int bottom,android.graphics.Paint p){float step=p.getTextSize()/8f;android.graphics.Paint q=new android.graphics.Paint(p);q.setAntiAlias(true);q.setStyle(android.graphics.Paint.Style.FILL);for(int r=0;r<7;r++)for(int col=0;col<rows[r].length();col++)if(rows[r].charAt(col)=='1')c.drawCircle(x+(col+.5f)*step,y-(6.5f-r)*step,step*.34f,q);}},i,i+1,android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);}return out;}
 TextView digitalBoardLabel(String value,int color,int size){TextView v=boardLabel(value,color,size);v.setText(digitalText(value));return v;}
 TextView boardExpansionButton(String content){TextView plus=boardLabel("+",0xffe6dda3,22);plus.setGravity(Gravity.CENTER);plus.setMinimumHeight(dp46(48));setBoardExpansion(plus,false,content);return plus;}
 void setBoardExpansion(TextView plus,boolean open,String content){plus.setText(open?"−":"+");plus.setContentDescription((open?"Collapse ":"Expand ")+content);}
 LinearLayout.LayoutParams departureGlyphLayout(View mode,boolean compact){
  int size=dp46(BoardControlLayout.departureGlyphDp(compact)),inset=dp46(BoardControlLayout.departureGlyphInsetDp(compact));
  mode.setPadding(inset,0,inset,0);
  return new LinearLayout.LayoutParams(BoardControlLayout.departureGlyphColumnPx(size,inset),size);
 }
 LinearLayout installResponsiveDepartureRow(LinearLayout entry,LinearLayout line,TextView plus,TextView time,View mode,TextView route,TextView compass,TextView head,View map,View bookmark,View favourite){
  LinearLayout destinationRow=new LinearLayout(this);destinationRow.setOrientation(LinearLayout.HORIZONTAL);destinationRow.setGravity(Gravity.CENTER_VERTICAL);destinationRow.setPadding(dp46(12),0,0,dp46(8));destinationRow.setVisibility(View.GONE);entry.addView(destinationRow,1,new LinearLayout.LayoutParams(-1,-2));
  final boolean[] compact={false};
  Runnable reflow=()->{int width=entry.getWidth();if(width<=0)return;boolean narrow=compactDepartureBoard(width);if(narrow==compact[0])return;compact[0]=narrow;for(View item:new View[]{head,map,bookmark,favourite}){line.removeView(item);destinationRow.removeView(item);}
   if(narrow){destinationRow.addView(head,new LinearLayout.LayoutParams(0,-2,1));destinationRow.addView(map,new LinearLayout.LayoutParams(dp46(44),dp46(48)));destinationRow.addView(favourite,new LinearLayout.LayoutParams(dp46(44),dp46(48)));destinationRow.addView(bookmark,new LinearLayout.LayoutParams(dp46(44),dp46(48)));destinationRow.setVisibility(View.VISIBLE);plus.setLayoutParams(new LinearLayout.LayoutParams(dp46(36),-2));plus.setMinimumHeight(dp46(48));time.setLayoutParams(new LinearLayout.LayoutParams(-2,-2));mode.setLayoutParams(departureGlyphLayout(mode,true));route.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));compass.setLayoutParams(new LinearLayout.LayoutParams(dp46(38),-2));map.setLayoutParams(new LinearLayout.LayoutParams(dp46(44),dp46(48)));map.setPadding(dp46(10),dp46(10),dp46(10),dp46(10));bookmark.setLayoutParams(new LinearLayout.LayoutParams(dp46(44),dp46(48)));bookmark.setPadding(dp46(10),dp46(10),dp46(10),dp46(10));favourite.setPadding(dp46(10),dp46(10),dp46(10),dp46(10));}
   else{destinationRow.setVisibility(View.GONE);line.addView(head,new LinearLayout.LayoutParams(0,-2,1));line.addView(map,new LinearLayout.LayoutParams(dp46(48),dp46(48)));line.addView(favourite,new LinearLayout.LayoutParams(dp46(48),dp46(48)));line.addView(bookmark,new LinearLayout.LayoutParams(dp46(48),dp46(48)));plus.setLayoutParams(new LinearLayout.LayoutParams(dp46(40),dp46(48)));time.setLayoutParams(new LinearLayout.LayoutParams(dp46(70),-2));mode.setLayoutParams(departureGlyphLayout(mode,false));route.setLayoutParams(new LinearLayout.LayoutParams(dp46(108),-2));compass.setLayoutParams(new LinearLayout.LayoutParams(dp46(44),-2));map.setLayoutParams(new LinearLayout.LayoutParams(dp46(48),dp46(48)));map.setPadding(dp46(12),dp46(12),dp46(12),dp46(12));bookmark.setLayoutParams(new LinearLayout.LayoutParams(dp46(48),dp46(48)));bookmark.setPadding(dp46(12),dp46(12),dp46(12),dp46(12));favourite.setPadding(dp46(12),dp46(12),dp46(12),dp46(12));}
  };entry.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,orr,ob)->{entry.post(reflow);});entry.post(reflow);return destinationRow;
 }
 void explorerDepartures(String[] stop,LinearLayout body){explorerDepartures(stop,body,LocalDateTime.now(ZoneId.of("America/Toronto")).withSecond(0).withNano(0),7200);}
 void explorerDepartures(String[] stop,LinearLayout body,LocalDateTime now,int duration){explorerDepartures(stop,body,now,duration,new BoardFilter());}
 void explorerDepartures(String[] stop,LinearLayout body,LocalDateTime now,int duration,BoardFilter filter){final boolean periodic=filter.periodic;filter.periodic=false;final String[] guideDestination=filter.browsing?null:destination;final boolean guideEnabled=start!=null&&guideDestination!=null;ScrollView ancestor=null;for(ViewParent p=body.getParent();p!=null;p=p.getParent())if(p instanceof ScrollView){ancestor=(ScrollView)p;break;}final ScrollView viewport=ancestor;final int oldScroll=viewport==null?0:viewport.getScrollY();filter.preview=null;filter.reorderBookmarks=()->{};final String query=filter.query;final String routeId=filter.routeId,routeHead=filter.routeHead,routeQualifier=filter.routeQualifier;final boolean favouriteBoard=filter.favourite;final List<String[]> routePlatforms=filter.routePlatforms==null?null:new ArrayList<>(filter.routePlatforms);final boolean only=filter.only;final boolean nearbySubway=filter.nearbySubway;final boolean futureFallback=filter.futureFallback;final boolean expiredFallback=filter.expiredFallback;final String direction=filter.direction;final Set<String> modes=new HashSet<>(filter.modes);final Object request=new Object();body.setTag(request);if(!periodic){body.removeAllViews();filter.collapseRows.clear();filter.bookmarkRows.clear();}TextView text=new TextView(this);text.setPadding(12,8,12,12);text.setTextColor(0xffdddddd);text.setText("Loading scheduled departures…");if(!periodic)body.addView(text);worker.executeLatest(body,()->{if(releasingResources)return;ArrayList<Departure> rows=new ArrayList<>();String error=null;String summary="";try{long earliest=now.toLocalDate().toEpochDay()*86400+now.toLocalTime().toSecondOfDay();HashSet<String> seen=new HashSet<>();ArrayList<String[]> grouped=routePlatforms==null?boardPlatforms(stop):new ArrayList<>(routePlatforms);HashSet<String> basePlatforms=new HashSet<>();for(String[] x:grouped)basePlatforms.add(x[0]+"|"+x[1]);HashSet<String> stationChildren=new HashSet<>();for(String[] child:routePlatforms==null?feed.stationChildStops(stop[0],stop[1],null):Collections.<String[]>emptyList()){String childKey=child[0]+"|"+child[1];stationChildren.add(childKey);if(basePlatforms.add(childKey))grouped.add(child);}double[] center=coords(stop);if(routePlatforms==null&&nearbySubway&&center!=null){double dy=500.0/110000,dx=dy/Math.max(.1,Math.cos(Math.toRadians(center[0])));HashSet<String> keys=new HashSet<>(basePlatforms);try(Cursor nearby=feed.stops(center[0]-dy,center[0]+dy,center[1]-dx,center[1]+dx)){while(nearby.moveToNext()){String n=nearby.getString(0),id=nearby.getString(1);if(!enabled(n)||keys.contains(n+"|"+id))continue;try{double[] point={Double.parseDouble(nearby.getString(3)),Double.parseDouble(nearby.getString(4))};if(metres(center,point)<=500&&n.equals("TTC")){grouped.add(new String[]{n,id,nearby.getString(2)});keys.add(n+"|"+id);}}catch(NumberFormatException ignored){}}}}Map<String,LocalDate> starts=new HashMap<>(),ends=new HashMap<>();TreeSet<String> warnings=new TreeSet<>();for(String[] platform:grouped){diag("EXPLORER PLATFORM "+stopKey(platform));if(!enabled(platform[0])||platform[0].equals("PDF"))continue;for(int offset=-1;offset<=1;offset++){LocalDate date=now.toLocalDate().plusDays(offset);LocalDate first=starts.get(platform[0]);if(!starts.containsKey(platform[0])){first=firstServiceDate(platform[0]);starts.put(platform[0],first);}LocalDate serviceDate=date;boolean estimated=first!=null&&date.isBefore(first);if(estimated){if(offset>=0&&(offset==0||now.plusSeconds(duration).toLocalDate().isAfter(now.toLocalDate())))warnings.add(platform[0]+" timetable starts "+first);if(!futureFallback)continue;serviceDate=first.plusDays(Math.floorMod(date.getDayOfWeek().getValue()-first.getDayOfWeek().getValue(),7));}if(!ends.containsKey(platform[0]))ends.put(platform[0],lastServiceDate(platform[0]));LocalDate last=ends.get(platform[0]);if(last!=null&&date.isAfter(last)){estimated=true;if(offset>=0&&(offset==0||now.plusSeconds(duration).toLocalDate().isAfter(now.toLocalDate())))warnings.add(platform[0]+" timetable expired "+last+(expiredFallback?" (estimates enabled)":" (estimates disabled)"));if(!expiredFallback)continue;serviceDate=last.minusDays(Math.floorMod(last.getDayOfWeek().getValue()-date.getDayOfWeek().getValue(),7));}if(first!=null&&serviceDate.isBefore(first)||last!=null&&serviceDate.isAfter(last))continue;String day=serviceDate.format(java.time.format.DateTimeFormatter.BASIC_ISO_DATE);try(Cursor c=feed.getReadableDatabase().rawQuery("SELECT s.a,s.e,s.c,r.b,t.e,r.e,t.b FROM data s JOIN data t ON t.kind='trips' AND t.feed=s.feed AND t.a=s.a LEFT JOIN data r ON r.kind='routes' AND r.feed=t.feed AND r.a=t.b WHERE s.kind='stop_times' AND s.feed=? AND s.b=? AND COALESCE(s.g,'')<>'1' AND EXISTS (SELECT 1 FROM data u WHERE u.kind='stop_times' AND u.feed=s.feed AND u.a=s.a AND CAST(u.e AS INTEGER)>CAST(s.e AS INTEGER) AND u.b<>s.b AND COALESCE(u.h,'')<>'1') AND "+feed.active(day,serviceDate.getDayOfWeek().getValue())+(routeId==null?"":" AND t.b=? AND COALESCE(t.e,'')=?"+(favouriteBoard?"":" AND COALESCE(TRIM(s.g),'') IN ('','0')")),routeId==null?new String[]{platform[0],platform[1]}:new String[]{platform[0],platform[1],routeId,routeHead})){while(c.moveToNext()){Departure d=new Departure(c.getString(0),c.getString(1),c.getString(2),c.getString(3),c.getString(4),platform[0],date);d.estimated=estimated;d.boardingId=platform[1];d.type=c.getString(5);d.routeId=c.getString(6);boolean isSubway=modeName(d.type,d.feed,d.route).equals("Subway");boolean own=(platform[0].equals(stop[0])&&platform[1].equals(stop[1]))||stationChildren.contains(platform[0]+"|"+platform[1]);boolean base=basePlatforms.contains(platform[0]+"|"+platform[1]);if(!base&&!isSubway)continue;if(routePlatforms==null&&isSubway&&!own&&!(stop[0].equals(platform[0])&&hub(stop[2])&&sameHub(stop[2],platform[2]))&&(!nearbySubway||metres(center,coords(platform))>500))continue;if(d.minute>=earliest&&d.minute<earliest+duration&&seen.add(d.feed+"|"+d.trip+"|"+d.minute))rows.add(d);}}}}rows.sort(Comparator.comparingLong(d->d.minute));final int selectedModes=BoardTransportMode.selectedMask(modes);rows.removeIf(d->!BoardTransportMode.matches(selectedModes,BoardTransportMode.routeBit(d.type,d.feed,d.route))||(only&&!marked(d))||!matchesBoard(d,query)||(routeId!=null&&!routeQualifier.isEmpty()&&!matchesRouteAlighting(d,routeQualifier)));HashMap<String,double[]> boardingPositions=new HashMap<>();HashMap<String,String> directionCache=new HashMap<>();for(Departure d:rows){String platformKey=d.feed+"|"+d.boardingId;if(!boardingPositions.containsKey(platformKey))boardingPositions.put(platformKey,coords(new String[]{d.feed,d.boardingId,""}));double[] boarding=boardingPositions.get(platformKey);String k=d.feed+"|"+d.trip+"|"+d.seq+"|"+d.boardingId;d.compass=directionCache.computeIfAbsent(k,ignored->boardDirection(d,boarding));}rows.removeIf(d->!direction.equals("All")&&!direction.equals(d.compass));TreeMap<String,Integer> departureCounts=new TreeMap<>(),visiblePlatforms=new TreeMap<>();HashSet<String> platformKeys=new HashSet<>();for(Departure d:rows){departureCounts.merge(d.feed,1,Integer::sum);if(platformKeys.add(d.feed+"|"+d.boardingId))visiblePlatforms.merge(d.feed,1,Integer::sum);}summary="Matching platforms: "+visiblePlatforms+" • Departures: "+departureCounts+(warnings.isEmpty()?"":"\n"+String.join("; ",warnings)+" • ~ times are estimates, not confirmed for selected date");if(!enabled("TTC"))summary+=" • TTC disabled";else if(feed.count("TTC")==0)summary+=" • TTC not imported";diag("EXPLORER "+stopKey(stop)+" "+now+" "+summary);String[] target=guideDestination;if(target!=null){Map<String,Double> targetStops=destinationStopDistances(target);double[] goal=guideEnabled?directTargetPoint:null;for(Departure d:rows){double[] boarding=boardingPositions.get(d.feed+"|"+d.boardingId);d.direct=directStop(d,targetStops,target,goal,boarding);d.directTarget=target;}}}catch(Exception e){error=e.toString();}final String err=error, boardSummary=summary;runOnUiThread(()->{if(isDestroyed()||body.getTag()!=request)return;body.removeAllViews();filter.collapseRows.clear();filter.bookmarkRows.clear();if(!boardSummary.isEmpty())body.addView(boardLabel(boardSummary,0xffcccccc,12));if(err!=null)body.addView(boardLabel(err,0xffffaaaa,14));if(rows.isEmpty()&&err==null)body.addView(boardLabel("No scheduled departures match the selected filters or time window",0xffffffff,16));if(filter.autoBookmark){filter.autoBookmark=false;Departure next=null;for(Departure candidate:rows){if(!candidate.estimated&&stop[0].equals(candidate.feed)&&stop[1].equals(candidate.boardingId)&&(next==null||candidate.minute<next.minute))next=candidate;}if(next!=null&&!marked(next))toggleMark(next);}if(filter.departureKeys!=null){Set<String> renderedKeys=new HashSet<>();for(Departure departure:rows)renderedKeys.add(markKey(departure));filter.departureKeys.accept(renderedKeys);}final ArrayList<LinearLayout> orderedEntries=new ArrayList<>();final ArrayList<Departure> orderedDepartures=new ArrayList<>();final LinearLayout pinnedRows=new LinearLayout(this),directRows=new LinearLayout(this),guidedRows=new LinearLayout(this),otherRows=new LinearLayout(this);for(LinearLayout group:new LinearLayout[]{pinnedRows,directRows,guidedRows,otherRows}){group.setOrientation(1);body.addView(group);}final Runnable reorder=()->{if(body.getTag()!=request)return;for(LinearLayout group:new LinearLayout[]{pinnedRows,directRows,guidedRows,otherRows})group.removeAllViews();for(int i=0;i<orderedEntries.size();i++){Departure item=orderedDepartures.get(i);boolean saved=marked(item);if(only&&!saved)continue;LinearLayout group=saved?pinnedRows:item.direct!=null?directRows:guidedDeparture(item)?guidedRows:otherRows;if(group.getChildCount()==0)group.addView(boardLabel(group==pinnedRows?"BOOKMARKED DEPARTURES":group==directRows?"DIRECT TO DESTINATION":group==guidedRows?"TOWARDS DESTINATION":"OTHER DEPARTURES",group==guidedRows?GuidedExploration.BLUE:group==otherRows?0xffcccccc:0xffffae50,14));group.addView(orderedEntries.get(i));}};filter.reorderBookmarks=()->{body.removeCallbacks(reorder);body.post(reorder);};Departure autoCandidate=null;if(filter.live&&autoGpsAllowed()&&!direction.equals("All")){for(Departure candidate:rows){if(!candidate.estimated&&(autoCandidate==null||(candidate.direct!=null&&autoCandidate.direct==null)||markKey(candidate).equals(autoGpsMark)))autoCandidate=candidate;if(markKey(candidate).equals(autoGpsMark))break;}}for(Departure d:rows){if(d.direct!=null&&filter.preview==null)filter.preview=d;LinearLayout entry=new LinearLayout(this);entry.setOrientation(1);orderedEntries.add(entry);orderedDepartures.add(d);LinearLayout line=new LinearLayout(this);line.setGravity(Gravity.CENTER_VERTICAL);line.setPadding(0,10,0,10);TextView plus=boardExpansionButton("subsequent stops");line.addView(plus,new LinearLayout.LayoutParams(dp46(40),dp46(48)));TextView time=boardLabel((d.estimated?"~":"")+clock(d.minute),d.estimated?0xffffae50:0xffe6dda3,18);time.setGravity(Gravity.END|Gravity.CENTER_VERTICAL);time.setPadding(time.getPaddingLeft(),time.getPaddingTop(),0,time.getPaddingBottom());line.addView(time,new LinearLayout.LayoutParams(dp46(70),-2));View mode=transportView(d.type,d.feed,d.route);line.addView(mode,departureGlyphLayout(mode,false));TextView route=boardLabel(operatorName(d.feed)+"\n"+(d.route==null?"":d.route),0xffffffff,12);route.setBackgroundColor(0xff245c49);line.addView(route,new LinearLayout.LayoutParams(dp46(108),-2));TextView compass=digitalBoardLabel(d.compass,0xffe5b52c,14);compass.setGravity(Gravity.CENTER);compass.setContentDescription(d.compass.equals("← W")?"Mostly westbound":d.compass.equals("→ E")?"Mostly eastbound":d.compass.equals("↑ N")?"Mostly northbound":d.compass.equals("↓ S")?"Mostly southbound":"Direction unavailable");line.addView(compass,new LinearLayout.LayoutParams(dp46(44),-2));String destinationName=(d.head==null||d.head.isEmpty()?"View stops":d.head).toUpperCase(Locale.ROOT);TextView head=boardLabel(destinationName,0xffffffff,16);android.text.SpannableStringBuilder destinationText=new android.text.SpannableStringBuilder(digitalText(destinationName.replaceAll("(?<=\\d)(?=[A-Z])", " ").replaceAll("(?<=[A-Z])(?=\\d)", " ")));destinationText.setSpan(new android.text.style.ForegroundColorSpan(0xffe5b52c),0,destinationText.length(),android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);destinationText.append("  ·  ");int stopLabelStart=destinationText.length();destinationText.append(digitalText("STOP "+d.boardingId));destinationText.setSpan(new android.text.style.ForegroundColorSpan(0xffe5b52c),stopLabelStart,destinationText.length(),android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);if(d.direct!=null)destinationText.append("\nDirect to "+d.direct.name+" · "+clock(d.direct.time));
else if(guidedDeparture(d)){int hintStart=destinationText.length();destinationText.append("\nCloser stop • "+remainingDistance(d.guideRemaining)+" straight-line remaining");destinationText.setSpan(new android.text.style.ForegroundColorSpan(GuidedExploration.BLUE),hintStart,destinationText.length(),android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);destinationText.setSpan(new android.text.style.RelativeSizeSpan(.78f),hintStart,destinationText.length(),android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);}
head.setText(destinationText);line.addView(head,new LinearLayout.LayoutParams(0,-2,1));entry.addView(line);LinearLayout details=new LinearLayout(this);details.setOrientation(1);details.setPadding(dp46(24),0,dp46(8),dp46(8));details.setBackgroundColor(0xff303236);details.setVisibility(View.GONE);entry.addView(details);plus.setContentDescription("Expand subsequent stops");filter.collapseRows.add(()->{if(details.getVisibility()==View.VISIBLE){details.setVisibility(View.GONE);setBoardExpansion(plus,false,"subsequent stops");}});final boolean autoSelected=d==autoCandidate;final Runnable[] markRefresh={()->{}};View.OnClickListener toggleDeparture=v->{boolean open=details.getVisibility()!=View.VISIBLE;if(open)filter.expanded.add(markKey(d));else filter.expanded.remove(markKey(d));details.setVisibility(open?View.VISIBLE:View.GONE);setBoardExpansion(plus,open,"subsequent stops");if(open&&details.getChildCount()==0)expandBoardStops(d,details,query,request,body,filter.browsing,filter.live,markRefresh[0],autoSelected,filter);};plus.setOnClickListener(toggleDeparture);head.setOnClickListener(toggleDeparture);View divider=new View(this);divider.setBackgroundColor(0xff444444);entry.addView(divider,new LinearLayout.LayoutParams(-1,1));line.setBackgroundColor(marked(d)?0xff50451b:0xff303236);line.setOnClickListener(toggleDeparture);final String[] boardingIdentity=d.boardingId==null||d.boardingId.isEmpty()?stop:
    new String[]{d.feed,d.boardingId,null};
java.util.function.Supplier<String[]> boardingStop=()->{
 if(boardingIdentity[2]==null)boardingIdentity[2]=chartName(boardingIdentity[0],boardingIdentity[1]);
 return boardingIdentity;
};
ImageButton departureMap=resultMapButton("Show boarding stop on map",()->showResultOnMap(boardingStop.get(),filter.owner,filter.direction));
line.addView(departureMap,new LinearLayout.LayoutParams(dp46(48),dp46(48)));
ImageButton bookmark=new ImageButton(this);
bookmark.setBackground(new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(0x33ffffff),null,new android.graphics.drawable.ColorDrawable(0xffffffff)));
bookmark.setPadding(dp46(12),dp46(12),dp46(12),dp46(12));bookmark.setScaleType(ImageView.ScaleType.FIT_CENTER);
line.addView(bookmark,new LinearLayout.LayoutParams(dp46(48),dp46(48)));
DepartureFavourite serviceFavourite=new DepartureFavourite(d.feed,d.boardingId,d.routeId,d.head,d.route,"");
ImageButton favourite=favouriteStarButton("Save departure favourite",()->toggleDepartureFavourite(serviceFavourite,boardingStop.get()[2]));
line.addView(favourite,line.indexOfChild(bookmark),new LinearLayout.LayoutParams(dp46(48),dp46(48)));
favourite.setEnabled(serviceFavourite.valid());
Runnable paintFavourite=()->paintDepartureFavourite(favourite,serviceFavourite);
paintFavourite.run();
LinearLayout destinationRow=installResponsiveDepartureRow(entry,line,plus,time,mode,route,compass,head,departureMap,bookmark,favourite);
Runnable paintBookmark=()->{
 int role=filter.bookmarkRole.getAsInt();boolean saved=marked(d);
 String[] item=boardingIdentity;
 paintBoardBookmark(bookmark,role,item,saved);
 boolean endpoint=BoardBookmarkMode.isEndpoint(role)&&BoardBookmarkMode.isSaved(role,item,start,destination,false);
 entry.setBackground(guidedRowBackground(saved||endpoint?0xff50451b:d.direct!=null?0xff503019:0xff303236,guidedDeparture(d)));
 line.setBackgroundColor(android.graphics.Color.TRANSPARENT);
};
Runnable updateMark=()->{paintBookmark.run();restartGpsRow(details);};
filter.bookmarkRows.add(updateMark);
markRefresh[0]=updateMark;updateMark.run();
android.content.SharedPreferences prefs=getPreferences(0);
android.content.SharedPreferences.OnSharedPreferenceChangeListener markListener=(preferences,key)->{
 if("departureMarks".equals(key)){updateMark.run();body.removeCallbacks(reorder);body.post(reorder);}
 else if("start".equals(key)||"destination".equals(key))paintBookmark.run();
 else if(DEPARTURE_FAVOURITES.equals(key))paintFavourite.run();
};
bookmark.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener(){
 public void onViewAttachedToWindow(View v){prefs.registerOnSharedPreferenceChangeListener(markListener);updateMark.run();paintFavourite.run();}
 public void onViewDetachedFromWindow(View v){prefs.unregisterOnSharedPreferenceChangeListener(markListener);}
});
if(bookmark.isAttachedToWindow())prefs.registerOnSharedPreferenceChangeListener(markListener);
bookmark.setEnabled(true);
Runnable toggleDepartureMark=()->{
 if(markKey(d).equals(autoGpsMark))autoGpsMark="";
 toggleMark(d);
 if(!marked(d))removeChartKey(markKey(d));else if(d.direct!=null&&BoardBookmarkMode.matches(d.directTarget,destination))recordChart(d,d.direct);
 updateMark.run();body.removeCallbacks(reorder);body.post(reorder);
};
bookmark.setOnClickListener(v->{
 int role=filter.bookmarkRole.getAsInt();
 if(BoardBookmarkMode.isEndpoint(role)&&filter.endpointToggle!=null)filter.endpointToggle.accept(role,boardingStop.get());
 else if(role==BoardBookmarkMode.DEPARTURE)toggleDepartureMark.run();
});
Runnable dropMark=null;
if(filter.selectDepartureBookmark!=null){
 View.OnClickListener rowAction=v->{if(filter.bookmarkRole.getAsInt()==BoardBookmarkMode.DEPARTURE)toggleDepartureMark.run();else toggleDeparture.onClick(v);};
 line.setOnClickListener(rowAction);head.setOnClickListener(rowAction);destinationRow.setOnClickListener(rowAction);
 dropMark=()->{if(isDestroyed()||!bookmark.isAttachedToWindow())return;filter.selectDepartureBookmark.run();if(!marked(d))toggleDepartureMark.run();};
}
installBoardBookmarkDrop(line,boardingStop,filter.endpointDrop,dropMark);
installBoardBookmarkDrop(destinationRow,boardingStop,filter.endpointDrop,dropMark);
if(filter.expanded.contains(markKey(d))){toggleDeparture.onClick(plus);}}reorder.run();if(periodic&&viewport!=null&&body.isShown())viewport.post(()->{if(body.isShown())viewport.scrollTo(0,oldScroll);});});});}
 void assistedQuery(){
  if(start==null||destination==null){showActionProblem("Journey endpoints required","Choose start and destination");return;}
  if(planning||downloading)return;
  final String[] origin=stations[0]==null?start:stations[0], end=destination, pin=lastStop;
  int index=0;for(int i=0;i<8;i++)if(stations[i]!=null)index=i;final String[] from=stations[index]==null?origin:stations[index];final Departure selectedTrip=chosen[index];final Long incoming=arrival[index];
  planning=true;mapHint.setText("Testing assisted transport queries…");
  worker.execute(()->{StringBuilder report=new StringBuilder();ArrayList<Departure> matches=new ArrayList<>();try{
   report.append("Local query assistant (no AI model yet)\nOrigin: ").append(stopKey(origin)).append("\nTest boarding area: ").append(stopKey(from)).append("\n");
   double[] point=coords(end);ArrayList<String[]> ends=destinationStops(end,point);if(pin!=null){ends.clear();ends.add(new String[]{pin[0],pin[1],pin[2],"0"});}
   report.append("Destination stops: ").append(ends.size()).append("\n");for(String[] x:ends)report.append(stopKey(x)).append("\n");
   ArrayList<String[]> boarding=platforms(from);report.append("\nGrouped boarding platforms: ").append(boarding.size()).append("\n");for(String[] x:boarding)report.append(stopKey(x)).append("\n");
   if(selectedTrip!=null&&!selectedTrip.feed.equals("PDF")){report.append("\nRaw downstream stops on selected trip ").append(selectedTrip.trip).append("\n");try(Cursor c=feed.getReadableDatabase().rawQuery("SELECT u.b,p.b,u.c,u.e FROM data u LEFT JOIN data p ON p.kind='stops' AND p.feed=u.feed AND p.a=u.b WHERE u.kind='stop_times' AND u.feed=? AND u.a=? AND CAST(u.e AS INTEGER)>CAST(? AS INTEGER) ORDER BY CAST(u.e AS INTEGER)",new String[]{selectedTrip.feed,selectedTrip.trip,selectedTrip.seq})){while(c.moveToNext())report.append(c.getString(0)).append(" ").append(c.getString(1)).append(" ").append(c.getString(2)).append(" seq=").append(c.getString(3)).append("\n");}}
   ZonedDateTime now=ZonedDateTime.now(ZoneId.of("America/Toronto"));long earliest=incoming==null?now.toLocalDate().toEpochDay()*86400+now.toLocalTime().toSecondOfDay():incoming+600;
   matches=reverseFinal(from,ends,earliest,earliest+21600);report.append("\nDirect destination matches in six hours: ").append(matches.size()).append("\n");for(int i=0;i<Math.min(30,matches.size());i++){Departure d=matches.get(i);report.append(d.feed).append(" ").append(d.route).append(" ").append(clock(d.minute)).append(" → ").append(d.finish.station[2]).append(" ").append(clock(d.finish.time)).append("\n");}
   if(matches.isEmpty())report.append("No direct match. Try another interchange or use Auto Complete Journey.\n");
  }catch(Exception e){report.append("\nQuery error: ").append(e.toString());}final String result=report.toString();for(String line:result.split("\n"))diag("ASSIST "+line);runOnUiThread(()->{planning=false;if(isDestroyed())return;mapHint.setText("Assisted query test complete");TextView t=new TextView(this);t.setTextIsSelectable(true);t.setPadding(16,16,16,16);t.setText(result);ScrollView sc=new ScrollView(this);sc.setVerticalScrollBarEnabled(false);sc.setHorizontalScrollBarEnabled(false);sc.addView(t);new AlertDialog.Builder(this).setTitle("Assisted journey evidence").setView(sc).setPositiveButton("Close",null).setNeutralButton("Copy report",(d,w)->{android.content.ClipboardManager cb=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);cb.setPrimaryClip(android.content.ClipData.newPlainText("Transit query report",result));}).show();});});
 }
 void connectMapStations(){if(start==null||destination==null){showActionProblem("Journey endpoints required","Choose start and destination");return;}if(mapWaypoints.isEmpty()||stations[0]==null){suggestGeographic();return;}applyGeographicChain(stations[0],new ArrayList<>(mapWaypoints));}
 void applyGeographicChain(String[] first,List<String[]> waypoints){resetFrom(0);clearLater(0);stations[0]=first;mapWaypoints.clear();mapWaypoints.addAll(waypoints);directChain=waypoints.isEmpty();int i=1;for(String[] stop:waypoints)stations[i++]=stop;autoMode=false;int count=i+1<=4?4:i+1<=6?6:8;expanded=-1;layoutPicker.setSelection(count==4?2:count==6?3:4);buildBoards(count);solveChain(0);}
 void suggestGeographic(){if(planning||downloading)return;final String[] origin=stations[0]==null?start:stations[0],end=lastStop==null?destination:lastStop;final int token=++chainToken;final int padding=corridorKm;final ArrayList<String[]> mandatory=new ArrayList<>(mapWaypoints);planning=true;mapHint.setText("Searching transport inside map boundary…");worker.execute(()->{List<String[]> path=Collections.emptyList();String error=null;try{if(!mandatory.isEmpty()){if(origin[0].equals("ADDRESS"))throw new IllegalArgumentException("Choose first boarding stop to retain selected interchanges");path=new ArrayList<>();path.add(origin);path.addAll(mandatory);path.add(end);}else{path=StationPlanner.plan(this,origin,end,null,7,padding);if(path.isEmpty()&&padding<20){diag("GEO retry wider boundary");path=StationPlanner.plan(this,origin,end,null,7,Math.min(20,padding*2));}}}catch(Exception e){error=e.toString();}final List<String[]> result=path;final String err=error;diag("GEO suggested nodes="+result.size()+" error="+err);runOnUiThread(()->{planning=false;if(isDestroyed()||token!=chainToken)return;if(result.size()<2){mapHint.setText(err==null?"No station sequence in boundary; widen search or select pins":err);return;}applyGeographicChain(result.get(0),new ArrayList<>(result.subList(1,result.size()-1)));});});}
 static final long CHAIN_WINDOW=21600;
 ArrayList<Departure> chainLeg(String[] from,String[] to,ArrayList<String[]> ends,long earliest,long latest){
  ArrayList<Departure> result=new ArrayList<>();ArrayList<String[]> targets=platforms(to);HashSet<String> seen=new HashSet<>();LocalDate base=LocalDate.ofEpochDay(Math.floorDiv(earliest,86400));
  for(String[] platform:platforms(from)){if(!enabled(platform[0])||platform[0].equals("PDF"))continue;for(int offset=-1;offset<=1;offset++){LocalDate service=base.plusDays(offset);String day=service.format(java.time.format.DateTimeFormatter.BASIC_ISO_DATE);try(Cursor c=feed.getReadableDatabase().rawQuery("SELECT s.a,s.e,s.c,r.b,t.e FROM data s JOIN data t ON t.kind='trips' AND t.feed=s.feed AND t.a=s.a LEFT JOIN data r ON r.kind='routes' AND r.feed=t.feed AND r.a=t.b WHERE s.kind='stop_times' AND s.feed=? AND s.b=? AND "+feed.active(day,service.getDayOfWeek().getValue()),new String[]{platform[0],platform[1]})){while(c.moveToNext()){Departure d=new Departure(c.getString(0),c.getString(1),c.getString(2),c.getString(3),c.getString(4),platform[0],service);if(d.minute<earliest||d.minute>latest||!seen.add(d.feed+"|"+d.trip+"|"+d.seq+"|"+d.minute))continue;if(to==null){d.finish=finalStop(d,ends);if(d.finish!=null)result.add(d);}else{d.next=reaches(d,targets);if(d.next!=null&&d.next>=d.minute)result.add(d);}}}}}result.sort(Comparator.comparingLong(d->d.minute));return result;
 }

 // Start with destination stop occurrences, then join earlier boarding occurrences on the same trip.
 ArrayList<Departure> reverseFinal(String[] from, ArrayList<String[]> ends,long earliest,long latest){
  ArrayList<Departure> result=new ArrayList<>(); double[] origin=coords(from); if(origin==null)return result;
  Map<String,String[]> targets=new HashMap<>(); for(String[] x:ends)targets.put(x[0]+"|"+x[1],x);
  Map<String,Double> boarding=new HashMap<>();
  try(Cursor c=feed.stops(origin[0]-.012,origin[0]+.012,origin[1]-.018,origin[1]+.018)){while(c.moveToNext()){try{double m=metres(origin,new double[]{Double.parseDouble(c.getString(3)),Double.parseDouble(c.getString(4))});if(m<=800&&enabled(c.getString(0)))boarding.put(c.getString(0)+"|"+c.getString(1),m);}catch(Exception ignored){}}}
  diag("REVERSE destinationStops="+ends.size()+" boardingStops="+boarding.size()+" from="+stopKey(from));
  LocalDate base=LocalDate.ofEpochDay(Math.floorDiv(earliest,86400)); Map<String,Departure> found=new HashMap<>();
  for(String network:new String[]{"GO","TTC","YRT","DRT","UP"}){if(!enabled(network))continue;ArrayList<String> destIds=new ArrayList<>(),boardIds=new ArrayList<>();for(String[] x:ends)if(network.equals(x[0]))destIds.add(x[1]);for(String key:boarding.keySet())if(key.startsWith(network+"|"))boardIds.add(key.substring(network.length()+1));if(destIds.isEmpty()||boardIds.isEmpty())continue;
   for(int offset=-1;offset<=1;offset++){LocalDate service=base.plusDays(offset);String day=service.format(java.time.format.DateTimeFormatter.BASIC_ISO_DATE);ArrayList<String> args=new ArrayList<>();args.add(network);args.addAll(destIds);args.addAll(boardIds);
    String sql="SELECT s.a,s.e,s.c,r.b,t.e,z.b,z.c,s.b FROM data z JOIN data s ON s.kind='stop_times' AND s.feed=z.feed AND s.a=z.a AND CAST(s.e AS INTEGER)<CAST(z.e AS INTEGER) JOIN data t ON t.kind='trips' AND t.feed=s.feed AND t.a=s.a LEFT JOIN data r ON r.kind='routes' AND r.feed=t.feed AND r.a=t.b WHERE z.kind='stop_times' AND z.feed=? AND z.b IN ("+String.join(",",Collections.nCopies(destIds.size(),"?"))+") AND s.b IN ("+String.join(",",Collections.nCopies(boardIds.size(),"?"))+") AND "+feed.active(day,service.getDayOfWeek().getValue());
    try(Cursor c=feed.getReadableDatabase().rawQuery(sql,args.toArray(new String[0]))){while(c.moveToNext()){Departure d=new Departure(c.getString(0),c.getString(1),c.getString(2),c.getString(3),c.getString(4),network,service);long at=absolute(service,c.getString(6));if(d.minute<earliest||d.minute>latest||at<d.minute)continue;String[] x=targets.get(network+"|"+c.getString(5));if(x==null)continue;double distance=Double.parseDouble(x[3]);d.finish=new StopSuggestion(new String[]{x[0],x[1],x[2]},at,distance);String key=network+"|"+d.trip+"|"+d.seq+"|"+d.minute;Departure old=found.get(key);if(old==null||distance<old.finish.distance)found.put(key,d);}}
   }diag("REVERSE network="+network+" destinationStops="+destIds.size()+" boardingStops="+boardIds.size()+" cumulativeMatches="+found.size());
  }result.addAll(found.values());result.sort(Comparator.comparingLong(d->d.minute));return result;
 }
 void solveChain(int first){final int token=++chainToken;final int legs=mapWaypoints.size()+1;final String[][] path=Arrays.copyOf(stations,legs);final String[] end=destination,pin=lastStop;final Long incoming=arrival[first];final Departure prior=first>0?chosen[first-1]:null;autoMode=false;mapHint.setText("Matching complete journey…");worker.execute(()->{Departure[] answer=null;String failure=null;try{ZonedDateTime now=ZonedDateTime.now(ZoneId.of("America/Toronto"));long startTime=absolute(now.toLocalDate(),now.toLocalTime().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")));long earliest=Math.max(startTime,incoming==null?startTime:incoming);ArrayList<String[]> ends=destinationStops(end,coords(end));if(pin!=null)ends.removeIf(x->!x[0].equals(pin[0])||!x[1].equals(pin[1]));ArrayList<ArrayList<Departure>> options=new ArrayList<>();for(int k=first;k<legs;k++)options.add(null);for(int k=legs-1;k>=first;k--){ArrayList<Departure> rows=k==legs-1?reverseFinal(path[k],ends,earliest,earliest+CHAIN_WINDOW):chainLeg(path[k],path[k+1],ends,earliest,earliest+CHAIN_WINDOW);options.set(k-first,rows);diag("CHAIN leg="+(k+1)+" candidates="+rows.size()+" from="+stopKey(path[k])+" final="+(k==legs-1)+" destinationStops="+ends.size());}for(int buffer:new int[]{600}){Map<Departure,Departure> link=new IdentityHashMap<>();Map<Departure,Long> finish=new IdentityHashMap<>();for(int k=legs-1;k>=first;k--){for(Departure d:options.get(k-first)){if(k==legs-1){finish.put(d,d.finish.time);continue;}Departure best=null;for(Departure n:options.get(k+1-first)){if(n.minute<d.next+buffer||!finish.containsKey(n)||sameTrip(d,n))continue;if(best==null||finish.get(n)<finish.get(best))best=n;}if(best!=null){link.put(d,best);finish.put(d,finish.get(best));}}}Departure best=null;for(Departure d:options.get(0)){if(d.minute<earliest+(incoming==null?0:buffer)||!finish.containsKey(d)||(prior!=null&&sameTrip(prior,d)))continue;if(best==null||finish.get(d)<finish.get(best))best=d;}if(best!=null){answer=new Departure[legs];for(int k=first;k<legs;k++){answer[k]=best;best=link.get(best);}diag("CHAIN complete buffer="+buffer);break;}}if(answer==null)failure="No complete scheduled connection through selected stations within six hours. Try another interchange or destination stop.";}catch(Exception e){failure=e.toString();}final Departure[] result=answer;final String error=failure;diag("CHAIN result="+(result!=null)+" error="+error);runOnUiThread(()->{if(isDestroyed()||token!=chainToken)return;if(result==null){mapHint.setText(error);buildBoards(visible);return;}for(int k=first;k<legs;k++){chosen[k]=result[k];if(k+1<legs){arrival[k+1]=result[k].next;notes[k+1]="Reaches station area ~"+clock(result[k].next);}}mapHint.setText("Complete scheduled journey • arrival "+clock(result[legs-1].finish.time));buildBoards(visible);});});}
 boolean sameTrip(Departure a,Departure b){return a.feed.equals(b.feed)&&a.trip.equals(b.trip)&&a.date.equals(b.date);}

 @Override protected void onStart(){super.onStart();activityStarted=true;if(stationMap!=null)stationMap.onStart();for(MapView map:journeyMaps)startJourneyMap(map);} @Override protected void onResume(){super.onResume();if(stationMap!=null)stationMap.onResume();for(MapView map:journeyMaps)resumeJourneyMap(map);gpsForeground=true;syncSharedLocation();for(GpsSession g:gpsSessions)g.start();scheduleStartupGps();} @Override protected void onPause(){gpsForeground=false;syncSharedLocation();for(MapView map:journeyMaps)pauseJourneyMap(map);if(stationMap!=null)stationMap.onPause();super.onPause();} @Override protected void onStop(){activityStarted=false;for(MapView map:journeyMaps)stopJourneyMap(map);if(stationMap!=null)stationMap.onStop();super.onStop();} @Override public void onLowMemory(){super.onLowMemory();trimResourceCaches();if(stationMap!=null)stationMap.onLowMemory();for(MapView map:journeyMaps)map.onLowMemory();}
 @Override public void onTrimMemory(int level){super.onTrimMemory(level);if(level>=android.content.ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW)trimResourceCaches();}
 void trimResourceCaches(){transportGlyphCache.evictAll();buildingIcons.clear();if(feed!=null)feed.clearDerivedCaches();StationPlanner.clearCache();}
 @Override protected void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);if(stationMap!=null)stationMap.onSaveInstanceState(b);}

 boolean dark(){return true;}
 int goodColor(){return dark()?0xff91dfad:0xff126b32;}
 Button roundedButton(){Button b=new Button(this);android.graphics.drawable.GradientDrawable g=new android.graphics.drawable.GradientDrawable();g.setColor(0xff30343a);g.setStroke(dp46(1),0xff51545a);g.setCornerRadius(dp46(16));b.setBackground(new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(0x33888888),g,null));b.setTextColor(new android.content.res.ColorStateList(new int[][]{new int[]{-android.R.attr.state_enabled},new int[]{}},new int[]{0xff858585,0xfff2e7bf}));b.setAllCaps(false);LinearLayout.LayoutParams spacing=new LinearLayout.LayoutParams(-1,-2);spacing.setMargins(dp46(2),dp46(2),dp46(2),dp46(2));b.setLayoutParams(spacing);return b;}
 volatile String[] lastStop; Button lastButton; boolean autoMode=false;
 void updateLast(){if(lastButton!=null)lastButton.setText(lastStop==null?"Choose last alighting stop":"Last: "+lastStop[2]);}
 void chooseLast(){if(destination==null){showActionProblem("Destination required","Choose destination first");return;}final String[] end=destination;worker.execute(()->{ArrayList<String[]> stops=destinationStops(end,coords(end));stops.sort(Comparator.comparingDouble(x->Double.parseDouble(x[3])));runOnUiThread(()->{if(isDestroyed()||end!=destination)return;String[] labels=new String[stops.size()];for(int i=0;i<labels.length;i++){String[] x=stops.get(i);labels[i]=x[2]+" ["+x[0]+"]"+distanceLabel(Double.parseDouble(x[3]));}new AlertDialog.Builder(this).setTitle("Last alighting stop").setItems(labels,(d,i)->{lastStop=stops.get(i);diag("LAST "+stopKey(lastStop));updateLast();if(!mapWaypoints.isEmpty())connectMapStations();else{resetFrom(0);buildBoards(visible);}}).setNeutralButton("Automatic",(d,w)->{lastStop=null;updateLast();if(!mapWaypoints.isEmpty())connectMapStations();else{resetFrom(0);buildBoards(visible);}}).setNegativeButton("Cancel",null).show();});});}
 void populate(){if(planning||downloading)return;if(start==null||destination==null){showActionProblem("Journey endpoints required","Choose start and destination");return;}final String[] first=stations[0],end=lastStop==null?destination:lastStop;final int token=chainToken;diag("PLAN first="+stopKey(first)+" end="+stopKey(end));planning=true;mapHint.setText("Preparing station sequence…");worker.execute(()->{List<String[]> path=Collections.emptyList();String error=null;try{path=StationPlanner.plan(this,first==null?start:first,end,null,8);}catch(Exception e){error=e.getMessage();}diag("PLAN result size="+path.size()+" error="+error);for(String[] node:path)diag("PLAN node="+stopKey(node));final List<String[]> result=path;final String err=error;runOnUiThread(()->{planning=false;if(isDestroyed()||token!=chainToken)return;if(result.size()<2){mapHint.setText("No station sequence found");new AlertDialog.Builder(this).setTitle("No station sequence found").setMessage(err==null?"No connection in imported networks":err).setPositiveButton("OK",null).show();return;}mapHint.setText("Station sequence ready");resetFrom(0);Arrays.fill(stations,null);for(int i=0;i<result.size();i++)stations[i]=result.get(i);autoMode=true;int count=result.size()<=2?2:result.size()<=4?4:result.size()<=6?6:8;layoutPicker.setSelection(count==2?1:count==4?2:count==6?3:4);buildBoards(count);});});}
 String[] start; Button startButton; String[] destination; Button destinationButton;
 void updateStart(){startButton.setText(start==null?"Choose start address or stop":"Start: "+start[2]);}
 double[] coords(String[] x){if(x==null)return null;try{if(x[0].equals("ADDRESS"))return new double[]{Double.parseDouble(x[1].split(",")[0]),Double.parseDouble(x[1].split(",")[1])};try(Cursor c=feed.getReadableDatabase().rawQuery("SELECT c,e FROM data WHERE kind='stops' AND feed=? AND a=?",new String[]{x[0],x[1]})){if(c.moveToFirst())return new double[]{Double.parseDouble(c.getString(0)),Double.parseDouble(c.getString(1))};}}catch(Exception ignored){}return null;}
 void clearEndpointMarkersNow(){if(!mapReady)return;++mapGeneration;Style style=stationMapEngine.getStyle();if(style!=null){org.maplibre.android.style.sources.GeoJsonSource source=style.getSourceAs("journey-endpoints");if(source!=null)source.setGeoJson(org.maplibre.geojson.FeatureCollection.fromFeatures(new ArrayList<org.maplibre.geojson.Feature>()));}}

 void saveEndpoint(int i,String[] x){if(x==null)clearEndpointMarkersNow();mapWaypoints.clear();lastStop=null;updateLast();if(i==9){start=x;updateStart();}else{destination=x;updateDestination();}String key=i==9?"start":"destination";if(x==null)getPreferences(0).edit().remove(key).apply();else getPreferences(0).edit().putString(key,new JSONArray(Arrays.asList(x)).toString()).apply();clearJourney();}
 Spinner layoutPicker; boolean planning=false;
 void autoBoards(){pick(0);}
 void clearJourney(){mapWaypoints.clear();buildExplorer();}
 double metres(double[] a,double[] b){if(a==null||b==null)return Double.POSITIVE_INFINITY;float[] out=new float[1];android.location.Location.distanceBetween(a[0],a[1],b[0],b[1],out);return out[0];}
 String distanceLabel(double m){return !Double.isFinite(m)?"":m<1000?String.format(Locale.CANADA," • %.0f m",m):String.format(Locale.CANADA," • %.1f km",m/1000);}
 void useCurrentStart(AlertDialog dialog){if(stationGps==null){showActionProblem("Map unavailable","Map location is not ready");return;}stationGps.enabled=true;stationGps.start();android.location.Location fix=stationGps.fix;if(fix==null||android.os.SystemClock.elapsedRealtimeNanos()-fix.getElapsedRealtimeNanos()>20000000000L){if(checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION)!=android.content.pm.PackageManager.PERMISSION_GRANTED&&checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION)!=android.content.pm.PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{android.Manifest.permission.ACCESS_FINE_LOCATION,android.Manifest.permission.ACCESS_COARSE_LOCATION},91);stationGps.status.setText("Waiting for a fresh location. Try again shortly.");return;}dialog.dismiss();saveEndpoint(9,new String[]{"ADDRESS",fix.getLatitude()+","+fix.getLongitude(),"Current location"});}
 void manualLocation(int i){
  EditText e=new EditText(this);e.setHint("latitude, longitude");
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Enter coordinates").setView(e).setNegativeButton("Cancel",null).setPositiveButton("Use",null).create();
  dialog.setOnShowListener(v->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(button->{
   try{
    String[] coordinates=e.getText().toString().split(",",-1);
    if(coordinates.length!=2)throw new IllegalArgumentException();
    double lat=Double.parseDouble(coordinates[0].trim()),lon=Double.parseDouble(coordinates[1].trim());
    if(!Double.isFinite(lat)||!Double.isFinite(lon)||Math.abs(lat)>90||Math.abs(lon)>180)throw new IllegalArgumentException();
    saveEndpoint(i,new String[]{"ADDRESS",lat+","+lon,"Custom location: "+lat+", "+lon});
    dialog.dismiss();
   }catch(Exception ex){e.setError("Invalid coordinates");}
  }));
  dialog.show();
 }
 final ResourceExecutor addressWorker=new ResourceExecutor("transit-addressWorker",2,this::workloadBusy);
 volatile int addressToken=0; android.app.ProgressDialog addressProgress;
 void address(int i,String term){address(i,term,null);}
 void address(int i,String term,java.util.function.Consumer<ArrayList<String[]>> inlineResult){
  if(term.trim().isEmpty()){showActionProblem("Address required","Enter a place or street address first");return;}
  if(addressProgress!=null&&addressProgress.isShowing())addressProgress.dismiss();
  final int token=++addressToken;
  android.app.ProgressDialog progress=inlineResult==null?new android.app.ProgressDialog(this):null;if(progress!=null){progress.setMessage("Looking up address…");progress.setCancelable(true);progress.setOnCancelListener(d->{if(addressToken==token)addressToken++;});progress.show();}addressProgress=progress;
  addressWorker.executeLatest("address",()->{if(token!=addressToken||releasingResources)return;
   ArrayList<String[]> matches=new ArrayList<>();String lower=term.toLowerCase(Locale.ROOT);String query=term;
   boolean walmart=lower.contains("walmart")&&(lower.contains("vaughan")||lower.contains("vaughn")||lower.contains("mackenzie"));
   if(walmart)query="3600 Major Mackenzie Drive West, Vaughan, Ontario, Canada";else if(!lower.contains("ontario")&&!lower.contains("canada"))query+=", Ontario, Canada";
   try{if(android.location.Geocoder.isPresent()){
    java.util.concurrent.CompletableFuture<List<android.location.Address>> future=new java.util.concurrent.CompletableFuture<>();
    new android.location.Geocoder(this,Locale.CANADA).getFromLocationName(query,5,new android.location.Geocoder.GeocodeListener(){public void onGeocode(List<android.location.Address> results){future.complete(results);}public void onError(String error){future.completeExceptionally(new java.io.IOException(error));}});
    for(android.location.Address z:future.get(8,java.util.concurrent.TimeUnit.SECONDS)){if(!z.hasLatitude()||!z.hasLongitude())continue;String label=z.getAddressLine(0)==null?query:z.getAddressLine(0);addAddressMatch(matches,z.getLatitude(),z.getLongitude(),label);}
   }}catch(Exception ex){android.util.Log.w("TransitExplorer","Android address lookup failed: "+ex.getClass().getSimpleName());}
   if(matches.isEmpty())try{photonAddress(query,matches);if(matches.isEmpty()&&!query.equals(term))photonAddress(term+", Ontario, Canada",matches);}catch(Exception ex){android.util.Log.w("TransitExplorer","Fallback address lookup failed: "+ex.getClass().getSimpleName());}
   runOnUiThread(()->{if(isDestroyed()||isFinishing())return;if(progress!=null&&progress.isShowing())progress.dismiss();if(token!=addressToken)return;
    if(inlineResult!=null){inlineResult.accept(matches);return;}
    if(matches.isEmpty()){new AlertDialog.Builder(this).setTitle("Address not found").setMessage("Neither Android nor the online fallback returned a matching GTA location. Check your connection or try a full street address.").setNegativeButton("Cancel",null).show();return;}
    String[] labels=new String[matches.size()];for(int k=0;k<labels.length;k++)labels[k]=matches.get(k)[2];new AlertDialog.Builder(this).setTitle("Choose matching location").setItems(labels,(d,w)->{String[] result=matches.get(w);new AlertDialog.Builder(this).setTitle("Confirm location").setMessage(result[2]).setPositiveButton("Use location",(dd,ww)->saveEndpoint(i,result)).setNegativeButton("Cancel",null).show();}).setNegativeButton("Cancel",null).show();
   });
  });
 }
 void addAddressMatch(ArrayList<String[]> matches,double lat,double lon,String label){if(!Double.isFinite(lat)||!Double.isFinite(lon)||lat<42.8||lat>45.2||lon< -81.0||lon> -77.0)return;matches.add(new String[]{"ADDRESS",lat+","+lon,label});}
 void photonAddress(String query,ArrayList<String[]> matches)throws Exception{
  String url="https://photon.komoot.io/api/?limit=5&lat=43.75&lon=-79.4&bbox=-81,42.8,-77,45.2&q="+java.net.URLEncoder.encode(query,"UTF-8");
  java.net.HttpURLConnection connection=(java.net.HttpURLConnection)new java.net.URL(url).openConnection();connection.setConnectTimeout(8000);connection.setReadTimeout(8000);connection.setRequestProperty("User-Agent","TransitExplorer/0.69.26");
  try{if(connection.getResponseCode()!=200)throw new java.io.IOException("Address service HTTP "+connection.getResponseCode());java.io.ByteArrayOutputStream bytes=new java.io.ByteArrayOutputStream();try(java.io.InputStream in=connection.getInputStream()){byte[] buffer=new byte[4096];int n;while((n=in.read(buffer))!=-1){bytes.write(buffer,0,n);if(bytes.size()>1000000)throw new java.io.IOException("Address response too large");}}
   org.json.JSONArray features=new org.json.JSONObject(bytes.toString("UTF-8")).getJSONArray("features");for(int k=0;k<features.length();k++){org.json.JSONObject f=features.getJSONObject(k),props=f.getJSONObject("properties");org.json.JSONArray xy=f.getJSONObject("geometry").getJSONArray("coordinates");String label=String.join(", ",java.util.Arrays.asList(props.optString("name"), (props.optString("housenumber")+" "+props.optString("street")).trim(),props.optString("city"),props.optString("state"),props.optString("country")).stream().filter(x->!x.isEmpty()).toArray(String[]::new));if(!label.isEmpty())addAddressMatch(matches,xy.getDouble(1),xy.getDouble(0),label+" (OpenStreetMap)");}
  }finally{connection.disconnect();}
 }

 int dashboardOffset=0;
 int layoutCount(int i){return i==0?1:i==1?2:i==2?4:i==3?6:8;}
 void updateDestination(){destinationButton.setText(destination==null?"Choose final destination (stop or station)":"Destination: "+destination[2]);}
 String[] targetFor(int i){if(i+1<visible&&stations[i+1]!=null)return stations[i+1];for(int k=i+2;k<visible;k++)if(stations[k]!=null)return null;return destination;}
 LinearLayout dashboard; String[][] stations=new String[8][]; LinearLayout[] boardText=new LinearLayout[8]; Button[] boardTitle=new Button[8]; int[] boardGen=new int[8]; boolean[] busy=new boolean[8]; int visible=4; int expanded=-1;
 final Runnable tick=new Runnable(){public void run(){refreshBoards();handler.postDelayed(this,60000);}};
 void buildBoards(int count){visible=count;dashboard.removeAllViews();Arrays.fill(boardText,null);for(int i=0;i<8;i++){boardGen[i]++;busy[i]=false;}if(expanded>=count)expanded=-1;final int n=expanded>=0?1:count;final int cols=n>=4?2:1;final int rows=(n+cols-1)/cols;
 LinearLayout shell=new LinearLayout(this);dashboard.addView(shell,new LinearLayout.LayoutParams(-1,-1));
 if(n>4){ScrollView outer=new ScrollView(this){{setVerticalScrollBarEnabled(false);setHorizontalScrollBarEnabled(false);}@Override public boolean onInterceptTouchEvent(MotionEvent e){return false;} @Override public boolean onTouchEvent(MotionEvent e){return false;}};outer.setFillViewport(false);outer.setVerticalScrollBarEnabled(false);shell.addView(outer,new LinearLayout.LayoutParams(0,-1,1));LinearLayout stack=new LinearLayout(this);stack.setOrientation(1);outer.addView(stack,new ScrollView.LayoutParams(-1,-2));ArrayList<LinearLayout> rowViews=new ArrayList<>();for(int r=0;r<rows;r++){LinearLayout row=new LinearLayout(this);stack.addView(row,new LinearLayout.LayoutParams(-1,1));rowViews.add(row);addPanel(row,r*2);TextView grip=new TextView(this);grip.setText("⋮");grip.setGravity(Gravity.CENTER);grip.setTextSize(22);grip.setBackgroundColor(0x22888888);row.addView(grip,new LinearLayout.LayoutParams((int)(24*getResources().getDisplayMetrics().density),-1));grip.setOnTouchListener(new View.OnTouchListener(){float last;public boolean onTouch(View v,android.view.MotionEvent e){if(e.getActionMasked()==MotionEvent.ACTION_DOWN){last=e.getRawY();outer.requestDisallowInterceptTouchEvent(true);return true;}if(e.getActionMasked()==MotionEvent.ACTION_MOVE){float y=e.getRawY();outer.scrollBy(0,(int)(last-y));last=y;dashboardOffset=outer.getScrollY();return true;}if(e.getActionMasked()==MotionEvent.ACTION_UP||e.getActionMasked()==MotionEvent.ACTION_CANCEL){outer.requestDisallowInterceptTouchEvent(false);return true;}return true;}});addPanel(row,r*2+1);}outer.post(()->{for(LinearLayout row:rowViews)row.getLayoutParams().height=Math.max(1,outer.getHeight()/2);stack.requestLayout();outer.post(()->outer.scrollTo(0,dashboardOffset));});outer.setOnScrollChangeListener((v,x,y,ox,oy)->dashboardOffset=y);
 }else{LinearLayout stack=new LinearLayout(this);stack.setOrientation(1);shell.addView(stack,new LinearLayout.LayoutParams(-1,-1));for(int r=0;r<rows;r++){LinearLayout row=new LinearLayout(this);stack.addView(row,new LinearLayout.LayoutParams(-1,0,1));for(int c=0;c<cols;c++)addPanel(row,expanded>=0?expanded:r*cols+c);}}}
 void addPanel(LinearLayout row,final int i){LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(5,5,5,5);panel.setBackground(goldPanel(0x11088855,10));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-1,1);lp.setMargins(3,3,3,3);row.addView(panel,lp);Button title=roundedButton();boardTitle[i]=title;title.setTextSize(12);title.setAllCaps(false);title.setText(stations[i]==null?"Choose station "+(i+1):stations[i][2]);panel.addView(title);title.setOnClickListener(v->pick(i));Button zoom=roundedButton();zoom.setText(expanded>=0?"Back to boards":"Expand");zoom.setTextSize(11);panel.addView(zoom,new LinearLayout.LayoutParams(-1,-2));zoom.setOnClickListener(v->{expanded=expanded>=0?-1:i;buildBoards(visible);});ScrollView scroll=new ScrollView(this){{setVerticalScrollBarEnabled(false);setHorizontalScrollBarEnabled(false);}@Override public boolean dispatchTouchEvent(MotionEvent e){if(e.getActionMasked()==MotionEvent.ACTION_DOWN)getParent().requestDisallowInterceptTouchEvent(true);boolean handled=super.dispatchTouchEvent(e);if(e.getActionMasked()==MotionEvent.ACTION_UP||e.getActionMasked()==MotionEvent.ACTION_CANCEL)getParent().requestDisallowInterceptTouchEvent(false);return handled;}};panel.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));LinearLayout t=new LinearLayout(this);t.setOrientation(1);scroll.addView(t);TextView initial=new TextView(this);initial.setText(stations[i]==null?"Select a station above":"Loading…");t.addView(initial);boardText[i]=t;boardGen[i]++;busy[i]=false;if(!autoMode||i==0||arrival[i]!=null)refreshBoard(i);}
 void refreshBoards(){if(autoMode)return;for(int i=0;i<8;i++)if(chosen[i]==null)refreshBoard(i);}
 static String modeName(String type,String network,String route){return BoardTransportMode.modeName(type,network,route);}
 View transportView(String type,String network,String route){
  ImageView icon=new ImageView(this);icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
  icon.setImageDrawable(transportGlyphDrawable(BoardTransportMode.routeGlyphCategory(type,network,route),0xffe6dda3,30,30,true));
  icon.setContentDescription(BoardTransportMode.routeDescription(type,network,route));
  return icon;
 }
 void appendBoardTransportGlyph(android.text.SpannableStringBuilder text,String type,String network,String route,int color,int sizeDp){
  int start=text.length();text.append("\uFFFC");
  android.graphics.drawable.Drawable icon=transportGlyphDrawable(BoardTransportMode.routeGlyphCategory(type,network,route),color,sizeDp,sizeDp,true);
  icon.setBounds(0,0,dp46(sizeDp),dp46(sizeDp));
  android.text.style.ImageSpan span=new android.text.style.ImageSpan(icon,android.text.style.DynamicDrawableSpan.ALIGN_CENTER);
  span.setContentDescription(BoardTransportMode.routeDescription(type,network,route));
  text.setSpan(span,start,text.length(),android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
 }
 CharSequence journeyLegLabel(JSONObject j,boolean expanded){
  android.text.SpannableStringBuilder text=new android.text.SpannableStringBuilder((expanded?"−  ":"+  ")+(j.optBoolean("estimated")?"~":"")+clock(j.optLong("dep"))+"  ");
  appendBoardTransportGlyph(text,j.optString("type"),j.optString("feed"),j.optString("route"),0xffe6dda3,24);
  text.append("  ").append(j.optString("feed")).append(" ").append(j.optString("route")).append("  ·  ").append(j.optString("toName"));
  return text;
 }
 static class Departure {String trip,seq,time,route,routeId,head,feed,boardingId,type;LocalDate date;long minute;BoardStop direct;String[] directTarget;double guideRemaining=Double.POSITIVE_INFINITY;double[] guidePoint,guideBoarding;Long next; StopSuggestion finish; boolean estimated=false; String compass="·"; int progress=0; Departure(String trip,String seq,String time,String route,String head,String feed,LocalDate date){this.trip=trip;this.seq=seq;this.time=time;this.route=route;this.head=head;this.feed=feed;this.date=date;minute=absolute(date,time);}}
 static long absolute(LocalDate d,String t){if(t==null)return Long.MIN_VALUE;try{String[] a=t.trim().split(":");if(a.length<2||a.length>3)return Long.MIN_VALUE;long h=Long.parseLong(a[0].trim()),m=Long.parseLong(a[1].trim()),sec=a.length>2?Long.parseLong(a[2].trim()):0;if(h<0||m<0||m>59||sec<0||sec>59)return Long.MIN_VALUE;return d.toEpochDay()*86400+h*3600+m*60+sec;}catch(NumberFormatException e){return Long.MIN_VALUE;}}
 static String clock(long seconds){long x=Math.floorMod(seconds,86400);return String.format(Locale.ROOT,"%02d:%02d",x/3600,x/60%60);}
 Departure[] chosen=new Departure[8]; Long[] arrival=new Long[8]; String[] notes=new String[8]; int chainToken=0;
 void resetFrom(int i){chainToken++;for(int k=i;k<8;k++){chosen[k]=null;arrival[k]=null;notes[k]=null;}}
 // Resolve terminal platforms by proximity, across enabled feeds. Roadside stops stay exact.
 boolean hub(String name){return name.toLowerCase(Locale.ROOT).matches(".*(station|terminal|bus loop|transit centre|transit center|yorkdale| go$).*");}
 String hubKey(String name){return name.toLowerCase(Locale.ROOT).replaceAll("\\s*[-–]\\s*(northbound|southbound|eastbound|westbound|platform|bay).*", "").replaceAll("\\b(bus terminal|bus station|subway station|train station|go station|bus loop|transit centre|transit center|station|terminal|go)\\b", " ").replaceAll("[^\\p{L}\\p{N}]+", " ").trim();}
 boolean sameHub(String a,String b){String x=hubKey(a),y=hubKey(b);return x.length()>=4&&x.equals(y);}
 ArrayList<String[]> destinationStops(String[] end,double[] point){ArrayList<String[]> out=new ArrayList<>();if(point==null)return out;double dy=destinationRadius/110000.0,dx=dy/Math.max(.1,Math.cos(Math.toRadians(point[0])));try(Cursor c=feed.stops(point[0]-dy,point[0]+dy,point[1]-dx,point[1]+dx)){while(c.moveToNext()){try{double[] p={Double.parseDouble(c.getString(3)),Double.parseDouble(c.getString(4))};if(enabled(c.getString(0))&&metres(point,p)<=destinationRadius)out.add(new String[]{c.getString(0),c.getString(1),c.getString(2),""+metres(point,p)});}catch(Exception ignored){}}}return out;}
 ArrayList<String[]> boardPlatforms(String[] target){ArrayList<String[]> out=platforms(target);double[] p=coords(target);if(p==null)return out;double radius=hub(target[2])?JourneyConnections.WALK_RADIUS_METRES:150;double latPad=radius/110000.0,lonPad=latPad/Math.max(.1,Math.cos(Math.toRadians(p[0])));HashSet<String> seen=new HashSet<>();for(String[] x:out)seen.add(x[0]+"|"+x[1]);try(Cursor c=feed.stops(p[0]-latPad,p[0]+latPad,p[1]-lonPad,p[1]+lonPad)){while(c.moveToNext()){String n=c.getString(0),id=c.getString(1),name=c.getString(2);if(!enabled(n)||seen.contains(n+"|"+id))continue;try{double dy=(Double.parseDouble(c.getString(3))-p[0])*111000,dx=(Double.parseDouble(c.getString(4))-p[1])*111000*Math.cos(Math.toRadians(p[0]));if(Math.hypot(dx,dy)<=radius){out.add(new String[]{n,id,name});seen.add(n+"|"+id);}}catch(Exception ignored){}}}return out;}
 ArrayList<String[]> platforms(String[] target){ArrayList<String[]> out=new ArrayList<>();if(target==null)return out;if(target[0].equals("ADDRESS")){double[] p=coords(target);if(p!=null)try(Cursor c=feed.stops(p[0]-.025,p[0]+.025,p[1]-.035,p[1]+.035)){while(c.moveToNext()){try{double dy=(Double.parseDouble(c.getString(3))-p[0])*111000,dx=(Double.parseDouble(c.getString(4))-p[1])*111000*Math.cos(Math.toRadians(p[0]));if(enabled(c.getString(0))&&Math.hypot(dx,dy)<=destinationRadius)out.add(new String[]{c.getString(0),c.getString(1),c.getString(2)});}catch(Exception ignored){}}}return out;}out.add(target);if(target[0].equals("PDF")||!hub(target[2]))return out;
 double lat,lon;try(Cursor c=feed.getReadableDatabase().rawQuery("SELECT c,e FROM data WHERE kind='stops' AND feed=? AND a=?",new String[]{target[0],target[1]})){if(!c.moveToFirst())return out;lat=Double.parseDouble(c.getString(0));lon=Double.parseDouble(c.getString(1));}catch(Exception e){return out;}
 try(Cursor c=feed.stops(lat-.009,lat+.009,lon-.013,lon+.013)){while(c.moveToNext()){String n=c.getString(0),id=c.getString(1);if(!enabled(n)||(n.equals(target[0])&&id.equals(target[1])))continue;try{double dy=(Double.parseDouble(c.getString(3))-lat)*111000,dx=(Double.parseDouble(c.getString(4))-lon)*111000*Math.cos(Math.toRadians(lat));if(Math.hypot(dx,dy)<=400||(Math.hypot(dx,dy)<=900&&hub(c.getString(2))&&sameHub(target[2],c.getString(2))))out.add(new String[]{n,id,c.getString(2)});}catch(Exception ignored){}}}return out;}
 Long reaches(Departure d,ArrayList<String[]> targets){if(d.feed.equals("PDF"))return null;ArrayList<String> ids=new ArrayList<>();for(String[] t:targets)if(d.feed.equals(t[0]))ids.add(t[1]);if(ids.isEmpty())return null;ArrayList<String> args=new ArrayList<>(Arrays.asList(d.feed,d.trip,d.seq));args.addAll(ids);try(Cursor c=feed.getReadableDatabase().rawQuery("SELECT c FROM data WHERE kind='stop_times' AND feed=? AND a=? AND CAST(e AS INTEGER)>CAST(? AS INTEGER) AND b IN ("+String.join(",",Collections.nCopies(ids.size(),"?"))+") ORDER BY CAST(e AS INTEGER) LIMIT 1",args.toArray(new String[0]))){if(!c.moveToFirst())return null;long at=absolute(d.date,c.getString(0));return at>=d.minute?at:null;}}
 StopSuggestion finalStop(Departure d,ArrayList<String[]> targets){
  if(d.feed.equals("PDF"))return null;Map<String,String[]> ids=new HashMap<>();for(String[] t:targets)if(d.feed.equals(t[0]))ids.put(t[1],t);if(ids.isEmpty())return null;StopSuggestion best=null;
  try(Cursor c=feed.getReadableDatabase().rawQuery("SELECT b,c FROM data WHERE kind='stop_times' AND feed=? AND a=? AND CAST(e AS INTEGER)>CAST(? AS INTEGER) ORDER BY CAST(e AS INTEGER)",new String[]{d.feed,d.trip,d.seq})){while(c.moveToNext()){String[] t=ids.get(c.getString(0));if(t==null)continue;long at=absolute(d.date,c.getString(1));double m=Double.parseDouble(t[3]);if(at>=d.minute&&(best==null||m<best.distance))best=new StopSuggestion(new String[]{t[0],t[1],t[2]},at,m);}}return best;
 }
 volatile int destinationRadius=1000;
 void arrivalPanel(int i,StopSuggestion f){diag("ARRIVAL board="+(i+1)+" "+stopKey(f.station)+" time="+clock(f.time));LinearLayout panel=boardText[i];if(panel==null)return;panel.removeAllViews();boardTitle[i].setText("Final arrival");TextView t=new TextView(this);t.setPadding(8,16,8,16);t.setText("Destination connection\n\n"+clock(f.time)+" • "+f.station[2]+"\n"+distanceLabel(f.distance)+" straight-line distance to destination\n\nJourney complete — walk to destination");t.setTextColor(goodColor());panel.addView(t);}
 void clearLater(int i){for(int k=i+1;k<8;k++){stations[k]=null;boardGen[k]++;busy[k]=false;getPreferences(0).edit().remove("board:"+k).apply();if(boardTitle[k]!=null)boardTitle[k].setText("Choose station "+(k+1));if(boardText[k]!=null){boardText[k].removeAllViews();TextView t=new TextView(this);t.setText("Choose preceding connection");boardText[k].addView(t);}}}
 void selectDeparture(int i,Departure d){diag("SELECT board="+(i+1)+" feed="+d.feed+" route="+d.route+" trip="+d.trip+" time="+d.time+" final="+(d.finish!=null));autoMode=false;
  Long prior=arrival[i];String note=notes[i];resetFrom(i);arrival[i]=prior;notes[i]=note;chosen[i]=d;boardGen[i]++;busy[i]=false;
  if(!mapWaypoints.isEmpty()&&i<mapWaypoints.size()&&stations[i+1]!=null){if(d.next==null){showActionProblem("Connection unavailable","No verified connection to selected interchange");return;}arrival[i+1]=d.next;notes[i+1]="Reaches station area ~"+clock(d.next);for(int k=i+1;k<8;k++){boardGen[k]++;busy[k]=false;}autoMode=false;solveChain(i+1);return;}
  clearLater(i);
  if(i==7){if(d.finish!=null)mapHint.setText("Final arrival "+clock(d.finish.time));return;}
  if(i+1>=visible){int count=visible<2?2:visible<4?4:visible<6?6:8;layoutPicker.setSelection(count==2?1:count==4?2:count==6?3:4);buildBoards(count);return;}
  refreshBoard(i+1);
 }
 static class StopSuggestion {String[] station;long time;double distance;StopSuggestion(String[] s,long t,double d){station=s;time=t;distance=d;}}
 void suggestStations(int i){
  if(i<=0||i>=visible||boardText[i]==null||stations[i]!=null||busy[i])return;
  final Departure d=chosen[i-1];if(d==null)return;
  final int g=++boardGen[i];busy[i]=true;final String[] end=destination;
  LinearLayout panel=boardText[i];panel.removeAllViews();TextView loading=new TextView(this);loading.setText("Finding stops on selected trip…");panel.addView(loading);
  worker.execute(()->{ArrayList<StopSuggestion> options=new ArrayList<>();String error=null;
   try{double[] dest=coords(end);if(!d.feed.equals("PDF"))try(Cursor c=feed.getReadableDatabase().rawQuery("SELECT p.a,p.b,p.c,p.e,u.c FROM data u JOIN data p ON p.kind='stops' AND p.feed=u.feed AND p.a=u.b WHERE u.kind='stop_times' AND u.feed=? AND u.a=? AND CAST(u.e AS INTEGER)>CAST(? AS INTEGER) ORDER BY CAST(u.e AS INTEGER)",new String[]{d.feed,d.trip,d.seq})){HashSet<String> seen=new HashSet<>();while(c.moveToNext()){if(!seen.add(c.getString(0)))continue;long at=absolute(d.date,c.getString(4));if(at<d.minute)continue;double distance=Double.POSITIVE_INFINITY;try{distance=metres(dest,new double[]{Double.parseDouble(c.getString(2)),Double.parseDouble(c.getString(3))});}catch(Exception ignored){}options.add(new StopSuggestion(new String[]{d.feed,c.getString(0),c.getString(1)},at,distance));}}
   diag("REACHABLE board="+(i+1)+" trip="+d.trip+" stops="+options.size());
   options.sort(Comparator.<StopSuggestion>comparingInt(x->x.distance<=destinationRadius?0:hub(x.station[2])?1:2).thenComparingDouble(x->x.distance).thenComparingLong(x->x.time));
   }catch(Exception ex){error=ex.getMessage();}final String err=error;
   runOnUiThread(()->{if(isDestroyed()||g!=boardGen[i]||stations[i]!=null||chosen[i-1]!=d)return;busy[i]=false;LinearLayout target=boardText[i];if(target==null)return;target.removeAllViews();TextView header=new TextView(this);header.setText("Reachable stops on "+operatorName(d.feed)+" "+d.route+" • Choose a connection\nAll downstream stops • major stations and destination stops first"+(err==null?"":"\n"+err));target.addView(header);
   for(StopSuggestion option:options){TextView item=new TextView(this);item.setTextSize(13);item.setPadding(6,12,6,12);item.setText(clock(option.time)+" • "+option.station[2]+(hub(option.station[2])?" • Hub":"")+(Double.isFinite(option.distance)?"\n"+distanceLabel(option.distance)+" from destination":""));item.setTextColor(goodColor());item.setBackgroundColor(0x2211aa44);item.setOnClickListener(v->{if(chosen[i-1]!=d||stations[i]!=null)return;setBoardStation(i,option.station,option.time);});target.addView(item);}
   if(options.isEmpty()){TextView empty=new TextView(this);empty.setText("No remaining GTFS stops found. Choose a station manually.");target.addView(empty);}
   });});
 }
 void setBoardStation(int i,String[] station,Long knownArrival){diag("STATION board="+(i+1)+" "+stopKey(station)+" incoming="+knownArrival);autoMode=false;
  final Departure prior=i>0?chosen[i-1]:null;resetFrom(i);stations[i]=station;getPreferences(0).edit().putString("board:"+i,new JSONArray(Arrays.asList(station)).toString()).apply();
  if(prior!=null&&knownArrival==null){final int token=chainToken;worker.execute(()->{Long at=null;try{at=reaches(prior,platforms(station));}catch(Exception ignored){}final Long result=at;runOnUiThread(()->{if(isDestroyed()||token!=chainToken||stations[i]!=station||chosen[i-1]!=prior)return;arrival[i]=result;notes[i]=result==null?"No verified connection to this station":"Reaches station area ~"+clock(result)+" • preferred after "+clock(result+600);boardGen[i]++;busy[i]=false;refreshBoard(i);});});}
  if(prior!=null&&knownArrival!=null){arrival[i]=knownArrival;notes[i]="Reaches station area ~"+clock(knownArrival)+" • preferred after "+clock(knownArrival+600);}
  clearLater(i);boardGen[i]++;busy[i]=false;if(boardTitle[i]!=null)boardTitle[i].setText(station[2]);if(prior==null||knownArrival!=null)refreshBoard(i);
 }
 // Bearing to the final remaining stop; progress is best reachable hub or destination-area stop.
 void direction(Departure d,double[] dest){
  if(d.feed.equals("PDF"))return;
  try(Cursor c=feed.getReadableDatabase().rawQuery("SELECT p.c,p.e,p.b,CAST(u.e AS INTEGER) FROM data u JOIN data p ON p.kind='stops' AND p.feed=u.feed AND p.a=u.b WHERE u.kind='stop_times' AND u.feed=? AND u.a=? AND CAST(u.e AS INTEGER)>=CAST(? AS INTEGER) ORDER BY CAST(u.e AS INTEGER)",new String[]{d.feed,d.trip,d.seq})){
   double[] first=null,last=null,previous=null;double travelled=0,best=Double.POSITIVE_INFINITY;int seq=Integer.parseInt(d.seq.trim());
   while(c.moveToNext()){double[] point;try{point=new double[]{Double.parseDouble(c.getString(0)),Double.parseDouble(c.getString(1))};}catch(Exception ex){continue;}if(c.getInt(3)==seq){first=point;previous=point;continue;}if(first==null)continue;if(previous!=null)travelled+=metres(previous,point);previous=point;if(last==null&&metres(first,point)>30)last=point;if(hub(c.getString(2))||metres(dest,point)<=1000)best=Math.min(best,metres(dest,point)+travelled*0.45);}
   if(first==null||last==null)return;float[] out=new float[2];android.location.Location.distanceBetween(first[0],first[1],last[0],last[1],out);if(out[0]>30){int n=((int)Math.round(out[1]/45.0)+8)%8;d.compass=new String[]{"↑ N","↗ NE","→ E","↘ SE","↓ S","↙ SW","← W","↖ NW"}[n];}if(dest!=null){double base=metres(first,dest);d.progress=best+250<base?1:best>base+250?-1:0;}
  }catch(Exception ignored){}
 }
 void refreshBoard(int i){if(boardText[i]==null||downloading||busy[i])return;if(stations[i]==null){if(i>0&&chosen[i-1]!=null&&chosen[i-1].finish!=null){arrivalPanel(i,chosen[i-1].finish);return;}suggestStations(i);return;}final String[] s=stations[i];final boolean mapChain=(directChain||!mapWaypoints.isEmpty())&&i<=mapWaypoints.size();final boolean finalLeg=mapChain&&i==mapWaypoints.size();final String[] target=finalLeg?null:(autoMode||mapChain)?targetFor(i):null;final String[] end=destination;final boolean intermediate=(autoMode||mapChain)&&i+1<visible&&stations[i+1]!=null;final Long incoming=arrival[i];final Departure previous=i>0?chosen[i-1]:null;final int g=++boardGen[i];busy[i]=true;worker.execute(()->{long started=android.os.SystemClock.elapsedRealtime();diag("BOARD "+(i+1)+" station="+stopKey(s)+" target="+stopKey(target)+" incoming="+incoming+" auto="+autoMode);ArrayList<Departure> rows=new ArrayList<>();String error=null;try{ZonedDateTime now=ZonedDateTime.now(ZoneId.of("America/Toronto"));LocalDate date=now.toLocalDate();long current=absolute(date,now.toLocalTime().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")));if(finalLeg){ArrayList<String[]> ends=destinationStops(end,coords(end));String[] pin=lastStop;if(pin!=null)ends.removeIf(x->!x[0].equals(pin[0])||!x[1].equals(pin[1]));long lower=Math.max(current,incoming==null?current:incoming);rows.addAll(reverseFinal(s,ends,lower,lower+CHAIN_WINDOW));}else if(!s[0].equals("PDF")){ArrayList<String[]> boardingPlatforms=platforms(s);for(String[] platform:boardingPlatforms){diag("PLATFORM board="+(i+1)+" "+stopKey(platform));for(int offset=-1;offset<=1;offset++){LocalDate service=date.plusDays(offset);String day=service.format(java.time.format.DateTimeFormatter.BASIC_ISO_DATE);try(Cursor c=feed.getReadableDatabase().rawQuery("SELECT s.a,s.e,s.c,r.b,t.e FROM data s JOIN data t ON t.kind='trips' AND t.feed=s.feed AND t.a=s.a LEFT JOIN data r ON r.kind='routes' AND r.feed=t.feed AND r.a=t.b WHERE s.kind='stop_times' AND s.feed=? AND s.b=? AND "+feed.active(day,service.getDayOfWeek().getValue())+" ORDER BY s.c",new String[]{platform[0],platform[1]})){while(c.moveToNext()){Departure d=new Departure(c.getString(0),c.getString(1),c.getString(2),c.getString(3),c.getString(4),platform[0],service);if(d.minute>=Math.max(current,incoming==null?current:incoming)&&d.minute<Math.max(current,incoming==null?current:incoming)+(mapChain?CHAIN_WINDOW:7200))rows.add(d);}}}}}else{for(int k=0;k<trips.length();k++){JSONObject t=trips.optJSONObject(k);JSONObject ts=t.optJSONObject("times");if(!type(date).equals(t.optString("day"))||!ts.has(s[1]))continue;int m=ts.optInt(s[1]);Departure d=new Departure(""+k,"0",String.format(Locale.ROOT,"%02d:%02d:00",m/60,m%60),t.optString("route"),t.optString("direction"),"PDF",date);if(d.minute>=Math.max(current,incoming==null?current:incoming)&&d.minute<Math.max(current,incoming==null?current:incoming)+(mapChain?CHAIN_WINDOW:7200))rows.add(d);}}diag("WINDOW board="+(i+1)+" start="+clock(Math.max(current,incoming==null?current:incoming))+" duration="+(mapChain?CHAIN_WINDOW:7200)+"s candidates="+rows.size());if(previous!=null)rows.removeIf(d->d.feed.equals(previous.feed)&&d.trip.equals(previous.trip)&&d.date.equals(previous.date));HashSet<String> seen=new HashSet<>();rows.removeIf(d->!seen.add(d.feed+"|"+d.trip+"|"+d.minute));ArrayList<String[]> targets=platforms(target);if(target!=null){for(Departure d:rows)d.next=reaches(d,targets);}double[] destPoint=coords(end);ArrayList<String[]> finalTargets=destinationStops(end,destPoint);String[] pinned=lastStop;diag("DEST board="+(i+1)+" nearby="+finalTargets.size()+" pinned="+stopKey(pinned));if(pinned!=null)finalTargets.removeIf(x->!x[0].equals(pinned[0])||!x[1].equals(pinned[1]));diag("DEST board="+(i+1)+" filtered="+finalTargets.size()+" nextPlatforms="+targets.size());HashMap<String,Departure> directions=new HashMap<>();for(Departure d:rows){String key=d.feed+"|"+d.trip+"|"+d.seq;Departure cached=directions.get(key);if(cached==null){if(!finalLeg){direction(d,destPoint);d.finish=finalStop(d,finalTargets);}directions.put(key,d);}else{d.compass=cached.compass;d.progress=cached.progress;d.finish=cached.finish==null?null:new StopSuggestion(cached.finish.station,cached.finish.time+(d.date.toEpochDay()-cached.date.toEpochDay())*86400,cached.finish.distance);}}if(finalLeg){int before=rows.size();rows.removeIf(d->d.finish==null);diag("FINAL LEG board="+(i+1)+" direct="+rows.size()+" of "+before);}else if(mapChain&&intermediate){rows.removeIf(d->d.next==null);}if(diagnosticEnabled){for(Departure d:rows)diag("CANDIDATE board="+(i+1)+" "+d.feed+" route="+d.route+" trip="+d.trip+" time="+d.time+" next="+d.next+" final="+(d.finish!=null)+" bufferOK="+(incoming==null||d.minute>=incoming+600));}rows.sort(Comparator.<Departure>comparingInt(d->incoming!=null&&d.minute<incoming+600?1:0).thenComparingInt(d->d.finish!=null?0:previous!=null&&d.feed.equals(previous.feed)&&Objects.equals(d.route,previous.route)&&Objects.equals(d.head,previous.head)?3:d.progress>0?1:2).thenComparingLong(d->d.minute));ArrayList<Departure> ordered=new ArrayList<>(),rest=new ArrayList<>();HashSet<String> patterns=new HashSet<>();for(Departure d:rows){String key=d.feed+"|"+d.route+"|"+d.head+"|"+(d.finish!=null)+"|"+(incoming!=null&&d.minute<incoming+600);if(patterns.add(key))ordered.add(d);else rest.add(d);}ordered.addAll(rest);rows.clear();rows.addAll(ordered);}catch(Exception e){error=e.getMessage();}diag("BOARD result="+(i+1)+" rows="+rows.size()+" elapsedMs="+(android.os.SystemClock.elapsedRealtime()-started)+" error="+error);final String err=error;runOnUiThread(()->{if(isDestroyed()||g!=boardGen[i])return;busy[i]=false;LinearLayout panel=boardText[i];if(panel==null)return;ScrollView sc=(ScrollView)panel.getParent();int scrollY=sc.getScrollY();panel.removeAllViews();TextView header=new TextView(this);header.setText((finalLeg?"Direct services to destination • ":"")+(hub(s[2])?"Station interchange":operatorName(s[0]))+" • Scheduled departures\n"+(notes[i]==null?"Tap a departure to connect":notes[i])+(feed.count("YRT")==0?"\nYRT not imported — use Networks / Download YRT":!enabled("YRT")?"\nYRT disabled — enable in Networks":"")+(err==null?"":"\nError: "+err));panel.addView(header);int count=0;for(Departure d:rows){if(count++>=500&&(chosen[i]==null||!sameTrip(chosen[i],d)||chosen[i].minute!=d.minute))continue;TextView row=new TextView(this);row.setTextSize(13);row.setPadding(4,9,4,9);row.setText(d.compass+"  "+clock(d.minute)+"  "+operatorName(d.feed)+" "+d.route+" → "+d.head+(d.finish!=null?" · DIRECT TO DESTINATION · "+clock(d.finish.time)+distanceLabel(d.finish.distance):target==null?"":d.next==null?(intermediate?" · No direct match":" · Onward transfer needed"):" · Arr ~"+clock(d.next)));boolean selected=chosen[i]!=null&&chosen[i].feed.equals(d.feed)&&chosen[i].trip.equals(d.trip)&&chosen[i].seq.equals(d.seq)&&chosen[i].minute==d.minute;Long at=arrival[i];if(intermediate&&d.next==null&&d.finish==null){row.setTextColor(0xff888888);}else if(at!=null){row.setTextColor(d.minute<at?0xff888888:d.minute<at+600?dark()?0xffffc078:0xff925000:goodColor());row.setBackgroundColor(d.minute<at?0x11888888:d.minute<at+600?0x22ff9900:0x2211aa44);}else if(target!=null&&d.next!=null){row.setTextColor(goodColor());row.setBackgroundColor(0x2211aa44);}if(d.finish!=null&& (at==null||d.minute>=at+600)){row.setTextColor(goodColor());row.setBackgroundColor(0x3311aa44);}else if(!intermediate&&d.next==null&&d.progress<0){row.setTextColor(dark()?0xffb8b8b8:0xff777777);}else if(at==null&&d.progress>0){row.setTextColor(goodColor());}row.setClickable(true);row.setOnClickListener(v->{if(arrival[i]!=null&&d.minute<arrival[i]){showActionProblem("Departure unavailable","Departure precedes your arrival");return;}selectDeparture(i,d);for(int j=1;j<panel.getChildCount();j++){View child=panel.getChildAt(j);if(child instanceof TextView){TextView item=(TextView)child;Runnable restore=(Runnable)item.getTag();if(restore!=null)restore.run();}}row.setBackgroundColor(0xff1565c0);row.setTextColor(0xffffffff);});final int normalColor=row.getCurrentTextColor();final int normalBg=row.getBackground() instanceof android.graphics.drawable.ColorDrawable?((android.graphics.drawable.ColorDrawable)row.getBackground()).getColor():0x00000000;row.setTag((Runnable)()->{row.setTextColor(normalColor);row.setBackgroundColor(normalBg);});if(selected){row.setBackgroundColor(0xff1565c0);row.setTextColor(0xffffffff);}panel.addView(row);}if(autoMode&&chosen[i]==null&&stations[i]!=null&&(!mapChain||i==0||incoming!=null)){Departure best=null;for(Departure candidate:rows){if((incoming==null||candidate.minute>=incoming+600)&&(intermediate?candidate.next!=null:candidate.finish!=null)){best=candidate;break;}}if(best!=null){diag("AUTO selected board="+(i+1)+" "+best.feed+" "+best.route+" final="+(best.finish!=null));chosen[i]=best;if(best.finish!=null&&!intermediate){autoMode=false;clearLater(i);if(i+1<visible)arrivalPanel(i+1,best.finish);}else if(i+1<visible){arrival[i+1]=best.next;notes[i+1]="Reaches station area ~"+clock(best.next);boardGen[i+1]++;busy[i+1]=false;refreshBoard(i+1);}refreshBoard(i);}else{diag("AUTO stopped board="+(i+1)+" no candidate with next/final match and required buffer");autoMode=false;header.setText(header.getText()+"\n"+(finalLeg?"No direct service with preferred transfer buffer; check final board":"No scheduled match for suggested station sequence; choose manually"));}}if(rows.isEmpty()){TextView empty=new TextView(this);empty.setText(finalLeg?"No direct service found within six hours. Try another interchange, a different last stop or a larger destination radius.":"No upcoming departures");panel.addView(empty);}sc.post(()->sc.scrollTo(0,scrollY));});});}
 // Bounded, optional stop-direction enrichment. Never runs on the map/search worker.
 final ResourceExecutor stopDirectionWorker=new ResourceExecutor("transit-stopDirectionWorker",16,this::workloadBusy);
 String stopDirection(String[] stop, android.os.CancellationSignal cancel){
  return CompassFilter.label(stopDirectionMask(stop,cancel));
 }
 int stopDirectionMask(String[] stop, android.os.CancellationSignal cancel){
  int named=CompassFilter.namedMask(stop[2]);if(named!=CompassFilter.UNKNOWN)return named;
  if("PDF".equals(stop[0])||"ADDRESS".equals(stop[0]))return CompassFilter.UNKNOWN;
  int mask=0;
  String sql="SELECT s.a,s.e FROM data s INDEXED BY stoplookup WHERE s.kind='stop_times' AND s.feed=? AND s.b=? AND COALESCE(s.g,'')<>'1' AND EXISTS (SELECT 1 FROM data u INDEXED BY routing_order WHERE u.kind='stop_times' AND u.feed=s.feed AND u.a=s.a AND CAST(u.e AS INTEGER)>CAST(s.e AS INTEGER) AND u.b<>s.b AND COALESCE(u.h,'')<>'1') LIMIT 24";
  try(Cursor trips=feed.getReadableDatabase().rawQuery(sql,new String[]{stop[0],stop[1]},cancel)){
   double[] origin=coords(stop);if(origin==null)return CompassFilter.UNKNOWN;
   while(trips.moveToNext()){
    cancel.throwIfCanceled();
    int tripMask=0;
    try(Cursor next=feed.getReadableDatabase().rawQuery("SELECT p.c,p.e FROM data s INDEXED BY routing_order JOIN data p INDEXED BY lookup ON p.kind='stops' AND p.feed=s.feed AND p.a=s.b WHERE s.kind='stop_times' AND s.feed=? AND s.a=? AND CAST(s.e AS INTEGER)>CAST(? AS INTEGER) AND s.b<>? ORDER BY CAST(s.e AS INTEGER) LIMIT 6",new String[]{stop[0],trips.getString(0),trips.getString(1),stop[1]},cancel)){
     while(next.moveToNext()){double dy=Double.parseDouble(next.getString(0))-origin[0],dx=(Double.parseDouble(next.getString(1))-origin[1])*Math.cos(Math.toRadians(origin[0]));if(!Double.isFinite(dx)||!Double.isFinite(dy)||Math.hypot(dx,dy)<0.0001)continue;tripMask=Math.abs(dx)>Math.abs(dy)?(dx<0?CompassFilter.WEST:CompassFilter.EAST):(dy<0?CompassFilter.SOUTH:CompassFilter.NORTH);}
    }
    mask|=tripMask;
   }
  }catch(Exception ignored){return CompassFilter.UNKNOWN;}
  return mask;
 }
 void addInlineStartSearch(LinearLayout panel,AlertDialog dialog){buildPicker(9,panel,dialog);}
 void pick(int i){buildPicker(i,null,null);}
 void styleEndpointSearch(Button b,boolean active){android.graphics.drawable.GradientDrawable g=new android.graphics.drawable.GradientDrawable();g.setColor(active?0xff51482e:0xff30343a);g.setStroke(dp46(1),active?0xffd9bb65:0xff51545a);g.setCornerRadius(dp46(16));((View)b.getParent()).setBackground(g);b.setBackground(new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(0x33888888),null,new android.graphics.drawable.ColorDrawable(0xffffffff)));b.setTextColor(active?0xffffe49a:0xfff2e7bf);b.setSelected(active);}
 Button endpointBroom(String description){Button b=roundedButton();b.setContentDescription(description);android.graphics.drawable.Drawable icon=new android.graphics.drawable.Drawable(){final android.graphics.Paint paint=new android.graphics.Paint(3);public void draw(android.graphics.Canvas c){android.graphics.Rect r=getBounds();c.save();c.translate(r.left,r.top);c.scale(r.width()/24f,r.height()/24f);paint.setColor(0xffe5b52c);paint.setStrokeWidth(2);paint.setStrokeCap(android.graphics.Paint.Cap.ROUND);c.drawLine(18,3,11,12,paint);android.graphics.Path path=new android.graphics.Path();path.moveTo(8,10);path.lineTo(15,15);path.lineTo(10,22);path.lineTo(2,16);path.close();c.drawPath(path,paint);c.restore();}public void setAlpha(int a){paint.setAlpha(a);}public void setColorFilter(android.graphics.ColorFilter f){paint.setColorFilter(f);}public int getOpacity(){return android.graphics.PixelFormat.TRANSLUCENT;}};icon.setBounds(0,0,dp46(22),dp46(22));b.setCompoundDrawables(null,null,null,null);b.setPadding(0,0,0,0);b.setGravity(Gravity.CENTER);b.setText("");b.setForeground(icon);b.setForegroundGravity(Gravity.CENTER);b.setBackground(new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(0x33888888),null,new android.graphics.drawable.ColorDrawable(0xffffffff)));return b;}
 static int journeyMatchRank(String name,String id,String term){String n=searchKey(name),q=searchKey(term);if(id.equalsIgnoreCase(term)||n.equals(q))return 0;if(n.startsWith(q))return 1;if(n.contains(q))return 2;return 3;}
 boolean pickerSame(String[] a,String[] b){return a!=null&&b!=null&&a.length>=2&&b.length>=2&&Objects.equals(a[0],b[0])&&Objects.equals(a[1],b[1]);}
 void pinPickerEndpoints(ArrayList<String[]> rows){for(String[] endpoint:new String[][]{destination,start}){if(endpoint==null)continue;rows.removeIf(x->pickerSame(x,endpoint));rows.add(0,endpoint);}}
 void stylePickerBookmark(LinearLayout row,String[] item,java.util.function.BiConsumer<String[],Integer> action,Dialog owner,java.util.function.Supplier<String> heading){stylePickerBookmark(row,item,action,owner,heading,true);}
 void stylePickerBookmark(LinearLayout row,String[] item,java.util.function.BiConsumer<String[],Integer> action,Dialog owner,java.util.function.Supplier<String> heading,boolean offerEndpoint){stylePickerBookmark(row,item,action,owner,heading,offerEndpoint,0);}
 void stylePickerBookmark(LinearLayout row,String[] item,java.util.function.BiConsumer<String[],Integer> action,Dialog owner,java.util.function.Supplier<String> heading,boolean offerEndpoint,int selectedRole){addResultMapIcon(row,item,owner,heading);boolean a=pickerSame(item,start),b=pickerSame(item,destination);if(a||b)row.setBackgroundColor(0xff50451b);for(int color:new int[]{a?0xff71ad79:0,b?0xffe98080:0}){if(color==0)continue;android.widget.ImageView mark=new android.widget.ImageView(this);mark.setImageDrawable(bookmarkIcon(true,color));mark.setContentDescription(color==0xff71ad79?"Start bookmark":"Stop bookmark");mark.setFocusable(false);mark.setPadding(dp46(12),dp46(12),dp46(12),dp46(12));mark.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);mark.setOnClickListener(v->action.accept(item,color==0xff71ad79?9:8));row.addView(mark,new LinearLayout.LayoutParams(dp46(48),dp46(48)));}if(offerEndpoint&&(selectedRole==BoardBookmarkMode.START?!a:selectedRole==BoardBookmarkMode.STOP?!b:!a&&!b)){android.widget.ImageView mark=new android.widget.ImageView(this);mark.setImageDrawable(bookmarkIcon(false));mark.setContentDescription("Assign endpoint bookmark");mark.setFocusable(false);mark.setPadding(dp46(12),dp46(12),dp46(12),dp46(12));mark.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);mark.setOnClickListener(v->action.accept(item,0));row.addView(mark,new LinearLayout.LayoutParams(dp46(48),dp46(48)));}}
 void pickerAddressRows(ListView l,ArrayList<String[]> found,java.util.List<String[]> matches,java.util.function.BiConsumer<String[],Integer> action,Dialog owner){found.clear();found.addAll(matches);pinPickerEndpoints(found);ArrayList<String> labels=new ArrayList<>();for(String[] x:found)labels.add(x[2]);l.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_list_item_1,labels){@Override public View getView(int position,View convertView,android.view.ViewGroup parent){LinearLayout row=new LinearLayout(MainActivity.this);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp46(12),dp46(8),dp46(12),dp46(8));TextView label=new TextView(MainActivity.this);label.setText(getItem(position));label.setTextSize(16);row.addView(label,new LinearLayout.LayoutParams(0,-2,1));stylePickerBookmark(row,found.get(position),action,owner,()->"All");return row;}});}
 void buildPicker(int i,LinearLayout parent,AlertDialog existing){if(downloading)return;boolean inline=parent!=null;final int[] mode={i};final boolean[] planning={inline};LinearLayout p=new LinearLayout(this);p.setOrientation(1);EditText q=new EditText(this);q.setSingleLine(true);q.setHint(i>=8?"Search stop or enter address":"Search station or stop");p.addView(q);CheckBox all=new CheckBox(this);all.setText("Show all nearby start stops (ignore geographic filter)");if(i<8)p.addView(all);Button addr=roundedButton();addr.setText("Search online address (not transport stops)");if(i>=8&&!inline)p.addView(addr);final LinearLayout[] endpointInputs=new LinearLayout[2];Button clearEndpoints=roundedButton();Button stopSearch=roundedButton();Button clearStart=endpointBroom("Clear start"),clearStop=endpointBroom("Clear stop");Runnable refreshLabels=()->{if(inline){addr.setText("");stopSearch.setText("");}};LinearLayout endpointBar=new LinearLayout(this);endpointBar.setGravity(Gravity.CENTER);if(inline){for(Button mark:new Button[]{addr,stopSearch}){mark.setText("");mark.setMinWidth(0);mark.setMinimumWidth(0);mark.setMinHeight(0);mark.setMinimumHeight(0);mark.setPadding(dp46(12),dp46(12),dp46(12),dp46(12));mark.setGravity(Gravity.CENTER);mark.setContentDescription(mark==addr?"Start bookmark":"Stop bookmark");android.graphics.drawable.Drawable icon=bookmarkIcon(true,mark==addr?0xff71ad79:0xffe98080);icon.setBounds(0,0,dp46(24),dp46(24));mark.setCompoundDrawables(null,icon,null,null);mark.setCompoundDrawablePadding(0);endpointBar.addView(mark,new LinearLayout.LayoutParams(dp46(48),dp46(48)));}clearEndpoints.setText("Clear Start and Stop");refreshLabels.run();}ListView l=new ListView(this);l.setVerticalScrollBarEnabled(false);l.setHorizontalScrollBarEnabled(false);final Runnable[] switchTab={null},tabLookup={null};java.util.function.BiConsumer<String[],Integer> bookmarkTap=(item,role)->{int endpoint=role==0?mode[0]:role;boolean remove=role!=0;String[] selected=remove?null:item.clone();if(endpoint==9){start=selected;updateStart();}else destination=selected;android.content.SharedPreferences.Editor edit=getPreferences(0).edit();String key=endpoint==9?"start":"destination";if(remove)edit.remove(key);else edit.putString(key,new JSONArray(Arrays.asList(selected)).toString());edit.apply();mapWaypoints.clear();lastStop=null;updateLast();updateDestination();refreshStationMap();refreshLabels.run();if(tabLookup[0]!=null)tabLookup[0].run();l.setSelection(0);};
if(inline){
  LinearLayout controls=new LinearLayout(this);controls.setOrientation(LinearLayout.VERTICAL);
  while(parent.getChildCount()>0){View child=parent.getChildAt(0);parent.removeViewAt(0);controls.addView(child);}
  // Keep endpoint search outside the resizable direction viewport.
  ScrollView viewport=new ScrollView(this);viewport.setVerticalScrollBarEnabled(false);viewport.setHorizontalScrollBarEnabled(false);viewport.addView(controls,new ScrollView.LayoutParams(-1,-2));
  parent.addView(viewport,new LinearLayout.LayoutParams(-1,0));
  Button showEndpoints=roundedButton();showEndpoints.setText("Journey");showEndpoints.setAllCaps(false);p.addView(showEndpoints,new LinearLayout.LayoutParams(-1,-2));
  showEndpoints.setOnClickListener(v->{
   ((android.view.inputmethod.InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(q.getWindowToken(),0);
   existing.dismiss();showChart();
  });
  parent.addView(p,new LinearLayout.LayoutParams(-1,-2));
  installResizableControls(parent,viewport,controls,"plannerControlsFraction","plannerControlsLastFraction","Journey search controls");
  View grip=parent.getChildAt(parent.getChildCount()-1);
  parent.addView(endpointBar,new LinearLayout.LayoutParams(-1,-2));parent.addView(l,new LinearLayout.LayoutParams(-1,0,1));l.setVisibility(View.VISIBLE);
  switchTab[0]=()->{p.setVisibility(View.VISIBLE);controls.setVisibility(View.VISIBLE);grip.setVisibility(View.VISIBLE);parent.requestLayout();};
 }else{p.addView(l,new LinearLayout.LayoutParams(-1,0,1));p.setMinimumHeight(600);}AlertDialog d=inline?existing:new AlertDialog.Builder(this).setTitle(i==9?"Choose start":i==8?"Choose final destination":"Choose board "+(i+1)).setView(p).setNegativeButton("Cancel",null).setNeutralButton("Clear",(x,y)->{if(i>=8){saveEndpoint(i,null);return;}resetFrom(Math.max(0,i-1));stations[i]=null;getPreferences(0).edit().remove("board:"+i).apply();buildBoards(visible);}).create();ArrayList<String[]> found=new ArrayList<>();int[] token={0};android.os.CancellationSignal[] pending={null};Runnable cancelDirections=()->{if(pending[0]!=null)pending[0].cancel();};Runnable[] lookupRetry={null};Runnable lookup=()->{handler.removeCallbacks(lookupRetry[0]);if(!d.isShowing())return;cancelDirections.run();int g=++token[0];String term=q.getText().toString().trim();final boolean nearby=inline&&term.isEmpty();final int endpointMode=mode[0];final boolean endpointNearby=false;android.location.Location fix=stationGps==null?null:stationGps.fix;final double[] live=fix==null?null:new double[]{fix.getLatitude(),fix.getLongitude()};if(nearby&&live==null){if(start!=null||destination!=null){pickerAddressRows(l,found,Collections.emptyList(),bookmarkTap,d);handler.postDelayed(lookupRetry[0],2000);return;}found.clear();l.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_list_item_1,Collections.singletonList("Waiting for current location…")));l.setVisibility(View.VISIBLE);handler.postDelayed(lookupRetry[0],2000);return;}boolean restrict=i<8&&!all.isChecked()&&term.isEmpty()&&i==0;String[] origin=start,end=destination,previous=i>0&&i<8?stations[i-1]:null;Set<String> nets=new HashSet<>();for(String n:NETWORKS)if(enabled(n))nets.add(n);worker.execute(()->{ArrayList<String[]> rows=new ArrayList<>();double[] a=coords(origin),b=coords(end);String geo="";ArrayList<String> args=new ArrayList<>();if(restrict&&a!=null){double[] z=i==0||b==null?a:b;double pad=corridorKm/111.0;geo=" AND CAST(c AS REAL) BETWEEN ? AND ? AND CAST(e AS REAL) BETWEEN ? AND ?";args.add(""+(Math.min(a[0],z[0])-pad));args.add(""+(Math.max(a[0],z[0])+pad));args.add(""+(Math.min(a[1],z[1])-pad*1.4));args.add(""+(Math.max(a[1],z[1])+pad*1.4));}double[] reference=endpointNearby?(endpointMode==9?(a==null?live:a):b):inline?live:i==0?a:i<8?(previous==null?a:coords(previous)):null;Map<String,Double> distances=new HashMap<>();if(endpointNearby&&reference==null){runOnUiThread(()->{if(d.isShowing()&&g==token[0]){found.clear();l.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_list_item_1,Collections.singletonList("Enter a stop, station or address to select this endpoint.")));}});return;}if(nearby||endpointNearby){double pad=5.0/111.0;double lonPad=pad/Math.max(.1,Math.cos(Math.toRadians(reference[0])));geo=" AND CAST(c AS REAL) BETWEEN ? AND ? AND CAST(e AS REAL) BETWEEN ? AND ?";args.add(""+(reference[0]-pad));args.add(""+(reference[0]+pad));args.add(""+(reference[1]-lonPad));args.add(""+(reference[1]+lonPad));}try(Cursor c=feed.getReadableDatabase().rawQuery("SELECT feed,a,b,c,e FROM data WHERE kind='stops'"+geo,args.toArray(new String[0]))){while(c.moveToNext())if(nets.contains(c.getString(0))&&stopMatches(c.getString(2),c.getString(1),term)){String[] item={c.getString(0),c.getString(1),c.getString(2)};double m=Double.POSITIVE_INFINITY;try{m=metres(reference,new double[]{Double.parseDouble(c.getString(3)),Double.parseDouble(c.getString(4))});}catch(Exception ignored){}if((nearby||endpointNearby)&&m>5000)continue;distances.put(item[0]+":"+item[1],m);rows.add(item);if((nearby||endpointNearby)&&rows.size()>20){String[] far=Collections.max(rows,Comparator.comparingDouble(x->distances.get(x[0]+":"+x[1])));rows.remove(far);distances.remove(far[0]+":"+far[1]);}}}catch(Exception ignored){}if(inline){if(term.isEmpty())rows.sort(Comparator.comparing(x->x[2],String.CASE_INSENSITIVE_ORDER));else rows.sort(Comparator.<String[]>comparingInt(x->journeyMatchRank(x[2],x[1],term)).thenComparingDouble(x->distances.getOrDefault(x[0]+":"+x[1],Double.POSITIVE_INFINITY)).thenComparing(x->x[2],String.CASE_INSENSITIVE_ORDER));}else rows.sort(Comparator.<String[]>comparingDouble(x->distances.getOrDefault(x[0]+":"+x[1],Double.POSITIVE_INFINITY)).thenComparingInt(x->x[2].toLowerCase(Locale.ROOT).matches(".*(station|terminal).*")?0:1).thenComparing(x->x[2]));if(rows.size()>100)rows.subList(100,rows.size()).clear();if(!nearby&&!endpointNearby&&!restrict&&nets.contains("GO")&&feed.count("GO")==0){Set<String> names=new TreeSet<>();for(int k=0;k<trips.length();k++){Iterator<String> it=trips.optJSONObject(k).optJSONObject("times").keys();while(it.hasNext())names.add(it.next());}for(String name:names)if(name.toLowerCase(Locale.ROOT).contains(term.toLowerCase(Locale.ROOT)))rows.add(new String[]{"PDF",name,name});}runOnUiThread(()->{if(!d.isShowing()||g!=token[0])return;if(inline)pinPickerEndpoints(rows);found.clear();found.addAll(rows);ArrayList<String> labels=new ArrayList<>();for(String[] x:rows)labels.add(x[2]+distanceLabel(distances.getOrDefault(x[0]+":"+x[1],Double.POSITIVE_INFINITY))+"\n"+operatorName(x[0])+" · Stop "+x[1]);final String[] compass=new String[rows.size()];Arrays.fill(compass,"✥ MULTI");
 ArrayAdapter<String> adapter=new ArrayAdapter<String>(this,android.R.layout.simple_list_item_1,labels){@Override public View getView(int position,View convertView,android.view.ViewGroup parent){LinearLayout row=new LinearLayout(MainActivity.this);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp46(16),dp46(8),dp46(12),dp46(8));row.setMinimumHeight(dp46(48));TextView indicator=new TextView(MainActivity.this);indicator.setTextColor(0xffe6dda3);indicator.setTextSize(13);indicator.setText(digitalText(compass[position]));indicator.setContentDescription(compass[position].equals("✥ MULTI")?"Multiple or undetermined directions":compass[position]);row.addView(indicator,new LinearLayout.LayoutParams(dp46(76),-2));TextView label=new TextView(MainActivity.this);label.setTextSize(16);String display=getItem(position);int split=display.indexOf('\n');android.text.SpannableString styled=new android.text.SpannableString(display);if(split>=0){styled.setSpan(new android.text.style.RelativeSizeSpan(0.82f),split+1,display.length(),0);styled.setSpan(new android.text.style.ForegroundColorSpan(0xffbdbdbd),split+1,display.length(),0);}if(inline){android.text.SpannableStringBuilder boardStyle=new android.text.SpannableStringBuilder(digitalText((split>=0?display.substring(0,split):display).toUpperCase(java.util.Locale.ROOT)));if(split>=0){int detailStart=boardStyle.length();boardStyle.append(display.substring(split));boardStyle.setSpan(new android.text.style.RelativeSizeSpan(0.82f),detailStart,boardStyle.length(),0);boardStyle.setSpan(new android.text.style.ForegroundColorSpan(0xffbdbdbd),detailStart,boardStyle.length(),0);}label.setTextColor(0xffe6dda3);label.setText(boardStyle);}else label.setText(styled);row.addView(label,new LinearLayout.LayoutParams(0,-2,1));if(inline)stylePickerBookmark(row,rows.get(position),bookmarkTap,d,()->"All");else addResultMapIcon(row,rows.get(position),d,()->"All");return row;}};
 l.setAdapter(adapter);if(inline)l.setVisibility(View.VISIBLE);android.os.CancellationSignal signal=new android.os.CancellationSignal();pending[0]=signal;
 if(true)stopDirectionWorker.executeLatest(d,()->{for(int k=0;k<rows.size()&&!signal.isCanceled();k++){final int index=k;final String value=stopDirection(rows.get(k),signal);if(signal.isCanceled())break;runOnUiThread(()->{if(!d.isShowing()||g!=token[0]||signal.isCanceled())return;compass[index]=value;adapter.notifyDataSetChanged();});}});});});};lookupRetry[0]=lookup;tabLookup[0]=lookup;java.util.function.IntConsumer highlight=active->{if(inline){addr.setBackgroundColor(active==9?0xff50451b:0x00000000);stopSearch.setBackgroundColor(active==8?0xff50451b:0x00000000);addr.setSelected(active==9);stopSearch.setSelected(active==8);}};if(inline){
 for(Button bookmark:new Button[]{addr,stopSearch}){final int endpoint=bookmark==addr?9:8;final float[] down={0,0};final boolean[] dragging={false};java.util.function.BooleanSupplier begin=()->{if(dragging[0])return true;dragging[0]=bookmark.startDragAndDrop(android.content.ClipData.newPlainText("Journey bookmark",endpoint==9?"Start":"End"),new View.DragShadowBuilder(bookmark),Integer.valueOf(endpoint),0);if(dragging[0])bookmark.setPressed(false);return dragging[0];};bookmark.setOnLongClickListener(v->begin.getAsBoolean());bookmark.setOnTouchListener((v,e)->{switch(e.getActionMasked()){case android.view.MotionEvent.ACTION_DOWN:down[0]=e.getRawX();down[1]=e.getRawY();dragging[0]=false;v.getParent().requestDisallowInterceptTouchEvent(true);return false;case android.view.MotionEvent.ACTION_MOVE:if(!dragging[0]&&Math.hypot(e.getRawX()-down[0],e.getRawY()-down[1])>android.view.ViewConfiguration.get(MainActivity.this).getScaledTouchSlop()){if(begin.getAsBoolean()){android.view.MotionEvent cancel=android.view.MotionEvent.obtain(e);cancel.setAction(android.view.MotionEvent.ACTION_CANCEL);v.onTouchEvent(cancel);cancel.recycle();return true;}}return dragging[0];case android.view.MotionEvent.ACTION_UP:case android.view.MotionEvent.ACTION_CANCEL:v.getParent().requestDisallowInterceptTouchEvent(false);return dragging[0];default:return false;}});}
 l.setOnDragListener((v,event)->{switch(event.getAction()){
 case android.view.DragEvent.ACTION_DRAG_STARTED:return event.getLocalState() instanceof Integer;
 case android.view.DragEvent.ACTION_DRAG_LOCATION:case android.view.DragEvent.ACTION_DRAG_ENTERED:{int pos=l.pointToPosition((int)event.getX(),(int)event.getY());for(int k=0;k<l.getChildCount();k++)l.getChildAt(k).setBackgroundColor(k+l.getFirstVisiblePosition()==pos?0x557eaa55:(k+l.getFirstVisiblePosition()<found.size()&&(pickerSame(found.get(k+l.getFirstVisiblePosition()),start)||pickerSame(found.get(k+l.getFirstVisiblePosition()),destination))?0xff50451b:0x00000000));return true;}
 case android.view.DragEvent.ACTION_DRAG_EXITED:case android.view.DragEvent.ACTION_DRAG_ENDED:for(int k=0;k<l.getChildCount();k++)l.getChildAt(k).setBackgroundColor(k+l.getFirstVisiblePosition()<found.size()&&(pickerSame(found.get(k+l.getFirstVisiblePosition()),start)||pickerSame(found.get(k+l.getFirstVisiblePosition()),destination))?0xff50451b:0x00000000);return true;
 case android.view.DragEvent.ACTION_DROP:{int pos=l.pointToPosition((int)event.getX(),(int)event.getY());if(pos<0||pos>=found.size())return false;int endpoint=(Integer)event.getLocalState();String[] selected=found.get(pos).clone();mode[0]=endpoint;if(endpoint==9){start=selected;updateStart();}else destination=selected;getPreferences(0).edit().putString(endpoint==9?"start":"destination",new JSONArray(Arrays.asList(selected)).toString()).apply();mapWaypoints.clear();lastStop=null;updateLast();updateDestination();refreshStationMap();refreshLabels.run();highlight.accept(endpoint);lookup.run();l.setSelection(0);return true;}
 default:return true;}});
 }all.setOnCheckedChangeListener((v,on)->lookup.run());if(inline){highlight.accept(mode[0]);q.setHint(mode[0]==8?"Type destination address or station":"Type start address or station");stopSearch.setOnClickListener(v->{boolean changed=mode[0]!=8;highlight.accept(8);mode[0]=8;if(changed){q.requestFocus();return;}String term=q.getText().toString().trim();q.setHint("Type destination address or station");if(term.isEmpty()){lookup.run();q.requestFocus();((android.view.inputmethod.InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).showSoftInput(q,android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);}else{cancelDirections.run();handler.removeCallbacks(lookup);int g=++token[0];found.clear();l.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_list_item_1,Collections.singletonList("Looking up address…")));l.setVisibility(View.VISIBLE);address(8,term,matches->{if(!d.isShowing()||g!=token[0])return;if(matches.isEmpty()){found.clear();l.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_list_item_1,Collections.singletonList("No online address matches. Try another search.")));l.setVisibility(View.VISIBLE);return;}pickerAddressRows(l,found,matches,bookmarkTap,d);l.setVisibility(View.VISIBLE);});}});java.util.function.IntConsumer clearOne=endpoint->{highlight.accept(mode[0]);clearEndpointMarkersNow();if(endpoint==9){start=null;updateStart();}else{destination=null;updateDestination();}getPreferences(0).edit().remove(endpoint==9?"start":"destination").apply();mapWaypoints.clear();lastStop=null;updateLast();refreshStationMap();refreshLabels.run();mode[0]=9;highlight.accept(9);q.setHint("Type start address or station");q.setText("");lookup.run();};clearStart.setOnClickListener(v->clearOne.accept(9));clearStop.setOnClickListener(v->clearOne.accept(8));clearEndpoints.setOnClickListener(v->{highlight.accept(mode[0]);clearEndpointMarkersNow();start=null;destination=null;mapWaypoints.clear();lastStop=null;updateLast();updateStart();refreshLabels.run();updateDestination();getPreferences(0).edit().remove("start").remove("destination").apply();refreshStationMap();mode[0]=9;highlight.accept(9);q.setHint("Type start address or station");q.setText("");lookup.run();});}addr.setOnClickListener(v->{String term=q.getText().toString().trim();if(!inline){d.dismiss();address(mode[0],term);return;}boolean changed=mode[0]!=9;highlight.accept(9);mode[0]=9;if(changed){q.requestFocus();return;}q.setHint("Type start address or station");if(term.isEmpty()){lookup.run();q.requestFocus();((android.view.inputmethod.InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).showSoftInput(q,android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);return;}cancelDirections.run();handler.removeCallbacks(lookup);int g=++token[0];found.clear();l.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_list_item_1,Collections.singletonList("Looking up address…")));l.setVisibility(View.VISIBLE);address(9,term,matches->{if(!d.isShowing()||g!=token[0])return;if(matches.isEmpty()){found.clear();l.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_list_item_1,Collections.singletonList("No online address matches. Try another search.")));l.setVisibility(View.VISIBLE);return;}pickerAddressRows(l,found,matches,bookmarkTap,d);l.setVisibility(View.VISIBLE);});});if(inline){q.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);q.setOnEditorActionListener((view,action,event)->{if(action==android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH||(event!=null&&event.getKeyCode()==android.view.KeyEvent.KEYCODE_ENTER&&event.getAction()==android.view.KeyEvent.ACTION_DOWN)){if(!q.getText().toString().trim().isEmpty()){(mode[0]==8?stopSearch:addr).performClick();((android.view.inputmethod.InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(q.getWindowToken(),0);}return true;}return false;});}q.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int f){}public void onTextChanged(CharSequence s,int a,int b,int c){cancelDirections.run();token[0]++;handler.removeCallbacks(lookup);found.clear();l.setAdapter(null);handler.postDelayed(lookup,350);}public void afterTextChanged(android.text.Editable e){}});l.setOnItemClickListener((a,v,pos,id)->{if(pos>=found.size())return;if(i>=8){String[] selected=found.get(pos);highlight.accept(mode[0]);if(inline&&q.getText().toString().trim().isEmpty()){d.dismiss();openStationBoard(selected,Long.MIN_VALUE,false,false,false,"All",true);}else{if(inline){int endpoint=mode[0];if(endpoint==9){start=selected;updateStart();}else destination=selected;getPreferences(0).edit().putString(endpoint==9?"start":"destination",new JSONArray(Arrays.asList(selected)).toString()).apply();mapWaypoints.clear();lastStop=null;updateLast();refreshStationMap();}else saveEndpoint(mode[0],selected);if(inline){refreshLabels.run();updateDestination();q.setHint(mode[0]==8?"Type destination address or station":"Type start address or station");q.setText("");lookup.run();}else d.dismiss();}return;}String[] station=found.get(pos);d.dismiss();setBoardStation(i,station,null);});d.setOnDismissListener(x->{cancelDirections.run();token[0]++;handler.removeCallbacks(lookup);});if(!inline){d.show();lookup.run();}else handler.post(()->{if(!d.isShowing())return;Button footer=d.getButton(AlertDialog.BUTTON_POSITIVE);footer.setAllCaps(false);footer.setTextColor(0xffe5b52c);android.graphics.drawable.Drawable broom=new android.graphics.drawable.Drawable(){final android.graphics.Paint paint=new android.graphics.Paint(3);public void draw(android.graphics.Canvas c){android.graphics.Rect b=getBounds();c.save();c.translate(b.left,b.top);c.scale(b.width()/24f,b.height()/24f);paint.setColor(0xffe5b52c);paint.setStrokeWidth(2);paint.setStrokeCap(android.graphics.Paint.Cap.ROUND);c.drawLine(18,3,11,12,paint);android.graphics.Path path=new android.graphics.Path();path.moveTo(8,10);path.lineTo(15,15);path.lineTo(10,22);path.lineTo(2,16);path.close();c.drawPath(path,paint);c.restore();}public void setAlpha(int a){paint.setAlpha(a);}public void setColorFilter(android.graphics.ColorFilter f){paint.setColorFilter(f);}public int getOpacity(){return android.graphics.PixelFormat.TRANSLUCENT;}};broom.setBounds(0,0,dp46(22),dp46(22));footer.setCompoundDrawables(broom,null,null,null);footer.setCompoundDrawablePadding(dp46(6));footer.setOnClickListener(v->clearEndpoints.performClick());switchTab[0].run();lookup.run();});}
 void applyArea(){buildExplorer();refreshStationMap();}
 protected void onDestroy(){
  releasingResources=true;gpsForeground=false;
  if(sharedLocation!=null)sharedLocation.setActive(false);
  if(automaticChartCancel!=null)automaticChartCancel.cancel();
  if(exploreCancel!=null)exploreCancel.cancel();if(finderCancel!=null)finderCancel.cancel();
  addressToken++;mapGeneration++;finderGeneration++;
  addressWorker.shutdownNow();finderWorker.shutdownNow();exploreWorker.shutdownNow();stopDirectionWorker.shutdownNow();imageryWorker.shutdownNow();
  worker.shutdownNow();importWorker.shutdown(); // allow accepted data/backup writes to complete
  for(Dialog board:new ArrayList<>(activeDepartureBoards))board.dismiss();
  if(currentJourneyDialog!=null)currentJourneyDialog.dismiss();
  if(addressProgress!=null)addressProgress.dismiss();
  for(GpsSession g:new ArrayList<>(gpsSessions))g.close();
  for(MapView map:new ArrayList<>(journeyMaps))disposeJourneyMap(map);
  if(stationMap!=null)stationMap.onDestroy();
  handler.removeCallbacksAndMessages(null);gpsRowTicks.clear();retainedBoardMatches.clear();trimResourceCaches();
  // Close only when existing SQLite cursors/writers have finished.
  final Feed closingFeed=feed;
  final ResourceExecutor[] queues={worker,importWorker,addressWorker,finderWorker,exploreWorker,stopDirectionWorker,imageryWorker};
  new Thread(()->{try{for(ResourceExecutor queue:queues)while(!queue.awaitTermination(30,java.util.concurrent.TimeUnit.SECONDS)){}if(closingFeed!=null)closingFeed.close();}catch(InterruptedException interrupted){Thread.currentThread().interrupt();}},"transit-resource-cleanup").start();
  super.onDestroy();
 }
 protected void onActivityResult(int request,int result,android.content.Intent data){super.onActivityResult(request,result,data);if(request>=60&&request<65){if(result==RESULT_OK&&data!=null&&data.getData()!=null){String n=NETWORKS[request-60];runImports(new String[]{n},new String[]{null},data.getData());}return;}if(request>=70&&request<85){if(result==RESULT_OK&&data!=null&&data.getData()!=null)saveRealtimeSnapshot(request,data.getData());return;}if(request==55){if(result==RESULT_OK&&data!=null&&data.getData()!=null)runImports(new String[]{"YRT"},new String[]{null},data.getData());return;}if(request==53||request==54){if(result==RESULT_OK&&data!=null&&data.getData()!=null){if(request==53)backupOperation(data.getData(),false);else new AlertDialog.Builder(this).setTitle("Restore backup?").setMessage("This replaces saved preferences and, for a complete backup, imported transit data. Export your current data first.").setNegativeButton("Cancel",null).setPositiveButton("Restore",(d,w)->backupOperation(data.getData(),true)).show();}return;}if(request==52){if(result==RESULT_OK&&data!=null){try(java.io.OutputStream out=getContentResolver().openOutputStream(data.getData())){if(out==null)throw new java.io.IOException("Cannot open export");out.write(diagnosticText().getBytes(java.nio.charset.StandardCharsets.UTF_8));}catch(Exception e){showActionProblem("Export failed","Export failed: "+e.getClass().getSimpleName());}}return;}if(request!=51||result!=RESULT_OK||data==null)return;android.net.Uri uri=data.getData();EditText input=new EditText(this);input.setHint("GO, TTC, DRT, YRT or UP");new AlertDialog.Builder(this).setTitle("Name this transit feed").setView(input).setNegativeButton("Cancel",null).setPositiveButton("Import",(dialog,which)->{String name=input.getText().toString().trim().toUpperCase(java.util.Locale.ROOT);if(!name.isEmpty())runImports(new String[]{name},new String[]{null},uri);}).show();}
 boolean enabled(String name){return getPreferences(0).getBoolean("show:"+name,true);}
 static String operatorName(String code){if(code==null)return "";switch(code){case "GO":return "GO Transit";case "DRT":return "Durham Region Transit";case "TTC":return "Toronto Transit Commission";case "YRT":return "York Region Transit";case "UP":return "Union Pearson Express";case "PDF":return "PDF timetable";case "ADDRESS":return "Address";default:return code;}}
 static final String[] NETWORKS={"GO","TTC","DRT","UP","YRT"};
 static final String[] URLS={"https://assets.metrolinx.com/raw/upload/Documents/Metrolinx/Open%20Data/GO-GTFS.zip","https://ckan0.cf.opendata.inter.prod-toronto.ca/dataset/7795b45e-e65a-4465-81fc-c36b9dfff169/resource/cfb6b2b8-6191-41e3-bda1-b175c51148cb/download/TTC%20Routes%20and%20Schedules%20Data.zip","https://maps.durham.ca/OpenDataGTFS/GTFS_Durham_TXT.zip","https://assets.metrolinx.com/raw/upload/Documents/Metrolinx/Open%20Data/UP-GTFS.zip",null};
 boolean downloading=false;
 boolean transitSetupPromptedThisSession=false;
 void startupTransitSetup(){
  if(isDestroyed()||isFinishing()||downloading||transitSetupPromptedThisSession)return;
  transitSetupPromptedThisSession=true;
  StringBuilder status=new StringBuilder(); boolean missing=false;
  for(String n:NETWORKS){int count=feed.count(n);status.append(operatorName(n)).append(": ").append(count>0?"Installed ("+count+" stops)":"Not installed").append("\n");if(count==0)missing=true;}
  if(!missing)return;
  status.append("\nOpen Settings → Transit Data & Backup to download individual providers or import a timetable. No downloads start automatically.");
  new AlertDialog.Builder(this).setTitle("Transit data availability").setMessage(status.toString()).setPositiveButton("Open Transit Data Settings",(d,w)->networkManager()).setNeutralButton("Restore from Backup",(d,w)->launchBackupChoice(3)).setNegativeButton("Later",null).show();
 }
 static final String YRT_FORM="https://forms.yrt.ca/YRT-GTFS-Data";
 void openYrtWebsite(){try{startActivity(new android.content.Intent(android.content.Intent.ACTION_VIEW,android.net.Uri.parse(YRT_FORM)));}catch(android.content.ActivityNotFoundException e){new AlertDialog.Builder(this).setTitle("Official YRT website").setMessage(YRT_FORM).setPositiveButton("OK",null).show();}}
 void pickYrtArchive(){if(downloading)return;android.content.Intent i=new android.content.Intent(android.content.Intent.ACTION_OPEN_DOCUMENT);i.setType("*/*");i.addCategory(android.content.Intent.CATEGORY_OPENABLE);startActivityForResult(i,55);}
 void showYrtAccess(){if(isDestroyed()||isFinishing()||downloading)return;new AlertDialog.Builder(this).setTitle("YRT Data Access").setMessage("York Region Transit requires registration and acceptance of its Open Data Licence Agreement.\n\n1. Open the official YRT website. Enter your name, phone and email. If you have no company, try Not Applicable (N/A). Review and accept the licence on the website.\n2. Download YRT scheduled GTFS data (ZIP).\n3. Return here and choose Import YRT ZIP.\n\nYour registration details are entered directly on YRT's website, not stored by TransitExplorer. Existing schedules are retained if validation fails.").setPositiveButton("Open official website",(d,w)->{openYrtWebsite();showYrtAccess();}).setNeutralButton("Import YRT ZIP",(d,w)->pickYrtArchive()).setNegativeButton("Skip YRT",null).show();}

 void providerLink(String url){try{startActivity(new android.content.Intent(android.content.Intent.ACTION_VIEW,android.net.Uri.parse(url)));}catch(Exception e){showActionProblem("Cannot open website","No browser available");}}
 static final String[] PROVIDER_PAGES={"https://www.metrolinx.com/en/about-us/open-data","https://open.toronto.ca/dataset/ttc-routes-and-schedules/","https://www.durhamregiontransit.com/","https://www.metrolinx.com/en/about-us/open-data",YRT_FORM};
 void providerPick(int request){android.content.Intent i=new android.content.Intent(android.content.Intent.ACTION_OPEN_DOCUMENT);i.setType("*/*");i.addCategory(android.content.Intent.CATEGORY_OPENABLE);startActivityForResult(i,request);}
 void gridAction(LinearLayout p,String label,Runnable action){Button b=supportButton(label,false);supportAdd(p,b,5);b.setOnClickListener(v->action.run());}
 void networkManager(){
 if(downloading)return;Dialog dialog=new Dialog(this);dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
 LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp46(12),dp46(10),dp46(12),dp46(10));panel.setBackground(goldPanel(0xff202226,24));
 LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);panel.addView(header);header.addView(supportText("Transit Data & Backup",0xffe5b52c,22,true),new LinearLayout.LayoutParams(0,-2,1));Button close=supportButton("×",false);close.setMinWidth(0);close.setMinimumWidth(0);close.setContentDescription("Close");header.addView(close,new LinearLayout.LayoutParams(dp46(48),dp46(48)));close.setOnClickListener(v->dialog.dismiss());
 ScrollView sc=new ScrollView(this);sc.setVerticalScrollBarEnabled(false);sc.setHorizontalScrollBarEnabled(false);sc.setVerticalScrollBarEnabled(false);LinearLayout.LayoutParams scrollParams=new LinearLayout.LayoutParams(-1,0,1);scrollParams.topMargin=dp46(12);panel.addView(sc,scrollParams);LinearLayout body=new LinearLayout(this);body.setOrientation(1);sc.addView(body);
 LinearLayout backups=new LinearLayout(this);body.addView(backups);for(int j=0;j<2;j++){final int k=j;Button b=supportButton(j==0?"Create Backup":"Restore Backup",false);backups.addView(b,new LinearLayout.LayoutParams(0,-2,1));b.setOnClickListener(v->{dialog.dismiss();launchBackupChoice(k==0?0:3);});}
 supportAdd(body,supportText("Transit Networks",0xffe5b52c,18,true),12);
 int cols=getResources().getConfiguration().screenWidthDp>=500?2:1;LinearLayout row=null;
 for(int i=0;i<NETWORKS.length;i++){final int k=i;String n=NETWORKS[i];if(i%cols==0){row=new LinearLayout(this);row.setBaselineAligned(false);body.addView(row);}LinearLayout card=new LinearLayout(this);card.setOrientation(1);card.setPadding(dp46(8),dp46(8),dp46(8),dp46(8));card.setBackground(goldPanel(0xff303236,14));LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(0,-2,1);cp.setMargins(dp46(3),dp46(5),dp46(3),dp46(5));row.addView(card,cp);
 supportAdd(card,supportText(n,0xffe5b52c,20,true),0);supportAdd(card,supportText(operatorName(n),0xffeeeeee,14,false),2);int count=feed.count(n);supportAdd(card,supportText(count+" stops stored",count>0?0xff69c58b:0xffe5b52c,13,false),4);
 if(count>0){
  long updated=getPreferences(0).getLong("updated:"+n,0L);String source=getPreferences(0).getString("source:"+n,"");
  String date=updated>0?java.time.Instant.ofEpochMilli(updated).atZone(java.time.ZoneId.of("America/Toronto")).toLocalDate().toString():"Unknown";
  supportAdd(card,supportText(("Local file".equals(source)?"Imported: ":"Last updated: ")+date,0xffcccccc,13,false),2);
  LocalDate first=null,last=null;try{first=firstServiceDate(n);}catch(Exception ignored){}try{last=lastServiceDate(n);}catch(Exception ignored){}
  supportAdd(card,supportText("Valid from: "+(first==null?"Unknown":first.toString()),0xffcccccc,13,false),2);
  supportAdd(card,supportText("Valid until: "+(last==null?"Unknown":last.toString()),0xffcccccc,13,false),2);
  LocalDate today=LocalDate.now(java.time.ZoneId.of("America/Toronto"));boolean expired=last!=null&&last.isBefore(today),future=first!=null&&first.isAfter(today);String validity=expired?"Timetable expired":future?"Timetable not yet effective":first==null||last==null?"Validity unknown":"Within timetable date range";
  supportAdd(card,supportText(validity,expired?0xffff8a80:future||first==null||last==null?0xffe5b52c:0xff69c58b,13,false),2);
 }
 if(URLS[k]!=null)gridAction(card,"Download / Update",()->{dialog.dismiss();runImports(new String[]{n},new String[]{URLS[k]},null);});else gridAction(card,"YRT Data Access",()->{dialog.dismiss();showYrtAccess();});
 gridAction(card,"Official Website",()->providerLink(PROVIDER_PAGES[k]));gridAction(card,"Import GTFS ZIP",()->{dialog.dismiss();providerPick(60+k);});
 LinearLayout extras=new LinearLayout(this);extras.setOrientation(1);extras.setVisibility(View.GONE);Button expand=supportButton("Real-Time Data ▾",false);supportAdd(card,expand,6);card.addView(extras);expand.setOnClickListener(v->{boolean open=extras.getVisibility()!=View.VISIBLE;extras.setVisibility(open?View.VISIBLE:View.GONE);expand.setText(open?"Real-Time Data ▴":"Real-Time Data ▾");});
 String[] types={"Trip Updates","Vehicle Positions","Service Alerts"};for(int t=0;t<3;t++){final int type=t;supportAdd(extras,supportText(types[t],0xffe5b52c,14,true),8);java.io.File f=new java.io.File(getFilesDir(),"realtime-"+n+"-"+t+".pb");supportAdd(extras,supportText(f.exists()?"Saved snapshot • "+f.length()+" bytes • not used for live predictions":"No snapshot stored",0xffb5bac3,12,false),2);gridAction(extras,"Provider Download",()->providerLink(PROVIDER_PAGES[k]));gridAction(extras,"Import File",()->{dialog.dismiss();providerPick(70+k*3+type);});}
 if(i==NETWORKS.length-1&&cols==2)row.addView(new View(this),new LinearLayout.LayoutParams(0,1,1));}
 dialog.setContentView(panel);dialog.show();Window w=dialog.getWindow();if(w!=null){w.setBackgroundDrawableResource(android.R.color.transparent);w.setLayout((int)(getResources().getDisplayMetrics().widthPixels*.96),(int)(getResources().getDisplayMetrics().heightPixels*.90));}}
 void saveRealtimeSnapshot(int request,android.net.Uri uri){int idx=request-70;java.io.File target=new java.io.File(getFilesDir(),"realtime-"+NETWORKS[idx/3]+"-"+(idx%3)+".pb");importWorker.execute(()->{java.io.File tmp=null;String result;try{tmp=java.io.File.createTempFile("rt-",".pb",getFilesDir());try(java.io.InputStream in=getContentResolver().openInputStream(uri)){copyArchive(in,tmp,-1,(a,b,c)->{},"Reading snapshot");}if(tmp.length()==0)throw new java.io.IOException("Empty file");try(java.io.InputStream in=new java.io.FileInputStream(tmp)){if(in.read()!=10)throw new java.io.IOException("Expected GTFS-Realtime protobuf header");}if(!tmp.renameTo(target))throw new java.io.IOException("Cannot save snapshot");result=null;}catch(Exception e){result="Import failed: "+e.getMessage();}finally{if(tmp!=null)tmp.delete();}final String msg=result;runOnUiThread(()->{if(!isDestroyed()&&!isFinishing()){networkManager();if(msg!=null)showActionProblem("Real-time import failed",msg);}});});}


 interface ImportProgress {void update(String stage,long done,long total);}
 void runImports(String[] ns,String[] urls,android.net.Uri uri){runImports(ns,urls,uri,null);}
 void runImports(String[] ns,String[] urls,android.net.Uri uri,Runnable after){
  if(downloading)return;downloading=true;
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp46(20),dp46(12),dp46(20),dp46(12));
  TextView stage=new TextView(this),detail=new TextView(this);panel.addView(stage);
  ProgressBar bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(1000);bar.setIndeterminate(true);bar.setProgressTintList(android.content.res.ColorStateList.valueOf(0xffe5b52c));bar.setIndeterminateTintList(android.content.res.ColorStateList.valueOf(0xffe5b52c));panel.addView(bar);panel.addView(detail);
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Transit data update").setView(panel).setCancelable(false).create();dialog.show();dialog.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
  if(!importWorker.offer(()->{StringBuilder report=new StringBuilder();for(int i=0;i<ns.length;i++){String n=ns[i],u=urls[i];final String prefix=(i+1)+" / "+ns.length+" • "+n+" • ";java.io.File tmp=null;
   ImportProgress progress=(name,done,total)->runOnUiThread(()->{if(isDestroyed())return;stage.setText(prefix+name);bar.setIndeterminate(total<=0);if(total>0)bar.setProgress((int)Math.min(999,1000.0*done/total));detail.setText(String.format(Locale.ROOT,"%.2f MiB%s",done/1048576.0,total>0?String.format(Locale.ROOT," / %.2f MiB (%.1f%%)",total/1048576.0,Math.min(99.9,100.0*done/total)):" processed"));});
   try{tmp=java.io.File.createTempFile("gtfs-",".zip",getCacheDir());String used="Local file";if(u!=null){String[] candidates=new String[]{u};StringBuilder errors=new StringBuilder();boolean ok=false;for(String candidate:candidates){try{String label=candidate.equals(u)?"Official source":"Mobility Database archive";downloadArchive(candidate,tmp,progress,label);progress.update("Validating archive",0,-1);validateArchive(tmp);used=label;ok=true;break;}catch(Exception ex){errors.append(candidate).append(": ").append(ex.getMessage()).append("; ");}}if(!ok)throw new java.io.IOException(errors.toString());}else{long size=-1;try(android.database.Cursor c=getContentResolver().query(uri,new String[]{android.provider.OpenableColumns.SIZE},null,null,null)){if(c!=null&&c.moveToFirst()&&!c.isNull(0))size=c.getLong(0);}try(java.io.InputStream in=getContentResolver().openInputStream(uri)){copyArchive(in,tmp,size,progress,"Reading local archive");}progress.update("Validating archive",0,-1);validateArchive(tmp);}
   final long archiveSize=tmp.length();progress.update("Importing schedules",0,archiveSize);try(java.io.InputStream in=new java.io.FileInputStream(tmp)){feed.load(new java.io.FilterInputStream(in){long done=0,last=0;void tick(int count){if(count>0){done+=count;long now=android.os.SystemClock.elapsedRealtime();if(now-last>=250){last=now;progress.update("Importing schedules (archive bytes)",done,totalSize);}}}final long totalSize=archiveSize;public int read()throws java.io.IOException{int v=super.read();tick(v<0?0:1);return v;}public int read(byte[] b,int o,int l)throws java.io.IOException{int v=super.read(b,o,l);tick(v);return v;}},n);}getPreferences(0).edit().putLong("updated:"+n,System.currentTimeMillis()).putString("source:"+n,used).apply();report.append(n).append(": SUCCESS — ").append(String.format(Locale.ROOT,"%.2f MiB archive",tmp.length()/1048576.0)).append(" via ").append(used).append("\n").append(feed.summary(n)).append("\n");
   }catch(Exception e){report.append(n).append(": FAILED — ").append(e.toString()).append("\n");}finally{if(tmp!=null)tmp.delete();}}
   runOnUiThread(()->{downloading=false;if(isDestroyed())return;dialog.dismiss();applyArea();new AlertDialog.Builder(this).setTitle("Import results").setMessage(report.toString()).setPositiveButton("OK",(d,w)->{if(after!=null)after.run();}).setCancelable(after==null).show();});})){downloading=false;dialog.dismiss();workloadBusy();}
 }
 static void copyArchive(java.io.InputStream in,java.io.File tmp,long expected,ImportProgress progress,String stage)throws java.io.IOException{if(in==null)throw new java.io.IOException("Cannot open file");long total=0,last=0;progress.update(stage,0,expected);try(java.io.OutputStream out=new java.io.FileOutputStream(tmp)){byte[] buf=new byte[65536];int len;while((len=in.read(buf))!=-1){total+=len;if(total>500000000L)throw new java.io.IOException("Archive exceeds 500 MB");out.write(buf,0,len);long now=android.os.SystemClock.elapsedRealtime();if(now-last>=250){last=now;progress.update(stage,total,expected);}}}if(expected>=0&&total!=expected)throw new java.io.IOException("Incomplete transfer: expected "+expected+" bytes, received "+total);progress.update(stage,total,expected);}
 static void downloadArchive(String url,java.io.File tmp,ImportProgress progress,String label)throws java.io.IOException{java.net.HttpURLConnection c=(java.net.HttpURLConnection)new java.net.URL(url).openConnection();try{c.setConnectTimeout(12000);c.setReadTimeout(30000);c.setUseCaches(false);c.setRequestProperty("Accept-Encoding","identity");c.setRequestProperty("User-Agent","TransitExplorer/0.69.23");int status=c.getResponseCode();if(status!=200||c.getHeaderField("Content-Range")!=null)throw new java.io.IOException("Unexpected HTTP response "+status);try(java.io.InputStream in=c.getInputStream()){copyArchive(in,tmp,c.getContentLengthLong(),progress,"Downloading • "+label);}}finally{c.disconnect();}}
 static void validateArchive(java.io.File tmp)throws java.io.IOException{try(java.util.zip.ZipFile z=new java.util.zip.ZipFile(tmp)){java.util.Set<String> names=new java.util.HashSet<>();String end="";java.util.Enumeration<? extends java.util.zip.ZipEntry> entries=z.entries();while(entries.hasMoreElements()){java.util.zip.ZipEntry e=entries.nextElement();String name=e.getName();name=name.substring(name.lastIndexOf('/')+1);if(e.getSize()>0)names.add(name);if(name.equals("calendar.txt")||name.equals("calendar_dates.txt")){try(java.io.BufferedReader r=new java.io.BufferedReader(new java.io.InputStreamReader(z.getInputStream(e),java.nio.charset.StandardCharsets.UTF_8))){String header=r.readLine();if(header==null)continue;int ix=Feed.csv(header.replace("\ufeff","")).indexOf(name.equals("calendar.txt")?"end_date":"date");String line;while(ix>=0&&(line=r.readLine())!=null){java.util.List<String> fields=Feed.csv(line);if(ix<fields.size()){String date=fields.get(ix);if(date.matches("[0-9]{8}")&&date.compareTo(end)>0)end=date;}}}}}if(!names.containsAll(java.util.Arrays.asList("stops.txt","routes.txt","trips.txt","stop_times.txt"))||end.isEmpty())throw new java.io.IOException("Incomplete GTFS archive");if(end.compareTo(java.time.LocalDate.now(java.time.ZoneId.of("America/Toronto")).format(java.time.format.DateTimeFormatter.BASIC_ISO_DATE))<0)throw new java.io.IOException("Timetable expired: "+end);}}
 Spinner spinner(LinearLayout root,String[] items){Spinner s=new Spinner(this);ArrayAdapter<String>a=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,items);s.setAdapter(a);root.addView(s);return s;}
 String type(LocalDate d){return d.getDayOfWeek().getValue()>=6?"weekend":"weekday";}
}
