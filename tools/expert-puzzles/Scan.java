import java.util.*; import java.util.concurrent.*; import java.util.concurrent.atomic.*; import java.nio.file.*; import java.io.*;
/** Finds groups Black catches in exactly 6..10 moves with one right first move. */
class Scan { public static void main(String[] a) throws Exception {
  int step=Integer.parseInt(a[2]), min=Integer.parseInt(a[3]); long lim=Long.parseLong(a[4]);
  List<String> lines=Files.readAllLines(Path.of(a[0])); PrintWriter out=new PrintWriter(new FileWriter(a[1]));
  ExecutorService ex=Executors.newFixedThreadPool(14); AtomicInteger done=new AtomicInteger(); int[] hist=new int[12]; AtomicInteger multi=new AtomicInteger(),lost=new AtomicInteger(),uns=new AtomicInteger(); long t0=System.currentTimeMillis();
  for(String ln:lines){ String[] f=ln.split(" "); if(Integer.parseInt(f[2])%step!=0) continue; 
   ex.submit(()->{ try{ int size=Integer.parseInt(f[0]); for(int sw=0;sw<2;sw++){ 
     Solver.B b=Solver.board(size,f[5],sw==1); boolean[] seen=new boolean[Solver.N]; Solver u=new Solver(0,false,0);
     for(int i=0;i<size*size;i++){ int p=Solver.pt(size,i); if(b.c[p]!=2||seen[p])continue; int[] g=u.chain(b,p); for(int j=0;j<g[0];j++)seen[g[2+j]]=true;
       if(g[0]<3||g[1]<2||g[1]>7) continue; Solver s=new Solver(p,false,lim); int n=0; 
       try{ for(int k=g[1];k<=10;k++){ if(s.black(b,k)){n=k;break;} } }catch(Solver.Out e){uns.incrementAndGet();continue;}
       if(n==0){lost.incrementAndGet();continue;} synchronized(hist){hist[n]++;} if(n<min) continue;
       int wins=0,ans=0; s.limit=s.nodes+lim*3; try{ int[] l=s.blackMoves(b,n,0); for(int m=1;m<=l[0]&&wins<2;m++){Solver.B c=s.play(b,l[m],1); if(c!=null&&s.white(c,n-1)){wins++;ans=l[m];}} }catch(Solver.Out e){uns.incrementAndGet();continue;}
       if(wins!=1){multi.incrementAndGet();continue;}
       synchronized(out){ StringBuilder q=new StringBuilder(); for(int z=0;z<size*size;z++)q.append(b.c[Solver.pt(size,z)]); out.println(size+" "+f[1]+" "+f[2]+" "+sw+" "+n+" "+i+" "+Solver.idx(size,ans)+" "+g[0]+" "+g[1]+" "+s.nodes+" "+q); out.flush(); } } } }catch(Throwable e){e.printStackTrace();}
     int d=done.incrementAndGet(); if(d%2000==0) System.out.println(d+" "+(System.currentTimeMillis()-t0)/1000+"s"); }); }
  ex.shutdown(); ex.awaitTermination(9,TimeUnit.HOURS); out.close(); System.out.println("pos "+done+" hist "+Arrays.toString(hist)+" multi "+multi+" lost "+lost+" unsure "+uns+" "+(System.currentTimeMillis()-t0)/1000+"s"); } }
