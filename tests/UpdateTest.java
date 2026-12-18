package id.xiero.crphone;
import java.nio.file.*;
import java.security.*;
import java.util.jar.*;
public class UpdateTest {
 public static void main(String[] args)throws Exception{
  var keys=KeyPairGenerator.getInstance("Ed25519").generateKeyPair();
  var d=Files.createTempDirectory("CrPhoneTest");
  Path old=d.resolve("old.jar"), staged=d.resolve("new.part");
  Files.writeString(old,"before");
  try(var jar=new JarOutputStream(Files.newOutputStream(staged))){
   jar.putNextEntry(new JarEntry("fabric.mod.json"));
   jar.write("{\"id\":\"crphone\",\"version\":\"1.0.0\",\"depends\":{\"minecraft\":\"1.21.11\"}}".getBytes());
   jar.closeEntry();jar.putNextEntry(new JarEntry("id/xiero/crphone/CrPhone.class"));jar.closeEntry();
  }
  String sha=Updates.hash(Files.readAllBytes(staged)), previous=Updates.hash(Files.readAllBytes(old));
  byte[] data=("crphone 1.21.11 1.0.0 "+sha).getBytes(), key=keys.getPublic().getEncoded();
  Signature s=Signature.getInstance("Ed25519");s.initSign(keys.getPrivate());s.update(data);
  var sig=s.sign();
  assert Updates.manifest(data,sig,key,"1.0.0-beta.2").equals("1.0.0 "+sha);
  assert Updates.manifest(data,sig,key,"1.0.1")==null;
  assert Updates.manifest(data,sig,key,"1.0.0")==null;
  data[0]^=1;
  try{Updates.manifest(data,sig,key,"0.9.0");throw new AssertionError();}catch(SignatureException expected){}
  try{Updates.install(old,staged,d,previous,"1.0.0",previous);throw new AssertionError();}catch(java.io.IOException expected){}
  try{Updates.install(old,staged,d,previous,"1.1.0",sha);throw new AssertionError();}catch(java.io.IOException expected){}
  assert Files.readString(old).equals("before");
  Updates.install(old,staged,d,previous,"1.0.0",sha);
  assert Files.readString(d.resolve("backups/"+previous+".jar")).equals("before");
  assert Updates.hash(Files.readAllBytes(old)).equals(sha);
  System.out.println("UpdateTest OK");
 }
}
