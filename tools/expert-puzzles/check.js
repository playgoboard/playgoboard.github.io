// Plays every line of every Expert puzzle with the site's own code.
const fs=require("fs"),S=__dirname+"/../../js/";global.window=global;global.self=global;try{global.document=undefined}catch{}
global.location={protocol:"file:"};
for(const f of["go-rules.js","go-bot.js","puzzle-solver.js"])(0,eval)(fs.readFileSync(S+f,"utf8"));
window.GO_PUZZLES=[];(0,eval)(fs.readFileSync(process.argv[2]||S+"expert-puzzles.js","utf8"));
const {boardFromDiagram,judge}=GoPuzzleSolver,{FastBoard}=GoBot,L="ABCDEFGHJKLMNOPQRST";let bad=0,lines=0;const count={};
GO_EXPERT_PUZZLES.forEach((p,k)=>{const s=p.rows.length,t=p.targets[0],ti=(s-+t.slice(1))*s+L.indexOf(t[0]);const r=judge(p,[ti]);const fail=m=>{bad++;console.log("puzzle",k,m)};
 count[s+"x"+p.moves]=(count[s+"x"+p.moves]||0)+1;
 let b0=boardFromDiagram(p.rows);if(b0.cells[ti]!==2)fail("target");
 for(let i=0;i<s*s;i++)if(b0.cells[i]&&b0.scanGroup(i,1)===0)fail("no liberties");
 const wins=[];for(let i=0;i<s*s;i++)if(r.moveWins(b0,i,p.moves))wins.push(i);if(wins.length!==1)fail("first moves "+wins.length);
 (function go(b,left){let any=0;for(let i=0;i<s*s;i++){if(!r.moveWins(b,i,left))continue;any++;const n=new FastBoard(s);n.copyFrom(b);n.play(i,1);
   if(n.cells[ti]!==2){lines++;if(left<1)fail("too long");continue;} if(left<=1){fail("not captured in time");continue;}
   const w=r.whiteReply(n,left-1);if(w!==null){if(!n.isLegal(w,2)){fail("illegal reply");continue;}n.play(w,2);}else n.ko=-1; go(n,left-1);} if(!any)fail("stuck");})(b0,p.moves);});
console.log(GO_EXPERT_PUZZLES.length,"puzzles",JSON.stringify(count),lines,"lines played, problems:",bad);process.exit(bad?1:0);
