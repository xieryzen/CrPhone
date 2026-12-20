package id.xiero.crphone;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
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
 static Phone INSTANCE;
 final Map<String,String> directory=new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
 Relay relay;
 String myName="",transport="";
 Path gallery;
 Perspective previousPerspective;
 boolean selfie,cameraMode,hydrating; byte[] review;
 KeyBinding extra,flip,delete;
 final MinecraftClient mc=MinecraftClient.getInstance();
 final List<Wire> feed=new ArrayList<>(),inbox=new ArrayList<>();
 final List<byte[]> photos=new ArrayList<>();
 final Identifier textureId=Identifier.of("crphone","display");
 NativeImageBackedTexture texture;
 byte[] shown,preview,remote,attachment;
 String peer="",partner="",draft="",status="",notice="";
 int app,idx,sel,accent,session;
 long next,until,opened;
 boolean big,walking,capturing,snap;
 Sound audio;
 KeyBinding key;
 final String[] apps={"Pesan","Panggil","Kamera","Galeri","Feed","Tema","Kontak"};
 final int[] colors={0xffed4266,0xff16b6ab,0xff9474f7,0xff398ced};
 final int white=0xfff7f7ff,dim=0xffb3bfd7;
 long now(){return System.currentTimeMillis();}
 boolean visible(){return walking&&mc.currentScreen==null||mc.currentScreen instanceof Panel;}
 boolean controls(){return walking&&mc.player!=null&&mc.currentScreen==null;}
 void open(){
  walking=true;opened=now();go(status.isEmpty()?0:7);
 }
 void closePhone(){hang();restoreCamera();walking=false;if(mc.currentScreen instanceof Panel)mc.setScreen(null);}
 void restoreCamera(){if(previousPerspective!=null){mc.options.setPerspective(previousPerspective);previousPerspective=null;}cameraMode=false;selfie=false;}
 void camera(boolean active){
  if(active&&!cameraMode){previousPerspective=mc.options.getPerspective();cameraMode=true;selfie=false;preview=null;snap=false;mc.options.setPerspective(Perspective.FIRST_PERSON);}
  else if(!active&&cameraMode)restoreCamera();
 }
 void flipCamera(){if(!cameraMode)return;selfie=!selfie;mc.options.setPerspective(selfie?Perspective.THIRD_PERSON_FRONT:Perspective.FIRST_PERSON);preview=null;next=now()+350;}
 void savePhotos(){if(gallery!=null)try{LocalPhotos.write(gallery,photos);}catch(Exception e){notifyUser("Galeri gagal disimpan");}}
 void join(){
  reset();myName=mc.player==null?"":mc.player.getGameProfile().name();
  try{
   Path dir=FabricLoader.getInstance().getConfigDir().resolve("crphone");
   if(mc.player!=null){gallery=dir.resolve("gallery-"+mc.player.getUuid()+".bin");photos.addAll(LocalPhotos.read(gallery));}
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
  INSTANCE=this;
  var category=KeyBinding.Category.create(Identifier.of("crphone","phone"));
  key=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.crphone.toggle",90,category));
  extra=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.crphone.extra",71,category));
  flip=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.crphone.flip",82,category));
  delete=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.crphone.delete",261,category));
  ClientPlayNetworking.registerGlobalReceiver(Wire.ID,(w,c)->receive(w));
  ClientPlayConnectionEvents.JOIN.register((handler,sender,client)->client.execute(this::join));
  ClientPlayConnectionEvents.DISCONNECT.register((handler,client)->reset());
  ClientTickEvents.END_CLIENT_TICK.register(c->{
   if(c.player==null)return;
   if(walking&&c.currentScreen!=null&&!(c.currentScreen instanceof Panel)){closePhone();}
   while(key.wasPressed()&&c.currentScreen==null){if(walking)closePhone();else open();}
   if(controls()){
    while(extra.wasPressed())special();
    while(flip.wasPressed())flipCamera();
    while(delete.wasPressed())deletePost();
   }else {while(extra.wasPressed()){}while(flip.wasPressed()){}while(delete.wasPressed()){}}
   camera(visible()&&(app==3||audio!=null));
   if(cameraMode)mc.options.setPerspective(selfie?Perspective.THIRD_PERSON_FRONT:Perspective.FIRST_PERSON);
  });
   WorldRenderEvents.END_MAIN.register(context->{if(visible()&&mc.world!=null&&(app==3||audio!=null))capture();});
  HudElementRegistry.addLast(Identifier.of("crphone","hud"),(g,t)->{
   if(controls()&&mc.world!=null)draw(g,g.getScaledWindowWidth(),g.getScaledWindowHeight());
  });
 }
 void reset(){
  session++;hydrating=false;if(relay!=null)relay.close();relay=null;transport="";directory.clear();restoreCamera();stop();walking=false;gallery=null;feed.clear();photos.clear();inbox.clear();peer=draft=notice="";attachment=preview=shown=review=null;capturing=snap=false;go(0);
  if(texture!=null){mc.getTextureManager().destroyTexture(textureId);texture=null;}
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
   case "feedclear"->feed.clear();
   case "histclear"->{inbox.clear();hydrating=true;}
   case "histdone"->hydrating=false;
   case "post"->{feed.removeIf(p->p.aux().equals(w.aux()));add(feed,w,64);}
   case "blocked"->notifyUser("Kedua pemain harus simpan kontak");
   case "photo","text","sent"->{
    inbox.removeIf(p->p.aux().equals(w.aux()));add(inbox,w,64);
    if(!hydrating){if(!w.op().equals("sent"))notifyUser("Pesan "+w.peer());else notifyUser("Terkirim");}
   }
   case "offline"->notifyUser("Tidak tersedia");
   case "busy"->notifyUser("Sedang sibuk");
   case "slow"->notifyUser("Coba lagi nanti");
   case "ring","wait","live"->{
    if(w.op().equals("ring")&&mc.currentScreen instanceof Panel){send(new Wire("end",w.peer()));notifyUser("Panggilan saat mengetik ditolak");return;}
    partner=w.peer();status=w.op();go(7);
    if(status.equals("ring"))notifyUser("Panggilan "+partner+" • "+key.getBoundKeyLocalizedText().getString());
    if(status.equals("live")){
     if(!visible()){hang();return;}
     audio=new Sound(s->mc.execute(()->notifyUser(s)));
    }
   }
   case "frame"->{if(audio!=null&&partner.equals(w.peer()))remote=w.data();}
   case "pcm"->{if(audio!=null&&partner.equals(w.peer()))audio.queue.offer(w.data());}
   case "end"->{stop();go(0);notifyUser("Panggilan selesai");}
  }
 }
 void stop(){restoreCamera();if(audio!=null)audio.stop();audio=null;partner=status="";remote=null;}
 void hang(){if(!status.isEmpty())send(new Wire("end",partner));stop();}
 void go(int page){app=page;idx=sel=0;draft="";if(page!=8)attachment=null;}
 void capture(){
  if(capturing||now()<next||!cameraMode)return;
  next=now()+225;capturing=true;
  int token=session;Sound call=audio;boolean front=selfie;
  ScreenshotRecorder.takeScreenshot(mc.getFramebuffer(),image->{
   try(image){
    byte[] b=new byte[28800];int k=0;
    int sw=image.getWidth(),sh=image.getHeight();
    if(sw<1||sh<1)throw new IllegalStateException("Framebuffer kosong");
    int w=Math.min(sw,sh*16/9),h=Math.min(sh,sw*9/16);
    for(int y=0;y<90;y++)for(int x=0;x<160;x++){
     int c=image.getColorArgb((sw-w)/2+x*w/160,(sh-h)/2+y*h/90);
     int r=(c>>16)&0xff,g=(c>>8)&0xff,bl=c&0xff;
     int rgb=((r>>3)<<11)|((g>>2)<<5)|(bl>>3);
     b[k++]=(byte)(rgb>>8);b[k++]=(byte)rgb;
    }
    int first=((b[0]&255)<<8)|(b[1]&255);boolean same=true;
    for(int i=2;i<b.length;i+=2){if((((b[i]&255)<<8)|(b[i+1]&255))!=first){same=false;break;}}
    if(same&&first>=0xff00)throw new IllegalStateException("Framebuffer belum siap");
    mc.execute(()->{
     if(token!=session)return;
     capturing=false;
     if(!visible()||front!=selfie||!cameraMode)return;
     if(call!=null&&call==audio)send(new Wire("frame",partner,"",b));
     if(app==3){preview=b;if(snap){snap=false;review=b;go(11);}}
    });
   }catch(Exception e){mc.execute(()->{capturing=false;notifyUser("Kamera gagal");});}
  });
 }
 void picture(DrawContext g,byte[] b,int y){
  if(b==null||b.length!=28800){box(g,10,y,120,68,0xff202c40);return;}
  if(texture==null){
   texture=new NativeImageBackedTexture("CrPhone",160,90,false);
   mc.getTextureManager().registerTexture(textureId,texture);
  }
  if(b!=shown){
   var img=texture.getImage();int k=0;
   for(int j=0;j<90;j++)for(int i=0;i<160;i++){
    int c=(b[k++]&255)*256+(b[k++]&255);
    int red=(c>>11)&31,green=(c>>5)&63,blue=c&31;
    red=(red<<3)|(red>>2);green=(green<<2)|(green>>4);blue=(blue<<3)|(blue>>2);
    img.setColorArgb(i,j,0xff000000|(red<<16)|(green<<8)|blue);
   }
   texture.upload();shown=b;
  }
  g.drawTexture(RenderPipelines.GUI_TEXTURED,textureId,10,y,0,0,120,68,160,90,160,90);
 }
 List<String> names(){return directory.entrySet().stream().filter(e->e.getValue().endsWith("1")).map(Map.Entry::getKey).toList();}
 List<String> allNames(){return new ArrayList<>(directory.keySet());}
 boolean online(String n){return directory.getOrDefault(n,"00").startsWith("1");}
 boolean saved(String n){return directory.getOrDefault(n,"00").endsWith("1");}
 void compose(String recipient,byte[] photo,int target){go(8);peer=recipient;attachment=photo;sel=target;mc.setScreen(new Panel());}
 void deletePost(){if(app==5&&!feed.isEmpty()){Wire w=feed.get(Math.min(idx,feed.size()-1));if(w.peer().equalsIgnoreCase(myName))send(new Wire("delete","","",w.aux().split(":",3)[0],new byte[0]));else notifyUser("Hanya pemilik postingan");}}
 int count(){return switch(app){
  case 0->7;case 11->4;case 10->allNames().size();case 1,2->names().size();case 4->photos.size();case 5->feed.size();case 9->inbox.size();case 6->colors.length;default->1;
 };}
 void scroll(int step){
  if(app==8){sel=attachment==null?0:Math.floorMod(sel+step,4);return;}
  idx=Math.floorMod(idx+step,Math.max(1,count()));
 }
 void back(){
  if(app==7){hang();go(0);}
  else if(app==0)closePhone();
  else if(app==11){review=null;go(3);}
  else if(app==8){go(attachment!=null?4:0);mc.setScreen(null);}
  else go(0);
 }
 void action(){
  if(count()==0){notifyUser("Belum ada data");return;}
  idx=Math.min(idx,count()-1);
  switch(app){
   case 0->go(idx==6?10:idx+1);
   case 1,2->{peer=names().get(idx);if(app==2)send(new Wire("dial",peer));else compose(peer,null,0);}
   case 3->{if(preview!=null){review=preview;go(11);}else snap=true;}
   case 4->compose("",photos.get(idx),1);
   case 5->{var post=feed.get(idx);if(!post.peer().equalsIgnoreCase(myName))compose(post.peer(),null,0);else notifyUser("Delete • Hapus posting");}
   case 6->{accent=idx;go(0);}
   case 7->{
    if(status.equals("ring"))send(new Wire("accept",partner));
    else if(audio!=null){
     Sound a=audio;a.toggle(b->mc.execute(()->{if(audio==a&&a.mic&&visible())send(new Wire("pcm",partner,"",b));}));
    }else back();
   }
   case 8->{
    if(attachment!=null&&sel>0){if(sel==3&&peer.isBlank()){notifyUser("Pilih kontak dengan Tab");return;}send(new Wire("post",peer,draft,new String[]{"","public","contacts","private"}[sel],attachment));}
    else if(!peer.isBlank()&&(attachment!=null||!draft.isBlank()))send(new Wire(attachment==null?"text":"photo",peer,draft,attachment==null?new byte[0]:attachment));
    else {notifyUser("Pilih penerima");return;}
    go(0);mc.setScreen(null);
   }
   case 9->compose(inbox.get(idx).peer(),null,0);
   case 10->{String n=allNames().get(idx);send(new Wire(saved(n)?"remove":"add",n));}
   case 11->{if(review==null){go(3);return;}byte[] photo=review;review=null;switch(idx){
    case 0->{add(photos,photo,32);savePhotos();go(4);}
    case 1->compose("",photo,1);
    case 2->{if(names().isEmpty()){review=photo;notifyUser("Tambah kontak dahulu");return;}compose(names().getFirst(),photo,0);}
    case 3->go(3);
   }}
  }
 }
 void special(){
  if(app==1)go(9);
  else if(app==3)go(4);
  else if(app==4&&count()>0){var players=names();if(players.isEmpty()){notifyUser("Tidak ada kontak");return;}compose(players.getFirst(),photos.get(idx),0);}
  else if(app==8&&attachment!=null){var n=names();if(!n.isEmpty()){peer=n.get((n.indexOf(peer)+1)%n.size());}}
  else if(app==9&&!inbox.isEmpty()&&inbox.get(idx).data().length>0){add(photos,inbox.get(idx).data(),32);savePhotos();notifyUser("Foto disimpan");}
  else if(app==10&&count()>0){String n=allNames().get(idx);if(saved(n))compose(n,null,0);else notifyUser("Simpan kontak dahulu");}else big=!big;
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
   if(app==8){if(code==259&&!draft.isEmpty())draft=draft.substring(0,draft.offsetByCodePoints(draft.length(),-1));return true;}
   if(key.matchesKey(k)){mc.setScreen(null);return true;}
   if(code==32&&(app==3||audio!=null)){walking=true;mc.setScreen(null);}
   return true;
  }
  public boolean charTyped(CharInput c){
   if(app==8&&draft.length()+c.asString().length()<=90&&c.asString().codePointAt(0)>=32)draft+=c.asString();
   return true;
  }
 }
 void box(DrawContext g,int x,int y,int w,int h,int c){
  g.fill(x+2,y,x+w-2,y+h,c);g.fill(x,y+2,x+2,y+h-2,c);g.fill(x+w-2,y+2,x+w,y+h-2,c);
 }
 void label(DrawContext g,String s,int x,int y,int c){g.drawText(mc.textRenderer,s,x,y,c,false);}
 void center(DrawContext g,String s,int y,int c){label(g,s,70-mc.textRenderer.getWidth(s)/2,y,c);}
 void para(DrawContext g,String s,int y,int lines){
  for(var line:mc.textRenderer.wrapLines(Text.literal(s),118)){if(lines--<=0)break;g.drawText(mc.textRenderer,line,11,y,white,false);y+=10;}
 }
 void button(DrawContext g,String s,int y){box(g,10,y,120,19,colors[accent]);center(g,s,y+6,white);}
 void icon(DrawContext g,int i,int x,int y){
  int[] cs={0xff209c84,0xff5279e2,0xff69728a,0xffdf5768,0xff9955e4,0xffc67831,0xff3b9dd1};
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
  }
  label(g,apps[i],x+14-mc.textRenderer.getWidth(apps[i])/2,y+34,i==idx?white:dim);
 }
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
   for(int i=0;i<7;i++)icon(g,i,14+42*(i%3),100+45*(i/3));
   center(g,transport.isEmpty()?"CrPhone • offline":"CrPhone • "+transport,232,dim);
  }else{
   String title=app<=6?apps[app-1]:app==7?"Video call":app==8?"Kirim":app==10?"Kontak":app==11?"Hasil foto":"Riwayat";
   label(g,"<  "+title,9,26,white);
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
    case 11->{picture(g,review,42);String[] options={"Simpan galeri","Posting foto","Kirim ke kontak","Ambil ulang"};for(int i=0;i<4;i++){box(g,10,118+25*i,120,21,i==idx?colors[accent]:0xff303950);center(g,options[i],125+25*i,white);}}
    case 3->{picture(g,preview,64);center(g,selfie?"SELFIE • R":"KAMERA BELAKANG • R",151,white);button(g,"Ambil foto",172);center(g,"G • Galeri",208,dim);}
    case 4->{if(n>0){picture(g,photos.get(idx),60);button(g,"Buat postingan",156);center(g,"G • Kirim pribadi",193,dim);}else center(g,"Galeri kosong",102,dim);}
    case 5,9->{
     var entries=app==5?feed:inbox;
     if(n==0)center(g,"Belum ada kiriman",110,dim);
     else{
      Wire w=entries.get(idx);label(g,(w.op().equals("sent")?"Ke ":"@")+w.peer(),10,44,white);
      boolean pic=w.data().length>0;
      if(pic)picture(g,w.data(),58);
      para(g,w.text(),pic?132:60,pic?6:12);button(g,"Balas pribadi",196);
      if(pic&&app==9)center(g,"G • Simpan",220,dim);if(app==5&&w.peer().equalsIgnoreCase(myName))center(g,"Delete • Hapus",220,dim);
     }
    }
    case 6->{
     for(int i=0;i<4;i++){if(idx==i)box(g,8,56+i*32,124,26,white);box(g,10,58+i*32,120,22,colors[i]);center(g,new String[]{"Rose","Laguna","Iris","Ocean"}[i],65+i*32,white);}
     center(g,"Klik untuk pilih",209,dim);
    }
    case 7->{
     center(g,partner,47,white);picture(g,remote,63);
     center(g,audio!=null?"POV game dibagikan":status.equals("ring")?"Bagikan POV game?":"Memanggil...",141,white);
     button(g,audio!=null?(audio.mic?"Matikan mic":"Aktifkan mic"):status.equals("ring")?"Terima":"Batalkan",166);
     center(g,"R • Ganti kamera",193,dim);center(g,"Klik kanan • Tutup",208,dim);
    }
    case 8->{
     if(attachment!=null){picture(g,attachment,42);center(g,"Tab • Ganti tujuan",116,dim);}
     box(g,9,131,122,60,0xff303950);para(g,draft+"_",136,5);
     button(g,attachment!=null&&sel>0?new String[]{"","Publik","Kontak saja","Hanya "+peer}[sel]:"Ke "+peer,197);
     if(attachment!=null)center(g,"Scroll • Privasi/DM",220,dim);
    }
   }
  }
  if(now()<until){box(g,5,218,130,20,0xff111421);center(g,mc.textRenderer.trimToWidth(notice,122),224,white);}
  box(g,48,241,44,5,0xff8491a5);m.popMatrix();
  String hint=app==8?"Enter • Kirim   Tab • Kontak   Esc • Kembali":"Z • Tutup    Scroll • Pilih    Klik kiri • Buka    Klik kanan • Kembali";
  g.drawCenteredTextWithShadow(mc.textRenderer,Text.literal(hint),width/2,5,white);
 }
}
