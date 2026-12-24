package id.xiero.crphone;
import java.nio.file.*;
import java.util.*;

/** Server-side regression coverage for the HandyPhone-inspired social layer. */
public class FeatureTest {
 static final byte[] EMPTY=Message.EMPTY;
 static Message packet(String op,String peer,String text,String aux){return new Message(op,peer,text,aux,EMPTY);}
 static boolean has(List<Message> list,String op){return list.stream().anyMatch(m->m.op().equals(op));}
 static void clear(Hub hub){hub.cooldown.clear();}
 public static void main(String[] args)throws Exception{
  Notifications alerts=new Notifications();
  assert alerts.current(0)==null;
  alerts.offer("Pesan baru","Alice",100);
  alerts.offer("Foto baru","Bob",200);
  assert alerts.current(101).sender().equals("Alice");
  assert alerts.current(5100).sender().equals("Bob");
  assert alerts.current(5200)==null;
  for(int i=0;i<6;i++)alerts.offer("Pesan baru","P"+i,6000);
  assert alerts.current(6001).sender().equals("P1");
  alerts.clear();assert alerts.current(6002)==null;
  Path path=Files.createTempDirectory("crphone-features").resolve("data.bin");
  Hub hub=new Hub(path);var alice=new ArrayList<Message>();var bob=new ArrayList<Message>();var cara=new ArrayList<Message>();
  assert hub.join("Alice",alice::add);assert hub.join("Bob",bob::add);assert hub.join("Cara",cara::add);
  hub.receive("Alice",packet("add","Bob","",""));hub.receive("Bob",packet("add","Alice","",""));
  hub.receive("Alice",packet("add","Cara","",""));hub.receive("Cara",packet("add","Alice","",""));

  clear(hub);alice.clear();bob.clear();hub.receive("Alice",packet("gcreate","","Party",""));
  assert hub.groups.containsKey("party");
  clear(hub);hub.receive("Alice",packet("ginvite","Party","Bob",""));assert has(bob,"ginvite");
  clear(hub);hub.receive("Bob",packet("gaccept","Party","",""));assert hub.groups.get("party").members().contains("bob");
  clear(hub);alice.clear();bob.clear();hub.receive("Alice",packet("text","Party","hello group",""));assert has(bob,"text");

  clear(hub);hub.receive("Alice",new Message("post","","hello feed","public",new byte[28800]));
  String postId=hub.posts.getLast().aux().split(":",3)[0];
  clear(hub);hub.receive("Bob",packet("like","","",postId));assert hub.likes.get(postId).contains("bob");
  clear(hub);hub.receive("Cara",packet("comment","","nice post",postId));assert hub.comments.get(postId).size()==1;

  clear(hub);bob.clear();hub.receive("Alice",packet("location","Bob","10,72,-3",""));assert has(bob,"location");
  clear(hub);hub.receive("Alice",new Message("avatar","","","",new byte[28800]));assert hub.avatars.containsKey("alice");
  clear(hub);hub.receive("Alice",packet("block","Bob","",""));assert hub.blocked.get("alice").contains("bob");

  Hub restored=new Hub(path);assert restored.groups.containsKey("party");assert restored.likes.containsKey(postId);assert restored.avatars.containsKey("alice");
  System.out.println("FeatureTest OK — groups, reactions, comments, location, avatars and persistence");
 }
}
