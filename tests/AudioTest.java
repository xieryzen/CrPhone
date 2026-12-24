package id.xiero.crphone;

public class AudioTest {
 public static void main(String[] args){
  // Ring output remains local; the CrPhone class must not expose microphone capture or PCM codecs.
  for(var m:Sound.class.getDeclaredMethods()){
   assert !java.util.Set.of("toggle","encodeUlaw","decodeUlaw","enqueueUlaw").contains(m.getName());
  }
  assert java.util.Arrays.stream(Sound.class.getDeclaredFields()).noneMatch(f->f.getName().equals("mic"));
  System.out.println("AudioTest OK — local ringtone only");
 }
}
