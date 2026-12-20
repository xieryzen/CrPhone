package id.xiero.crphone;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.util.*;
public class MediaTest {
 public static void main(String[] args)throws Exception{
  var image=new BufferedImage(1920,1080,BufferedImage.TYPE_INT_RGB);
  for(int y=0;y<1080;y++)for(int x=0;x<1920;x++)image.setRGB(x,y,((x/8)&255)<<16|((y/5)&255)<<8|((x+y)&255));
  byte[] photo=Media.photo(image);assert photo!=null;assert Media.size(photo,Media.PHOTO_LIMIT).equals(new Media.Size(1920,1080));
  byte[] video=Media.adaptive(image,Media.VIDEO_BUDGET);assert video!=null&&video.length<=Media.VIDEO_BUDGET;
  var decoded=Media.decode(video,Media.WIRE_LIMIT);assert decoded!=null;assert Media.pixelSize(Media.pixels(decoded)).width()==decoded.getWidth();
  byte[] shared=Media.share(photo);assert shared!=null&&shared.length<=Media.WIRE_LIMIT;
  assert Media.size(new byte[]{-1,-40,-1,-39},Media.WIRE_LIMIT)==null;
  var dir=Files.createTempDirectory("crphone-hd-test");var file=dir.resolve("gallery.bin");
  LocalPhotos.write(file,List.of(photo,new byte[28800]));
  assert Arrays.equals(photo,LocalPhotos.read(file).getFirst());assert LocalPhotos.read(file).size()==2;
  var stream=new Media.Stream();
  assert stream.profile()==Media.Profile.BALANCED;
  for(int i=0;i<8;i++)stream.feedback(stream.profile().fps);
  assert stream.profile()==Media.Profile.ULTRA;
  stream.feedback(10);stream.feedback(10);assert stream.profile()==Media.Profile.HIGH;
  stream.mode=4;stream.reset();assert stream.profile().fps==60;
  long start=1_000_000_000L;int frames=0;
  for(int i=0;i<120;i++)if(stream.due(start+i*1_000_000_000L/120))frames++;
  assert frames==60:frames;
  var packet=Media.stream(image,Media.STREAM_BUDGET);assert packet!=null&&packet.length<=Media.STREAM_BUDGET;
  System.out.println("MediaTest OK: photo "+photo.length+" B, video "+decoded.getWidth()+"x"+decoded.getHeight()+" "+video.length+" B");
 }
}
