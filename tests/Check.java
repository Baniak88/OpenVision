package pl.openvision.live;
import java.nio.file.*;
public class Check {
 public static void main(String[] args)throws Exception{
  String data=new String(Files.readAllBytes(Paths.get("assets/list.m3u")),"UTF-8");
  if(Playlist.parse(data).size()!=15)throw new AssertionError();
  String sample="#EXTINF:0 group-title=\"a,b\",Test\r\n#comment\r\nhttps://example.org/live\n#EXTINF:0,Skip\nhttp://example.org/test";
  if(Playlist.parse(sample).size()!=1||!Playlist.parse(sample).containsKey("Test"))throw new AssertionError();
  System.out.println("Playlist tests passed");
 }
}
