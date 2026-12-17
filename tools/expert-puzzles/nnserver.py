import sys, struct, numpy as np, onnxruntime as ort
o=ort.SessionOptions(); o.intra_op_num_threads=8
s=ort.InferenceSession(sys.argv[1],o,providers=["CPUExecutionProvider"])
i,w=sys.stdin.buffer,sys.stdout.buffer
def rd(n):
    b=b""
    while len(b)<n:
        c=i.read(n-len(b))
        if not c: sys.exit()
        b+=c
    return b
while True:
    size,cnt=struct.unpack("<ii",rd(8))
    a=np.frombuffer(rd(cnt*22*size*size*4),np.float32).reshape(cnt,22,size,size)
    g=np.frombuffer(rd(cnt*19*4),np.float32).reshape(cnt,19)
    p,own=s.run(["policy","ownership"],{"bin_input":a,"global_input":g})
    w.write(p.astype("<f4").tobytes()); w.write(np.tanh(own).astype("<f4").tobytes()); w.flush()
