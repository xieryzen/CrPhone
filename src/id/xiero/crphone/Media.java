package id.xiero.crphone;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import javax.imageio.*;
import javax.imageio.stream.*;

/** Bounded JPEG pipeline. No game classes: regression tests and relay share it. */
final class Media {
 static final int WIDTH=1920,HEIGHT=1080,PHOTO_LIMIT=2*1024*1024,WIRE_LIMIT=131072,VIDEO_BUDGET=98304;
 static final int LEGACY=28800;
 // Motion JPEG remains compatible with the existing wire format. 48 KiB x 60 ~= 24 Mbit/s max.
 static final int STREAM_BUDGET=49152;
 enum Profile {
  PERFORMANCE("480p/30",854,30), BALANCED("720p/30",1280,30),
  HIGH("720p/60",1280,60), ULTRA("1080p/60",1920,60);
  final String label; final int width,fps;
  Profile(String label,int width,int fps){this.label=label;this.width=width;this.fps=fps;}
 }
 static final class Stream {
  int mode=0,tier=1,bad=0,good=0; // 0 = Auto
  long next=0;
  Profile profile(){return Profile.values()[mode==0?tier:mode-1];}
  String label(){return mode==0?"Auto ("+profile().label+")":profile().label;}
  void reset(){tier=1;bad=good=0;next=0;}
  void cycle(){mode=(mode+1)%5;reset();}
  boolean due(long ns){
   long interval=1_000_000_000L/profile().fps;
   if(ns+500_000L<next)return false;
   next=next==0||ns-next>interval?ns+interval:next+interval;
   return true;
  }
  void feedback(int fps){
   if(mode!=0)return;
   int target=profile().fps;
   if(fps<target*0.75){good=0;if(++bad>=2){tier=Math.max(0,tier-1);bad=0;}}
   else if(fps>=target*0.90){bad=0;if(++good>=4){tier=Math.min(3,tier+1);good=0;}}
   else {bad=good=0;}
  }
 }
 static byte[] stream(BufferedImage image,int budget){
  // Single fast attempt for normal frames, at most three attempts per resolution.
  for(float q:new float[]{.73f,.55f,.38f}){
   byte[] b=jpeg(image,q);if(b!=null&&b.length<=budget)return b;
  }
  int w=Math.min(854,image.getWidth()),h=Math.max(1,Math.round(image.getHeight()*w/(float)image.getWidth()));
  if(w==image.getWidth())return null;
  byte[] b=jpeg(scale(image,w,h),.50f);return b!=null&&b.length<=budget?b:null;
 }
 record Size(int width,int height){}
 // Aspect-ratio preserving, centered source crop for edge-to-edge video displays.
 record Crop(int x,int y,int width,int height){}
 static Crop coverCrop(int sw,int sh,int dw,int dh){
  if(sw<=0||sh<=0||dw<=0||dh<=0)throw new IllegalArgumentException("Invalid crop dimensions");
  int w=sw,h=sh;
  if((long)sw*dh>(long)sh*dw)w=Math.max(1,(int)Math.round((double)sh*dw/dh));
  else if((long)sw*dh<(long)sh*dw)h=Math.max(1,(int)Math.round((double)sw*dh/dw));
  return new Crop((sw-w)/2,(sh-h)/2,w,h);
 }

 // Minecraft projection FOV is vertical. Crop the already rendered world without
 // touching GameOptions or the renderer projection. A narrower source cannot be widened.
 static final float FRONT_FOV=30f,REAR_FOV=65f;
 static Crop cameraCrop(int sw,int sh,float sourceFov,boolean front){
  Crop bounds=coverCrop(sw,sh,16,9);
  if(!Float.isFinite(sourceFov)||sourceFov<=0||sourceFov>=179) return bounds;
  double target=front?FRONT_FOV:REAR_FOV;
  double ratio=Math.min(1.0,Math.tan(Math.toRadians(target/2))/Math.tan(Math.toRadians(sourceFov/2)));
  int h=Math.max(1,Math.min(bounds.height(),(int)Math.round(sh*ratio)));
  int w=Math.max(1,Math.min(bounds.width(),(int)Math.round(h*16.0/9)));
  return new Crop((sw-w)/2,(sh-h)/2,w,h);
 }

