package id.xiero.crphone;
import de.maxhenkel.voicechat.api.*;
import de.maxhenkel.voicechat.api.events.*;
import de.maxhenkel.voicechat.api.packets.MicrophonePacket;
import de.maxhenkel.voicechat.api.packets.StaticSoundPacket;
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;
import java.util.function.Consumer;

public final class VoicechatBridgeTest {
 interface Handler { Object call(Object proxy, Method method, Object[] args) throws Throwable; }
 @SuppressWarnings("unchecked")
 static <T> T proxy(Class<T> type, Handler h) {
  return (T)Proxy.newProxyInstance(type.getClassLoader(),new Class<?>[]{type},
   (p,m,a)->h.call(p,m,a==null?new Object[0]:a));
 }
 static final class Peer {
  final UUID id=UUID.randomUUID();
  boolean installed=true, connected=true, disabled=false;
  final VoicechatConnection connection=proxy(VoicechatConnection.class,(p,m,a)->switch(m.getName()){
   case "isInstalled"->installed;
   case "isConnected"->connected;
   case "isDisabled"->disabled;
   case "getPlayer"->proxy(m.getReturnType(),(p2,m2,a2)->m2.getName().equals("getUuid")?id:null);
   default->throw new AssertionError("Unexpected connection method: "+m);
  });
 }
 static final class Mic {
  boolean cancelled;
  final byte[] payload={1,2,3}; // opaque dummy packet; never decoded or played
  final Map<String,Object> fields=new HashMap<>();
  final MicrophonePacket packet=proxy(MicrophonePacket.class,(p,m,a)->{
   if(m.getName().equals("getOpusEncodedData"))return payload;
   if(m.getName().equals("staticSoundPacketBuilder"))return proxy(m.getReturnType(),(builder,bm,ba)->{
    if(bm.getName().equals("build"))return proxy(StaticSoundPacket.class,(p3,m3,a3)->null);
    fields.put(bm.getName(),ba[0]);return builder;
   });
   throw new AssertionError("Unexpected microphone method: "+m);
  });
  MicrophonePacketEvent event(Peer from){return proxy(MicrophonePacketEvent.class,(p,m,a)->switch(m.getName()){
   case "getSenderConnection"->from.connection;
   case "getPacket"->packet;
   case "cancel"->{cancelled=true;yield true;}
   default->throw new AssertionError("Unexpected event method: "+m);
  });}
 }
 static final class Harness {
  final Map<UUID,Peer> peers=new HashMap<>();
  final Map<Class<?>,Consumer<?>> handlers=new HashMap<>();
  VoicechatConnection recipient;
  int sends;
  final VoicechatServerApi api=proxy(VoicechatServerApi.class,(p,m,a)->switch(m.getName()){
   case "getConnectionOf"->{Peer peer=peers.get(a[0]);yield peer==null?null:peer.connection;}
   case "sendStaticSoundPacketTo"->{recipient=(VoicechatConnection)a[0];sends++;yield null;}
   default->throw new AssertionError("Unexpected API method: "+m);
  });
  final EventRegistration registration=proxy(EventRegistration.class,(p,m,a)->{
   if(!m.getName().equals("registerEvent"))throw new AssertionError(m);
   handlers.put((Class<?>)a[0],(Consumer<?>)a[1]);return null;
  });
  @SuppressWarnings("unchecked") <T extends Event> void fire(Class<T> type,T event){
   Consumer<T> c=(Consumer<T>)handlers.get(type);
   if(c==null)throw new AssertionError("Missing event handler: "+type);
   c.accept(event);
  }
  Mic send(Peer from){Mic mic=new Mic();fire(MicrophonePacketEvent.class,mic.event(from));return mic;}
 }
 public static void main(String[] args)throws Exception{
  var cr=new CrPhone();CrPhone.INSTANCE=cr;cr.hub=new Hub(Files.createTempDirectory("crphone-svc-test").resolve("data.bin"));
  var h=cr.hub;var a=new Peer();var b=new Peer();var c=new Peer();var harness=new Harness();
  for(var e:Map.of("Alice",a,"Bob",b,"Carol",c).entrySet()){
   CrPhone.playerNames.put(e.getValue().id,e.getKey());harness.peers.put(e.getValue().id,e.getValue());h.join(e.getKey(),m->{});
  }
  var bridge=new VoicechatBridge();bridge.initialize(harness.api);bridge.registerEvents(harness.registration);
  harness.fire(ClientVoicechatConnectionEvent.class,proxy(ClientVoicechatConnectionEvent.class,(p,m,x)->true));
  assert VoicechatStatus.connected;
  harness.fire(ClientVoicechatConnectionEvent.class,proxy(ClientVoicechatConnectionEvent.class,(p,m,x)->false));
  assert !VoicechatStatus.connected;
  assert !harness.send(a).cancelled&&harness.sends==0;
  h.receive("Alice",new Message("add","Bob"));h.receive("Bob",new Message("add","Alice"));
  h.receive("Alice",new Message("dial","Bob"));
  assert !harness.send(a).cancelled&&harness.sends==0;
  h.receive("Bob",new Message("accept","Alice"));
  assert h.callPeer("Alice").equals("Bob");
  Mic first=harness.send(a);
  assert first.cancelled&&harness.sends==1&&harness.recipient==b.connection;
  assert first.fields.get("channelId") instanceof UUID && first.fields.get("opusEncodedData")==first.payload;
  assert harness.send(b).cancelled&&harness.sends==2&&harness.recipient==a.connection;
  assert !harness.send(c).cancelled&&harness.sends==2;
  b.installed=false;assert harness.send(a).cancelled&&harness.sends==2;b.installed=true;
  b.connected=false;assert harness.send(a).cancelled&&harness.sends==2;b.connected=true;
  b.disabled=true;assert harness.send(a).cancelled&&harness.sends==2;b.disabled=false;
  a.connected=false;assert harness.send(a).cancelled&&harness.sends==2;a.connected=true;
  a.disabled=true;assert harness.send(a).cancelled&&harness.sends==2;a.disabled=false;
  h.leave("Bob");assert !harness.send(a).cancelled&&harness.sends==2;
  CrPhone.playerNames.clear();CrPhone.INSTANCE=null;
  System.out.println("VoicechatBridgeTest OK — registered events, private bidirectional routing, no voice to absent/disconnected/disabled peer, disconnected sender, ordinary proximity after call");
 }
}
