package id.xiero.crphone;
import java.util.*;
final class Calls {
 record Link(String caller,String receiver,long deadline,long start){
  String other(String name){return name.equals(caller)?receiver:caller;}
  boolean live(){return deadline==0;}
 }
 final Map<String,Link> links=new HashMap<>();
 void put(Link l){links.put(l.caller,l);links.put(l.receiver,l);}
 boolean dial(String from,String to,long now){
  if(from.equals(to)||links.containsKey(from)||links.containsKey(to))return false;
  put(new Link(from,to,now+30000,0));return true;
 }
 boolean accept(String from,String to,long now){
  Link l=links.get(from);
  if(l==null||!l.receiver.equals(from)||!l.caller.equals(to)||now>=l.deadline)return false;
  put(new Link(to,from,0,now));return true;
 }
 Link peek(String from){return links.get(from);}
 String end(String from){
  Link l=links.remove(from);if(l==null)return null;
  String to=l.other(from);links.remove(to);return to;
 }
 boolean allowed(String from,String to){
  Link l=links.get(from);return l!=null&&l.live()&&l.other(from).equals(to);
 }
}
