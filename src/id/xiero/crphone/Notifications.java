package id.xiero.crphone;
import java.util.ArrayDeque;

/** Client-only HUD messages. No history replay, bounded backlog and expiry. */
final class Notifications {
 record Banner(String title,String sender,long expires){}
 private final ArrayDeque<Banner> queue=new ArrayDeque<>();
 private static final int MAX=5;
 private static final long TTL=5000;
 void offer(String title,String sender,long now){
  current(now);
  if(queue.size()>=MAX)queue.removeFirst();
  queue.addLast(new Banner(title,sender,now+TTL));
 }
 Banner current(long now){
  while(!queue.isEmpty()&&queue.peekFirst().expires()<=now)queue.removeFirst();
  return queue.peekFirst();
 }
 void clear(){queue.clear();}
}
