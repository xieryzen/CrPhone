package id.xiero.crphone;
import javax.sound.sampled.*;
import java.util.concurrent.*;
import java.util.function.Consumer;

final class Sound {
 static final AudioFormat FORMAT=new AudioFormat(16000,16,1,true,false);
 volatile boolean active=true,mic;
 volatile int generation;
 volatile int volume=80;
 volatile boolean ringing;
 volatile int ringGeneration;
 final ArrayBlockingQueue<byte[]> queue=new ArrayBlockingQueue<>(12);
 final Consumer<String> report;
 Sound(Consumer<String> report){
  this.report=report;
  Thread.ofPlatform().daemon().start(()->{
   try(SourceDataLine out=AudioSystem.getSourceDataLine(FORMAT)){
    out.open(FORMAT,6400);out.start();
    while(active){
     byte[] b=queue.poll(150,TimeUnit.MILLISECONDS);
     if(b!=null&&active){
      int v=volume;
      if(v<100){
       for(int i=0;i+1<b.length;i+=2){
        int s=(short)((b[i]&0xff)|(b[i+1]<<8));
        s=s*v/100;
        b[i]=(byte)s;b[i+1]=(byte)(s>>8);
       }
      }
      out.write(b,0,b.length);
     }
    }
   }catch(Exception e){report.accept("Speaker gagal");}
  });
 }
 void setVolume(int v){volume=Math.max(0,Math.min(100,v));}
 static byte[] toneChunk(int freq,int samples,int vol){
  byte[] b=new byte[samples*2];
  for(int i=0;i<samples;i++){
   double t=(double)i/16000.0;
   int s=(int)(12000*Math.sin(2*Math.PI*freq*t)*vol/100.0);
   b[i*2]=(byte)s;b[i*2+1]=(byte)(s>>8);
  }
  return b;
 }
 void playTone(int freq){
  if(!active)return;
  for(int k=0;k<3;k++)queue.offer(toneChunk(freq,800,volume));
 }
 void startRing(int freq){
  stopRing();
  int id=++ringGeneration;ringing=true;
  Thread.ofPlatform().daemon().start(()->{
   try{
    while(active&&ringing&&id==ringGeneration){
     for(int k=0;k<8&&active&&ringing&&id==ringGeneration;k++){
      while(!queue.offer(toneChunk(freq,800,volume))){
       if(!active||!ringing||id!=ringGeneration)return;
       Thread.sleep(50);
      }
      Thread.sleep(50);
     }
     Thread.sleep(400);
    }
   }catch(Exception ignored){}
  });
 }
 void stopRing(){ringing=false;ringGeneration++;}
 void toggle(Consumer<byte[]> send){
  int id=++generation;
  mic=!mic;if(!mic)return;
  Thread.ofPlatform().daemon().start(()->{
   try(TargetDataLine in=AudioSystem.getTargetDataLine(FORMAT)){
    in.open(FORMAT,6400);in.start();
    while(active&&mic&&id==generation){
     byte[] b=new byte[1600];int n=in.read(b,0,b.length);
     if(n==b.length&&active&&mic&&generation==id)send.accept(b);
    }
   }catch(Exception e){if(generation==id){mic=false;report.accept("Mikrofon gagal");}}
  });
 }
 void stop(){active=false;mic=false;ringing=false;generation++;ringGeneration++;queue.clear();}
}
