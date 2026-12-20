package id.xiero.crphone;
import java.util.*;
import java.nio.file.*;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.*;
import net.fabricmc.fabric.api.event.lifecycle.v1.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.WorldSavePath;
import static net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.*;
public class CrPhone implements ModInitializer {
 Hub hub;
 static String name(ServerPlayerEntity p){return p.getGameProfile().name();}
 public void onInitialize(){
  Updates.start();
  PayloadTypeRegistry.playC2S().register(Wire.ID,Wire.CODEC);
  PayloadTypeRegistry.playS2C().register(Wire.ID,Wire.CODEC);
  ServerLifecycleEvents.SERVER_STARTED.register(s->{
   try{hub=new Hub(s.getSavePath(WorldSavePath.ROOT).resolve("crphone/data.bin"));}
   catch(Exception e){System.err.println("[CrPhone] Storage unavailable: "+e);}
  });
  registerGlobalReceiver(Wire.ID,(w,c)->{
   if(hub!=null)try{
    String n=name(c.player());
    if(w.op().equals("sync")&&!hub.online.containsKey(Hub.id(n)))hub.join(n,m->{if(canSend(c.player(),Wire.ID))send(c.player(),new Wire(m));});
    else hub.receive(n,w.message());
   }catch(Exception e){System.err.println("[CrPhone] Request failed: "+e);}
  });
  ServerPlayConnectionEvents.JOIN.register((h,s,sender)->{if(hub!=null)hub.register(name(h.player));});
  ServerPlayConnectionEvents.DISCONNECT.register((h,s)->{if(hub!=null)hub.leave(name(h.player));});
  ServerTickEvents.END_SERVER_TICK.register(s->{if(hub!=null&&s.getTicks()%20==0)hub.tick();});
  ServerLifecycleEvents.SERVER_STOPPED.register(s->hub=null);
 }
}
