package pl.openvision.live;
import java.util.*;
// Adapted from SERFF/iptv-app M3uParser.kt (Apache-2.0).
// Java port with a restricted HTTPS catalogue and simplified groups.
final class Playlist {
 static int separator(String s){
  boolean quoted=false;
  for(int i=0;i<s.length();i++){
   char c=s.charAt(i);
   if(c=='"') quoted=!quoted;
   if(c==','&&!quoted)return i;
  }
  return -1;
 }
 static Map<String,String> parse(String data){
  Map<String,String> result=new LinkedHashMap<>();
  String name=null;
  for(String raw:data.split("\n")){
   String s=raw.trim();
   if(s.startsWith("#EXTINF:")){
    int i=separator(s);
    name=i<0?null:s.substring(i+1).trim();
   }else if(!s.isEmpty()&&!s.startsWith("#")){
    if(name!=null&&!name.isEmpty()&&s.startsWith("https://"))result.put(name,s);
    name=null;
   }
  }
  return result;
 }
}
