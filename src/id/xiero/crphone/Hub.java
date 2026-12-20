package id.xiero.crphone;
import java.util.*;
import java.util.function.Consumer;
import java.io.*;
import java.nio.file.*;

final class Hub {
 static final int USERS=128, HISTORY=64, POSTS=64, GROUPS=64, COMMENTS=32;
 final Path path;
 final Calls calls=new Calls();
 record User(String name,Set<String> contacts,Deque<Message> history){}
 record Group(String name,String owner,LinkedHashSet<String> members){}
 final Map<String,User> users=new TreeMap<>();
 final Map<String,Consumer<Message>> online=new HashMap<>();
 final Map<String,Long> cooldown=new HashMap<>();
 final Deque<Message> posts=new ArrayDeque<>();
 final Map<String,Set<String>> blocked=new HashMap<>();
 final Map<String,byte[]> avatars=new HashMap<>();
 final Map<String,Group> groups=new TreeMap<>();
 final Map<String,Set<String>> likes=new HashMap<>();
 final Map<String,Deque<Message>> comments=new HashMap<>();
 Hub(Path path)throws IOException{this.path=path;load();}
 synchronized String callPeer(String username){
  String key=id(username);Calls.Link link=calls.peek(key);
  return link!=null&&link.live()?name(link.other(key)):null;
 }
 static String id(String s){return s.toLowerCase(Locale.ROOT);}
 static boolean validName(String s){return s.matches("[a-zA-Z0-9_]{1,16}");}
 static boolean validGroup(String s){return s!=null&&s.matches("[a-zA-Z0-9_ ]{1,16}")&&!s.isBlank();}
 static void limit(Deque<?> q,int max){while(q.size()>max)q.removeFirst();}
 boolean isBlocked(String a,String b){return blocked.getOrDefault(a,Set.of()).contains(b)||blocked.getOrDefault(b,Set.of()).contains(a);}
 synchronized boolean register(String name){
  if(!validName(name))return false;
  String k=id(name);
  if(users.containsKey(k))return true;
  if(groups.containsKey(k))return false;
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
  if(isBlocked(viewer,author))return false;
  String mode=post.aux().split(":",3)[1];
  return mode.equals("public")||mode.equals("contacts")&&users.get(author).contacts.contains(viewer)||mode.equals("private")&&post.aux().endsWith(":"+viewer);
 }
 void feed(String k){
  send(k,new Message("feedclear",""));
  for(var p:posts)if(canSee(k,p)){
   send(k,p);
   String pid=p.aux().split(":",3)[0];
   Set<String> likers=likes.getOrDefault(pid,Set.of());
   send(k,new Message("like",likers.contains(k)?"1":"0",likers.size()+"",pid));
   for(var c:comments.getOrDefault(pid,new ArrayDeque<>()))send(k,c);
  }
 }
 void sendGroupList(String k){
  send(k,new Message("gclear",""));
  for(var g:groups.values())if(g.members().contains(k)){
   send(k,new Message("group",g.name(),name(g.owner()),g.members().size()+""));
   for(String m:g.members())send(k,new Message("gmember",g.name(),name(m),m.equals(g.owner())?"owner":""));
  }
 }
 void sync(String k){
  directory(k);feed(k);
  send(k,new Message("gclear",""));
  for(var g:groups.values())if(g.members().contains(k)){
   send(k,new Message("group",g.name(),name(g.owner()),g.members().size()+""));
   for(String m:g.members())send(k,new Message("gmember",g.name(),name(m),m.equals(g.owner())?"owner":""));
  }
  send(k,new Message("blockclear",""));
  for(String b:blocked.getOrDefault(k,Set.of()))send(k,new Message("block",name(b)));
  send(k,new Message("avatarclear",""));
  Set<String> seen=new HashSet<>();
  for(String c:users.get(k).contacts())if(avatars.containsKey(c)&&seen.add(c))send(k,new Message("avatar",name(c),"","",avatars.get(c)));
  for(var g:groups.values())if(g.members().contains(k))for(String m:g.members())if(!m.equals(k)&&avatars.containsKey(m)&&seen.add(m))send(k,new Message("avatar",name(m),"","",avatars.get(m)));
  for(var m:users.get(k).history()){String p=id(m.peer());if(users.containsKey(p)&&avatars.containsKey(p)&&seen.add(p))send(k,new Message("avatar",name(p),"","",avatars.get(p)));}
  send(k,new Message("histclear",""));
  for(var m:users.get(k).history())send(k,m);send(k,new Message("histdone",""));
 }
 void refreshFeed(){for(String k:online.keySet())feed(k);}
 void logCall(String a,String b,String text){
  if(!users.containsKey(a)||!users.containsKey(b))return;
  String uid=UUID.randomUUID().toString();
  var ma=new Message("text",name(b),text,uid,Message.EMPTY);
  var mb=new Message("text",name(a),text,uid,Message.EMPTY);
  users.get(a).history().addLast(ma);limit(users.get(a).history(),HISTORY);
  users.get(b).history().addLast(mb);limit(users.get(b).history(),HISTORY);
  save();send(a,ma);send(b,mb);
 }
 void finish(String from){
  var link=calls.peek(from);
  String other=calls.end(from);if(other!=null){
   send(other,new Message("end",name(from)));send(from,new Message("end",name(other)));
   if(link!=null){
    String text;
    if(link.live()){
     long secs=Math.max(0,(System.currentTimeMillis()-link.start())/1000);
     text="Video call · "+String.format("%02d:%02d",secs/60,secs%60);
    }else text="Panggilan tak terjawab";
    logCall(from,other,text);
   }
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
   case "photo","post","avatar"->-4;case "frame"->-2;case "pcm"->-3;
   case "sync","text","dial","accept","end","add","remove","delete","gcreate","ginvite","gaccept","gdecline","grename","gleave","ginfo","block","unblock","like","comment","typing","location","vstat"->0;default->-1;
  };
  boolean valid=required>=0&&required==p.data().length;
  if(required==-4)valid=Media.validPhoto(p.data(),Wire.MAX_DATA);
  if(op.equals("frame"))valid=p.data().length>0&&p.data().length<=Media.VIDEO_BUDGET;
  if(op.equals("pcm"))valid=p.data().length==320||p.data().length==640||p.data().length==1600;
  if(op.equals("vstat"))valid=valid&&p.text().matches("[0-9]{1,2}")&&Integer.parseInt(p.text())<=60;
  if(!valid)return;
  long delay=switch(op){case "pcm"->15;case "frame"->14;case "vstat"->850;case "post","dial","sync","avatar","gcreate","ginvite"->1000;case "typing","like","comment"->500;case "location"->1000;case "accept","end"->0;default->200;};
  String limitKey=from+"/"+op;
  if(now<cooldown.getOrDefault(limitKey,0L))return;
  cooldown.put(limitKey,now+delay);
  String text=p.text().replaceAll("[\\p{Cntrl}§]","").strip();
  if(op.equals("sync")){sync(from);return;}
  if(op.equals("end")){finish(from);return;}
  if(op.equals("add")||op.equals("remove")){
   if(!users.containsKey(to)||from.equals(to))return;
   if(op.equals("add"))u.contacts().add(to);else u.contacts().remove(to);
   save();directory(from);refreshFeed();return;
  }
  if(op.equals("gcreate")){
   String gname=text;
   if(!validGroup(gname))return;
   String gk=id(gname);
   if(groups.containsKey(gk)||users.containsKey(gk)||groups.size()>=GROUPS)return;
   var members=new LinkedHashSet<String>();members.add(from);
   groups.put(gk,new Group(gname,from,members));save();
   send(from,new Message("gcreated",gname,name(from)));
   sendGroupList(from);return;
  }
  if(op.equals("ginvite")){
   String gk=id(p.peer());var g=groups.get(gk);
   if(g==null||!g.members().contains(from))return;
   String invitee=id(text);
   if(!users.containsKey(invitee)||invitee.equals(from)||g.members().contains(invitee))return;
   if(isBlocked(from,invitee))return;
   var invite=new Message("ginvite",g.name(),name(from));
   users.get(invitee).history().addLast(invite);limit(users.get(invitee).history(),HISTORY);save();send(invitee,invite);return;
  }
  if(op.equals("gaccept")){
   String gk=id(p.peer());var g=groups.get(gk);
   if(g==null||g.members().contains(from))return;
   boolean invited=false;
   for(var m:users.get(from).history())if(m.op().equals("ginvite")&&id(m.peer()).equals(gk)){invited=true;break;}
   if(!invited)return;
   users.get(from).history().removeIf(m->m.op().equals("ginvite")&&id(m.peer()).equals(gk));
   g.members().add(from);save();
   for(String m:g.members())send(m,new Message("gjoined",g.name(),name(from)));
   for(String m:g.members())sendGroupList(m);
   return;
  }
  if(op.equals("gdecline")){
   String gk=id(p.peer());
   users.get(from).history().removeIf(m->m.op().equals("ginvite")&&id(m.peer()).equals(gk));save();return;
  }
  if(op.equals("grename")){
   String gk=id(p.peer());var g=groups.get(gk);
   if(g==null||!g.owner().equals(from))return;
   String nname=text;if(!validGroup(nname))return;
   String nk=id(nname);
   if(groups.containsKey(nk)||users.containsKey(nk))return;
   groups.remove(gk);groups.put(nk,new Group(nname,g.owner(),g.members()));save();
   for(String m:g.members()){send(m,new Message("grenamed",nname,g.name()));sendGroupList(m);}
   return;
  }
  if(op.equals("gleave")){
   String gk=id(p.peer());var g=groups.get(gk);
   if(g==null||!g.members().contains(from))return;
   g.members().remove(from);
   String leaver=name(from);
   if(g.members().isEmpty()){
    groups.remove(gk);
    for(var usr:users.values())usr.history().removeIf(m->m.op().equals("ginvite")&&id(m.peer()).equals(gk));
    send(from,new Message("gleft",g.name(),leaver));sendGroupList(from);
    save();return;
   }
   if(g.owner().equals(from)){
    String newOwner=g.members().iterator().next();
    groups.put(gk,new Group(g.name(),newOwner,g.members()));
   }
   save();
   for(String m:g.members()){send(m,new Message("gleft",g.name(),leaver));sendGroupList(m);}
   send(from,new Message("gleft",g.name(),leaver));sendGroupList(from);
   return;
  }
  if(op.equals("ginfo")){
   String gk=id(p.peer());var g=groups.get(gk);
   if(g==null||!g.members().contains(from))return;
   for(String m:g.members())send(from,new Message("gmember",g.name(),name(m),m.equals(g.owner())?"owner":""));
   return;
  }
  if(op.equals("block")||op.equals("unblock")){
   if(!users.containsKey(to)||from.equals(to))return;
   var set=blocked.computeIfAbsent(from,k->new TreeSet<>());
   if(op.equals("block"))set.add(to);else set.remove(to);
   if(set.isEmpty())blocked.remove(from);
   save();send(from,new Message(op,name(to)));refreshFeed();return;
  }
  if(op.equals("avatar")){
   avatars.put(from,p.data().clone());save();
   Set<String> viewers=new HashSet<>();
   viewers.addAll(u.contacts());
   for(var g:groups.values())if(g.members().contains(from))viewers.addAll(g.members());
   for(var m:u.history()){String pp=id(m.peer());if(users.containsKey(pp))viewers.add(pp);}
   for(String v:viewers)if(!v.equals(from))send(v,new Message("avatar",u.name(),"","",p.data()));
   return;
  }
  if(op.equals("like")){
   String pid=p.aux();
   Message found=null;for(var post:posts)if(post.aux().split(":",3)[0].equals(pid)){found=post;break;}
   if(found==null||!canSee(from,found))return;
   var set=likes.computeIfAbsent(pid,k->new TreeSet<>());
   if(set.contains(from))set.remove(from);else set.add(from);
   if(set.isEmpty())likes.remove(pid);
   save();
   for(String k:online.keySet())if(canSee(k,found))send(k,new Message("like",likes.getOrDefault(pid,Set.of()).contains(k)?"1":"0",likes.getOrDefault(pid,Set.of()).size()+"",pid));
   return;
  }
  if(op.equals("comment")){
   String pid=p.aux();
   if(text.isBlank())return;
   Message found=null;for(var post:posts)if(post.aux().split(":",3)[0].equals(pid)){found=post;break;}
   if(found==null||!canSee(from,found))return;
   var c=new Message("comment",u.name(),text,pid,Message.EMPTY);
   var dq=comments.computeIfAbsent(pid,k->new ArrayDeque<>());
   dq.addLast(c);limit(dq,COMMENTS);save();
   for(String k:online.keySet())if(canSee(k,found))send(k,c);
   return;
  }
  if(op.equals("typing")){
   if(groups.containsKey(to)){
    var g=groups.get(to);
    if(g==null||!g.members().contains(from))return;
    for(String m:g.members())if(!m.equals(from)&&!isBlocked(from,m))send(m,new Message("typing",g.name(),name(from),"group",Message.EMPTY));
    return;
   }
   if(!users.containsKey(to)||from.equals(to)||isBlocked(from,to))return;
   send(to,new Message("typing",u.name(),"","",Message.EMPTY));return;
  }
  if(op.equals("location")){
   if(text.isBlank())return;
   String uid=UUID.randomUUID().toString();
   if(groups.containsKey(to)){
    var g=groups.get(to);
    if(g==null||!g.members().contains(from))return;
    var sent=new Message("location",g.name(),text,uid,Message.EMPTY);
    u.history().addLast(sent);limit(u.history(),HISTORY);
    for(String m:g.members()){
     if(m.equals(from)||isBlocked(from,m))continue;
     var message=new Message("location",u.name(),text,uid,Message.EMPTY);
     users.get(m).history().addLast(message);limit(users.get(m).history(),HISTORY);send(m,message);
    }
    save();send(from,sent);return;
   }
   if(!users.containsKey(to)||from.equals(to)||!u.contacts().contains(to)||!users.get(to).contacts().contains(from)||isBlocked(from,to)){send(from,new Message("blocked",name(to)));return;}
   var message=new Message("location",u.name(),text,uid,Message.EMPTY);
   var sent=new Message("location",name(to),text,uid,Message.EMPTY);
   users.get(to).history().addLast(message);limit(users.get(to).history(),HISTORY);
   u.history().addLast(sent);limit(u.history(),HISTORY);save();send(to,message);send(from,sent);return;
  }
  if(op.equals("post")){
   String mode=p.aux();
   if(!Set.of("public","contacts","private").contains(mode)||mode.equals("private")&&!u.contacts().contains(to))return;
   var item=new Message("post",u.name(),text,UUID.randomUUID()+":"+mode+(mode.equals("private")?":"+to:""),p.data());
   String evictedId=null;
   if(posts.size()>=POSTS&&!posts.isEmpty())evictedId=posts.getFirst().aux().split(":",3)[0];
   boolean evicted=posts.size()>=POSTS;posts.addLast(item);limit(posts,POSTS);
   if(evictedId!=null){likes.remove(evictedId);comments.remove(evictedId);}
   save();
   if(evicted)refreshFeed();else for(String k:online.keySet())if(canSee(k,item))send(k,item);
   return;
  }
  if(op.equals("delete")){
   String pid=p.aux();
   if(posts.removeIf(post->id(post.peer()).equals(from)&&post.aux().split(":",3)[0].equals(pid))){likes.remove(pid);comments.remove(pid);save();refreshFeed();}
   return;
  }
  if(op.equals("text")||op.equals("photo")){
   if(groups.containsKey(to)){
    var g=groups.get(to);
    if(g==null||!g.members().contains(from))return;
    if(op.equals("text")&&text.isBlank())return;
    String uid=UUID.randomUUID().toString();
    var sent=new Message("sent",g.name(),text,uid,p.data());
    u.history().addLast(new Message(op,g.name(),text,uid,p.data()));limit(u.history(),HISTORY);
    for(String m:g.members()){
     if(m.equals(from))continue;
     if(isBlocked(from,m))continue;
     var msg=new Message(op,g.name(),text,uid,p.data());
     users.get(m).history().addLast(msg);limit(users.get(m).history(),HISTORY);
     send(m,msg);
    }
    save();send(from,sent);return;
   }
  }
  if(!users.containsKey(to)||from.equals(to)){send(from,new Message("offline",""));return;}
  switch(op){
   case "dial"->{
    if(!u.contacts().contains(to)||!users.get(to).contacts().contains(from)||isBlocked(from,to)){send(from,new Message("blocked",name(to)));return;}
    if(!online.containsKey(to)){send(from,new Message("offline",""));return;}
    if(!calls.dial(from,to,now)){send(from,new Message("busy",name(to)));return;}
    send(to,new Message("ring",u.name()));send(from,new Message("wait",name(to)));
   }
   case "accept"->{if(calls.accept(from,to,now)){send(to,new Message("live",u.name()));send(from,new Message("live",name(to)));}}
   case "frame","pcm","vstat"->{if(calls.allowed(from,to))send(to,new Message(op,u.name(),op.equals("vstat")?text:"",p.aux(),p.data()));}
   case "photo","text"->{
    if(!u.contacts().contains(to)||!users.get(to).contacts().contains(from)||isBlocked(from,to)){send(from,new Message("blocked",name(to)));return;}
    if(op.equals("text")&&text.isBlank())return;
    String uid=UUID.randomUUID().toString();
    var message=new Message(op,u.name(),text,uid,p.data());var sent=new Message("sent",name(to),text,uid,p.data());
    users.get(to).history().addLast(message);limit(users.get(to).history(),HISTORY);
    u.history().addLast(sent);limit(u.history(),HISTORY);save();send(to,message);send(from,sent);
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
     o.writeUTF(u.name());o.writeInt(u.contacts().size());for(var c:u.contacts())o.writeUTF(c);
     o.writeInt(u.history().size());for(var m:u.history())m.write(o);
    }o.writeInt(posts.size());for(var m:posts)m.write(o);
    o.writeInt(blocked.size());for(var e:blocked.entrySet()){o.writeUTF(e.getKey());o.writeInt(e.getValue().size());for(var b:e.getValue())o.writeUTF(b);}
    o.writeInt(avatars.size());for(var e:avatars.entrySet()){o.writeUTF(e.getKey());byte[] a=e.getValue();o.writeInt(a.length);o.write(a);}
    o.writeInt(groups.size());for(var g:groups.values()){o.writeUTF(g.name());o.writeUTF(g.owner());o.writeInt(g.members().size());for(var m:g.members())o.writeUTF(m);}
    o.writeInt(likes.size());for(var e:likes.entrySet()){o.writeUTF(e.getKey());o.writeInt(e.getValue().size());for(var l:e.getValue())o.writeUTF(l);}
    o.writeInt(comments.size());for(var e:comments.entrySet()){o.writeUTF(e.getKey());o.writeInt(e.getValue().size());for(var c:e.getValue())c.write(o);}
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
    int c=count(i,USERS);for(int k=0;k<c;k++)u.contacts().add(i.readUTF());
    int h=count(i,HISTORY);for(int k=0;k<h;k++)u.history().add(Message.read(i));
   }
   int p=count(i,POSTS);for(int j=0;j<p;j++)posts.add(Message.read(i));
   try{
    int bc=count(i,USERS);for(int j=0;j<bc;j++){String user=i.readUTF();int c=count(i,USERS);Set<String> s=new TreeSet<>();for(int k=0;k<c;k++)s.add(i.readUTF());blocked.put(user,s);}
    int ac=count(i,USERS);for(int j=0;j<ac;j++){String user=i.readUTF();int len=i.readInt();if(len<0||len>Wire.MAX_DATA)throw new IOException("Invalid avatar");byte[] a=new byte[len];i.readFully(a);if(len>0)avatars.put(user,a);}
    int gc=count(i,GROUPS);for(int j=0;j<gc;j++){String gname=i.readUTF();String owner=i.readUTF();int mc=count(i,USERS);LinkedHashSet<String> members=new LinkedHashSet<>();for(int k=0;k<mc;k++)members.add(i.readUTF());groups.put(id(gname),new Group(gname,owner,members));}
    int lc=count(i,USERS);for(int j=0;j<lc;j++){String pid=i.readUTF();int c=count(i,USERS);Set<String> s=new TreeSet<>();for(int k=0;k<c;k++)s.add(i.readUTF());likes.put(pid,s);}
    int cc=count(i,USERS);for(int j=0;j<cc;j++){String pid=i.readUTF();int c=count(i,COMMENTS);Deque<Message> dq=new ArrayDeque<>();for(int k=0;k<c;k++)dq.addLast(Message.read(i));comments.put(pid,dq);}
   }catch(EOFException e){/* legacy file without new sections */}
  }
 }
}
