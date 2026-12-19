package id.xiero.crphone;
import javax.net.ssl.*;
import java.net.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Consumer;
final class Relay implements AutoCloseable {
 final ArrayBlockingQueue<Message> pending=new ArrayBlockingQueue<>(384);
 volatile SSLSocket socket;
 volatile boolean closed,ready;
 final Properties config;
 final Consumer<Message> receive;
 final Consumer<String> state;
 Relay(Properties c,Consumer<Message> onMessage,Consumer<String> onState){config=c;receive=onMessage;state=onState;}
 static Properties config(Path dir)throws IOException{
  Files.createDirectories(dir);Path p=dir.resolve("relay.properties");
  if(!Files.exists(p))Files.writeString(p,"# Set enabled=true after obtaining private credentials.\nenabled=false\nhost=\nport=24454\nusername=\ntoken=\n");
  var c=new Properties();try(var r=Files.newBufferedReader(p)){c.load(r);}return c;
 }
 void start(){
  Thread.ofPlatform().daemon().name("CrPhone relay").start(()->{
   try{
    String host=config.getProperty("host","").strip(),user=config.getProperty("username","").strip(),token=config.getProperty("token","").strip();
    if(host.isBlank()||!Hub.validName(user)||!token.matches("[0-9a-fA-F]{64}"))throw new IOException("Invalid relay settings");
    var s=(SSLSocket)SSLSocketFactory.getDefault().createSocket();socket=s;if(closed){s.close();return;}
    s.connect(new InetSocketAddress(host,Integer.parseInt(config.getProperty("port","24454"))),8000);
    var tls=s.getSSLParameters();tls.setEndpointIdentificationAlgorithm("HTTPS");s.setSSLParameters(tls);s.setSoTimeout(15000);s.startHandshake();
    var out=new DataOutputStream(new BufferedOutputStream(s.getOutputStream()));var in=new DataInputStream(new BufferedInputStream(s.getInputStream()));
    out.writeUTF("CRPHONE2");out.writeUTF(user);out.writeUTF(token);out.flush();
    if(!in.readBoolean())throw new IOException("Relay account rejected");
    s.setSoTimeout(0);ready=true;state.accept("Relay terhubung");
    Thread.ofPlatform().daemon().start(()->{
     try{while(!closed){var msg=pending.poll(1,TimeUnit.SECONDS);if(msg!=null){msg.write(out);out.flush();}}}catch(Exception e){close();}
    });
    while(!closed)receive.accept(Message.read(in));
   }catch(Exception e){if(!closed)state.accept("Relay gagal terhubung");}
   finally{boolean was=ready;close();if(was)state.accept("Relay offline");}
  });
 }
 void send(Message m){if(ready&&!closed&&!pending.offer(m)&&!Set.of("frame","pcm").contains(m.op()))state.accept("Relay sibuk");}
 public void close(){closed=true;ready=false;pending.clear();try{if(socket!=null)socket.close();}catch(IOException ignored){}}
}
