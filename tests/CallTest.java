package id.xiero.crphone;
public class CallTest {
 public static void main(String[] args){
  var c=new Calls();
  assert !c.dial("A","A",0);
  assert c.dial("A","B",0);
  assert !c.allowed("A","B");
  assert !c.dial("C","B",1);
  assert !c.accept("A","B",1);
  assert !c.accept("C","A",1);
  assert c.accept("B","A",2);
  assert c.allowed("A","B")&&c.allowed("B","A");
  assert !c.allowed("B","C")&&!c.allowed("C","B");
  assert !c.accept("B","A",3);
  assert c.end("B").equals("A");
  assert !c.allowed("A","B")&&c.links.isEmpty();
  assert c.dial("B","A",10);
  assert !c.accept("A","B",30010);
  assert c.end("A").equals("B")&&c.end("B")==null;
  System.out.println("CallTest OK");
 }
}
