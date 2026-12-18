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
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.texture.*;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class Phone implements ClientModInitializer {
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
 final String[] apps={"Pesan","Panggil","Kamera","Galeri","Feed","Tema"};
 final int[] colors={0xffed4266,0xff16b6ab,0xff9474f7,0xff398ced};
 final int white=0xfff7f7ff,dim=0xffb3bfd7;
 long now(){return System.currentTimeMillis();}
 boolean visible(){return mc.currentScreen instanceof Panel||walking&&mc.currentScreen==null;}
 public void onInitializeClient(){
  key=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.crphone.toggle",90,KeyBinding.Category.create(Identifier.of("crphone","phone"))));
  ClientPlayNetworking.registerGlobalReceiver(Wire.ID,(w,c)->receive(w));
  ClientPlayConnectionEvents.JOIN.register((handler,sender,client)->{reset();send(new Wire("sync",""));});
  ClientPlayConnectionEvents.DISCONNECT.register((handler,client)->reset());
  ClientTickEvents.END_CLIENT_TICK.register(c->{
   if(c.player==null)return;
   if(walking&&c.currentScreen!=null){walking=false;hang();}
   while(key.wasPressed()&&c.currentScreen==null){
    if(!walking){opened=now();go(status.isEmpty()?0:7);}
    walking=false;c.setScreen(new Panel());
   }
  });
  HudElementRegistry.addLast(Identifier.of("crphone","hud"),(g,t)->{
   if(visible()&&mc.world!=null){
    if(app==3||audio!=null)capture();
    if(walking)draw(g,g.getScaledWindowWidth(),g.getScaledWindowHeight());
   }
  });
 }
 void reset(){
  session++;stop();walking=false;feed.clear();photos.clear();inbox.clear();peer=draft=notice="";attachment=preview=shown=null;capturing=snap=false;go(0);
  if(texture!=null){mc.getTextureManager().destroyTexture(textureId);texture=null;}
 }
 void notifyUser(String s){
  notice=s;until=now()+2600;
  if(mc.player!=null)mc.player.sendMessage(Text.literal("CrPhone • "+s),true);
 }
 void send(Wire w){
  if(mc.getNetworkHandler()!=null&&ClientPlayNetworking.canSend(Wire.ID))ClientPlayNetworking.send(w);
  else if(!w.op().equals("sync"))notifyUser("Server tanpa CrPhone");
 }
 static <T> void add(List<T> list,T v,int max){list.addFirst(v);if(list.size()>max)list.removeLast();}
 void receive(Wire w){
  switch(w.op()){
   case "post"->add(feed,w,16);
   case "photo","text","sent"->{
    add(inbox,w,64);
    if(!w.op().equals("sent"))notifyUser("Pesan "+w.peer());
    else notifyUser("Terkirim");
   }
   case "offline"->notifyUser("Tidak tersedia");
   case "busy"->notifyUser("Sedang sibuk");
   case "slow"->notifyUser("Coba lagi nanti");
   case "ring","wait","live"->{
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
 void stop(){if(audio!=null)audio.stop();audio=null;partner=status="";remote=null;}
 void hang(){if(!status.isEmpty())send(new Wire("end",partner));stop();}
 void go(int page){app=page;idx=sel=0;draft="";if(page!=8)attachment=null;}
 void capture(){
  if(capturing||now()<next)return;
  next=now()+225;capturing=true;
  int token=session;Sound call=audio;
  ScreenshotRecorder.takeScreenshot(mc.getFramebuffer(),image->{
   try(image){
    byte[] b=new byte[28800];int k=0;
    int sw=image.getWidth(),sh=image.getHeight();
    int w=Math.min(sw,sh*16/9),h=Math.min(sh,sw*9/16);
    for(int y=0;y<90;y++)for(int x=0;x<160;x++){
     int c=image.getColorArgb((sw-w)/2+x*w/160,(sh-h)/2+y*h/90);
     int rgb=((c>>8)&0xf800)|((c>>5)&0x7e0)|((c>>3)&31);
     b[k++]=(byte)(rgb>>8);b[k++]=(byte)rgb;
    }
    mc.execute(()->{
     if(token!=session)return;
     capturing=false;
     if(!visible())return;
     if(call!=null&&call==audio)send(new Wire("frame",partner,"",b));
     if(app==3){preview=b;if(snap){snap=false;add(photos,b,32);notifyUser("Foto tersimpan");}}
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
    img.setColorArgb(i,j,0xff000000|((c&0xf800)<<8)|((c&0x7e0)<<5)|((c&31)<<3));
   }
   texture.upload();shown=b;
  }
  g.drawTexture(RenderPipelines.GUI_TEXTURED,textureId,10,y,0,0,120,68,160,90,160,90);
 }
 List<String> names(){
  if(mc.getNetworkHandler()==null||mc.player==null)return List.of();
  return mc.getNetworkHandler().getPlayerList().stream().map(e->e.getProfile().name()).filter(n->!n.equals(mc.player.getGameProfile().name())).sorted().toList();
 }
 int count(){return switch(app){
  case 0->6;case 1,2->names().size();case 4->photos.size();case 5->feed.size();case 9->inbox.size();case 6->colors.length;default->1;
 };}
 void scroll(int step){
  if(app==8){sel=Math.floorMod(sel+step,2);return;}
  idx=Math.floorMod(idx+step,Math.max(1,count()));
 }
 void back(){
  if(app==7){hang();go(0);}
  else if(app==0)mc.setScreen(null);
  else if(app==8&&attachment!=null)go(4);
  else go(0);
 }
 void action(){
  if(count()==0){notifyUser("Belum ada data");return;}
  idx=Math.min(idx,count()-1);
  switch(app){
   case 0->go(idx+1);
   case 1,2->{peer=names().get(idx);if(app==2)send(new Wire("dial",peer));else go(8);}
   case 3->snap=true;
   case 4->{byte[] b=photos.get(idx);go(8);attachment=b;peer="";sel=1;}
   case 5->{var post=feed.get(idx);peer=post.peer();go(8);}
   case 6->{accent=idx;go(0);}
   case 7->{
    if(status.equals("ring"))send(new Wire("accept",partner));
    else if(audio!=null){
     Sound a=audio;a.toggle(b->mc.execute(()->{if(audio==a&&a.mic&&visible())send(new Wire("pcm",partner,"",b));}));
    }else back();
   }
   case 8->{
    if(attachment!=null&&sel==1)send(new Wire("post","",draft,attachment));
    else if(!peer.isBlank()&&(attachment!=null||!draft.isBlank()))send(new Wire(attachment==null?"text":"photo",peer,draft,attachment==null?new byte[0]:attachment));
    else {notifyUser("Pilih penerima");return;}
    go(0);
   }
   case 9->{peer=inbox.get(idx).peer();go(8);}
  }
 }
 void special(){
  if(app==1)go(9);
  else if(app==3)go(4);
  else if(app==4&&count()>0){var players=names();if(players.isEmpty()){notifyUser("Tidak ada pemain");return;}byte[] b=photos.get(idx);go(8);attachment=b;peer=players.getFirst();}
  else if(app==8&&attachment!=null){var n=names();if(!n.isEmpty()){peer=n.get((n.indexOf(peer)+1)%n.size());sel=0;}}
  else if(app==9&&!inbox.isEmpty()&&inbox.get(idx).data().length>0){add(photos,inbox.get(idx).data(),32);notifyUser("Foto disimpan");}
  else big=!big;
 }
 final class Panel extends Screen{
  Panel(){super(Text.literal("CrPhone"));}
  public boolean shouldPause(){return false;}
  public void renderBackground(DrawContext g,int x,int y,float delta){}
  public void render(DrawContext g,int x,int y,float delta){draw(g,width,height);}
  public void removed(){if(!walking)hang();}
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
  int[] cs={0xff209c84,0xff5279e2,0xff69728a,0xffdf5768,0xff9955e4,0xffc67831};
  if(i==idx)box(g,x-2,y-2,32,32,white);
  box(g,x,y,28,28,cs[i]);
  int c=cs[i];
  switch(i){
   case 0->{box(g,x+5,y+6,18,13,white);g.fill(x+7,y+17,x+11,y+22,white);g.fill(x+8,y+11,x+20,y+13,c);}
   case 1->{box(g,x+5,y+8,13,12,white);g.fill(x+19,y+10,x+23,y+18,white);}
   case 2->{box(g,x+4,y+8,20,13,white);g.fill(x+10,y+6,x+17,y+9,white);box(g,x+10,y+10,9,9,c);}
   case 3->{box(g,x+5,y+6,18,16,white);g.fill(x+7,y+8,x+21,y+20,c);for(int j=0;j<11;j++)g.fill(x+8+j,y+14+Math.abs(5-j),x+9+j,y+20,white);}
   case 4->{for(int j=0;j<3;j++)g.fill(x+6,y+7+6*j,x+22-3*j,y+10+6*j,white);}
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
   for(int i=0;i<6;i++)icon(g,i,14+42*(i%3),127+51*(i/3));
   center(g,"CrPhone  /  Xiero",226,dim);
  }else{
   String title=app<=6?apps[app-1]:app==7?"Video call":app==8?"Kirim":"Riwayat";
   label(g,"<  "+title,9,26,white);
   if(n>1)label(g,(idx+1)+"/"+n,98,26,dim);
   switch(app){
    case 1,2->{
     var players=names();if(n==0)center(g,"Pemain lain offline",92,dim);
     int start=Math.max(0,idx-4);
     for(int i=start;i<Math.min(start+6,n);i++){
      int y=48+(i-start)*23;box(g,9,y,122,21,i==idx?colors[accent]:0xff303c53);label(g,players.get(i),14,y+6,white);
     }
     if(app==1)button(g,"Tab • Riwayat",206);else center(g,"Bagikan POV game",207,dim);
    }
    case 3->{picture(g,preview,64);center(g,"FOTO    1x",151,white);button(g,"Ambil foto",172);center(g,"Tab • Galeri",208,dim);}
    case 4->{if(n>0){picture(g,photos.get(idx),60);button(g,"Buat postingan",156);center(g,"Tab • Kirim pribadi",193,dim);}else center(g,"Galeri kosong",102,dim);}
    case 5,9->{
     var entries=app==5?feed:inbox;
     if(n==0)center(g,"Belum ada kiriman",110,dim);
     else{
      Wire w=entries.get(idx);label(g,(w.op().equals("sent")?"Ke ":"@")+w.peer(),10,44,white);
      boolean pic=w.data().length>0;
      if(pic)picture(g,w.data(),58);
      para(g,w.text(),pic?132:60,pic?6:12);button(g,"Balas pribadi",196);
      if(pic&&app==9)center(g,"Tab • Simpan",220,dim);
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
     center(g,"Klik kanan • Tutup",203,dim);
    }
    case 8->{
     if(attachment!=null){picture(g,attachment,42);center(g,"Tab • Ganti tujuan",116,dim);}
     box(g,9,131,122,60,0xff303950);para(g,draft+"_",136,5);
     button(g,attachment!=null&&sel==1?"Posting publik":"Ke "+peer,197);
     if(attachment!=null)center(g,"Scroll • Publik/DM",220,dim);
    }
   }
  }
  if(now()<until){box(g,5,218,130,20,0xff111421);center(g,mc.textRenderer.trimToWidth(notice,122),224,white);}
  box(g,48,241,44,5,0xff8491a5);m.popMatrix();
  String hint=walking?key.getBoundKeyLocalizedText().getString()+" • Kontrol":app==3||audio!=null?"Spasi • Jalan    Kanan • Kembali":"Scroll • Pilih    Kiri • Buka    Kanan • Kembali    Tengah • Zoom";
  g.drawCenteredTextWithShadow(mc.textRenderer,Text.literal(hint),width/2,5,white);
 }
}
