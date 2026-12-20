package id.xiero.crphone;
import javax.sound.sampled.*;
import java.util.concurrent.*;
import java.util.function.Consumer;

final class Sound {
 static final int SAMPLE_RATE=16000;
 static final int PCM_BYTES=640; // 20 ms of 16-bit mono PCM at 16 kHz
 static final int ULAW_BYTES=PCM_BYTES/2;
 static final int ULAW_BIAS=0x84,ULAW_CLIP=32635;
 static final byte[] SILENCE=new byte[PCM_BYTES];
 static final AudioFormat FORMAT=new AudioFormat(SAMPLE_RATE,16,1,true,false);
 record Chunk(long sequence,byte[] data){}
 volatile boolean active=true,mic;
 volatile int generation;
 volatile int volume=80;
 volatile boolean ringing;
 volatile int ringGeneration;
 final ArrayBlockingQueue<Chunk> queue=new ArrayBlockingQueue<>(80);
 final Consumer<String> report;
 volatile boolean prebuffer;
 volatile long prebufferUntil;
 long lastPlayed=-1;
 Sound(Consumer<String> report){
  this.report=report;
  Thread.ofPlatform().daemon().name("CrPhone audio output").start(()->{
   try(SourceDataLine out=AudioSystem.getSourceDataLine(FORMAT)){
    out.open(FORMAT,6400);out.start();
    while(active){
     if(prebuffer){
      if(queue.size()<3&&System.nanoTime()<prebufferUntil){Thread.sleep(10);continue;}
      prebuffer=false;
     }
     Chunk chunk=queue.poll();
     while(chunk!=null&&chunk.sequence()>=0&&chunk.sequence()<=lastPlayed)chunk=queue.poll();
     if(!active)break;
     if(chunk!=null&&chunk.sequence()>=0)lastPlayed=chunk.sequence();
     byte[] b=chunk==null?SILENCE:chunk.data();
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
   }catch(Exception e){if(active)report.accept("Speaker gagal");}
  });
 }
 void setVolume(int v){volume=Math.max(0,Math.min(100,v));}
 static byte[] toneChunk(int freq,int samples,int vol){
  byte[] b=new byte[samples*2];
  for(int i=0;i<samples;i++){
   double t=(double)i/SAMPLE_RATE;
   int s=(int)(12000*Math.sin(2*Math.PI*freq*t)*vol/100.0);
   b[i*2]=(byte)s;b[i*2+1]=(byte)(s>>8);
  }
  return b;
 }
 void enqueue(byte[] data,long sequence){
  if(!active||data==null||data.length==0)return;
  var chunk=new Chunk(sequence,data);
  while(!queue.offer(chunk))queue.poll();
 }
 void enqueueUlaw(byte[] data,long sequence){enqueue(decodeUlaw(data),sequence);}
 static byte[] encodeUlaw(byte[] pcm){
  if(pcm==null||pcm.length%2!=0)return new byte[0];
  byte[] ulaw=new byte[pcm.length/2];
  for(int i=0;i<ulaw.length;i++){
   int sample=(short)((pcm[i*2]&255)|(pcm[i*2+1]<<8));
   int sign=(sample>>8)&0x80;
   if(sign!=0)sample=-sample;
   if(sample>ULAW_CLIP)sample=ULAW_CLIP;
   sample+=ULAW_BIAS;
   int exponent=7;
   for(int mask=0x4000;(sample&mask)==0&&exponent>0;exponent--,mask>>=1){}
   int mantissa=(sample>>(exponent+3))&0x0f;
   ulaw[i]=(byte)~(sign|(exponent<<4)|mantissa);
  }
  return ulaw;
 }
 static byte[] decodeUlaw(byte[] ulaw){
  if(ulaw==null)return new byte[0];
  byte[] pcm=new byte[ulaw.length*2];
  for(int i=0;i<ulaw.length;i++){
   int value=~ulaw[i]&255;
   int sample=((value&0x0f)<<3)+ULAW_BIAS;
   sample<<=(value&0x70)>>4;
   sample=(value&0x80)!=0?ULAW_BIAS-sample:sample-ULAW_BIAS;
   pcm[i*2]=(byte)sample;pcm[i*2+1]=(byte)(sample>>8);
  }
  return pcm;
 }
 void resetPlayback(){queue.clear();lastPlayed=-1;prebuffer=true;prebufferUntil=System.nanoTime()+180_000_000L;}
 void playTone(int freq){
  if(!active)return;
  for(int k=0;k<3;k++)enqueue(toneChunk(freq,800,volume),-1);
 }
 void startRing(int freq){
  stopRing();
  int id=++ringGeneration;ringing=true;
  Thread.ofPlatform().daemon().name("CrPhone ringtone").start(()->{
   try{
    while(active&&ringing&&id==ringGeneration){
     for(int k=0;k<8&&active&&ringing&&id==ringGeneration;k++){
      enqueue(toneChunk(freq,800,volume),-1);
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
  Thread.ofPlatform().daemon().name("CrPhone microphone").start(()->{
   try(TargetDataLine in=AudioSystem.getTargetDataLine(FORMAT)){
    in.open(FORMAT,6400);in.start();
    while(active&&mic&&id==generation){
     byte[] b=new byte[PCM_BYTES];int n=in.read(b,0,b.length);
     if(n==b.length&&active&&mic&&generation==id)send.accept(b);
    }
   }catch(Exception e){if(generation==id){mic=false;report.accept("Mikrofon gagal");}}
  });
 }
 void stop(){active=false;mic=false;ringing=false;prebuffer=false;generation++;ringGeneration++;queue.clear();}
}
