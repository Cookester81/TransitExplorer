package org.transitexplorer.veilocity;
import org.maplibre.android.maps.Style;
import org.maplibre.android.style.layers.*;
import java.util.*;
import org.maplibre.android.style.sources.RasterSource;
import org.maplibre.android.style.sources.TileSet;
import static org.maplibre.android.style.layers.PropertyFactory.*;
final class SoftMapTheme {
 private final List<Runnable> soft=new ArrayList<>(), original=new ArrayList<>();
 private final Style style;
 private static final String SOURCE="te-satellite-source", LAYER="te-satellite-layer";
 private static final String BASE="https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/";
 SoftMapTheme(Style style){
  this.style=style;
  for(Layer layer:style.getLayers()){
   String id=layer.getId().toLowerCase(Locale.ROOT);
   if(layer instanceof BackgroundLayer){BackgroundLayer l=(BackgroundLayer)layer;PropertyValue<?> old=l.getBackgroundColor();add(()->l.setProperties(backgroundColor(0xfff0eee9)),()->l.setProperties(old));}
   else if(layer instanceof FillLayer){FillLayer l=(FillLayer)layer;int color=0;
    if(id.equals("water")||id.equals("water_ocean")||id.equals("water_lake"))color=0xffb9d4e8;
    else if(id.contains("park")||id.contains("grass")||id.contains("wood")||id.contains("forest"))color=0xffdce8d8;
    if(color!=0){final int c=color;PropertyValue<?> old=l.getFillColor();add(()->l.setProperties(fillColor(c)),()->l.setProperties(old));}
   }else if(layer instanceof LineLayer){LineLayer l=(LineLayer)layer;int color=0;
    if(id.startsWith("waterway")&&!id.contains("label"))color=0xffb9d4e8;
    else if(id.startsWith("road_")&&!id.contains("case")&&!id.contains("casing")&&!id.contains("bridge")&&!id.contains("tunnel")&&!id.contains("rail")&&!id.contains("path")&&!id.contains("dash")){
      if(id.contains("motorway")||id.contains("trunk")||id.contains("primary"))color=0xffead5ac;
      else if(id.contains("minor")||id.contains("service")||id.contains("residential"))color=0xfff8f7f4;
    }
    if(color!=0){final int c=color;PropertyValue<?> old=l.getLineColor();add(()->l.setProperties(lineColor(c)),()->l.setProperties(old));}
   }
  }
 }
 private void add(Runnable a,Runnable b){soft.add(a);original.add(b);}
 void apply(boolean enabled){for(Runnable r:enabled?soft:original){try{r.run();}catch(RuntimeException e){android.util.Log.w("TransitExplorer","Map palette layer skipped",e);}}}
 static boolean imageryAvailable(){
  java.net.HttpURLConnection c=null;
  try{c=(java.net.HttpURLConnection)new java.net.URL(BASE+"9/186/143").openConnection();c.setConnectTimeout(5000);c.setReadTimeout(5000);return c.getResponseCode()==200&&c.getContentType()!=null&&c.getContentType().startsWith("image/");}catch(Exception e){return false;}finally{if(c!=null)c.disconnect();}
 }
 boolean satellite(boolean enabled){
  try{
   if(style.getLayer(LAYER)!=null){style.getLayer(LAYER).setProperties(visibility(enabled?"visible":"none"));return true;}
   if(!enabled)return true;
   if(style.getSource(SOURCE)==null){TileSet tiles=new TileSet("2.2.0",BASE+"{z}/{y}/{x}");tiles.setAttribution("Imagery © Esri, Maxar, Earthstar Geographics, and the GIS User Community");tiles.setMaxZoom(19f);style.addSource(new RasterSource(SOURCE,tiles,256));}
   RasterLayer raster=new RasterLayer(LAYER,SOURCE);
   String firstLabel=null;for(Layer l:style.getLayers()){if(l instanceof SymbolLayer){firstLabel=l.getId();break;}}
   if(firstLabel!=null)style.addLayerBelow(raster,firstLabel);else style.addLayer(raster);
   return true;
  }catch(RuntimeException e){android.util.Log.w("TransitExplorer","Satellite layer unavailable",e);return false;}
 }
}
