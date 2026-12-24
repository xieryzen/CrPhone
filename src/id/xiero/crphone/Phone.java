package id.xiero.crphone;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.*;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.*;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.*;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.Perspective;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Path;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.texture.*;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class Phone implements ClientModInitializer {
 static final int FRAME_WIDTH=160,FRAME_HEIGHT=90,FRAME_BYTES=28800;
 static final int MAX_MEDIA_BYTES=Wire.MAX_DATA;
 static Phone INSTANCE;
 final Map<String,String> directory=new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
 final Map<String,byte[]> avatars=new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
 final Set<String> blockedNames=new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
 final Map<String,String> groups=new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
 final Map<String,Integer> groupCounts=new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
 final Map<String,Set<String>> groupMembers=new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
 final Set<String> invites=new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
 final Map<String,Integer> likes=new HashMap<>();
 final Map<String,Boolean> liked=new HashMap<>();
 final Map<String,List<String>> comments=new HashMap<>();
 final Map<String,String> locations=new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
 Relay relay;
 String myName="",transport="";
 Path gallery;
 Perspective previousPerspective;
 boolean selfie,cameraMode,hydrating; byte[] review;
 float renderedFov=70f;
 // Observed from the current world projection; never change the game FOV option.
 public static void observeWorldFov(float fov){
  Phone p=INSTANCE;
  if(p!=null&&Float.isFinite(fov)&&fov>0&&fov<179)p.renderedFov=fov;
 }
 KeyBinding extra,flip,delete;
 final MinecraftClient mc=MinecraftClient.getInstance();
 final ExecutorService frameEncoder=mediaExecutor("CrPhone video encoder");
 final ExecutorService frameDecoder=mediaExecutor("CrPhone video decoder");
 final AtomicBoolean encodingFrame=new AtomicBoolean();
 final AtomicBoolean decodingFrame=new AtomicBoolean();
 final AtomicLong videoOutSequence=new AtomicLong();
 final Media.Stream stream=new Media.Stream();
 final Media.Encoder videoEncoder=new Media.Encoder();
 final Notifications notifications=new Notifications();
 long videoStatAt,videoRxBytes;int videoReceived,displayFps,displayKbps;
 Path videoConfig;
 void loadVideoMode(){
  try{videoConfig=FabricLoader.getInstance().getConfigDir().resolve("crphone/video-mode.txt");
   if(java.nio.file.Files.exists(videoConfig))stream.choose(Integer.parseInt(java.nio.file.Files.readString(videoConfig).strip()));
  }catch(Exception ignored){}
 }
 void saveVideoMode(){
  try{if(videoConfig!=null){java.nio.file.Files.createDirectories(videoConfig.getParent());java.nio.file.Files.writeString(videoConfig,Integer.toString(stream.mode));}}
  catch(Exception e){notifyUser("Mode video gagal disimpan");}
 }
 String serverPing(){
  if(mc.player==null||mc.getNetworkHandler()==null)return "Ping —";
  var entry=mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
  return entry==null?"Ping —":"Ping "+Math.max(0,entry.getLatency())+" ms";
 }
 void videoStats(){
  if(!"live".equals(status))return;
  long t=now(),elapsed=t-videoStatAt;if(elapsed<1000)return;
  displayFps=(int)Math.min(60,Math.round(videoReceived*1000.0/elapsed));displayKbps=(int)Math.min(Integer.MAX_VALUE,Math.round(videoRxBytes*8.0/elapsed));videoReceived=0;videoRxBytes=0;videoStatAt=t;
  send(new Wire("vstat",partner,Integer.toString(displayFps)));
 }

 volatile long remoteVideoSequence=-1;
 final List<Wire> feed=new ArrayList<>(),inbox=new ArrayList<>();
 final List<byte[]> photos=new ArrayList<>();
 final List<LocalPhotos.Photo> photoMeta=new ArrayList<>();
 final Identifier textureId=Identifier.of("crphone","display");
 final Identifier selfTextureId=Identifier.of("crphone","self-preview");
 NativeImageBackedTexture texture,selfTexture;
 int textureWidth,textureHeight,selfTextureWidth,selfTextureHeight;
 byte[] shown,selfShown,preview,attachment;
 volatile byte[] remote;
 String peer="",partner="",draft="",status="",notice="";
 String activeGroup="",commentPost="",typingName="";
 int editorMode;
 int app,idx,sel,accent,session;
 long callStarted,dialPendingAt,typingUntil,lastTyping;
 int speakerVolume=80;
 long next,until,opened;
 boolean big,walking,capturing,snap;
 volatile Sound audio;
 KeyBinding key;
 final String[] apps={"Pesan","Panggil","Kamera","Galeri","Feed","Tema","Kontak","Grup","Peta"};
 final int[] colors={0xffed4266,0xff16b6ab,0xff9474f7,0xff398ced};
 final int white=0xfff7f7ff,dim=0xffb3bfd7;
 static ExecutorService mediaExecutor(String name){
  return Executors.newSingleThreadExecutor(r->{Thread t=new Thread(r,name);t.setDaemon(true);return t;});
 }
 long now(){return System.currentTimeMillis();}
 boolean visible(){return walking&&mc.currentScreen==null||mc.currentScreen instanceof Panel;}
 boolean controls(){return walking&&mc.player!=null&&mc.currentScreen==null;}
 boolean callActive(){return !status.isEmpty();}
 void open(){
  walking=true;opened=now();go(status.isEmpty()?0:7);
 }
 // Hiding the phone must never send a hang-up. The server owns the call lifecycle.
 void closePhone(){restoreCamera();walking=false;if(mc.currentScreen instanceof Panel)mc.setScreen(null);if(callActive())notifyUser("HP disembunyikan • video dijeda • Z buka lagi");}
 boolean liveCall(){return "live".equals(status);}
 boolean cameraWanted(){return visible()&&(app==3||liveCall());}
 void restoreCamera(){if(previousPerspective!=null){mc.options.setPerspective(previousPerspective);previousPerspective=null;}cameraMode=false;selfie=false;}
 void camera(boolean active){
  if(active&&!cameraMode){previousPerspective=mc.options.getPerspective();cameraMode=true;selfie=false;preview=null;snap=false;mc.options.setPerspective(Perspective.FIRST_PERSON);}
  else if(!active&&cameraMode)restoreCamera();
 }
 void flipCamera(){if(!cameraMode)return;selfie=!selfie;mc.options.setPerspective(selfie?Perspective.THIRD_PERSON_FRONT:Perspective.FIRST_PERSON);preview=null;next=now()+350;}
 void savePhotos(){if(gallery!=null)try{
  while(photoMeta.size()<photos.size())photoMeta.add(new LocalPhotos.Photo(photos.get(photoMeta.size()),now(),0,0,0));
  while(photoMeta.size()>photos.size())photoMeta.remove(photoMeta.size()-1);
  LocalPhotos.writePhotos(gallery,photoMeta);
 }catch(Exception e){notifyUser("Galeri gagal disimpan");}}
 void addPhoto(byte[] photo){
  if(!Media.validPhoto(photo,Media.PHOTO_LIMIT))return;
  int x=mc.player==null?0:mc.player.getBlockX(),y=mc.player==null?0:mc.player.getBlockY(),z=mc.player==null?0:mc.player.getBlockZ();
  photos.add(0,photo);photoMeta.add(0,new LocalPhotos.Photo(photo,now(),x,y,z));
  while(photos.size()>32){photos.remove(photos.size()-1);if(!photoMeta.isEmpty())photoMeta.remove(photoMeta.size()-1);}
 }
 String locationText(){
  if(mc.player==null)return "";
  return mc.player.getBlockX()+","+mc.player.getBlockY()+","+mc.player.getBlockZ();
 }
 void join(){
  reset();myName=mc.player==null?"":mc.player.getGameProfile().name();
  try{
   Path dir=FabricLoader.getInstance().getConfigDir().resolve("crphone");
   if(mc.player!=null){
    gallery=dir.resolve("gallery-"+mc.player.getUuid()+".bin");
    for(var photo:LocalPhotos.readPhotos(gallery)){photos.add(photo.data());photoMeta.add(photo);}
   }
   if(ClientPlayNetworking.canSend(Wire.ID)){transport="server";send(new Wire("sync",""));return;}
   var config=Relay.config(dir);
   if(Boolean.parseBoolean(config.getProperty("enabled","false"))){
    int token=session;myName=config.getProperty("username","");
    relay=new Relay(config,m->mc.execute(()->{if(token==session)receive(new Wire(m));}),msg->mc.execute(()->{if(token==session){transport=relay!=null&&relay.ready?"relay":"";if(msg.contains("offline")||msg.contains("gagal")){stop();directory.clear();feed.clear();inbox.clear();}notifyUser(msg);}}));
    relay.start();
   }
  }catch(Exception e){notifyUser("CrPhone: konfigurasi/galeri gagal");}
 }
 public static boolean click(int button,int action){
  Phone p=INSTANCE;if(p==null||!p.controls()||button>2)return false;
  if(action==1){switch(button){case 0->p.action();case 1->p.back();case 2->p.big=!p.big;}}
  return true;
 }
 public static boolean wheel(double y){Phone p=INSTANCE;if(p==null||!p.controls()||y==0)return false;p.scroll(y>0?-1:1);return true;}

 public void onInitializeClient(){
  INSTANCE=this;loadVideoMode();
  var category=KeyBinding.Category.create(Identifier.of("crphone","phone"));
  key=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.crphone.toggle",90,category));
  extra=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.crphone.extra",71,category));
  flip=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.crphone.flip",82,category));
  delete=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.crphone.delete",261,category));
  ClientPlayNetworking.registerGlobalReceiver(Wire.ID,(w,c)->receive(w));
  ClientPlayConnectionEvents.JOIN.register((handler,sender,client)->client.execute(this::join));
  ClientPlayConnectionEvents.DISCONNECT.register((handler,client)->{VoicechatStatus.connected=false;reset();});
  ClientTickEvents.END_CLIENT_TICK.register(c->{
   if(c.player==null)return;
   // Other screens temporarily hide the HUD; resume it when the screen closes.
   while(key.wasPressed()&&c.currentScreen==null){if(walking)closePhone();else open();}
   if(controls()){
    while(extra.wasPressed())special();
    while(flip.wasPressed())flipCamera();
    while(delete.wasPressed())deletePost();
   }else {while(extra.wasPressed()){}while(flip.wasPressed()){}while(delete.wasPressed()){}}
   if(dialPendingAt!=0&&now()-dialPendingAt>8000){hang();go(2);notifyUser("Server belum merespons panggilan");}
   videoStats();
   camera(cameraWanted());
   if(cameraMode)mc.options.setPerspective(selfie?Perspective.THIRD_PERSON_FRONT:Perspective.FIRST_PERSON);
  });
   WorldRenderEvents.END_MAIN.register(context->{if(cameraWanted()&&mc.world!=null)capture();});
  HudElementRegistry.addLast(Identifier.of("crphone","hud"),(g,t)->{
   if(mc.world==null||mc.player==null)return;
   if(controls())draw(g,g.getScaledWindowWidth(),g.getScaledWindowHeight());
   drawNotification(g,g.getScaledWindowWidth());
  });
 }
 void reset(){
  notifications.clear();session++;hydrating=false;if(relay!=null)relay.close();relay=null;transport="";directory.clear();restoreCamera();stop();walking=false;gallery=null;feed.clear();photos.clear();inbox.clear();peer=draft=notice="";attachment=preview=shown=review=null;capturing=snap=false;go(0);
  if(texture!=null){mc.getTextureManager().destroyTexture(textureId);texture=null;}
  if(selfTexture!=null){mc.getTextureManager().destroyTexture(selfTextureId);selfTexture=null;}
  textureWidth=textureHeight=selfTextureWidth=selfTextureHeight=0;
  shown=selfShown=null;
 }
 void drawNotification(DrawContext g,int width){
  boolean ringing="ring".equals(status);
  Notifications.Banner b=ringing?new Notifications.Banner("Panggilan video masuk",partner,0):notifications.current(now());
  if(b==null||width<64)return;
  String hint=ringing?(controls()?"Terima / tolak di HP":(key==null?"Z":key.getBoundKeyLocalizedText().getString())+" • Buka HP"):"";
  int w=Math.min(width-12,Math.max(126,Math.max(mc.textRenderer.getWidth(b.title()),Math.max(mc.textRenderer.getWidth(b.sender()),mc.textRenderer.getWidth(hint)))+24));
  int x=(width-w)/2,y=controls()?17:7,h=ringing?42:31;
  g.fill(x,y,x+w,y+h,0xef111827);
  g.fill(x,y,x+w,y+2,ringing?0xff55df99:0xff70a8ff);
  g.drawCenteredTextWithShadow(mc.textRenderer,Text.literal(mc.textRenderer.trimToWidth(b.title(),w-12)),width/2,y+6,0xffd7e6ff);
  g.drawCenteredTextWithShadow(mc.textRenderer,Text.literal(mc.textRenderer.trimToWidth(b.sender(),w-12)),width/2,y+18,0xffffffff);
  if(ringing)g.drawCenteredTextWithShadow(mc.textRenderer,Text.literal(mc.textRenderer.trimToWidth(hint,w-12)),width/2,y+30,0xffa7e9c5);
 }
 void notifyUser(String s){
  notice=s;until=now()+2600;
  if(mc.player!=null)mc.player.sendMessage(Text.literal("CrPhone • "+s),true);
 }
 void send(Wire w){
  if(mc.getNetworkHandler()!=null&&ClientPlayNetworking.canSend(Wire.ID))ClientPlayNetworking.send(w);
  else if(relay!=null&&relay.ready)relay.send(w.message());
  else if(!w.op().equals("sync"))notifyUser("Relay belum terhubung");
 }
 static <T> void add(List<T> list,T v,int max){list.addFirst(v);if(list.size()>max)list.removeLast();}
 void receive(Wire w){
  switch(w.op()){
   case "dirclear"->directory.clear();
   case "contact"->directory.put(w.peer(),w.text());
   case "gclear"->{groups.clear();groupCounts.clear();groupMembers.clear();}
   case "group"->{
    groups.put(w.peer(),w.text());
    try{groupCounts.put(w.peer(),Integer.parseInt(w.aux()));}catch(Exception e){groupCounts.put(w.peer(),0);}
    groupMembers.computeIfAbsent(w.peer(),k->new TreeSet<>(String.CASE_INSENSITIVE_ORDER));
   }
   case "gmember"->{
    groupMembers.computeIfAbsent(w.peer(),k->new TreeSet<>(String.CASE_INSENSITIVE_ORDER)).add(w.text());
   }
   case "ginvite"->{
    invites.add(w.peer());add(inbox,w,64);notifyUser("Undangan grup: "+w.peer());
   }
   case "gcreated"->{groups.put(w.peer(),w.text());groupCounts.put(w.peer(),1);notifyUser("Grup dibuat: "+w.peer());}
   case "gjoined"->{notifyUser(w.text()+" bergabung ke "+w.peer());}
   case "grenamed"->{groups.remove(w.text());groups.put(w.peer(),w.peer());notifyUser("Nama grup diubah");}
   case "gleft"->{
    if(w.text().equalsIgnoreCase(myName)){groups.remove(w.peer());groupCounts.remove(w.peer());groupMembers.remove(w.peer());notifyUser("Keluar dari "+w.peer());}
    else notifyUser(w.text()+" keluar dari "+w.peer());
   }
   case "blockclear"->blockedNames.clear();
   case "block"->{blockedNames.add(w.peer());notifyUser("Diblokir: "+w.peer());}
   case "unblock"->{blockedNames.remove(w.peer());notifyUser("Buka blokir: "+w.peer());}
   case "avatarclear"->avatars.clear();
   case "avatar"->avatars.put(w.peer(),w.data());
   case "like"->{
    likes.put(w.aux(),parseInt(w.text(),0));liked.put(w.aux(),"1".equals(w.peer()));
   }
   case "comment"->comments.computeIfAbsent(w.aux(),k->new ArrayList<>()).add(w.peer()+": "+w.text());
   case "typing"->{typingName="group".equals(w.aux())?w.text():w.peer();typingUntil=now()+1800;}
   case "location"->{
    locations.put(w.peer(),w.text());
    inbox.removeIf(p->p.aux().equals(w.aux()));add(inbox,w,64);
    if(!hydrating)notifyUser("Lokasi dari "+w.peer());
   }
   case "feedclear"->feed.clear();
   case "histclear"->{inbox.clear();hydrating=true;}
   case "histdone"->hydrating=false;
   case "post"->{
    feed.removeIf(p->p.aux().equals(w.aux()));add(feed,w,64);
   }
   case "blocked"->callError("Kontak tidak tersedia atau diblokir");
   case "photo","text","sent"->{
    inbox.removeIf(p->p.aux().equals(w.aux()));add(inbox,w,64);
    if(!hydrating){
     if(!w.op().equals("sent"))notifications.offer(w.op().equals("photo")?"Foto baru":"Pesan baru",w.peer(),now());
     else notifyUser("Terkirim");
    }
   }
   case "offline"->callError("Tidak tersedia");
   case "busy"->callError("Sedang sibuk");
   case "slow"->callError("Coba lagi nanti");
   case "ring","wait","live"->{
    if(!w.op().equals("ring")&&(!callActive()||!partner.equalsIgnoreCase(w.peer())))return;
    dialPendingAt=0;partner=w.peer();status=w.op();go(7);
    if(status.equals("ring")){
     if(!walking){walking=true;opened=now();}
     if(audio!=null)audio.stop();audio=null;
     audio=new Sound(s->mc.execute(()->notifyUser(s)));
     audio.setVolume(speakerVolume);audio.startRing(660);
     // Incoming call is shown by the independent HUD until ring state ends.
    }
    if(status.equals("wait"))notifyUser("Memanggil video "+partner+"...");
    if(status.equals("live")){
     if(audio!=null)audio.stop();audio=null;
     videoOutSequence.set(0);remoteVideoSequence=-1;preview=null;callStarted=now();stream.reset();videoStatAt=callStarted;videoReceived=displayFps=displayKbps=0;videoRxBytes=0;
     // The player may be in inventory or Simple Voice Chat settings. Do not hang up.
    }
   }
   case "frame"->{
    if(callActive()&&partner.equalsIgnoreCase(w.peer())){
     videoRxBytes+=w.data().length;
     long sequence=mediaSequence(w.aux());
     if((sequence<0||sequence>remoteVideoSequence)&&!jpegFrame(w.aux())){
      remote=w.data();videoReceived++;
      if(sequence>=0)remoteVideoSequence=sequence;
     }else if((sequence<0||sequence>remoteVideoSequence)&&decodingFrame.compareAndSet(false,true)){
      int token=session;long started=callStarted;String source=w.peer();byte[] packet=w.data();
      frameDecoder.execute(()->{
       try{
        var image=Media.decode(packet,MAX_MEDIA_BYTES);byte[] decoded=image==null?null:Media.pixels(image);
        if(decoded==null){decodingFrame.set(false);return;}
        mc.execute(()->{
         try{if(token==session&&started==callStarted&&callActive()&&partner.equalsIgnoreCase(source)&&(sequence<0||sequence>remoteVideoSequence)){
          remote=decoded;remoteVideoSequence=sequence;videoReceived++;
         }}finally{decodingFrame.set(false);}
        });
       }catch(Exception e){decodingFrame.set(false);}
      });
     }
    }
   }
   case "vstat"->{if("live".equals(status)&&partner.equalsIgnoreCase(w.peer())){int fps=parseInt(w.text(),-1);if(fps>=0&&fps<=60)stream.feedback(fps);}}
   case "pcm"->{ /* Ignore legacy audio, including from an old server. */ }
   case "end"->{if(callActive()&&partner.equalsIgnoreCase(w.peer())){stop();go(0);notifyUser("Panggilan selesai");}}
  }
 }
 int parseInt(String s,int fallback){try{return Integer.parseInt(s);}catch(Exception e){return fallback;}}
 void callError(String message){if(dialPendingAt!=0){stop();go(2);}notifyUser(message);}
 void dial(String target){
  if(callActive()){go(7);return;}
  if(!online(target)){notifyUser("Kontak offline");return;}
  if(!(mc.getNetworkHandler()!=null&&ClientPlayNetworking.canSend(Wire.ID))&&(relay==null||!relay.ready)){notifyUser("Server CrPhone belum terhubung");return;}
  partner=target;status="wait";dialPendingAt=now();go(7);send(new Wire("dial",target));
 }
 boolean voiceReady(){return transport.equals("server")&&VoicechatStatus.connected;}
 String voiceMessage(){
  if(!FabricLoader.getInstance().isModLoaded("voicechat"))return "Pasang Simple Voice Chat untuk suara";
  if(!transport.equals("server"))return "Audio panggilan perlu CrPhone dan SVC di server";
  return voiceReady()?"Mic mengikuti Simple Voice Chat (V / PTT)":"SVC belum terhubung; periksa UDP dan pengaturan V";
 }
 void stop(){dialPendingAt=0;restoreCamera();if(audio!=null)audio.stop();audio=null;partner=status="";remote=null;callStarted=0;videoOutSequence.set(0);remoteVideoSequence=-1;}
 void hang(){if(!status.isEmpty())send(new Wire("end",partner));stop();}
 void go(int page){app=page;idx=sel=0;draft="";if(page!=8)attachment=null;}
 String groupAt(int i){return new ArrayList<>(groups.keySet()).get(i);}
 List<String> groupNames(){return new ArrayList<>(groups.keySet());}
 boolean isGroup(String name){return name!=null&&groups.containsKey(name);}
 String activeTarget(){return isGroup(peer)?peer:(names().isEmpty()?"":names().get(Math.min(idx,Math.max(0,names().size()-1))));}
 void beginComment(String post){commentPost=post;editorMode=3;go(16);mc.setScreen(new Panel());}
 void sendLocation(String target){
  String here=locationText();
  if(here.isBlank()){notifyUser("Posisi pemain belum tersedia");return;}
  send(new Wire("location",target,here,new byte[0]));notifyUser("Lokasi dibagikan");
 }
 void capture(){
  boolean live="live".equals(status),take=app==3&&snap;
  if(capturing||!cameraMode||encodingFrame.get())return;
  if(live){if(!stream.due(System.nanoTime())||now()<next)return;}
  else {if(!take&&now()<next)return;next=now()+100;}
  int videoWidth=stream.profile().width,videoBudget=stream.profile().budget;
  capturing=true;encodingFrame.set(true);
  int token=session;long started=callStarted;boolean front=selfie;float sourceFov=renderedFov;String target=partner;
  try { ScreenshotRecorder.takeScreenshot(mc.getFramebuffer(),image->frameEncoder.execute(()->{
   byte[] small=null,photo=null,video=null;
   try(image){
    int sw=image.getWidth(),sh=image.getHeight();
    if(sw<16||sh<9)throw new IllegalStateException("Framebuffer kosong");
    int w=Math.min(Media.WIDTH,Math.min(sw,(int)((long)sh*16/9))),h=Math.max(1,w*9/16);
    if(live||take){
     int selected=take?w:Math.min(w,videoWidth);
     var full=sampleImage(image,selected,Math.max(1,selected*9/16),sourceFov,front);
     small=Media.pixels(Media.scale(full,Math.min(320,selected),Math.min(180,full.getHeight())));
     if(take)photo=Media.photo(full);
     if(live)video=videoEncoder.encode(full,videoBudget);
    }else small=Media.pixels(sampleImage(image,Math.min(640,w),Math.min(360,h),sourceFov,front));
   }catch(Exception ignored){}
   if(small!=null&&small.length>7){boolean white=true;for(int i=4;i<small.length;i++)if((small[i]&255)<250){white=false;break;}if(white){small=null;photo=null;video=null;}}
   byte[] thumb=small,shot=photo,packet=video;
   mc.execute(()->{
    capturing=false;encodingFrame.set(false);
    if(token!=session||!cameraWanted()||front!=selfie||!cameraMode||(live&&started!=callStarted))return;
    if(thumb==null){if(take){snap=false;notifyUser("Kamera gagal");}return;}
    preview=thumb;
    if(take&&app==3){snap=false;if(shot!=null){review=shot;go(11);}else notifyUser("Foto gagal dikodekan");}
    if(packet!=null&&started==callStarted&&"live".equals(status)&&target.equalsIgnoreCase(partner)){
     long seq=videoOutSequence.incrementAndGet();send(new Wire("frame",target,"","j:"+seq,packet));
    }
   });
  })); } catch (RuntimeException e) {capturing=false;encodingFrame.set(false);if(take){snap=false;notifyUser("Kamera gagal");}}
 }
 BufferedImage sampleImage(NativeImage image,int width,int height,float sourceFov,boolean front){
  var crop=Media.cameraCrop(image.getWidth(),image.getHeight(),sourceFov,front);
  // Native STB crop/resize avoids millions of individual Java pixel reads.
  try(var resized=new NativeImage(image.getFormat(),width,height,false)){
   image.resizeSubRectTo(crop.x(),crop.y(),crop.width(),crop.height(),resized);
   var result=new BufferedImage(width,height,BufferedImage.TYPE_INT_RGB);
   result.setRGB(0,0,width,height,resized.copyPixelsArgb(),0,width);return result;
  }
 }
 void picture(DrawContext g,byte[] b,int y){picture(g,b,10,y,120,68,false);}
 void pictureAt(DrawContext g,byte[] b,int x,int y,int width,int height){picture(g,b,x,y,width,height,false);}
 void localPicture(DrawContext g,byte[] b,int x,int y,int width,int height){picture(g,b,x,y,width,height,true);}
 void picture(DrawContext g,byte[] b,int x,int y,int drawWidth,int drawHeight,boolean secondary){
  picture(g,b,x,y,drawWidth,drawHeight,secondary,false);
 }
 void picture(DrawContext g,byte[] b,int x,int y,int drawWidth,int drawHeight,boolean secondary,boolean cover){
  if(b==null){box(g,x,y,drawWidth,drawHeight,0xff202c40);return;}
  byte[] previous=secondary?selfShown:shown;
  boolean old=Media.legacy(b);Media.Size size=old?new Media.Size(FRAME_WIDTH,FRAME_HEIGHT):Media.pixelSize(b);
  byte[] pixels=b;
  if(size==null&&b==previous){
   int w=secondary?selfTextureWidth:textureWidth,h=secondary?selfTextureHeight:textureHeight;
   if(w>0&&h>0)size=new Media.Size(w,h);
  }else if(size==null){
   var image=Media.decode(b,Media.PHOTO_LIMIT);
   if(image!=null){pixels=Media.pixels(image);size=Media.pixelSize(pixels);}
  }
  if(size==null){box(g,x,y,drawWidth,drawHeight,0xff202c40);return;}
  int width=size.width(),height=size.height();
  Identifier id=secondary?selfTextureId:textureId;
  NativeImageBackedTexture current=secondary?selfTexture:texture;
  int currentWidth=secondary?selfTextureWidth:textureWidth;
  int currentHeight=secondary?selfTextureHeight:textureHeight;
  if(current==null||currentWidth!=width||currentHeight!=height){
   if(current!=null)mc.getTextureManager().destroyTexture(id);
   current=new NativeImageBackedTexture(secondary?"CrPhone self preview":"CrPhone",width,height,false);
   if(secondary){selfTexture=current;selfTextureWidth=width;selfTextureHeight=height;selfShown=null;}
   else{texture=current;textureWidth=width;textureHeight=height;shown=null;}
   mc.getTextureManager().registerTexture(id,current);
  }
  if(b!=previous){
   var img=current.getImage();int k=old?0:4;
   for(int j=0;j<height;j++)for(int i=0;i<width;i++){
     int red,green,blue;
     if(old){int c=(pixels[k++]&255)*256+(pixels[k++]&255);red=(c>>11)&31;green=(c>>5)&63;blue=c&31;
      red=(red<<3)|(red>>2);green=(green<<2)|(green>>4);blue=(blue<<3)|(blue>>2);
     }else{red=pixels[k++]&255;green=pixels[k++]&255;blue=pixels[k++]&255;}
    img.setColorArgb(i,j,0xff000000|(red<<16)|(green<<8)|blue);
   }
   current.upload();
   if(secondary)selfShown=b;else shown=b;
  }
  var crop=cover?Media.coverCrop(width,height,drawWidth,drawHeight):new Media.Crop(0,0,width,height);
  g.drawTexture(RenderPipelines.GUI_TEXTURED,id,x,y,crop.x(),crop.y(),drawWidth,drawHeight,crop.width(),crop.height(),width,height);
 }
 List<String> names(){return directory.entrySet().stream().filter(e->e.getValue().endsWith("1")&&!blockedNames.contains(e.getKey())).map(Map.Entry::getKey).toList();}
 List<String> allNames(){return new ArrayList<>(directory.keySet());}
 boolean online(String n){return directory.getOrDefault(n,"00").startsWith("1");}
 boolean saved(String n){return directory.getOrDefault(n,"00").endsWith("1");}
 String callTimer(){
  if(callStarted<=0)return "00:00";
  long seconds=Math.max(0,(now()-callStarted)/1000);return String.format("%02d:%02d",seconds/60,seconds%60);
 }
 static long mediaSequence(String aux){
  if(aux==null)return -1;
  int colon=aux.indexOf(':');
  if(colon<1||colon==aux.length()-1)return -1;
  try{return Long.parseLong(aux.substring(colon+1));}catch(NumberFormatException e){return -1;}
 }
 static boolean jpegFrame(String aux){return aux!=null&&aux.startsWith("j:");}
 String photoDate(int i){
  if(i<0||i>=photoMeta.size()||photoMeta.get(i).time()<=0)return "Tanggal tidak diketahui";
  return DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm",Locale.forLanguageTag("id-ID")).format(Instant.ofEpochMilli(photoMeta.get(i).time()).atZone(ZoneId.systemDefault()));
 }
 void compose(String recipient,byte[] photo,int target){go(8);peer=recipient;attachment=photo;sel=target;mc.setScreen(new Panel());}
 void deletePost(){
  if(app==7){hang();go(0);return;}
  if(app==12){var gs=groupNames();if(idx<gs.size()){send(new Wire("gleave",gs.get(idx)));notifyUser("Keluar dari grup");}return;}
  if(app==5&&!feed.isEmpty()){
   Wire w=feed.get(Math.min(idx,feed.size()-1));
   if(w.peer().equalsIgnoreCase(myName))send(new Wire("delete","","",w.aux().split(":",3)[0],new byte[0]));
   else notifyUser("Hanya pemilik postingan");
  }
 }
 int count(){return switch(app){
  case 0->apps.length;case 11->5;case 10->allNames().size();case 1,2->names().size();case 4->photos.size();case 5->feed.size();case 9->inbox.size();case 6->colors.length;case 14->5;case 17->Media.MENU.length;case 12->groups.size()+invites.size();case 13->names().size();case 15,16->1;default->1;
 };}
 void scroll(int step){
  if(app==8){sel=attachment==null?0:Math.floorMod(sel+step,4);return;}
  idx=Math.floorMod(idx+step,Math.max(1,count()));
 }
 void back(){
  if(app==7)closePhone();
  else if(app==0)closePhone();
  else if(app==17){go(14);idx=3;}
  else if(app==11){review=null;go(3);}
  else if(app==8){go(attachment!=null?4:0);mc.setScreen(null);}
  else if(app==15){go(12);mc.setScreen(null);}
  else if(app==16){go(5);mc.setScreen(null);}
  else go(0);
 }
 void action(){
  if(count()==0){notifyUser("Belum ada data");return;}
  idx=Math.min(idx,count()-1);
  switch(app){
   case 0->go(idx==6?10:idx==7?12:idx==8?13:idx+1);
   case 1,2->{peer=names().get(idx);if(app==2)dial(peer);else compose(peer,null,0);}
   case 3->{snap=true;notifyUser("Mengambil foto HD...");}
   case 4->compose("",photos.get(idx),1);
   case 5->{
    var post=feed.get(idx);
    if(post.peer().equalsIgnoreCase(myName))notifyUser("Delete • Hapus posting");
    else {String pid=post.aux().split(":",3)[0];send(new Wire("like","",post.text(),pid,new byte[0]));}
   }
   case 6->{accent=idx;go(0);}
   case 7->{
    if(status.equals("ring"))send(new Wire("accept",partner));
    else if(status.equals("wait"))notifyUser("Menunggu jawaban • Delete untuk batal");
    else notifyUser(voiceMessage());
   }
   case 8->{
    if(attachment!=null&&sel>0&&!isGroup(peer)){
     if(sel==3&&peer.isBlank()){notifyUser("Pilih kontak dengan Tab");return;}
     byte[] shared=Media.share(attachment);if(shared==null){notifyUser("Foto terlalu besar");return;}send(new Wire("post",peer,draft,new String[]{"","public","contacts","private"}[sel],shared));
    }else if(!peer.isBlank()&&(attachment!=null||!draft.isBlank())){
     byte[] shared=attachment==null?new byte[0]:Media.share(attachment);if(shared==null){notifyUser("Foto terlalu besar");return;}send(new Wire(attachment==null?"text":"photo",peer,draft,shared));
    }else {notifyUser("Pilih penerima");return;}
    go(0);mc.setScreen(null);
   }
   case 9->{
    Wire item=inbox.get(idx);
    if(item.op().equals("ginvite")){send(new Wire("gaccept",item.peer()));invites.remove(item.peer());notifyUser("Bergabung ke "+item.peer());}
    else if(item.op().equals("location")){locations.put(item.peer(),item.text());go(13);}
    else compose(item.peer(),null,0);
   }
   case 10->{String n=allNames().get(idx);send(new Wire(saved(n)?"remove":"add",n));}
   case 11->{if(review==null){go(3);return;}byte[] photo=review;review=null;switch(idx){
    case 0->{addPhoto(photo);savePhotos();if(gallery!=null&&Media.isJpeg(photo))try{var dir=java.nio.file.Files.createDirectories(gallery.getParent().resolve("photos"));java.nio.file.Files.write(dir.resolve("CrPhone-"+UUID.randomUUID()+".jpg"),photo,java.nio.file.StandardOpenOption.CREATE_NEW);}catch(Exception e){notifyUser("Ekspor JPEG gagal");}go(4);}
    case 1->compose("",photo,1);
    case 2->{if(names().isEmpty()){review=photo;notifyUser("Tambah kontak dahulu");return;}compose(names().getFirst(),photo,0);}
    case 3->go(3);
    case 4->{byte[] shared=Media.share(photo);if(shared==null){notifyUser("Foto terlalu besar");return;}send(new Wire("avatar","","",shared));avatars.put(myName,shared);notifyUser("Foto profil diperbarui");go(0);}
   }}
   case 12->{
    var gs=groupNames();
    if(idx<gs.size())compose(gs.get(idx),null,0);
    else {var pending=new ArrayList<>(invites);String g=pending.get(idx-gs.size());send(new Wire("gaccept",g));invites.remove(g);notifyUser("Bergabung ke "+g);}
   }
   case 13->{var ns=names();if(!ns.isEmpty())sendLocation(ns.get(idx));}
   case 14->{
    if(idx==0){accent=(accent+1)%colors.length;notifyUser("Warna diperbarui");}
    else if(idx==1){speakerVolume=speakerVolume>=100?20:speakerVolume+20;if(audio!=null)audio.setVolume(speakerVolume);notifyUser("Volume "+speakerVolume+"%");}
    else if(idx==2)notifyUser("Mic dikontrol lewat Simple Voice Chat (V)");
    else if(idx==3){go(17);for(int i=0;i<Media.MENU.length;i++)if(Media.MENU[i]==stream.mode)idx=i;}
    else notifyUser(blockedNames.isEmpty()?"Tidak ada blokir":"Gunakan Kontak untuk melihat status blokir");
   }
   case 17->{stream.choose(Media.MENU[idx]);saveVideoMode();go(14);idx=3;notifyUser("Video: "+stream.label());}
   case 15->{
    if(draft.isBlank()){notifyUser("Masukkan nama");return;}
    if(editorMode==1)send(new Wire("gcreate","",draft,new byte[0]));
    else if(editorMode==2&&!activeGroup.isBlank()){send(new Wire("ginvite",activeGroup,draft,new byte[0]));notifyUser("Undangan dikirim");}
    draft="";go(12);mc.setScreen(null);
   }
   case 16->{
    if(draft.isBlank()){notifyUser("Komentar masih kosong");return;}
    send(new Wire("comment","",draft,commentPost,new byte[0]));draft="";go(5);mc.setScreen(null);
   }
  }
 }
 void special(){
  if(app==1)go(9);
  else if(app==3)go(4);
  else if(app==4&&count()>0){var players=names();if(players.isEmpty()){notifyUser("Tidak ada kontak");return;}compose(players.getFirst(),photos.get(idx),0);}
  else if(app==5&&count()>0){beginComment(feed.get(idx).aux().split(":",3)[0]);}
  else if(app==6)go(14);
  else if(app==7){if(liveCall()){stream.cycle();saveVideoMode();notice="Kirim: "+stream.label();until=now()+2000;}else big=!big;}
  else if(app==8&&attachment!=null){var n=names();if(!n.isEmpty()){peer=n.get((n.indexOf(peer)+1+n.size())%n.size());}}
  else if(app==9&&!inbox.isEmpty()&&inbox.get(idx).data().length>0){addPhoto(inbox.get(idx).data());savePhotos();notifyUser("Foto disimpan");}
  else if(app==10&&count()>0){
   String n=allNames().get(idx);
   if(saved(n)){String op=blockedNames.contains(n)?"unblock":"block";send(new Wire(op,n));}
   else notifyUser("Simpan kontak dahulu");
  }
  else if(app==12){
   var gs=groupNames();
   if(idx<gs.size()){activeGroup=gs.get(idx);editorMode=2;go(15);mc.setScreen(new Panel());}
   else {editorMode=1;go(15);mc.setScreen(new Panel());}
  }
  else if(app==13&&count()>0)action();
  else if(app==14){speakerVolume=speakerVolume>=100?20:speakerVolume+20;if(audio!=null)audio.setVolume(speakerVolume);notifyUser("Volume "+speakerVolume+"%");}
  else big=!big;
 }
 final class Panel extends Screen{
  Panel(){super(Text.literal("CrPhone"));}
  public boolean shouldPause(){return false;}
  public void renderBackground(DrawContext g,int x,int y,float delta){}
  public void render(DrawContext g,int x,int y,float delta){draw(g,width,height);}
  public void removed(){if(app==8)go(0);}
  public boolean mouseScrolled(double x,double y,double h,double v){scroll(v>0?-1:1);return true;}
  public boolean mouseClicked(Click c,boolean dbl){
   switch(c.button()){case 0->action();case 1->back();case 2->big=!big;}return true;
  }
  public boolean keyPressed(KeyInput k){
   int code=k.key();
   if(code==256){back();return true;}
   if(code==257||code==335){action();return true;}
   if(code==258){special();return true;}
   if(code==265||code==264){scroll(code==265?-1:1);return true;}
   if(app==8||app==15||app==16){if(code==259&&!draft.isEmpty())draft=draft.substring(0,draft.offsetByCodePoints(draft.length(),-1));return true;}
   if(key.matchesKey(k)){mc.setScreen(null);return true;}
   if(code==32&&(app==3||callActive())){walking=true;mc.setScreen(null);}
   return true;
  }
  public boolean charTyped(CharInput c){
   if((app==8||app==15||app==16)&&draft.length()+c.asString().length()<=90&&c.asString().codePointAt(0)>=32){
    draft+=c.asString();
    if(app==8&&!peer.isBlank()&&now()-lastTyping>700){lastTyping=now();send(new Wire("typing",peer));}
   }
   return true;
  }
 }
 void box(DrawContext g,int x,int y,int w,int h,int c){
  g.fill(x+2,y,x+w-2,y+h,c);g.fill(x,y+2,x+2,y+h-2,c);g.fill(x+w-2,y+2,x+w,y+h-2,c);
 }
 void label(DrawContext g,String s,int x,int y,int c){g.drawText(mc.textRenderer,s,x,y,c,false);}
 void center(DrawContext g,String s,int y,int c){label(g,s,70-mc.textRenderer.getWidth(s)/2,y,c);}
 void smallHint(DrawContext g,String s,int y,int c){
  var m=g.getMatrices();m.pushMatrix();m.translate(70,y);m.scale(.72f,.72f);
  label(g,s,-mc.textRenderer.getWidth(s)/2,0,c);m.popMatrix();
 }
 String flipHint(){return (flip==null?"R":flip.getBoundKeyLocalizedText().getString())+" • Balik";}
 void para(DrawContext g,String s,int y,int lines){
  for(var line:mc.textRenderer.wrapLines(Text.literal(s),118)){if(lines--<=0)break;g.drawText(mc.textRenderer,line,11,y,white,false);y+=10;}
 }
 void button(DrawContext g,String s,int y){box(g,10,y,120,19,colors[accent]);center(g,s,y+6,white);}
 void icon(DrawContext g,int i,int x,int y){
  int[] cs={0xff209c84,0xff5279e2,0xff69728a,0xffdf5768,0xff9955e4,0xffc67831,0xff3b9dd1,0xffa64de8,0xff30a8a1};
  if(i==idx)box(g,x-2,y-2,32,32,white);
  box(g,x,y,28,28,cs[i]);
  int c=cs[i];
  switch(i){
   case 0->{box(g,x+5,y+6,18,13,white);g.fill(x+7,y+17,x+11,y+22,white);g.fill(x+8,y+11,x+20,y+13,c);}
   case 1->{box(g,x+5,y+8,13,12,white);g.fill(x+19,y+10,x+23,y+18,white);}
   case 2->{box(g,x+4,y+8,20,13,white);g.fill(x+10,y+6,x+17,y+9,white);box(g,x+10,y+10,9,9,c);}
   case 3->{box(g,x+5,y+6,18,16,white);g.fill(x+7,y+8,x+21,y+20,c);for(int j=0;j<11;j++)g.fill(x+8+j,y+14+Math.abs(5-j),x+9+j,y+20,white);}
   case 4->{for(int j=0;j<3;j++)g.fill(x+6,y+7+6*j,x+22-3*j,y+10+6*j,white);}
   case 6->{box(g,x+9,y+4,10,10,white);box(g,x+5,y+15,18,9,white);}
   case 5->{for(int j=0;j<3;j++){int a=y+7+6*j;g.fill(x+5,a,x+23,a+1,white);g.fill(x+8+j*4,a-2,x+11+j*4,a+3,white);}}
   case 7->{box(g,x+5,y+6,18,14,white);g.fill(x+9,y+10,x+19,y+12,c);g.fill(x+9,y+15,x+17,y+17,c);}
   case 8->{g.fill(x+13,y+4,x+15,y+24,white);g.fill(x+5,y+12,x+23,y+14,white);box(g,x+10,y+9,8,8,c);}
  }
  label(g,apps[i],x+14-mc.textRenderer.getWidth(apps[i])/2,y+34,i==idx?white:dim);
 }
 String pageTitle(){return switch(app){
  case 1->apps[0];case 2->apps[1];case 3->apps[2];case 4->apps[3];case 5->apps[4];case 6->apps[5];
  case 7->"Video call";case 8->"Kirim";case 9->"Riwayat";case 10->apps[6];case 11->"Hasil foto";
  case 12->apps[7];case 13->apps[8];case 14->"Setelan";case 15->editorMode==1?"Buat grup":"Undang anggota";case 16->"Komentar";case 17->"Kualitas video";default->"CrPhone";
 };}
 void draw(DrawContext g,int width,int height){
  int n=count();idx=Math.min(idx,Math.max(0,n-1));
  var m=g.getMatrices();m.pushMatrix();
  float open=Math.max(0,1-(now()-opened)/220f);
  float scale=Math.min(width/166f,(height-24)/(big?270f:308f));
  float sway=(float)Math.sin(now()/540.0);
  m.translate(big?width*.5f:Math.min(width*.76f,width-84*scale),height*.525f+open*open*height+1.5f*sway);
  m.scale(scale,scale);m.rotate(big?0:-.061f+sway*.007f);
  float angle=big?0:.32f+open*.75f;
  m.scale((float)Math.cos(angle),1);m.translate(-70,-124);
  int depth=(int)(10*Math.sin(angle));
  for(int j=depth;j>=0;j--)box(g,-6+j,-6+j,152,260,j==0?0xff10131b:j==1?0xff9299aa:0xff292e39);
  box(g,-7,50,3,33,0xff454b59);box(g,144,73,3,22,0xff454b59);
  g.fillGradient(0,0,140,248,0xff0e1423,0xff202b42);
  boolean fullCall=app==7&&liveCall();
  boolean fullCamera=app==3;
  if(fullCamera){
   // The camera app fills the phone display, just like the active video call.
   // Keep the source aspect ratio and center-crop only the on-screen preview.
   picture(g,preview,0,0,140,248,true,true);
   if(preview==null)center(g,"Menyiapkan kamera...",119,white);
   g.fillGradient(0,0,140,72,0xdd080d17,0x00080d17);
   g.fillGradient(0,151,140,248,0x00080d17,0xee080d17);
  }
  if(fullCall){
   picture(g,remote,0,0,140,248,false,true);
   if(remote==null)center(g,"Menunggu kamera...",119,white);
   g.fillGradient(0,0,140,78,0xdd080d17,0x00080d17);
   g.fillGradient(0,154,140,248,0x00080d17,0xee080d17);
  }
  String time=LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
  label(g,time,9,7,white);box(g,54,5,32,9,0xff050609);
  for(int i=0;i<4;i++)g.fill(104+i*3,13-i*2,106+i*3,15,white);
  g.fill(119,8,131,14,0xff59dbae);
  if(app==0){
   g.fillGradient(0,22,140,123,0xff101728,colors[accent]);
   for(int j=0;j<40;j++){int x=j*47%140,y=23+j*j%76;g.fill(x,y,x+1,y+1,0xaaffffff);}
   for(int x=0;x<140;x++){
    int y=96+(int)(9*Math.sin(x*.067)+4*Math.cos(x*.16));g.fill(x,y,x+1,125,0xff19223a);
   }
   m.pushMatrix();m.translate(14,42);m.scale(2.5f,2.5f);label(g,time,0,0,white);m.popMatrix();
   label(g,LocalDate.now().format(DateTimeFormatter.ofPattern("EEE, dd MMM",Locale.forLanguageTag("id-ID"))),15,70,white);
   for(int i=0;i<apps.length;i++)icon(g,i,14+42*(i%3),96+40*(i/3));
   center(g,transport.isEmpty()?"CrPhone • offline":"CrPhone • "+transport,232,dim);
  }else{
   String title=pageTitle();
   if(!fullCall)label(g,"<  "+title,9,26,white);
   if(n>1)label(g,(idx+1)+"/"+n,98,26,dim);
   switch(app){
    case 1,2,10->{
     var players=app==10?allNames():names();if(n==0)center(g,app==10?"Belum ada pemain":"Tambah kontak dahulu",92,dim);
     int start=Math.max(0,idx-4);
     for(int i=start;i<Math.min(start+6,n);i++){
      int y=48+(i-start)*23;box(g,9,y,122,21,i==idx?colors[accent]:0xff303c53);label(g,mc.textRenderer.trimToWidth(players.get(i),86),14,y+6,white);label(g,(saved(players.get(i))?"+":"-")+(online(players.get(i))?" ●":" ○"),104,y+6,white);
     }
     if(app==1)button(g,"G • Riwayat",206);else if(app==10){center(g,"Klik • Tambah/hapus",195,dim);center(g,"G • Pesan kontak",208,dim);}else center(g,"Bagikan POV game",207,dim);
    }
    case 11->{picture(g,review,42);String[] options={"Simpan galeri","Posting foto","Kirim ke kontak","Ambil ulang","Jadikan avatar"};for(int i=0;i<5;i++){box(g,10,112+24*i,120,20,i==idx?colors[accent]:0xff303950);center(g,options[i],118+24*i,white);}}
    case 3->{
     smallHint(g,(selfie?"Depan":"Belakang")+" • "+flipHint(),43,white);
     box(g,26,193,88,21,0xdc101622);
     center(g,"Ambil foto",200,white);
     smallHint(g,(extra==null?"G":extra.getBoundKeyLocalizedText().getString())+" • Galeri",224,white);
    }
    case 4->{if(n>0){picture(g,photos.get(idx),60);center(g,photoDate(idx),132,dim);button(g,"Buat postingan",156);center(g,"G • Kirim pribadi",193,dim);}else center(g,"Galeri kosong",102,dim);}
    case 5,9->{
     var entries=app==5?feed:inbox;
     if(n==0)center(g,app==5?"Belum ada kiriman":"Belum ada aktivitas",110,dim);
     else{
      Wire w=entries.get(idx);
      boolean invite=w.op().equals("ginvite"),loc=w.op().equals("location");
      label(g,(w.op().equals("sent")?"Ke ":invite?"Undangan grup • ":"@")+w.peer(),10,44,white);
      boolean pic=w.data().length>0;
      if(pic)picture(g,w.data(),58);
      if(loc){
       box(g,10,58,120,68,0xff263a55);center(g,"PIN LOKASI",70,0xff75d7c4);center(g,w.text(),93,white);center(g,"Buka Peta • Klik",115,dim);
      }else if(!invite)para(g,w.text(),pic?132:60,pic?5:10);
      else {center(g,"Kamu diundang oleh",78,dim);center(g,w.text(),95,white);center(g,"Klik untuk bergabung",116,white);}
      if(app==5){
       String pid=w.aux().split(":",3)[0];
       label(g,"♥ "+likes.getOrDefault(pid,0)+"  •  G • Komentar",10,177,liked.getOrDefault(pid,false)?0xffff718c:dim);
       var cs=comments.getOrDefault(pid,List.of());if(!cs.isEmpty())label(g,mc.textRenderer.trimToWidth(cs.getLast(),118),10,190,dim);
       if(w.peer().equalsIgnoreCase(myName))center(g,"Delete • Hapus",214,dim);else center(g,"Klik • Suka",214,dim);
      }else if(pic)center(g,"G • Simpan",212,dim);
      else if(invite)center(g,"Klik • Terima",212,dim);
      else if(loc)center(g,"Klik • Buka Peta",212,dim);
      else button(g,"Balas pribadi",196);
     }
    }
    case 6->{
     for(int i=0;i<4;i++){if(idx==i)box(g,8,56+i*32,124,26,white);box(g,10,58+i*32,120,22,colors[i]);center(g,new String[]{"Rose","Laguna","Iris","Ocean"}[i],65+i*32,white);}
     center(g,"Klik untuk pilih",209,dim);
    }
    case 7->{
     if(fullCall){
      center(g,mc.textRenderer.trimToWidth(partner,120),25,white);
      center(g,"VIDEO CALL • "+callTimer(),38,0xff75d7c4);
      var rs=Media.pixelSize(remote);
      if(rs!=null)smallHint(g,"RX "+rs.height()+"p / "+displayFps+" FPS",49,white);
      smallHint(g,String.format(java.util.Locale.ROOT,"%.1f Mbps • %s",displayKbps/1000.0,serverPing()),59,white);
      smallHint(g,"TX "+stream.label(),109,white);
      if(preview!=null){
       box(g,83,67,50,36,0xd90b111b);localPicture(g,preview,86,70,44,25);
       label(g,"YOU",87,96,white);
      }
      box(g,10,166,120,19,0xb50b111b);
      center(g,voiceReady()?"Mic: SVC (V)":"Suara nonaktif",172,white);
      smallHint(g,flipHint()+" • G Kualitas",190,white);
      box(g,10,202,120,19,0xffbd3652);center(g,"Delete • Akhiri",208,white);
      smallHint(g,"Z • Sembunyi",227,white);
     }else{
      center(g,mc.textRenderer.trimToWidth(partner,120),42,white);
      picture(g,remote,56);
      String callState=status.equals("ring")?"Panggilan masuk":"Menghubungkan video";
      center(g,callState,138,status.equals("ring")?0xffffb36b:0xff75d7c4);
      button(g,status.equals("ring")?"Terima video":"Menunggu jawaban",151);
      smallHint(g,"Delete • Akhiri",193,dim);smallHint(g,"Z • Sembunyi",207,dim);
     }
    }
    case 8->{
     if(attachment!=null){picture(g,attachment,42);center(g,"Tab • Ganti tujuan",116,dim);}
     box(g,9,131,122,60,0xff303950);para(g,draft+"_",136,5);
     String recipient=peer.isBlank()?"Pilih kontak":isGroup(peer)?"Kirim ke grup "+peer:"Ke "+peer;
     button(g,attachment!=null&&sel>0&&!isGroup(peer)?new String[]{"","Publik","Kontak saja","Hanya "+peer}[sel]:recipient,197);
     if(attachment!=null)center(g,"Scroll • Privasi/DM",220,dim);
     if(typingUntil>now())center(g,typingName+" sedang mengetik...",119,0xff75d7c4);
    }
    case 12->{
     var rows=new ArrayList<String>();rows.addAll(groupNames());rows.addAll(invites);
     if(rows.isEmpty())center(g,"Belum ada grup",92,dim);
     int start=Math.max(0,idx-4);
     for(int i=start;i<Math.min(start+6,rows.size());i++){
      String row=rows.get(i);boolean inviteRow=i>=groups.size();int y=48+(i-start)*23;
      box(g,9,y,122,21,i==idx?colors[accent]:0xff303c53);
      label(g,mc.textRenderer.trimToWidth((inviteRow?"✉ ":"# ")+row,98),14,y+6,white);
      if(!inviteRow)label(g,groupCounts.getOrDefault(row,0)+"",111,y+6,dim);
     }
     center(g,"Klik • Buka chat",196,dim);center(g,"G • Buat/undang",209,dim);center(g,"Delete • Keluar",222,dim);
    }
    case 13->{
     box(g,10,45,120,111,0xff18344d);
     for(int x=20;x<120;x+=20)g.fill(x,45,x+1,156,0x554f87a5);
     for(int y=55;y<156;y+=20)g.fill(10,y,130,y+1,0x554f87a5);
     int px=70,py=100;g.fill(px-3,py-3,px+4,py+4,0xff68e0c8);g.fill(px-1,py-8,px+2,py+10,0xff68e0c8);g.fill(px-8,py-1,px+10,py+2,0xff68e0c8);
     var ns=names();if(!ns.isEmpty()){
      String target=ns.get(Math.min(idx,ns.size()-1));String raw=locations.getOrDefault(target,"");String[] q=raw.split(",");
      int tx=70,ty=100;if(q.length>=3){tx=30+Math.floorMod(parseInt(q[0],0),80);ty=60+Math.floorMod(parseInt(q[2],0),75);}
      g.fill(tx-3,ty-3,tx+4,ty+4,0xffffbd66);label(g,"•",tx-2,ty-8,0xffffbd66);
      label(g,mc.textRenderer.trimToWidth(target,72),14,166,white);label(g,raw.isBlank()?"Belum ada lokasi":"XYZ "+raw,14,178,dim);
     }else center(g,"Simpan kontak dahulu",178,dim);
     button(g,ns.isEmpty()?"Tidak ada target":"Bagikan posisiku",198);
    }
    case 14->{
     String[] settings={"Warna UI: "+new String[]{"Rose","Laguna","Iris","Ocean"}[accent],"Volume dering: "+speakerVolume+"%","Mikrofon: Simple Voice Chat","Video: "+stream.label(),"Blokir: "+blockedNames.size()+" pemain"};
     for(int i=0;i<settings.length;i++){box(g,9,45+i*27,122,24,i==idx?colors[accent]:0xff303950);label(g,mc.textRenderer.trimToWidth(settings[i],112),14,52+i*27,white);}
     center(g,"Klik • Ubah   G • Volume",190,dim);center(g,"Profil: klik avatar setelah foto",207,dim);
    }
    case 17->{
     for(int i=0;i<Media.MENU.length;i++){
      int mode=Media.MENU[i],y=44+i*19;
      box(g,9,y,122,17,idx==i?colors[accent]:0xff303950);
      label(g,Media.modeLabel(mode),14,y+4,white);
      if(mode==stream.mode)label(g,"Aktif",98,y+4,white);
     }
     smallHint(g,"Klik • Pilih  /  Kanan • Kembali",222,dim);
    }
    case 15->{
     if(editorMode==2)center(g,"Grup: "+activeGroup,48,white);else center(g,"Nama grup baru",48,white);
     box(g,9,69,122,48,0xff303950);para(g,draft+"_",76,4);
     center(g,editorMode==2?"Ketik nama pemain":"Ketik nama grup",130,dim);button(g,"Simpan",151);
    }
    case 16->{
     center(g,"Tulis komentar",48,white);box(g,9,64,122,82,0xff303950);para(g,draft+"_",71,7);button(g,"Kirim komentar",158);center(g,"Esc • Batal",190,dim);
    }
   }
  }
  if(now()<until){int noticeY=fullCall?140:fullCamera?165:218;box(g,5,noticeY,130,20,0xff111421);center(g,mc.textRenderer.trimToWidth(notice,122),noticeY+6,white);}
  box(g,48,241,44,5,0xff8491a5);m.popMatrix();
  String hint=app==8?"Enter • Kirim   Tab • Kontak   Esc • Kembali":"Z • Tutup    Scroll • Pilih    Klik kiri • Buka    Klik kanan • Kembali";
  if(app==3||app==7){
   hint=app==3?flipHint()+"  •  Klik • Foto  •  Z • Tutup":flipHint()+"  •  Delete • Akhiri  •  Z • Sembunyi";
  }
  m.pushMatrix();m.translate(width/2f,5);m.scale(.72f,.72f);
  g.drawCenteredTextWithShadow(mc.textRenderer,Text.literal(hint),0,0,dim);m.popMatrix();
 }
}
