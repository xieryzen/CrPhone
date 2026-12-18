package id.xiero.crphone;
import javax.sound.sampled.*;
import java.util.concurrent.*;
import java.util.function.Consumer;

final class Sound {
 static final AudioFormat FORMAT=new AudioFormat(16000,16,1,true,false);
 volatile boolean active=true,mic;
 volatile int generation;
 final ArrayBlockingQueue<byte[]> queue=new ArrayBlockingQueue<>(6);
 final Consumer<String> report;
 Sound(Consumer<String> report){
  this.report=report;
  Thread.ofPlatform().daemon().start(()->{
   try(SourceDataLine out=AudioSystem.getSourceDataLine(FORMAT)){
    out.open(FORMAT,6400);out.start();
    while(active){
     byte[] b=queue.poll(150,TimeUnit.MILLISECONDS);
     if(b!=null&&active)out.write(b,0,b.length);
    }
   }catch(Exception e){report.accept("Speaker gagal");}
  });
 }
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
 void stop(){active=false;mic=false;generation++;queue.clear();}
}
