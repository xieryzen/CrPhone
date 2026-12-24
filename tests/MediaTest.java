package id.xiero.crphone;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.util.*;
public class MediaTest {
 public static void main(String[] args)throws Exception{
  for(int[] d:new int[][]{{1920,1080,140,248},{1280,720,140,248},{854,480,140,248},{160,90,140,248},{1080,1920,140,248},{140,248,140,248},{140,248,1920,1080}}){
   var c=Media.coverCrop(d[0],d[1],d[2],d[3]);
   assert c.x()>=0&&c.y()>=0&&c.width()>0&&c.height()>0;
   assert c.x()+c.width()<=d[0]&&c.y()+c.height()<=d[1];
   assert c.width()==d[0]||c.height()==d[1];
   assert Math.abs((long)c.width()*d[3]-(long)c.height()*d[2])<=Math.max(d[2],d[3]);
   assert Math.abs(2*c.x()+c.width()-d[0])<=1&&Math.abs(2*c.y()+c.height()-d[1])<=1;
  }
  assert Media.coverCrop(1920,1080,140,248).equals(new Media.Crop(655,0,610,1080));
  assert Media.coverCrop(640,360,140,248).equals(new Media.Crop(218,0,203,360));
  var livePreview=Media.coverCrop(320,180,140,248);
  assert livePreview.height()==180&&livePreview.width()==102;
  assert Math.abs(2*livePreview.x()+livePreview.width()-320)<=1;

  var selfie=Media.cameraCrop(1920,1080,70,true);
  var rear=Media.cameraCrop(1920,1080,70,false);
  assert selfie.height()<rear.height()&&rear.height()<1080;
  for(boolean front:new boolean[]{true,false}){
   for(float f:new float[]{30,60,65,70,90,110}){
    for(int[] d:new int[][]{{1920,1080},{2560,1080},{1024,768},{854,480}}){
     var c=Media.cameraCrop(d[0],d[1],f,front);
     assert c.width()>0&&c.height()>0&&c.x()>=0&&c.y()>=0;
     assert c.x()+c.width()<=d[0]&&c.y()+c.height()<=d[1];
     assert Math.abs(2*c.x()+c.width()-d[0])<=1&&Math.abs(2*c.y()+c.height()-d[1])<=1;
     assert Math.abs(c.width()*9-c.height()*16)<=16;
     double actual=Math.toDegrees(2*Math.atan(Math.tan(Math.toRadians(f/2.0))*c.height()/d[1]));
     assert actual<=Math.min(f,front?30:65)+.2;
     if(d[0]*9>=d[1]*16)assert Math.abs(actual-Math.min(f,front?30:65))<.2;
    }
   }
  }
  assert Media.cameraCrop(1920,1080,60,false).equals(new Media.Crop(0,0,1920,1080));
  assert Media.cameraCrop(1920,1080,Float.NaN,true).equals(new Media.Crop(0,0,1920,1080));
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
  for(int i=0;i<10;i++)stream.feedback(stream.profile().fps);
  assert stream.profile()==Media.Profile.ULTRA;
  stream.feedback(10);stream.feedback(10);assert stream.profile()==Media.Profile.HIGH;
  for(int i=0;i<12;i++)stream.feedback(0);
  assert stream.profile()==Media.Profile.LOW15;
  Set<Integer> modes=new HashSet<>();
  for(int mode:Media.MENU){stream.choose(mode);assert modes.add(mode);assert stream.profile().budget<=Media.VIDEO_BUDGET;assert stream.profile().fps<=60;}
  assert modes.size()==9;
  stream.choose(5);assert stream.profile()==Media.Profile.LOW15;
  stream.choose(8);assert stream.profile()==Media.Profile.FULLHD30;
  stream.choose(4);assert stream.profile().fps==60;
  stream.feedback(0);stream.feedback(0);assert stream.profile()==Media.Profile.ULTRA;
  long start=1_000_000_000L;int frames=0;
  for(int i=0;i<120;i++)if(stream.due(start+i*1_000_000_000L/120))frames++;
  assert frames==60:frames;
  var encoder=new Media.Encoder();for(var profile:Media.Profile.values()){var small=Media.scale(image,profile.width,profile.width*9/16);var encoded=encoder.encode(small,profile.budget);assert encoded!=null&&encoded.length<=profile.budget;}
  var packet=Media.stream(image,Media.STREAM_BUDGET);assert packet!=null&&packet.length<=Media.STREAM_BUDGET;
  System.out.println("MediaTest OK: photo "+photo.length+" B, video "+decoded.getWidth()+"x"+decoded.getHeight()+" "+video.length+" B");
 }
}
