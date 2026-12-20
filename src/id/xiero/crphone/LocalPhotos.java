package id.xiero.crphone;
import java.io.*;
import java.nio.file.*;
import java.util.*;
final class LocalPhotos {
 record Photo(byte[] data,long time,int x,int y,int z){}
 static final int MAGIC=0x43504733,OLD_MAGIC=0x43504732;
 static List<byte[]> read(Path path)throws IOException{
  var list=new ArrayList<byte[]>();
  for(var p:readPhotos(path))list.add(p.data());
  return list;
 }
 static List<Photo> readPhotos(Path path)throws IOException{
  var list=new ArrayList<Photo>();if(!Files.exists(path))return list;
  try(var i=new DataInputStream(new BufferedInputStream(Files.newInputStream(path)))){
   int first=i.readInt();
   if(first==MAGIC||first==OLD_MAGIC){
    int n=i.readInt();if(n<0||n>32)throw new IOException("Invalid gallery");
    for(int x=0;x<n;x++){long t=i.readLong();int px=i.readInt(),py=i.readInt(),pz=i.readInt();int len=first==MAGIC?i.readInt():28800;if(len<1||len>Media.PHOTO_LIMIT)throw new IOException("Bad photo size");byte[] b=new byte[len];i.readFully(b);if(!Media.validPhoto(b,Media.PHOTO_LIMIT))throw new IOException("Bad photo");list.add(new Photo(b,t,px,py,pz));}
   }else{
    int n=first;if(n<0||n>32)throw new IOException("Invalid gallery");
    for(int x=0;x<n;x++){byte[] b=new byte[28800];i.readFully(b);list.add(new Photo(b,0,0,0,0));}
   }
  }return list;
 }
 static void write(Path path,List<byte[]> list)throws IOException{
  var photos=new ArrayList<Photo>();
  for(var b:list)photos.add(new Photo(b,0,0,0,0));
  writePhotos(path,photos);
 }
 static void writePhotos(Path path,List<Photo> list)throws IOException{
  Files.createDirectories(path.getParent());Path tmp=path.resolveSibling("gallery.tmp");
  try(var o=new DataOutputStream(new BufferedOutputStream(Files.newOutputStream(tmp)))){
   o.writeInt(MAGIC);o.writeInt(list.size());
   for(var p:list){if(!Media.validPhoto(p.data(),Media.PHOTO_LIMIT))throw new IOException("Bad photo");o.writeLong(p.time());o.writeInt(p.x());o.writeInt(p.y());o.writeInt(p.z());o.writeInt(p.data().length);o.write(p.data());}
  }
  Files.move(tmp,path,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
 }
}
