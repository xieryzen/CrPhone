package id.xiero.crphone;

import de.maxhenkel.voicechat.api.VoicechatApi;
import de.maxhenkel.voicechat.api.VoicechatConnection;
import de.maxhenkel.voicechat.api.VoicechatPlugin;
import de.maxhenkel.voicechat.api.VoicechatServerApi;
import de.maxhenkel.voicechat.api.events.ClientVoicechatConnectionEvent;
import de.maxhenkel.voicechat.api.events.EventRegistration;
import de.maxhenkel.voicechat.api.events.MicrophonePacketEvent;
import de.maxhenkel.voicechat.api.packets.MicrophonePacket;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

/**
 * Optional Simple Voice Chat integration. The Fabric entrypoint is only loaded when the
 * voicechat mod is installed. No independent microphone transport exists.
 */
public final class VoicechatBridge implements VoicechatPlugin {
 volatile long lastWarning;
 VoicechatServerApi server;

 @Override public String getPluginId(){return "crphone";}

 @Override public void initialize(VoicechatApi api){
  if(api instanceof VoicechatServerApi s)server=s;
 }

 @Override public void registerEvents(EventRegistration registration){
  if(server!=null)registration.registerEvent(MicrophonePacketEvent.class,this::microphone,1000);
  // SVC initializes plugins with its server API even on the client.
  registration.registerEvent(ClientVoicechatConnectionEvent.class,e->VoicechatStatus.connected=e.isConnected());
 }

 void microphone(MicrophonePacketEvent event){
  if(server==null)return;
  try{
   VoicechatConnection sender=event.getSenderConnection();
   if(sender==null||!sender.isInstalled())return;
   UUID senderId=sender.getPlayer().getUuid();
   Hub hub=CrPhone.currentHub();
   String senderName=CrPhone.playerName(senderId);
   if(hub==null||senderName==null)return;
   String targetName=hub.callPeer(senderName);
   if(targetName==null)return;
   // Suppress proximity/group transmission while a private call is active, even if the peer loses UDP.
   if(!event.cancel())return;
   if(!sender.isConnected()||sender.isDisabled())return;
   UUID targetId=CrPhone.playerId(targetName);
   if(targetId==null||targetId.equals(senderId))return;
   VoicechatConnection target=server.getConnectionOf(targetId);
   if(target==null||!target.isInstalled()||!target.isConnected()||target.isDisabled())return;
   MicrophonePacket microphone=event.getPacket();
   byte[] opus=microphone.getOpusEncodedData();
   if(opus==null||opus.length==0)return;
   // Convert the original incoming packet: SVC retains sender and sequence.
   // This method exists in every 2.6 API; createPacket was added in 2.6.20.
   UUID channel=UUID.nameUUIDFromBytes(("crphone:call:"+senderId+":"+targetId).getBytes(StandardCharsets.UTF_8));
   var packet=microphone.staticSoundPacketBuilder();
   packet.channelId(channel);
   packet.opusEncodedData(opus);
   server.sendStaticSoundPacketTo(target,packet.build());
  }catch(RuntimeException|LinkageError failure){
   // Fail closed on API errors; never activate an independent mic path.
   long now=System.currentTimeMillis();
   if(now-lastWarning>30000){lastWarning=now;System.err.println("[CrPhone] Simple Voice Chat routing failed: "+failure);}
  }
 }
}
