import java.util.*;
/** Capture reader: can Black take the target within n Black moves whatever White does?
 *  White may always retake a ko (as if it had endless ko threats), so no puzzle depends on a ko. */
final class VSolver {
  static final int W=21, N=W*W; static final int[] D={1,-1,W,-W};
  static final long[][] Z=new long[3][N]; static final long[] ZKO=new long[N]; static final long ZT;
  static { Random r=new Random(7); for(long[] a:Z) for(int i=0;i<N;i++) a[i]=r.nextLong(); for(int i=0;i<N;i++) ZKO[i]=r.nextLong(); ZT=r.nextLong(); }
  static final class Out extends RuntimeException { Out(){super(null,null,false,false);} }
  static final class B { byte[] c=new byte[N]; int ko=-1; long h; 
    B copy(){B b=new B();b.c=c.clone();b.ko=ko;b.h=h;return b;} }
  final int target; final boolean wideB,wideW; long nodes, limit;
  static final int TB=20;  static final ThreadLocal<long[]> TK=ThreadLocal.withInitial(()->new long[1<<TB]); static final ThreadLocal<int[]> TV=ThreadLocal.withInitial(()->new int[1<<TB]);
  static final java.util.concurrent.atomic.AtomicLong SALT=new java.util.concurrent.atomic.AtomicLong(1);
  final long[] tk=new long[1<<TB]; final int[] tv=new int[1<<TB]; final long salt=SALT.getAndIncrement()*0x9E3779B97F4A7C15L;
  VSolver(int target, boolean wide, long limit){this(target,wide,wide,limit);}
  VSolver(int target, boolean wideB, boolean wideW, long limit){this.target=target;this.wideB=wideB;this.wideW=wideW;this.limit=limit;}

  // ---- groups ----
  final int[] mark=new int[N]; int stamp=0;
  int[] chain(B b,int p){ // [stones, libs, stones..., libs...]
    int s=++stamp; byte col=b.c[p]; int[] st=q1, lb=q2; int ns=1,nl=0; st[0]=p; mark[p]=s;
    for(int k=0;k<ns;k++) for(int d:D){int q=st[k]+d; if(mark[q]==s) continue; byte v=b.c[q]; if(v==0){mark[q]=s;lb[nl++]=q;} else if(v==col){mark[q]=s;st[ns++]=q;}}
    int[] r=new int[2+ns+nl]; r[0]=ns;r[1]=nl;System.arraycopy(st,0,r,2,ns);System.arraycopy(lb,0,r,2+ns,nl);return r; }
  final int[] q0=new int[N],q1=new int[N],q2=new int[N];
  int libs(B b,int p,int max){ int s=++stamp,ns=1,nl=0; byte col=b.c[p]; q0[0]=p;mark[p]=s;
    for(int k=0;k<ns;k++) for(int d:D){int q=q0[k]+d; if(mark[q]==s) continue; byte v=b.c[q]; if(v==0){mark[q]=s;if(++nl>=max)return nl;} else if(v==col){mark[q]=s;q0[ns++]=q;}}
    return nl; }
  B play(B b,int p,int col){ // null if illegal
    if(b.c[p]!=0||(col==1&&p==b.ko)) return null;
    B n=b.copy(); n.c[p]=(byte)col; n.h^=Z[col][p]; n.ko=-1; int opp=3-col,cap=0,at=-1;
    for(int d:D){int q=p+d; if(n.c[q]==opp&&libs(n,q,1)==0){ int[] g=chain(n,q); for(int i=0;i<g[0];i++){n.c[g[2+i]]=0;n.h^=Z[opp][g[2+i]];} cap+=g[0];at=q; }}
    if(cap==0&&libs(n,p,1)==0) return null;
    if(cap==1){ int[] g=chain(n,p); if(g[0]==1&&g[1]==1) n.ko=at; }
    return n; }

  // ---- reading. TT: low byte = most moves proven to fail, high byte = fewest proven to work, then best move ----
  long key(B b,boolean black){ long h=b.h^salt; if(black){h^=ZT; if(b.ko>=0) h^=ZKO[b.ko];} return h; }
  int look(long k){ int i=(int)(k>>>(64-TB)); return tk[i]==k?tv[i]:0xFF00; }
  void put(long k,boolean win,int n,int mv){ int i=(int)(k>>>(64-TB)); int v=tk[i]==k?tv[i]:0xFF00; int f=v&255,w=(v>>8)&255; if(win)w=Math.min(w,n);else f=Math.max(f,n);
    tk[i]=k; tv[i]=f|w<<8|(mv>0?mv:(v>>>16))<<16; }

  void add(int[] l,B b,int m){ if(b.c[m]!=0) return; for(int i=1;i<=l[0];i++) if(l[i]==m) return; if(l[0]<158) l[++l[0]]=m; }

