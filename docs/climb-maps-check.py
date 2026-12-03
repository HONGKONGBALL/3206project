"""Builds the seven Tower Climb map files from routes and blocked zones and prints build-space metrics."""
import math, sys, os
COLS, ROWS = 20, 12
OUT = sys.argv[1] if len(sys.argv) > 1 else "maps"
MAPS = {
 "mill_stream": dict(routes=[[(0,1),(17,1),(17,5),(2,5),(2,9),(19,9)]],
   blocked=[(0,10,6,11),(19,0,19,7),(0,0,4,0),(8,3,10,3),(18,10,19,11),(0,6,0,8),(5,7,6,7),(13,3,13,3),(18,2,18,4),(18,8,19,8),(17,6,18,7),(16,7,16,7),(17,8,17,8)]),
 "old_crossroads": dict(routes=[[(0,3),(6,3),(6,6),(10,6),(10,9),(16,9),(16,5),(19,5)],[(13,0),(13,3),(10,3),(10,6),(10,9),(16,9),(16,5),(19,5)]],
   blocked=[(0,0,3,1),(15,0,19,2),(0,8,4,11),(11,4,12,5),(17,6,19,8),(12,10,15,11),(8,8,8,8),(0,5,2,6),(7,0,9,1),(18,3,19,4),(17,10,19,11),(13,7,14,7),(0,2,1,2),(16,3,17,4)]),
 "frozen_lake": dict(routes=[[(0,1),(18,1),(18,10),(2,10),(2,4),(14,4),(14,7),(6,7)]],
   blocked=[(4,5,12,6),(8,8,13,9),(5,2,9,3),(0,0,7,0),(12,0,19,0),(19,1,19,11),(0,11,19,11),(16,5,17,7),(0,5,0,10),(3,8,4,9),(5,7,5,7)]),
 "twin_passes": dict(routes=[[(0,2),(7,2),(7,4),(13,4),(13,2),(17,2),(17,5),(19,5)],[(0,9),(5,9),(5,7),(11,7),(11,9),(17,9),(17,5),(19,5)]],
   blocked=[(0,5,7,6),(11,5,16,6),(0,0,5,0),(8,0,12,1),(14,0,19,0),(18,1,19,4),(0,11,3,11),(13,11,19,11),(18,6,19,10),(6,10,10,11),(0,3,2,4),(0,7,1,8),(0,1,1,1)]),
 "lava_switchback": dict(routes=[[(0,6),(4,6),(4,3),(8,3),(8,8),(12,8),(12,4),(16,4),(16,7),(19,7)]],
   blocked=[(0,0,3,2),(0,8,6,11),(10,0,14,2),(17,0,19,3),(13,9,19,11),(5,0,8,1),(7,4,7,5),(13,7,13,8),(9,10,12,11),(0,3,3,5),(18,5,19,6),(17,4,18,4),(17,5,17,6)]),
 "caldera_fork": dict(routes=[[(0,5),(4,5),(4,2),(13,2),(13,5),(16,5),(16,8),(19,8)],[(0,5),(4,5),(4,9),(13,9),(13,5),(16,5),(16,8),(19,8)]],
   blocked=[(5,3,12,4),(5,7,12,8),(5,5,5,6),(12,5,12,6),(0,0,2,3),(15,0,19,3),(0,7,2,11),(6,11,12,11),(17,10,19,11),(14,10,15,11),(18,4,19,7),(7,0,10,0),(17,5,17,7),(0,4,1,4)]),
 "spire_gate": dict(routes=[[(0,1),(6,1),(6,5),(19,5)],[(0,10),(6,10),(6,6),(16,6),(16,5),(19,5)]],
   blocked=[(0,3,4,8),(10,0,19,1),(10,10,19,11),(17,6,19,7),(0,0,1,0),(0,11,1,11),(8,3,8,3),(12,4,12,4),(15,3,15,3),(9,8,9,8),(13,7,13,7),(18,8,19,9),(18,2,19,3)]),
}
def expand(wp):
    t=[wp[0]]
    for (a,b),(c,d) in zip(wp,wp[1:]):
        assert a==c or b==d
        n=abs(c-a)+abs(d-b)
        for i in range(1,n+1):
            t.append((a+(c-a)*i//n if a!=c else a, b+(d-b)*i//n if b!=d else b))
    return t
for name,m in MAPS.items():
    lanes=[expand(r) for r in m["routes"]]
    road=set(t for l in lanes for t in l)
    g=[["." for _ in range(COLS)] for _ in range(ROWS)]
    for (c0,r0,c1,r1) in m["blocked"]:
        for r in range(r0,r1+1):
            for c in range(c0,c1+1):
                assert (c,r) not in road,(name,c,r)
                g[r][c]="X"
    for (c,r) in road: g[r][c]="#"
    for l in lanes:
        g[l[0][1]][l[0][0]]="S"; g[l[-1][1]][l[-1][0]]="B"
    build=[(c,r) for r in range(ROWS) for c in range(COLS) if g[r][c]=="."]
    d=lambda a,b: math.hypot(a[0]-b[0],a[1]-b[1])
    near=[t for t in build if min(d(t,x) for x in road)<=2.0]
    # exclusive tiles per lane
    excl=[set(l)-set().union(*[set(o) for o in lanes if o is not l]) if len(lanes)>1 else set() for l in lanes]
    def double(t):
        for li,l in enumerate(lanes):
            idx=[i for i,x in enumerate(l) if d(t,x)<=3.5]
            if idx and max(idx)-min(idx)>=6:
                # must be non-contiguous coverage or long span: require a gap (two separate passes)
                s=sorted(idx)
                if any(b-a>=6 for a,b in zip(s,s[1:])): return True
        if len(lanes)>1:
            hit=[any(d(t,x)<=3.5 for x in e) for e in excl]
            if sum(hit)>=2: return True
        return False
    dbl=[t for t in build if double(t)]
    os.makedirs(OUT,exist_ok=True)
    with open(os.path.join(OUT,name+".txt"),"w") as f:
        for row in g: f.write("".join(row)+"\n")
        for r in m["routes"]: f.write("route: "+" ".join("(%d,%d)"%p for p in r)+"\n")
    print(name,"lanes",[len(l)-1 for l in lanes],"road",len(road),"buildable",len(build),"near2",len(near),"double",len(dbl))
    print("\n".join("".join(r) for r in g))
