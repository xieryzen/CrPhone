package id.xiero.crphone;
import java.util.*;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.*;
import net.fabricmc.fabric.api.event.lifecycle.v1.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import static net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.*;

public class CrPhone implements ModInitializer {
 final Calls calls=new Calls();
 final Deque<Wire> feed=new ArrayDeque<>();
 final Map<String,Long> cooldown=new HashMap<>();
 static String name(ServerPlayerEntity p){return p.getGameProfile().name();}
 static void deliver(ServerPlayerEntity p,Wire w){if(p!=null&&canSend(p,Wire.ID))send(p,w);}
 void finish(MinecraftServer s,String from){
  String other=calls.end(from);if(other==null)return;
  deliver(s.getPlayerManager().getPlayer(other),new Wire("end",from));
  deliver(s.getPlayerManager().getPlayer(from),new Wire("end",other));
 }
 public void onInitialize(){
  Updates.start();
  PayloadTypeRegistry.playC2S().register(Wire.ID,Wire.CODEC);
  PayloadTypeRegistry.playS2C().register(Wire.ID,Wire.CODEC);
  registerGlobalReceiver(Wire.ID,(w,c)->receive(c.server(),c.player(),w));
  ServerPlayConnectionEvents.DISCONNECT.register((h,s)->{
   String n=name(h.player);finish(s,n); cooldown.keySet().removeIf(k->k.startsWith(n+"/"));
  });
  ServerTickEvents.END_SERVER_TICK.register(s->{
   if(s.getTicks()%20==0)for(var l:new HashSet<>(calls.links.values()))
    if(!l.live()&&System.currentTimeMillis()>=l.deadline())finish(s,l.caller());
  });
  ServerLifecycleEvents.SERVER_STOPPED.register(s->{feed.clear();calls.links.clear();cooldown.clear();});
 }
 void receive(MinecraftServer s,ServerPlayerEntity p,Wire w){
  var pm=s.getPlayerManager(); String from=name(p),op=w.op();long now=System.currentTimeMillis();
  int size=w.data().length;
  int required=switch(op){
   case "photo","post","frame"->28800;case "pcm"->1600;
   case "sync","text","dial","accept","end"->0;default->-1;
  };
  if(size!=required)return;
  String key=from+"/"+op;
  long delay=switch(op){case "pcm"->25;case "frame"->120;case "post","dial","sync"->2000;case "end","accept"->0;default->250;};
  if(now<cooldown.getOrDefault(key,0L)){if(delay>=250)deliver(p,new Wire("slow",""));return;}
  cooldown.put(key,now+delay);
  String msg=w.text().replaceAll("[\\p{Cntrl}§]","").strip();
  if(op.equals("sync")){for(var entry:feed)deliver(p,entry);return;}
  if(op.equals("post")){
   var item=new Wire("post",from,msg,w.data());feed.addLast(item);if(feed.size()>16)feed.removeFirst();
   for(var target:pm.getPlayerList())deliver(target,item);return;
  }
  if(op.equals("end")){finish(s,from);return;}
  var target=pm.getPlayer(w.peer());
  if(target==null||target==p||!canSend(target,Wire.ID)){deliver(p,new Wire("offline",""));return;}
  String to=name(target);
  switch(op){
   case "dial"->{
    if(!calls.dial(from,to,now)){deliver(p,new Wire("busy",to));return;}
    deliver(target,new Wire("ring",from));deliver(p,new Wire("wait",to));
   }
   case "accept"->{
    if(calls.accept(from,to,now)){deliver(target,new Wire("live",from));deliver(p,new Wire("live",to));}
   }
   case "frame","pcm"->{if(calls.allowed(from,to))deliver(target,new Wire(op,from,"",w.data()));}
   case "photo","text"->{
    if(op.equals("text")&&msg.isBlank())return;
    deliver(target,new Wire(op,from,msg,w.data()));deliver(p,new Wire("sent",to,msg,w.data()));
   }
  }
 }
}
