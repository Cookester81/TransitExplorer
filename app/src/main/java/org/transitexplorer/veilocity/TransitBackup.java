package org.transitexplorer.veilocity;
import android.content.*;import android.database.Cursor;import android.database.sqlite.*;import java.io.*;import java.util.*;import java.util.zip.*;import org.json.*;
final class TransitBackup {
 interface Listener { void update(String stage,long done,long total,long bytes,long started,boolean cancellable); }
 static final class Progress {
  final Listener listener; volatile boolean cancelled=false; boolean locked=false; long last=0,started=android.os.SystemClock.elapsedRealtime(); String stage="";
  Progress(Listener l){listener=l;}
  synchronized boolean cancel(){if(locked)return false;cancelled=true;return true;}
  void check() throws IOException {if(cancelled||Thread.currentThread().isInterrupted())throw new InterruptedIOException("Operation cancelled");}
  synchronized void lock() throws IOException {check();locked=true;}
  void report(String name,long done,long total,long bytes) throws IOException {check();long now=android.os.SystemClock.elapsedRealtime();if(!name.equals(stage)){stage=name;started=now;last=0;}if(now-last>=200||done==total){last=now;listener.update(name,done,total,bytes,started,!locked);}}
 }
 static final String COLS="feed,kind,a,b,c,e,f,g,h,i,j,k";
 static void exportData(MainActivity a, android.net.Uri uri, boolean full,boolean compressed,Progress p)throws Exception{
  p.report("Preparing preferences",0,-1,0);
  JSONObject prefs=new JSONObject(); for(Map.Entry<String,?> e:a.getPreferences(0).getAll().entrySet()){Object v=e.getValue();String t=v instanceof Set?"set":v instanceof Integer?"int":v instanceof Long?"long":v instanceof Float?"float":v instanceof Boolean?"bool":"string";prefs.put(e.getKey(),new JSONObject().put("type",t).put("value",v instanceof Set?new JSONArray((Set<?>)v):v));}
  byte[] metadata=new JSONObject().put("format",full?2:1).put("full",full).put("preferences",prefs).toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
  File snapshot=null;
  try {
   if(full){snapshot=File.createTempFile("snapshot-",".db",a.getCacheDir());if(!snapshot.delete())throw new IOException("Cannot prepare snapshot");p.report("Creating consistent SQLite snapshot",0,-1,0);a.feed.getWritableDatabase().execSQL("VACUUM INTO ?",new Object[]{snapshot.getAbsolutePath()});p.check();}
   try(ZipOutputStream z=new ZipOutputStream(new BufferedOutputStream(a.getContentResolver().openOutputStream(uri,"wt"),1048576))){
    z.setLevel(compressed?Deflater.BEST_SPEED:Deflater.NO_COMPRESSION);z.putNextEntry(new ZipEntry("preferences.json"));z.write(metadata);z.closeEntry();
    if(full){z.putNextEntry(new ZipEntry("transit.db"));try(InputStream in=new BufferedInputStream(new FileInputStream(snapshot),1048576)){byte[] buf=new byte[1048576];long done=0,total=snapshot.length();int n;while((n=in.read(buf))!=-1){p.check();z.write(buf,0,n);done+=n;p.report(compressed?"Compressing SQLite snapshot":"Writing SQLite snapshot",done,total,done);}}z.closeEntry();}
    p.lock();p.report("Finalising ZIP",0,-1,0);
   }
  }finally{if(snapshot!=null)snapshot.delete();}
 }

