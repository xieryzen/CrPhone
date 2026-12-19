package id.xiero.crphone;
import java.io.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.*;
import java.util.concurrent.*;
import javax.net.ssl.*;
public final class RelayServer {
 static final Semaphore slots=new Semaphore(128);
 static String digest(String s)throws Exception{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.US_ASCII)));}
 public static void main(String[] args)throws Exception{
  if(args.length==3&&args[0].equals("account")){
   String user=Hub.id(args[2]);if(!Hub.validName(user))throw new IllegalArgumentException("Invalid username");
   Path file=Path.of(args[1]);Properties p=accounts(file);if(p.containsKey(user))throw new IllegalStateException("Account exists");
   byte[] random=new byte[32];new SecureRandom().nextBytes(random);String token=HexFormat.of().formatHex(random);
   p.setProperty(user,digest(token));try(var out=Files.newOutputStream(file)){p.store(out,"CrPhone account hashes");}
   System.out.println("username="+user+"\ntoken="+token);return;
  }
  if(args.length!=3){System.err.println("Usage: java -jar CrPhone-relay.jar data-dir accounts.properties port (TLS via javax.net.ssl.keyStore)");return;}
  Path root=Path.of(args[0]),file=Path.of(args[1]);var hub=new Hub(root.resolve("data.bin"));
  var server=(SSLServerSocket)SSLServerSocketFactory.getDefault().createServerSocket(Integer.parseInt(args[2]));
  server.setEnabledProtocols(new String[]{"TLSv1.3","TLSv1.2"});
  var ticks=Executors.newSingleThreadScheduledExecutor();ticks.scheduleAtFixedRate(hub::tick,1,1,TimeUnit.SECONDS);
  System.out.println("CrPhone TLS relay listening on "+server.getLocalPort());
  while(true){var s=(SSLSocket)server.accept();if(!slots.tryAcquire()){s.close();continue;}
   Thread.ofVirtual().start(()->{try{handle(s,hub,file);}finally{slots.release();}});
  }
 }
 static Properties accounts(Path file)throws IOException{var p=new Properties();if(Files.exists(file))try(var in=Files.newInputStream(file)){p.load(in);}return p;}
 static void handle(SSLSocket s,Hub hub,Path file){
  String user=null;boolean joined=false;var queue=new ArrayBlockingQueue<Message>(512);
  try(s){
   s.setSoTimeout(10000);s.startHandshake();
   var in=new DataInputStream(new BufferedInputStream(s.getInputStream()));var out=new DataOutputStream(new BufferedOutputStream(s.getOutputStream()));
   String magic=in.readUTF(),name=in.readUTF(),token=in.readUTF();
   if(!magic.equals("CRPHONE2")||!Hub.validName(name)||!token.matches("[0-9a-fA-F]{64}"))return;
   user=Hub.id(name);String expected=accounts(file).getProperty(user,"");
   if(expected.isBlank()||!MessageDigest.isEqual(expected.getBytes(StandardCharsets.US_ASCII),digest(token).getBytes(StandardCharsets.US_ASCII))){out.writeBoolean(false);out.flush();return;}
   joined=hub.join(user,m->{if(!queue.offer(m)&&!Set.of("frame","pcm").contains(m.op()))try{s.close();}catch(IOException ignored){}});
   out.writeBoolean(joined);out.flush();if(!joined)return;
   s.setSoTimeout(0);
   Thread.ofVirtual().start(()->{try{while(!s.isClosed()){var m=queue.poll(1,TimeUnit.SECONDS);if(m!=null){m.write(out);out.flush();}}}catch(Exception e){try{s.close();}catch(IOException ignored){}}});
   while(!s.isClosed())hub.receive(user,Message.read(in));
  }catch(Exception e){System.err.println("Relay connection ended: "+e.getClass().getSimpleName());}
  finally{if(joined)hub.leave(user);}
 }
}
