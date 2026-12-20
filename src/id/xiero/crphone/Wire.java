package id.xiero.crphone;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
record Wire(String op,String peer,String text,String aux,byte[] data) implements CustomPayload {
 static final int MAX_DATA=131072; // Keep video packets bounded so audio can share the connection.
 static final Id<Wire> ID=new Id<>(Identifier.of("crphone","wire2"));
 static final PacketCodec<RegistryByteBuf,Wire> CODEC=new PacketCodec<>() {
  public Wire decode(RegistryByteBuf b){return new Wire(b.readString(12),b.readString(16),b.readString(180),b.readString(64),b.readByteArray(MAX_DATA));}
  public void encode(RegistryByteBuf b,Wire w){b.writeString(w.op,12);b.writeString(w.peer,16);b.writeString(w.text,180);b.writeString(w.aux,64);b.writeByteArray(w.data);}
 };
 public Id<Wire> getId(){return ID;}
 Wire(String op,String peer){this(op,peer,"","",new byte[0]);}
 Wire(String op,String peer,String text){this(op,peer,text,"",new byte[0]);}
 Wire(String op,String peer,String text,byte[] data){this(op,peer,text,"",data);}
 Wire(Message m){this(m.op(),m.peer(),m.text(),m.aux(),m.data());}
 Message message(){return new Message(op,peer,text,aux,data);}
}
