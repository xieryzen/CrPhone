package id.xiero.crphone;

public class AudioTest {
 public static void main(String[] args){
  byte[] pcm=new byte[Sound.PCM_BYTES];
  for(int i=0;i<Sound.PCM_BYTES/2;i++){
   int sample=(int)(12000*Math.sin(2*Math.PI*440*i/ Sound.SAMPLE_RATE));
   pcm[i*2]=(byte)sample;pcm[i*2+1]=(byte)(sample>>8);
  }
  byte[] encoded=Sound.encodeUlaw(pcm);assert encoded.length==Sound.ULAW_BYTES;
  byte[] decoded=Sound.decodeUlaw(encoded);assert decoded.length==pcm.length;
  int maxError=0;
  for(int i=0;i<pcm.length;i+=2){
   int expected=(short)((pcm[i]&255)|(pcm[i+1]<<8));
   int actual=(short)((decoded[i]&255)|(decoded[i+1]<<8));
   maxError=Math.max(maxError,Math.abs(expected-actual));
  }
  assert maxError<4096;
  System.out.println("AudioTest OK — μ-law 20 ms packet, max error "+maxError);
 }
}
