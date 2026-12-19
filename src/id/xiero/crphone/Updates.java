package id.xiero.crphone;

import com.google.gson.JsonParser;
import java.io.*;
import java.net.*;
import java.net.http.*;
import java.nio.file.*;
import java.security.*;
import java.security.spec.X509EncodedKeySpec;
import java.time.Duration;
import java.util.*;
import java.util.jar.*;
import net.fabricmc.loader.api.FabricLoader;

final class Updates {
 static final String ROOT="https://github.com/xieryzen/CrPhone/releases/";
 static final byte[] RELEASE_KEY=Base64.getDecoder().decode("MCowBQYDK2VwAyEAIb5E9/0/O+NN2fz14OWUWVQbkpI6Y2tstbrIVMrYRJU=");
 static final int LIMIT=8*1024*1024;
 static final String MC="1.21.11";
 static final Set<String> HOSTS=Set.of("github.com","release-assets.githubusercontent.com","objects.githubusercontent.com");
 static final HttpClient CLIENT=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
 static void start(){
  var loader=FabricLoader.getInstance();
  if(loader.isDevelopmentEnvironment())return;
  Thread.ofPlatform().name("CrPhone update").daemon().start(()->{
   try{
    var mod=loader.getModContainer("crphone").orElseThrow();
    Path current=mod.getOrigin().getPaths().getFirst().toAbsolutePath().normalize();
    if(!current.getParent().equals(loader.getGameDir().toAbsolutePath().normalize().resolve("mods"))||!Files.isRegularFile(current,LinkOption.NOFOLLOW_LINKS))return;
    Path dir=loader.getConfigDir().resolve("crphone");
    Files.createDirectories(dir);
    if(Files.exists(dir.resolve("disable-updates")))return;
    String version=mod.getMetadata().getVersion().getFriendlyString();
    check(current,dir,version);
   }catch(Exception e){System.err.println("[CrPhone] Update skipped: "+e.getMessage());}
  });
 }
 static byte[] get(String url,int limit)throws Exception{
  URI u=URI.create(url);
  for(int i=0;i<5;i++){
   if(!"https".equals(u.getScheme())||!HOSTS.contains(u.getHost())||u.getUserInfo()!=null||u.getPort()!=-1)throw new IOException("Untrusted host");
   var req=HttpRequest.newBuilder(u).timeout(Duration.ofSeconds(25)).header("User-Agent","CrPhone-Updater").build();
   var r=CLIENT.send(req,HttpResponse.BodyHandlers.ofInputStream());
   try(var in=r.body()){
    if(r.statusCode()==200){
     byte[] data=in.readNBytes(limit+1);
     if(data.length>limit)throw new IOException("Size limit");
     return data;
    }
    if(!Set.of(301,302,303,307,308).contains(r.statusCode()))throw new IOException("HTTP "+r.statusCode());
    u=u.resolve(r.headers().firstValue("Location").orElseThrow());
   }
  }
  throw new IOException("Redirect limit");
 }
 static String hash(byte[] b)throws Exception{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b));}
 static void verify(byte[] key,byte[] data,byte[] sig)throws Exception{
  Signature v=Signature.getInstance("Ed25519");
  v.initVerify(KeyFactory.getInstance("Ed25519").generatePublic(new X509EncodedKeySpec(key)));
  v.update(data);if(!v.verify(sig))throw new SignatureException("Invalid release signature");
 }
 static String manifest(byte[] data,byte[] sig,byte[] key,String installed)throws Exception{
  verify(key,data,sig);
  String[] fields=new String(data,java.nio.charset.StandardCharsets.US_ASCII).strip().split(" ");
  if(fields.length!=4||!fields[0].equals("crphone")||!fields[1].equals(MC)||!fields[2].matches("[0-9]{1,5}(\\.[0-9]{1,5}){2}")||!fields[3].matches("[0-9a-f]{64}"))throw new IOException("Invalid manifest");
  if(net.fabricmc.loader.api.SemanticVersion.parse(fields[2]).compareTo(net.fabricmc.loader.api.SemanticVersion.parse(installed))<=0)return null;
  return fields[2]+" "+fields[3];
 }
 static void validate(Path file,String version,String sha)throws Exception{
  if(Files.size(file)>LIMIT||!hash(Files.readAllBytes(file)).equals(sha))throw new IOException("SHA-256 mismatch");
  try(JarFile jar=new JarFile(file.toFile())){
   try(var in=jar.getInputStream(jar.getJarEntry("fabric.mod.json"))){
    var j=JsonParser.parseString(new String(in.readNBytes(65536),java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
    if(!j.get("id").getAsString().equals("crphone")||!version.equals(j.get("version").getAsString())||!MC.equals(j.getAsJsonObject("depends").get("minecraft").getAsString())||jar.getEntry("id/xiero/crphone/CrPhone.class")==null)throw new IOException("Wrong mod");
   }
  }
 }
 static void check(Path current,Path dir,String version)throws Exception{
  String latest=ROOT+"latest/download/";
  byte[] data=get(latest+"update.txt",256),sig=get(latest+"update.sig",64);
  Path pin=dir.resolve("release.der");
  byte[] key=RELEASE_KEY;
  if(Files.exists(pin)&&!MessageDigest.isEqual(Files.readAllBytes(pin),key))throw new SignatureException("Local key mismatch");
  String info=manifest(data,sig,key,version);
  if(!Files.exists(pin))Files.write(pin,key,StandardOpenOption.CREATE_NEW);
  if(info==null)return;
  String[] fields=info.split(" ");
  String ver=fields[0],sha=fields[1];
  Path staged=Files.createTempFile(dir,"pending-",".part");
  try{
   Files.write(staged,get(ROOT+"download/v"+ver+"/CrPhone-"+ver+"+mc"+MC+".jar",LIMIT));
   validate(staged,ver,sha);
   String previous=hash(Files.readAllBytes(current));
   Runtime.getRuntime().addShutdownHook(new Thread(()->{
    try{
     if(!Files.exists(dir.resolve("disable-updates")))install(current,staged,dir,previous,ver,sha);
    }catch(Exception e){System.err.println("[CrPhone] Install skipped: "+e.getMessage());}
    finally{try{Files.deleteIfExists(staged);}catch(IOException ignored){}}
   },"CrPhone install"));
   System.out.println("[CrPhone] Verified "+ver+" for next restart");
  }catch(Exception e){Files.deleteIfExists(staged);throw e;}
 }
 static void install(Path current,Path staged,Path dir,String previous,String ver,String sha)throws Exception{
  validate(staged,ver,sha);
  if(!Files.isRegularFile(current,LinkOption.NOFOLLOW_LINKS)||!hash(Files.readAllBytes(current)).equals(previous))throw new IOException("Current jar changed");
  Path backups=Files.createDirectories(dir.resolve("backups"));
  Path backup=backups.resolve(previous+".jar");
  if(!Files.exists(backup))Files.copy(current,backup);
  if(!hash(Files.readAllBytes(backup)).equals(previous))throw new IOException("Backup mismatch");
  Files.move(staged,current,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
 }
}
