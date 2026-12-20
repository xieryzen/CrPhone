package id.xiero.crphone;
import java.io.*;
record Message(String op,String peer,String text,String aux,byte[] data) {
 static final byte[] EMPTY=new byte[0];
 Message(String op,String peer){this(op,peer,"","",EMPTY);}
 Message(String op,String peer,String text){this(op,peer,text,"",EMPTY);}
 Message(String op,String peer,String text,String aux){this(op,peer,text,aux,EMPTY);}
 void write(DataOutput out)throws IOException{
  out.writeUTF(op);out.writeUTF(peer);out.writeUTF(text);out.writeUTF(aux);out.writeInt(data.length);out.write(data);
 }
 static Message read(DataInput in)throws IOException{
  String op=in.readUTF(),peer=in.readUTF(),text=in.readUTF(),aux=in.readUTF();
  int len=in.readInt();
  if(op.length()>12||peer.length()>16||text.length()>180||aux.length()>64||len<0||len>Wire.MAX_DATA)throw new IOException("Invalid packet");
  byte[] data=new byte[len];in.readFully(data);return new Message(op,peer,text,aux,data);
 }
}
