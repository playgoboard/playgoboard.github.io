const {spawn}=require("child_process"); const fs=require("fs");
const SITE=__dirname+"/../../";
global.self=global; (0,eval)(fs.readFileSync(SITE+"js/nn-features.js","utf8"));
const py=spawn("python",[__dirname+"/nnserver.py",SITE+"models/dragon-b10c128.onnx"],{stdio:["pipe","pipe","inherit"]});
let chunks=[],have=0,want=0,res=null;
py.stdout.on("data",c=>{chunks.push(c);have+=c.length;if(res&&have>=want){const b=Buffer.concat(chunks);chunks=[];have=0;const r=res;res=null;r(b);}});
async function evalBatch(list){const size=list[0].size,n=size*size,c=list.length;
 const bin=new Float32Array(c*22*n),glob=new Float32Array(c*19);
 list.forEach((p,k)=>GoNN.encode(p,bin.subarray(k*22*n,(k+1)*22*n),glob.subarray(k*19,(k+1)*19)));
 const h=Buffer.alloc(8);h.writeInt32LE(size,0);h.writeInt32LE(c,4);want=c*(2*n+1)*4;
 const pr=new Promise(r=>res=r);py.stdin.write(h);py.stdin.write(Buffer.from(bin.buffer));py.stdin.write(Buffer.from(glob.buffer));
 const b=await pr;const f=new Float32Array(b.buffer.slice(b.byteOffset,b.byteOffset+b.length));
 return list.map((p,k)=>({policy:f.subarray(k*(n+1),(k+1)*(n+1)),own:f.subarray(c*(n+1)+k*n,c*(n+1)+(k+1)*n)}));}
module.exports={evalBatch,stop:()=>py.kill()};