 static void restore(MainActivity a,android.net.Uri uri,Progress p)throws Exception{
  p.report("Opening backup",0,-1,0);
  File rows=File.createTempFile("restore-",".rows",a.getCacheDir());try{JSONObject meta=null;boolean hasRows=false,hasSnapshot=false;long extracted=0;try(ZipInputStream z=new ZipInputStream(new BufferedInputStream(a.getContentResolver().openInputStream(uri),1048576))){ZipEntry e;byte[] buf=new byte[1048576];while((e=z.getNextEntry())!=null){if(e.getName().equals("preferences.json")&&meta==null){ByteArrayOutputStream b=new ByteArrayOutputStream();int n;while((n=z.read(buf))!=-1){if(b.size()+n>16000000)throw new IOException("Preferences too large");b.write(buf,0,n);extracted+=n;p.report("Extracting and checking ZIP",extracted,-1,extracted);}meta=new JSONObject(b.toString("UTF-8"));}else if((e.getName().equals("transit.rows")||e.getName().equals("transit.db"))&&!hasRows&&!hasSnapshot){hasSnapshot=e.getName().equals("transit.db");hasRows=!hasSnapshot;try(OutputStream out=new BufferedOutputStream(new FileOutputStream(rows),1048576)){int n;while((n=z.read(buf))!=-1){out.write(buf,0,n);extracted+=n;p.report("Extracting and checking ZIP",extracted,-1,extracted);}}}else throw new IOException("Unexpected backup entry");z.closeEntry();}}
  p.report("Validating preferences",0,-1,0);
  if(meta==null||(meta.getInt("format")!=1&&meta.getInt("format")!=2)||meta.getBoolean("full")!=(hasRows||hasSnapshot)||(hasSnapshot&&meta.getInt("format")!=2)||(hasRows&&meta.getInt("format")!=1))throw new IOException("Invalid backup format");JSONObject prefs=meta.getJSONObject("preferences");SharedPreferences sp=a.getPreferences(0);SharedPreferences.Editor ed=sp.edit().clear();Iterator<String> keys=prefs.keys();while(keys.hasNext()){String k=keys.next();JSONObject pref=prefs.getJSONObject(k);switch(pref.getString("type")){case "string":ed.putString(k,pref.getString("value"));break;case "int":ed.putInt(k,pref.getInt("value"));break;case "long":ed.putLong(k,pref.getLong("value"));break;case "float":ed.putFloat(k,(float)pref.getDouble("value"));break;case "bool":ed.putBoolean(k,pref.getBoolean("value"));break;case "set":Set<String> set=new HashSet<>();JSONArray ar=pref.getJSONArray("value");for(int i=0;i<ar.length();i++)set.add(ar.getString(i));ed.putStringSet(k,set);break;default:throw new IOException("Unknown preference type");}}
  if(hasSnapshot){
   p.report("Validating SQLite snapshot",0,-1,0);
   try(SQLiteDatabase source=SQLiteDatabase.openDatabase(rows.getAbsolutePath(),null,SQLiteDatabase.OPEN_READONLY)){
    try(Cursor c=source.rawQuery("PRAGMA quick_check",null)){if(!c.moveToFirst()||!"ok".equals(c.getString(0))||c.moveToNext())throw new IOException("Invalid SQLite snapshot");}
    try(Cursor c=source.rawQuery("SELECT type FROM sqlite_master WHERE name='data'",null)){if(!c.moveToFirst()||!"table".equals(c.getString(0)))throw new IOException("Missing transit table");}
    try(Cursor c=source.rawQuery("PRAGMA table_info(data)",null)){String[] cols=COLS.split(",");int i=0;while(c.moveToNext()){if(i>=cols.length||!cols[i++].equals(c.getString(1)))throw new IOException("Invalid transit schema");}if(i!=cols.length)throw new IOException("Incomplete transit schema");}
   }
   SQLiteDatabase db=a.feed.getWritableDatabase();p.check();db.execSQL("ATTACH DATABASE ? AS backup_source",new Object[]{rows.getAbsolutePath()});
   try{db.beginTransaction();try{
    p.report("Restoring transit data in bulk",0,-1,0);db.delete("data",null,null);db.execSQL("INSERT INTO main.data ("+COLS+") SELECT "+COLS+" FROM backup_source.data");p.check();a.feed.invalidateBusIndex(db);p.lock();p.report("Committing database",0,-1,0);db.setTransactionSuccessful();
   }finally{db.endTransaction();}}finally{db.execSQL("DETACH DATABASE backup_source");}
   a.feed.revision++;
  }
  if(hasRows){SQLiteDatabase db=a.feed.getWritableDatabase();db.beginTransaction();try(DataInputStream in=new DataInputStream(new BufferedInputStream(new FileInputStream(rows)));SQLiteStatement st=db.compileStatement("INSERT INTO data VALUES(?,?,?,?,?,?,?,?,?,?,?,?)")){p.report("Preparing database transaction",0,-1,0);db.delete("data",null,null);int flag;long done=0,total=rows.length();p.report("Restoring transit rows",0,total,0);while((flag=in.readUnsignedByte())==1){p.check();done++;st.clearBindings();for(int i=1;i<=12;i++){int len=in.readInt();done+=4;if(len==-1)st.bindNull(i);else{if(len<0||len>16000000)throw new IOException("Invalid field length");byte[] b=new byte[len];in.readFully(b);done+=len;st.bindString(i,new String(b,java.nio.charset.StandardCharsets.UTF_8));}}st.executeInsert();p.report("Restoring transit rows",done,total,done);}if(flag!=0||in.read()!=-1)throw new IOException("Invalid transit data");p.lock();p.report("Committing database",0,-1,0);a.feed.invalidateBusIndex(db);db.setTransactionSuccessful();}finally{db.endTransaction();}a.feed.revision++;}p.lock();p.report("Saving preferences",0,-1,0);if(!ed.commit())throw new IOException("Could not save preferences");
  }finally{rows.delete();}
 }
}
