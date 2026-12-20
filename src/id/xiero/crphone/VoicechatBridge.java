package id.xiero.crphone;

import de.maxhenkel.voicechat.api.VoicechatApi;
import de.maxhenkel.voicechat.api.VoicechatClientApi;
import de.maxhenkel.voicechat.api.VoicechatConnection;
import de.maxhenkel.voicechat.api.VoicechatPlugin;
import de.maxhenkel.voicechat.api.VoicechatServerApi;
import de.maxhenkel.voicechat.api.events.ClientVoicechatConnectionEvent;
import de.maxhenkel.voicechat.api.events.EventRegistration;
import de.maxhenkel.voicechat.api.events.MicrophonePacketEvent;
import de.maxhenkel.voicechat.api.packets.MicrophonePacket;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Optional Simple Voice Chat integration. The service is only loaded when the
 * voicechat mod is installed; CrPhone keeps its own audio fallback otherwise.
 */
public final class VoicechatBridge implements VoicechatPlugin {
 static final UUID CHANNEL=UUID.nameUUIDFromBytes("crphone:video-call".getBytes(StandardCharsets.UTF_8));
 static final Map<UUID,Long> sequences=new ConcurrentHashMap<>();
 VoicechatServerApi server;
 VoicechatClientApi client;

 @Override public String getPluginId(){return "crphone";}

 @Override public void initialize(VoicechatApi api){
  if(api instanceof VoicechatServerApi s)server=s;
  if(api instanceof VoicechatClientApi c)client=c;
 }

 @Override public void registerEvents(EventRegistration registration){
  if(server!=null)registration.registerEvent(MicrophonePacketEvent.class,this::microphone,1000);
  if(client!=null)registration.registerEvent(ClientVoicechatConnectionEvent.class,e->VoicechatStatus.connected=e.isConnected());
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
   UUID targetId=CrPhone.playerId(targetName);
   if(targetId==null||targetId.equals(senderId))return;
   VoicechatConnection target=server.getConnectionOf(targetId);
   if(target==null||!target.isInstalled())return;
   MicrophonePacket microphone=event.getPacket();
   byte[] opus=microphone.getOpusEncodedData();
   if(opus==null||opus.length==0)return;
   long sequence=sequences.merge(senderId,1L,Long::sum)-1L;
   var packet=server.createPacket().staticSoundPacketBuilder();
   packet.channelId(CHANNEL);
   packet.sender(senderId);
   packet.opusEncodedData(opus);
   packet.sequenceNumber(sequence);
   server.sendStaticSoundPacketTo(target,packet.build());
   // Keep this call private: the regular proximity/group route must not duplicate it.
   microphone.setOpusEncodedData(new byte[0]);
  }catch(Exception ignored){
   // Simple Voice Chat is optional; a bridge failure must not break normal voice chat.
  }
 }
}
