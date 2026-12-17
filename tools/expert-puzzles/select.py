import sys,glob,json,collections
# usage: select.py out.js  wanted{size:{n:count}}
L="ABCDEFGHJKLMNOPQRST"
want={s:dict.fromkeys((10,9,8,7,6),999) for s in (13,19)}
P=[]
for f in glob.glob("b_*.txt"):
    for ln in open(f):
        a,b=ln.rstrip("\n").split(" | "); a=a.split(); near,chk,nodes,act,forced,tree=b.split(" ",5)
        size,n=int(a[0]),int(a[4]); P.append(dict(size=size,game=a[1],move=int(a[2]),n=n,target=int(a[5]),ans=int(a[6]),stones=int(a[7]),libs=int(a[8]),board=a[10],near=int(near),act=int(act),forced=int(forced),tree=json.loads(tree)))
def score(p): return p["act"]*2-p["forced"]*0.5-p["near"]*1.5+min(len(p["tree"]),20)*0.2+min(p["libs"],5)*0.6
P.sort(key=lambda p:-score(p))
used=collections.Counter(); seen=[]; out=[]
def dup(p):
    for q in out:
        if q["size"]==p["size"] and q["game"]==p["game"]:
            s=p["size"]; d=max(abs(p["target"]%s-q["target"]%s),abs(p["target"]//s-q["target"]//s))
            if d<=6: return True
    return used[p["game"]]>=2
for size in (13,19):
    for n in (10,9,8,7,6):
        k=0
        for p in P:
            if k>=want[size][n]: break
            if p["size"]!=size or p["n"]!=n or p["near"]>(2 if n>=9 else 0) or p["act"]<n-4 or p["stones"]>25 or dup(p): continue
            out.append(p); used[p["game"]]+=1; k+=1
        print(size,n,k,"of",sum(1 for p in P if p["size"]==size and p["n"]==n))
out.sort(key=lambda p:(p["size"],p["n"],score(p)))
c=lambda i,s:f"{L[i%s]}{s-i//s}"
js='''// The Expert puzzles: capture problems 6 to 10 moves deep on 13x13 and 19x19, found in Dragon's self-play
// games and checked by a much deeper reader than the page's (tools/expert-puzzles/): exactly one first move
// wins, and every White move on the board was tried against every winning line. White never needs a ko.
// Because reading this far is too slow on a phone, each puzzle carries its whole answer (tree): step k is a
// list of Black's winning moves [point, White's answer (-1 = pass), next step], or [point] when it captures.
// Rated puzzles knows them by their place in this list, so add new ones at the END.
// [size, moves, target, board from the top left (X Black, O White), tree]
(function () {
  const DATA = [
'''
js+="".join(f'  [{p["size"]},{p["n"]},"{c(p["target"],p["size"])}","{p["board"].translate(str.maketrans("012",".XO"))}",{json.dumps(p["tree"],separators=(",",":"))}],\n' for p in out)
js+='''  ];
  window.GO_EXPERT_PUZZLES = DATA.map(([size, moves, target, cells, tree]) => ({
    kind: moves === 10 ? "master" : "expert", level: "expert", moves, targets: [target], tree,
    rows: Array.from({ length: size }, (_, y) => cells.slice(y * size, y * size + size)),
  }));
  if (window.GO_PUZZLES) window.GO_PUZZLES.push(...window.GO_EXPERT_PUZZLES); // after all the others: their numbers are saved
})();
'''
open(sys.argv[1],"w",encoding="utf-8").write(js); json.dump(out,open("chosen.json","w")); print(len(out),"puzzles",len(js),"bytes")