 static boolean legacy(byte[] b){return b!=null&&b.length==LEGACY&&!isJpeg(b);}
 static boolean isJpeg(byte[] b){return b!=null&&b.length>=4&&(b[0]&255)==255&&(b[1]&255)==216&&(b[b.length-2]&255)==255&&(b[b.length-1]&255)==217;}
 static Size size(byte[] b,int limit){
  if(!isJpeg(b)||b.length>limit)return null;
  try(var in=new MemoryCacheImageInputStream(new ByteArrayInputStream(b))){
   var readers=ImageIO.getImageReadersByFormatName("JPEG");if(!readers.hasNext())return null;
   var reader=readers.next();try{
    reader.setInput(in,true,true);int w=reader.getWidth(0),h=reader.getHeight(0);
    return w>0&&h>0&&w<=WIDTH&&h<=HEIGHT?new Size(w,h):null;
   }finally{reader.dispose();}
  }catch(Exception e){return null;}
 }
 static boolean validPhoto(byte[] b,int limit){return legacy(b)||size(b,limit)!=null;}
 static BufferedImage decode(byte[] b,int limit){
  if(size(b,limit)==null)return null;
  try(var in=new MemoryCacheImageInputStream(new ByteArrayInputStream(b))){
   var reader=ImageIO.getImageReadersByFormatName("JPEG").next();
   try{reader.setInput(in,true,true);return reader.read(0);}finally{reader.dispose();}
  }catch(Exception e){return null;}
 }
 static BufferedImage scale(BufferedImage src,int w,int h){
  if(src.getWidth()==w&&src.getHeight()==h)return src;
  var dst=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);Graphics2D g=dst.createGraphics();
  try{g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);g.drawImage(src,0,0,w,h,null);}finally{g.dispose();}
  return dst;
 }
 static byte[] jpeg(BufferedImage image,float quality){
  var writers=ImageIO.getImageWritersByFormatName("JPEG");if(!writers.hasNext())return null;
  ImageWriter writer=writers.next();var bytes=new ByteArrayOutputStream();
  try(var stream=new MemoryCacheImageOutputStream(bytes)){
   writer.setOutput(stream);var p=writer.getDefaultWriteParam();p.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);p.setCompressionQuality(quality);
   writer.write(null,new IIOImage(image,null,null),p);stream.flush();return bytes.toByteArray();
  }catch(Exception e){return null;}finally{writer.dispose();}
 }
 static byte[] photo(BufferedImage image){
  for(float q:new float[]{.95f,.90f,.82f,.72f,.60f}){byte[] b=jpeg(image,q);if(b!=null&&b.length<=PHOTO_LIMIT)return b;}return null;
 }
 static byte[] adaptive(BufferedImage image,int budget){
  // Preserve resolution at a sensible quality before dropping to a lower tier.
  for(int width:new int[]{1920,1280,854,640,426}){
   if(width>image.getWidth()&&width!=1920)continue;
   int w=Math.min(width,image.getWidth()),h=Math.max(1,Math.round(image.getHeight()*(w/(float)image.getWidth())));
   var resized=scale(image,w,h);
   for(float q:new float[]{.82f,.65f,.50f}){byte[] b=jpeg(resized,q);if(b!=null&&b.length<=budget)return b;}
  }
  return null;
 }
 static byte[] share(byte[] data){
  if(legacy(data)||size(data,WIRE_LIMIT)!=null)return data;
  var img=decode(data,PHOTO_LIMIT);return img==null?null:adaptive(img,WIRE_LIMIT);
 }
 // Internal RGB888 image: header stores dimensions, not sent over network.
 static byte[] pixels(BufferedImage image){
  int w=image.getWidth(),h=image.getHeight();int[] rgb=image.getRGB(0,0,w,h,null,0,w);
  byte[] out=new byte[4+rgb.length*3];out[0]=(byte)(w>>8);out[1]=(byte)w;out[2]=(byte)(h>>8);out[3]=(byte)h;
  int k=4;for(int c:rgb){out[k++]=(byte)(c>>16);out[k++]=(byte)(c>>8);out[k++]=(byte)c;}return out;
 }
 static Size pixelSize(byte[] b){
  if(b==null||b.length<7)return null;int w=(b[0]&255)*256+(b[1]&255),h=(b[2]&255)*256+(b[3]&255);
  return w>0&&h>0&&w<=WIDTH&&h<=HEIGHT&&b.length==4+w*h*3?new Size(w,h):null;
 }
}
