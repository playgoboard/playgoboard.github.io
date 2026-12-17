import java.util.*; import java.util.concurrent.*; import java.util.concurrent.atomic.*; import java.nio.file.*; import java.io.*;
/** Re-checks candidates with a much wider search and writes the whole answer tree. */
class Build {
  static final class Bad extends RuntimeException { Bad(String m){super(m,null,false,false);} }
  final VSolver s,f; final int size; final Map<String,Integer> ids=new HashMap<>(); final List<String> nodes=new ArrayList<>(); int whiteChecked=0; final Set<Integer> main=new HashSet<>();
  Build(VSolver s,VSolver f,int size){this.s=s;this.f=f;this.size=size;}
  /** s proves wins (White may try much more), f proves failures (Black may try much more). */
  boolean win(VSolver.B c,int n){ if(!f.white(c,n)) return false; if(s.white(c,n)) return true; throw new Bad("ambiguous"); }
  List<Integer> wins(VSolver.B b,int n){ List<Integer> w=new ArrayList<>(); int[] l=f.blackMoves(b,n,0); for(int i=1;i<=l[0];i++){VSolver.B c=s.play(b,l[i],1); if(c!=null&&win(c,n-1)) w.add(l[i]);} return w; }
  int node(VSolver.B b,int n){
    String key=Arrays.toString(b.c)+b.ko; Integer have=ids.get(key); if(have!=null) return have;
    int id=nodes.size(); if(id>160) throw new Bad("tree"); ids.put(key,id); nodes.add(null); StringBuilder o=new StringBuilder("[");
    List<Integer> w=wins(b,n); if(w.isEmpty()) throw new Bad("nowin");
    for(int m:w){ VSolver.B c=s.play(b,m,1); if(o.length()>1)o.append(","); if(c.c[s.target]!=2){o.append("[").append(VSolver.idx(size,m)).append("]");continue;}
      int best=-2,bestW=999; VSolver.B bb=null; int ban=c.ko;
      // every White move on the board must fail, not only the likely ones
      for(int i=0;i<size*size;i++){ int p=VSolver.pt(size,i); VSolver.B d=s.play(c,p,2); if(d==null)continue; whiteChecked++; if(!s.black(d,n-1)) throw new Bad("escape"); }
      int[] l=s.whiteMoves(c,0); for(int i=1;i<=l[0];i++){ if(l[i]==ban)continue; VSolver.B d=s.play(c,l[i],2); if(d==null||f.black(d,n-2))continue;
        int k=wins(d,n-1).size()*4; int[] t=s.chain(d,l[i]); if(t[1]==1&&!touches(c,l[i]))k+=3; k+=3*Math.max(0,dist(c,l[i],m)-1); if(k<bestW){bestW=k;best=l[i];bb=d;} }
      if(n>2&&m==w.get(0)&&main.add(n)){ VSolver.B ps=c.copy(); ps.ko=-1; if(f.black(ps,n-2)) active++; if(w.size()==1) forced++; }
      if(bb==null){ if(n>4) throw new Bad("dull"); bb=c.copy(); bb.ko=-1; best=-1; }
      o.append("[").append(VSolver.idx(size,m)).append(",").append(best<0?-1:VSolver.idx(size,best)).append(",").append(node(bb,n-1)).append("]"); }
    nodes.set(id,o.append("]").toString()); return id; }
  /** How far a reply is from the fight: the marked group or Black's last move. */
  int dist(VSolver.B c,int p,int m){ int best=Math.max(Math.abs(p/VSolver.W-m/VSolver.W),Math.abs(p%VSolver.W-m%VSolver.W)); int[] t=s.chain(c,s.target); for(int i=0;i<t[0];i++){int q=t[2+i]; best=Math.min(best,Math.max(Math.abs(p/VSolver.W-q/VSolver.W),Math.abs(p%VSolver.W-q%VSolver.W)));} return best; }
  /** On the main line: how many White moves really matter (passing there would lose faster). */
  int active=0,forced=0;
  boolean touches(VSolver.B c,int p){ for(int d:VSolver.D) if(c.c[p+d]==2) return true; return false; }
  public static void main(String[] a) throws Exception {
    long lim=Long.parseLong(a[2]); List<String> lines=Files.readAllLines(Path.of(a[0])); PrintWriter out=new PrintWriter(new FileWriter(a[1])); ExecutorService ex=Executors.newFixedThreadPool(12); Map<String,Integer> why=new TreeMap<>();
    for(String ln:lines) ex.submit(()->{ String r; try{ String[] f=ln.split(" "); int size=Integer.parseInt(f[0]),n=Integer.parseInt(f[4]); VSolver.B b=VSolver.board(size,f[10],false); int tp=VSolver.pt(size,Integer.parseInt(f[5]));
      VSolver s=new VSolver(tp,false,true,lim),fs=new VSolver(tp,true,false,lim); Build q=new Build(s,fs,size); if(!s.white(s.play(b,VSolver.pt(size,Integer.parseInt(f[6])),1),n-1)) throw new Bad("wide-escape"); if(fs.black(b,n-1)) throw new Bad("shorter");
      int ans=VSolver.pt(size,Integer.parseInt(f[6])); int[] t=s.chain(b,tp); int near1=0,win=0;
      for(int i=0;i<size*size;i++){ int p=VSolver.pt(size,i); VSolver.B c=s.play(b,p,1); if(c==null)continue; if(p==ans||q.win(c,n-1)){win++; if(p!=ans) throw new Bad("second");} }
      if(win!=1) throw new Bad("noans");
      q.node(b,n);
      // how many other first moves would take just one or two moves longer (these feel unfair)
      for(int e=1;e<=1;e++) for(int i=0;i<size*size;i++){ int p=VSolver.pt(size,i); if(p==ans)continue; VSolver.B c=s.play(b,p,1); if(c!=null&&fs.white(c,n)) near1++; }
      synchronized(out){ out.println(ln+" | "+near1+" "+q.whiteChecked+" "+(s.nodes+fs.nodes)+" "+q.active+" "+q.forced+" "+q.nodes.toString().replace(" ","")); out.flush(); } r="ok"+n+(near1==0?"":"-near"); }
      catch(VSolver.Out e){r="unsure";} catch(Bad e){r=e.getMessage();} catch(Throwable e){e.printStackTrace();r="err";}
      synchronized(why){why.merge(r,1,Integer::sum);} });
    ex.shutdown(); ex.awaitTermination(9,TimeUnit.HOURS); out.close(); System.out.println(why); } }