  int[] blackMoves(B b,int n,int hint){
    int[] t=chain(b,target); int L=t[1],slack=n-L; int[] l=new int[160]; if(hint>0&&b.c[hint]==0) add(l,b,hint);
    for(int i=0;i<L;i++) add(l,b,t[2+t[0]+i]);
    if(slack>=1){
      int s=0; int[] seen=new int[64];
      for(int i=0;i<t[0];i++) for(int d:D){int q=t[2+i]+d; if(b.c[q]!=1) continue; helpBlack(b,l,q,seen,wideB?3:2);}
      for(int i=0;i<L;i++) for(int d:D){int q=t[2+t[0]+i]+d; if(b.c[q]==0) add(l,b,q); else if(b.c[q]==1) helpBlack(b,l,q,seen,2);}
      if(wideB) for(int i=0;i<L;i++) for(int d:D) for(int e:D){int q=t[2+t[0]+i]+d; if(b.c[q]==0&&b.c[q+e]==0) add(l,b,q+e);}
    }
    return l; }
  void helpBlack(B b,int[] l,int q,int[] seen,int max){
    if(libs(b,q,max+1)>max) return; int[] a=chain(b,q); int id=a[2]; for(int i=0;i<a[0];i++) id=Math.min(id,a[2+i]);
    for(int i=1;i<=seen[0];i++) if(seen[i]==id) return; if(seen[0]<60) seen[++seen[0]]=id;
    for(int i=0;i<a[1];i++) add(l,b,a[2+a[0]+i]);
    for(int i=0;i<a[0];i++) for(int d:D){int w=a[2+i]+d; if(b.c[w]!=2||libs(b,w,3)>(wideB?2:1)) continue; int[] g=chain(b,w); for(int j=0;j<g[1];j++) add(l,b,g[2+g[0]+j]);}
  }
  boolean black(B b,int n){
    if(n<=0) return false; int L=libs(b,target,n+1); if(L>n) return false;
    if(L==1){ int[] t=chain(b,target); if(t[2+t[0]]!=b.ko) return true; }
    if(++nodes>limit) throw new Out();
    long k=key(b,true); int v=look(k); if((v&255)>=n) return false; if(((v>>8)&255)<=n) return true;
    int[] l=blackMoves(b,n,v>>>16);
    for(int i=1;i<=l[0];i++){ B c=play(b,l[i],1); if(c!=null&&white(c,n-1)){put(k,true,n,l[i]);return true;} }
    put(k,false,n,0); return false; }

  int[] whiteMoves(B b,int hint){
    int[] t=chain(b,target); int L=t[1]; int[] l=new int[160]; if(hint>0&&b.c[hint]==0) add(l,b,hint);
    for(int i=0;i<L;i++) add(l,b,t[2+t[0]+i]);
    int[] seen=new int[64]; int max=wideW?5:3;
    for(int i=0;i<t[0];i++) for(int d:D){int q=t[2+i]+d; if(b.c[q]==1) fight(b,l,q,seen,max);}
    for(int i=0;i<L;i++) for(int d:D){int q=t[2+t[0]+i]+d; if(b.c[q]==0){ add(l,b,q);
        for(int e:D){ int r=q+e; if(b.c[r]==1) fight(b,l,r,seen,wideW?3:2); else if(wideW&&b.c[r]==0) add(l,b,r);} }
      else if(b.c[q]==1) fight(b,l,q,seen,wideW?4:2);
      else if(b.c[q]==2&&mark[q]!=-9){ int[] g=libs(b,q,4)<=3?chain(b,q):null; if(g!=null) for(int j=0;j<g[1];j++) add(l,b,g[2+g[0]+j]); } }
    return l; }
  void fight(B b,int[] l,int q,int[] seen,int max){
    int c=libs(b,q,max+1); if(c>max) return; int[] a=chain(b,q); int id=a[2]; for(int i=0;i<a[0];i++) id=Math.min(id,a[2+i]);
    for(int i=1;i<=seen[0];i++) if(seen[i]==id) return; if(seen[0]<60) seen[++seen[0]]=id;
    for(int i=0;i<a[1];i++) add(l,b,a[2+a[0]+i]);
    if(wideW&&c<=3) for(int i=0;i<a[1];i++) for(int d:D) if(b.c[a[2+a[0]+i]+d]==0) add(l,b,a[2+a[0]+i]+d);
    for(int i=0;i<a[0];i++) for(int d:D){int w=a[2+i]+d; if(b.c[w]!=2||libs(b,w,4)>(wideW?3:2)) continue; int[] g=chain(b,w); for(int j=0;j<g[1];j++) add(l,b,g[2+g[0]+j]);}
  }
  /** White to move, Black has n moves left. */
  boolean white(B b,int n){
    if(b.c[target]!=2) return true; if(n<=0) return false; if(libs(b,target,n+1)>n) return false;
    if(++nodes>limit) throw new Out();
    long k=key(b,false); int v=look(k); if((v&255)>=n) return false; if(((v>>8)&255)<=n) return true;
    B p=b.ko>=0?b.copy():b; p.ko=-1;
    if(!black(p,n)){put(k,false,n,0);return false;}
    int[] l=whiteMoves(b,v>>>16); B[] c=new B[l[0]+1]; 
    for(int i=1;i<=l[0];i++){ c[i]=play(b,l[i],2); if(c[i]!=null&&libs(c[i],target,n+1)>n){put(k,false,n,l[i]);return false;} }
    for(int i=1;i<=l[0];i++) if(c[i]!=null&&!black(c[i],n)){put(k,false,n,l[i]);return false;}
    put(k,true,n,0); return true; }

  static B board(int size,String s,boolean swap){ B b=new B(); Arrays.fill(b.c,(byte)3); for(int y=0;y<size;y++)for(int x=0;x<size;x++){int v=s.charAt(y*size+x)-'0'; if(swap&&v>0)v=3-v; int p=(y+1)*W+x+1; b.c[p]=(byte)v; if(v>0)b.h^=Z[v][p];} return b; }
  static int pt(int size,int i){return (i/size+1)*W+i%size+1;}
  static int idx(int size,int p){return (p/W-1)*size+p%W-1;}
}
