const {evalBatch,stop}=require("./nn.js");const fs=require("fs");
const [size,games,out,temp,seed]=[+process.argv[2],+process.argv[3],process.argv[4],+process.argv[5],process.argv[6]];
(async()=>{const maxM=size==19?230:130,n=size*size;let L=[];const t0=Date.now();
 for(let g=0;g<games;g++)L.push({id:seed+"-"+g,pos:{size,board:new Int8Array(n),toPlay:1,ko:-1,moves:[],boards:[]}});
 const w=fs.createWriteStream(out);
 for(let m=0;m<maxM&&L.length;m++){const ev=await evalBatch(L.map(l=>l.pos));const keep=[];
  L.forEach((l,k)=>{const p=ev[k].policy,pos=l.pos;let mx=-1e9;const c=[];
   for(let i=0;i<=n;i++){const at=i==n?-1:i;if(at>=0&&pos.board[at])continue;if(p[i]>mx)mx=p[i];c.push([at,p[i]]);}
   let sum=0;for(const x of c){x[1]=Math.exp((x[1]-mx)/temp);if(x[1]<0.01)x[1]=0;sum+=x[1];}
   for(let tr=0;tr<10;tr++){let r=Math.random()*sum,pick=-1;for(const x of c){r-=x[1];if(r<=0){pick=x[0];break;}}
    if(pick<0)return;const nx=GoNN.play(pos,pick);if(!nx)continue;l.pos=nx;nx.moves=nx.moves.slice(-6);keep.push(l);
    if(m>25)w.write(`${size} ${l.id} ${m} ${nx.toPlay} ${nx.ko} ${Array.from(nx.board).join("")}\n`);return;}});
  L=keep;if(m%40==0)console.log(m,L.length,((Date.now()-t0)/1000|0)+"s");}
 w.end(()=>{stop();process.exit();});})();
