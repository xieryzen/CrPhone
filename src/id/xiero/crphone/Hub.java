package id.xiero.crphone;
import java.util.*;
import java.util.function.Consumer;
import java.io.*;
import java.nio.file.*;

final class Hub {
 static final int USERS=128, HISTORY=64, POSTS=64;
 final Path path;
 final Calls calls=new Calls();
 record User(String name,Set<String> contacts,Deque<Message> history){}
 final Map<String,User> users=new TreeMap<>();
 final Map<String,Consumer<Message>> online=new HashMap<>();
 final Map<String,Long> cooldown=new HashMap<>();
 final Deque<Message> posts=new ArrayDeque<>();
 Hub(Path path)throws IOException{this.path=path;load();}
 static String id(String s){return s.toLowerCase(Locale.ROOT);}
 static boolean validName(String s){return s.matches("[a-zA-Z0-9_]{1,16}");}
 static void limit(Deque<?> q,int max){while(q.size()>max)q.removeFirst();}
 synchronized boolean register(String name){
  if(!validName(name))return false;
  String k=id(name);
  if(users.containsKey(k))return true;
  if(users.size()>=USERS)return false;
  users.put(k,new User(name,new TreeSet<>(),new ArrayDeque<>()));save();
  for(String onlineName:online.keySet())directory(onlineName);
  return true;
 }
 synchronized boolean join(String name,Consumer<Message> sink){
  if(!validName(name))return false;
  String k=id(name);
  if(online.containsKey(k))return false;
  if(!register(name))return false;
  online.put(k,sink);sync(k);for(String x:online.keySet())directory(x);return true;
 }
 synchronized void leave(String name){
  String k=id(name);online.remove(k);finish(k);cooldown.keySet().removeIf(x->x.startsWith(k+"/"));for(String x:online.keySet())directory(x);
 }
 void send(String k,Message m){var sink=online.get(k);if(sink!=null)sink.accept(m);}
 String name(String k){var u=users.get(k);return u==null?k:u.name;}
 void directory(String k){
  send(k,new Message("dirclear",""));
  for(var e:users.entrySet())if(!e.getKey().equals(k))
   send(k,new Message("contact",e.getValue().name,(online.containsKey(e.getKey())?"1":"0")+(users.get(k).contacts.contains(e.getKey())?"1":"0")));
 }
 boolean canSee(String viewer,Message post){
  String author=id(post.peer());
  if(author.equals(viewer))return true;
  String mode=post.aux().split(":",3)[1];
  return mode.equals("public")||mode.equals("contacts")&&users.get(author).contacts.contains(viewer)||mode.equals("private")&&post.aux().endsWith(":"+viewer);
 }
 void feed(String k){send(k,new Message("feedclear",""));for(var p:posts)if(canSee(k,p))send(k,p);}
 void sync(String k){
  directory(k);feed(k);send(k,new Message("histclear",""));
  for(var m:users.get(k).history)send(k,m);send(k,new Message("histdone",""));
 }
 void refreshFeed(){for(String k:online.keySet())feed(k);}
 void finish(String from){
  String other=calls.end(from);if(other!=null){
   send(other,new Message("end",name(from)));send(from,new Message("end",name(other)));
  }
 }
 synchronized void tick(){
  long now=System.currentTimeMillis();
  for(var l:new HashSet<>(calls.links.values()))if(!l.live()&&now>=l.deadline())finish(l.caller());
 }
 synchronized void receive(String username,Message p){
  String from=id(username),to=id(p.peer()),op=p.op();if(!online.containsKey(from))return;
  var u=users.get(from);long now=System.currentTimeMillis();
  int required=switch(op){
   case "photo","post","frame"->28800;case "pcm"->1600;
   case "sync","text","dial","accept","end","add","remove","delete"->0;default->-1;
  };
  if(required!=p.data().length)return;
  long delay=switch(op){case "pcm"->25;case "frame"->120;case "post","dial","sync"->1000;case "accept","end"->0;default->200;};
  String limit=from+"/"+op;
  if(now<cooldown.getOrDefault(limit,0L))return;
  cooldown.put(limit,now+delay);
  String text=p.text().replaceAll("[\\p{Cntrl}§]","").strip();
  if(op.equals("sync")){sync(from);return;}
  if(op.equals("end")){finish(from);return;}
  if(op.equals("add")||op.equals("remove")){
   if(!users.containsKey(to)||from.equals(to))return;
   if(op.equals("add"))u.contacts.add(to);else u.contacts.remove(to);
   save();directory(from);refreshFeed();return;
  }
  if(op.equals("post")){
   String mode=p.aux();
   if(!Set.of("public","contacts","private").contains(mode)||mode.equals("private")&&!u.contacts.contains(to))return;
   var item=new Message("post",u.name,text,UUID.randomUUID()+":"+mode+(mode.equals("private")?":"+to:""),p.data());
   boolean evicted=posts.size()>=POSTS;posts.addLast(item);limit(posts,POSTS);save();
   if(evicted)refreshFeed();else for(String k:online.keySet())if(canSee(k,item))send(k,item);
   return;
  }
  if(op.equals("delete")){
   if(posts.removeIf(post->id(post.peer()).equals(from)&&post.aux().split(":",3)[0].equals(p.aux()))){save();refreshFeed();}
   return;
  }
  if(!users.containsKey(to)||from.equals(to)){send(from,new Message("offline",""));return;}
  switch(op){
   case "dial"->{
    if(!u.contacts.contains(to)||!users.get(to).contacts.contains(from)){send(from,new Message("blocked",name(to)));return;}
    if(!online.containsKey(to)){send(from,new Message("offline",""));return;}
    if(!calls.dial(from,to,now)){send(from,new Message("busy",name(to)));return;}
    send(to,new Message("ring",u.name));send(from,new Message("wait",name(to)));
   }
   case "accept"->{if(calls.accept(from,to,now)){send(to,new Message("live",u.name));send(from,new Message("live",name(to)));}}
   case "frame","pcm"->{if(calls.allowed(from,to))send(to,new Message(op,u.name,"","",p.data()));}
   case "photo","text"->{
    if(!u.contacts.contains(to)||!users.get(to).contacts.contains(from)){send(from,new Message("blocked",name(to)));return;}
    if(op.equals("text")&&text.isBlank())return;
    String uid=UUID.randomUUID().toString();
    var message=new Message(op,u.name,text,uid,p.data());var sent=new Message("sent",name(to),text,uid,p.data());
    users.get(to).history.addLast(message);limit(users.get(to).history,HISTORY);
    u.history.addLast(sent);limit(u.history,HISTORY);save();send(to,message);send(from,sent);
   }
  }
 }
 void save(){
  try{
   Files.createDirectories(path.toAbsolutePath().getParent());
   Path tmp=path.resolveSibling(path.getFileName()+".tmp");
   try(var o=new DataOutputStream(new BufferedOutputStream(Files.newOutputStream(tmp)))){
    o.writeInt(0x43525032);o.writeInt(users.size());
    for(var u:users.values()){
     o.writeUTF(u.name);o.writeInt(u.contacts.size());for(var c:u.contacts)o.writeUTF(c);
     o.writeInt(u.history.size());for(var m:u.history)m.write(o);
    }o.writeInt(posts.size());for(var m:posts)m.write(o);
   }Files.move(tmp,path,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
  }catch(IOException e){throw new UncheckedIOException("CrPhone storage write failed",e);}
 }
 static int count(DataInput in,int max)throws IOException{int n=in.readInt();if(n<0||n>max)throw new IOException("Invalid count");return n;}
 void load()throws IOException{
  if(!Files.exists(path))return;
  try(var i=new DataInputStream(new BufferedInputStream(Files.newInputStream(path)))){
   if(i.readInt()!=0x43525032)throw new IOException("Invalid storage");
   int n=count(i,USERS);
   for(int j=0;j<n;j++){
    String name=i.readUTF();if(!validName(name))throw new IOException("Invalid name");
    var u=new User(name,new TreeSet<>(),new ArrayDeque<>());users.put(id(name),u);
    int c=count(i,USERS);for(int k=0;k<c;k++)u.contacts.add(i.readUTF());
    int h=count(i,HISTORY);for(int k=0;k<h;k++)u.history.add(Message.read(i));
   }
   int p=count(i,POSTS);for(int j=0;j<p;j++)posts.add(Message.read(i));
  }
 }
}
