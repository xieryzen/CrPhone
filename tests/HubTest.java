package id.xiero.crphone;
import java.nio.file.*;
import java.util.*;
public class HubTest {
 static Message post(String audience,String peer){return new Message("post",peer,"caption",audience,new byte[28800]);}
 static boolean has(List<Message> list,String op){return list.stream().anyMatch(x->x.op().equals(op));}
 static void clear(Hub h){h.cooldown.clear();}
 public static void main(String[] args)throws Exception{
  Path path=Files.createTempDirectory("crphone-hub").resolve("data.bin");
  var h=new Hub(path);var a=new ArrayList<Message>();var b=new ArrayList<Message>();var c=new ArrayList<Message>();
  assert h.join("Alice",a::add);assert h.join("Bob",b::add);assert h.join("Carol",c::add);
  assert !h.join("alice",a::add);
  assert h.users.size()==3;
  h.receive("Alice",new Message("add","Bob"));h.receive("Bob",new Message("add","Alice"));
  assert h.users.get("alice").contacts().contains("bob");
  a.clear();b.clear();c.clear();
  h.receive("Alice",post("contacts",""));assert has(a,"post")&&has(b,"post")&&!has(c,"post");
  clear(h);a.clear();b.clear();c.clear();
  h.receive("Alice",post("private","Carol"));assert !has(a,"post")&&!has(c,"post");
  clear(h);h.receive("Alice",post("private","Bob"));assert has(a,"post")&&has(b,"post")&&!has(c,"post");
  var privatePost=a.getLast();
  clear(h);h.receive("Carol",new Message("delete","","",privatePost.aux().split(":")[0],Message.EMPTY));assert h.posts.size()==2;
  clear(h);h.receive("Alice",new Message("delete","","",privatePost.aux().split(":")[0],Message.EMPTY));assert h.posts.size()==1;
  clear(h);h.receive("Alice",new Message("dial","Bob"));assert has(b,"ring");
  h.receive("Carol",new Message("accept","Alice"));assert !h.calls.allowed("alice","carol");
  assert h.callPeer("Alice")==null;
  h.receive("Bob",new Message("accept","Alice"));assert h.calls.allowed("alice","bob");assert h.callPeer("Alice").equals("Bob")&&h.callPeer("Bob").equals("Alice")&&h.callPeer("Carol")==null;
  b.clear();c.clear();clear(h);h.receive("Alice",new Message("frame","Bob","","j:1",new byte[120]));assert has(b,"frame")&&b.getLast().aux().equals("j:1")&&!has(c,"frame");
  b.clear();clear(h);h.receive("Alice",new Message("frame","Bob","","j:large",new byte[98304]));assert has(b,"frame")&&b.getLast().data().length==98304;
  b.clear();clear(h);h.receive("Alice",new Message("frame","Bob","","j:bad",new byte[98305]));assert !has(b,"frame");
  b.clear();clear(h);h.receive("Alice",new Message("vstat","Bob","57"));assert has(b,"vstat")&&b.getLast().text().equals("57");
  b.clear();clear(h);h.receive("Alice",new Message("vstat","Bob","99"));assert !has(b,"vstat");
  a.clear();clear(h);h.receive("Carol",new Message("vstat","Alice","30"));assert !has(a,"vstat");
  b.clear();clear(h);h.receive("Alice",new Message("pcm","Bob","","u:1",new byte[320]));assert !has(b,"pcm")&&!has(c,"pcm");
  b.clear();clear(h);h.receive("Alice",new Message("pcm","Bob","","a:2",new byte[640]));assert !has(b,"pcm")&&!has(c,"pcm");
  b.clear();clear(h);h.receive("Alice",new Message("frame","Bob","","r:2",new byte[28800]));assert has(b,"frame")&&b.getLast().data().length==28800;
  h.leave("Bob");assert !h.calls.allowed("alice","bob")&&h.callPeer("Alice")==null;
  h.receive("Alice",new Message("text","Bob","offline message"));assert h.users.get("bob").history().getLast().text().equals("offline message");
  clear(h);h.receive("Carol",new Message("text","Alice","not authorized"));assert has(c,"blocked");
  var h2=new Hub(path);assert h2.users.get("alice").contacts().contains("bob");assert h2.posts.size()==1;
  b.clear();assert h2.join("Bob",b::add);assert b.stream().anyMatch(m->m.op().equals("text")&&m.text().equals("offline message"));
  c.clear();assert h2.join("Carol",c::add);assert !has(c,"post");
  assert h2.join("Alice",a::add);h2.receive("Alice",new Message("remove","Bob"));b.clear();h2.receive("Bob",new Message("sync",""));assert !has(b,"post");
  Path gallery=path.resolveSibling("gallery.bin");LocalPhotos.write(gallery,List.of(new byte[28800]));assert LocalPhotos.read(gallery).size()==1;
  System.out.println("HubTest OK — contacts, access rules, deletion, calls, offline delivery, persistence, gallery");
 }
}
