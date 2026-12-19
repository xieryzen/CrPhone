package id.xiero.crphone;
import java.io.*;
import java.nio.file.*;
import java.util.*;
final class LocalPhotos {
 static List<byte[]> read(Path path)throws IOException{
  var list=new ArrayList<byte[]>();if(!Files.exists(path))return list;
  try(var i=new DataInputStream(Files.newInputStream(path))){
   int n=i.readInt();if(n<0||n>32)throw new IOException("Invalid gallery");for(int x=0;x<n;x++){byte[] b=new byte[28800];i.readFully(b);list.add(b);}
  }return list;
 }
 static void write(Path path,List<byte[]> list)throws IOException{
  Files.createDirectories(path.getParent());Path tmp=path.resolveSibling("gallery.tmp");
  try(var o=new DataOutputStream(Files.newOutputStream(tmp))){o.writeInt(list.size());for(var b:list){if(b.length!=28800)throw new IOException("Bad photo");o.write(b);}}
  Files.move(tmp,path,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
 }
}
