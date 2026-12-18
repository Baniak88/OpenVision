package pl.openvision.live;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.Uri;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.io.*;
import java.net.*;
import org.json.*;

public class Live extends Activity {
 static final int mint=0xff59e8c6, ink=0xff091323, soft=0xffa9bdd4, panel=0xff16263d;
 static final String api="https://vod.tvp.pl/api/products/lives?lang=PL&platform=BROWSER&maxResults=100";
 class Station {
  String title,url,group,web;
  Station(String t,String u,String g,String w){title=t;url=u;group=g;web=w;}
  boolean star(){return prefs.getBoolean("fav:"+url,false);}
 }
 SharedPreferences prefs;
 ArrayList<Station> all=new ArrayList<>(), current=new ArrayList<>();
 FrameLayout root;
 LinearLayout menu,rows,sidebar;
 TextView status,head;
 VideoView video;
 String group="Na żywo";
 int index;
 boolean updating;
 View last;
 int dp(int v){return Math.round(v*getResources().getDisplayMetrics().density);}
 LinearLayout box(boolean horizontal){
  LinearLayout l=new LinearLayout(this);
  l.setOrientation(horizontal?0:1);
  l.setGravity(Gravity.CENTER_VERTICAL);
  return l;
 }
 TextView label(String text,int size,int color){
  TextView t=new TextView(this);
  t.setText(text);t.setTextColor(color);t.setTextSize(size);
  t.setGravity(Gravity.CENTER_VERTICAL);t.setPadding(dp(12),0,dp(12),0);
  t.setTypeface(Typeface.create("sans-serif-medium",0));
  return t;
 }
 void paint(TextView t,boolean on,int bg){
  GradientDrawable d=new GradientDrawable();
  d.setColor(on?mint:bg);d.setCornerRadius(dp(10));
  t.setBackground(d);t.setTextColor(on?ink:Color.WHITE);
 }
 TextView button(String s,int bg,Runnable action){
  TextView b=label(s,16,Color.WHITE);
  b.setFocusable(true);b.setSingleLine(true);
  b.setOnClickListener(v->action.run());
  b.setOnFocusChangeListener((v,f)->paint(b,f,b.getTag()==null?bg:(Integer)b.getTag()));
  paint(b,false,bg);
  return b;
 }
 void add(LinearLayout l,View v,int h){
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(h));p.bottomMargin=dp(5);l.addView(v,p);
 }
 String read(InputStream in)throws IOException{
  try(InputStream input=in;ByteArrayOutputStream buffer=new ByteArrayOutputStream()){
   byte[] b=new byte[8192]; int n;
   while((n=input.read(b))!=-1){
    if(buffer.size()+n>4000000)throw new IOException();
    buffer.write(b,0,n);
   }
   return buffer.toString("UTF-8");
  }
 }
 String asset(String s){try{return read(getAssets().open(s));}catch(Exception e){return "";}}
 // Live catalogue endpoint adapted from KPL TVP, MIT. Open official webUrl only.
 ArrayList<Station> tvp(String data)throws Exception{
  JSONArray items=new JSONObject(data).getJSONArray("items");
  ArrayList<Station> result=new ArrayList<>();
  for(int i=0;i<items.length();i++){
   JSONObject o=items.getJSONObject(i);
   String url=o.optString("webUrl"),name=o.optString("title");
   if(!o.optBoolean("payable")&&url.startsWith("https://vod.tvp.pl/live,")&&!name.isEmpty())
    result.add(new Station(name,url,"TVP VOD",url));
  }
  if(result.isEmpty())throw new IOException();
  return result;
 }
 void refresh(){
  if(updating)return;
  updating=true;status.setText("Pobieram TVP…");
  new Thread(()->{
   try{
    HttpURLConnection c=(HttpURLConnection)URI.create(api).toURL().openConnection();
    c.setConnectTimeout(7000);c.setReadTimeout(9000);
    String data;
    try{data=read(c.getInputStream());}finally{c.disconnect();}
    ArrayList<Station> fresh=tvp(data);
    runOnUiThread(()->{
     updating=false;if(isDestroyed())return;
     prefs.edit().putString("cache",data).apply();
     all.removeIf(s->s.group.equals("TVP VOD"));all.addAll(fresh);
     status.setText("TVP VOD  •  "+fresh.size()+" pozycji");
     if(video==null&&group.equals("TVP VOD"))render();
    });
   }catch(Exception e){runOnUiThread(()->{updating=false;status.setText("TVP  •  kopia lokalna");});}
  }).start();
 }
 @Override public void onCreate(Bundle b){
  super.onCreate(b);
  prefs=getSharedPreferences("live",0);
  root=new FrameLayout(this);setContentView(root);
  root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xff102740,ink,0xff091527}));
  menu=box(true);menu.setPadding(dp(22),dp(14),dp(22),dp(12));root.addView(menu);
  sidebar=box(false);sidebar.setGravity(Gravity.TOP);ScrollView nav=new ScrollView(this);nav.addView(sidebar);menu.addView(nav,dp(183),-1);
  add(sidebar,label("OpenVision",23,mint),46);
  for(String g:new String[]{"Na żywo","Polska","UK","TVP VOD","Serwisy","★  Ulubione"}){
   TextView t=button(g,0,()->{group=g;render();if(rows.getChildCount()>0)rows.getChildAt(0).requestFocus();});
   add(sidebar,t,37);
  }
  add(sidebar,button("↻  Odśwież TVP",panel,this::refresh),36);
  status=label("",12,soft);add(sidebar,status,28);
  LinearLayout main=box(false);main.setPadding(dp(18),0,0,0);
  menu.addView(main,new LinearLayout.LayoutParams(0,-1,1));
  head=label("",21,Color.WHITE);add(main,head,46);
  ScrollView scroll=new ScrollView(this);rows=box(false);scroll.addView(rows);
  main.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
  add(main,label("OK  Otwórz      •      ★  Ulubione      •      Wstecz  Lista",12,soft),28);
  for(Map.Entry<String,String> e:Playlist.parse(asset("list.m3u")).entrySet()){
   String u=e.getValue();
   boolean uk=u.contains("bbc:pips")||u.contains("gbnews");
   all.add(new Station(e.getKey(),u,uk?"UK":"Polska",u.contains("bbc:pips")?"https://www.bbc.co.uk/iplayer/guide":null));
  }
  String[][] sites={{"ITVX","https://www.itv.com/watch/live"},{"Channel 4","https://www.channel4.com/now"},{"5","https://www.channel5.com/"},{"BBC iPlayer","https://www.bbc.co.uk/iplayer/guide"},{"MWE  /  tuTV  •  tylko UE, zaproszenie","https://tutv.pl/"}};
  for(String[] site:sites)all.add(new Station(site[0],site[1],"Serwisy",site[1]));
  try{all.addAll(tvp(prefs.getString("cache",asset("tvp.json"))));}catch(Exception ignored){}
  render();rows.getChildAt(0).requestFocus();refresh();
 }
 void render(){
  rows.removeAllViews();current.clear();
  for(int j=1;j<=6;j++){
   TextView t=(TextView)sidebar.getChildAt(j);
   int color=group.equals(t.getText().toString())?0xff225663:0;
   t.setTag(color);paint(t,t.hasFocus(),color);
  }
  for(Station s:all){
   boolean direct=s.url.endsWith(".m3u8");
   if(!(group.equals(s.group)||(group.equals("Na żywo")&&direct)||(group.startsWith("★")&&s.star())))continue;
   int pos=current.size();current.add(s);
   LinearLayout row=box(true);
   TextView title=button(String.format(Locale.ROOT,"%02d    %s",pos+1,s.title),panel,()->open(pos));
   title.setOnLongClickListener(v->{toggle(s);return true;});
   row.addView(title,new LinearLayout.LayoutParams(0,-1,1));
   row.addView(label(direct?s.group+"  •  HLS":"WWW ↗",12,soft),dp(105),-1);
   TextView star=button(s.star()?"★":"☆",panel,()->toggle(s));star.setGravity(Gravity.CENTER);star.setTextSize(22);
   row.addView(star,dp(52),-1);add(rows,row,48);
  }
  head.setText(group+"   /   "+current.size());
  if(current.isEmpty())add(rows,label("Wybierz ☆ obok kanału, aby go tutaj dodać.",15,soft),60);
 }
 void toggle(Station s){
  int p=current.indexOf(s);
  prefs.edit().putBoolean("fav:"+s.url,!s.star()).apply();render();
  if(!current.isEmpty())rows.getChildAt(Math.min(p,current.size()-1)).requestFocus();
  else sidebar.getChildAt(6).requestFocus();
 }
 void web(String url){
  try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));}
  catch(Exception e){toast("Brak aplikacji do otwarcia strony. Zainstaluj przeglądarkę.");}
 }
 void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
 void open(int pos){
  Station s=current.get(pos);
  if(s.url.equals(s.web)){web(s.url);return;}
  if(s.url.contains("bbc:pips")&&!prefs.getBoolean("bbc",false)){
   new AlertDialog.Builder(this).setTitle("BBC w Wielkiej Brytanii").setMessage("Do oglądania BBC potrzebujesz TV Licence. BBC One jest w wersji Yorkshire.")
    .setPositiveButton("Mam TV Licence",(d,i)->{prefs.edit().putBoolean("bbc",true).apply();play(pos);})
    .setNegativeButton("Anuluj",null).show();return;
  }
  play(pos);
 }
 void play(int pos){
  stop();index=pos;last=getCurrentFocus();Station s=current.get(pos);
  menu.setVisibility(View.GONE);
  VideoView v=new VideoView(this);video=v;
  root.setBackgroundColor(Color.BLACK);
  root.addView(v,new FrameLayout.LayoutParams(-1,-1,Gravity.CENTER));
  getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
  toast(s.title+"   •   Łączenie…");
  v.setOnErrorListener((mp,a,b)->{if(video==v)fail(s);return true;});
  v.setOnCompletionListener(mp->{if(video==v)stop();});
  v.setOnPreparedListener(mp->{if(video==v)v.start();});
  v.setOnClickListener(view->stop());
  v.setVideoURI(Uri.parse(s.url));v.requestFocus();
  root.postDelayed(()->{if(video==v&&!v.isPlaying())fail(s);},20000);
 }
 void fail(Station s){
  stop();if(isFinishing()||isDestroyed())return;
  AlertDialog.Builder b=new AlertDialog.Builder(this).setTitle(s.title).setMessage("Brak obrazu. Sprawdź sieć lub dostępność kanału w swoim kraju.")
   .setPositiveButton("Ponów",(d,i)->play(index)).setNegativeButton("Lista",null);
  if(s.web!=null)b.setNeutralButton("Nadawca",(d,i)->web(s.web));b.show();
 }
 void stop(){
  if(video==null)return;
  VideoView v=video;video=null;v.stopPlayback();root.removeView(v);
  getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
  root.setBackgroundColor(ink);menu.setVisibility(View.VISIBLE);if(last!=null)last.requestFocus();
 }
 @Override public boolean dispatchKeyEvent(KeyEvent e){
  int k=e.getKeyCode();
  if(video!=null&&e.getAction()==0){
   if(k==4||k==23||k==66){stop();return true;}
   if(k==19||k==20||k==166||k==167){
    int step=(k==19||k==166)?1:-1;
    for(int j=1;j<=current.size();j++){
     int n=(index+current.size()+step*j)%current.size();
     if(current.get(n).url.endsWith(".m3u8")){stop();rows.getChildAt(n).requestFocus();open(n);break;}
    }return true;
   }
  }
  return super.dispatchKeyEvent(e);
 }
 @Override protected void onStop(){stop();super.onStop();}
}
