# Car colouring pages for personal builds: cuts the user's own line drawings in
# ~/Desktop/Drawings app/ into one car per PNG (black lines, white inside, transparent outside).
# Output goes to the git-ignored app/src/debug/assets/cars/ (debug builds only) (+ region maps in carmaps/), so the public repo and APK never hold them.
# Run from the project root: python3 tools/make_cars.py
import os, sys, numpy as np
from PIL import Image
from scipy import ndimage as nd
src = os.path.expanduser("~/Desktop/Drawings app/")
out = sys.argv[1] if len(sys.argv) > 1 else "app/src/debug/assets/cars"
maps = os.path.join(os.path.dirname(out), "carmaps")
os.makedirs(out, exist_ok=True); os.makedirs(maps, exist_ok=True)
F1="678f9f56c1f887b668ed274211d33348.jpg"; F2="f943bf116c833ca38af9128e3c33b706.jpg"
F3="ff989d7844bbf188a4e2d40e34393922.jpg"; F4="canvas.png"
# (file, x0, y0, x1, y1, threshold, thicken)
CROPS = [
 (F1, 0, 85, 736, 490, 200, 1),
 (F2, 20, 440, 702, 810, 150, 0),
 (F3, 20, 90, 350, 340, 160, 0),
 (F3, 360, 90, 668, 310, 160, 0),
 (F3, 10, 380, 350, 585, 160, 0),
 (F3, 350, 325, 668, 585, 160, 0),
 (F3, 25, 590, 340, 755, 160, 0),
 (F3, 345, 595, 668, 885, 160, 0),
 (F3, 20, 810, 350, 990, 160, 0),
 (F3, 340, 895, 672, 1075, 160, 0),
 (F3, 35, 1010, 370, 1190, 160, 0),
 (F4, 40, 130, 1125, 775, 150, 0),
 (F4, 10, 680, 1060, 1375, 150, 0),
 (F4, 35, 1290, 1115, 1900, 150, 0),
]
LONG = 1400
def ball(r):
    yy, xx = np.mgrid[-r:r + 1, -r:r + 1]; return xx * xx + yy * yy <= r * r
GAP, SEED, REACH = 10, 200, 12
def regions(inside):
    """Paint areas: walls grown by GAP close small gaps in the lines; the seeds left over grow back
    over the inside. Cuts that no line backs up (narrow necks like a tyre) are merged again."""
    seeds, n = nd.label(inside & ~nd.binary_dilation(~inside, structure=ball(GAP)))
    sz = np.bincount(seeds.ravel()); sz[0] = 0
    keep = sz >= SEED; keep[0] = False
    remap = np.zeros(n + 1, int); remap[keep] = np.arange(1, keep.sum() + 1)
    lab = remap[seeds]
    four = np.array([[0, 1, 0], [1, 1, 1], [0, 1, 0]], bool)
    while True:
        grown = nd.grey_dilation(lab, footprint=four)
        add = inside & (lab == 0) & (grown > 0)
        if not add.any(): break
        lab[add] = grown[add]
    par = list(range(lab.max() + 1))
    def find(i):
        while par[i] != i: i = par[i]
        return i
    d = ball(REACH)
    for a, sl in enumerate(nd.find_objects(lab), 1):
        if sl is None: continue
        sl = tuple(slice(max(0, q.start - REACH - 1), q.stop + REACH + 1) for q in sl)
        sub = lab[sl]; A = sub == a
        touch = nd.binary_dilation(A) & ~A
        nearA = nd.binary_dilation(A, structure=d) & ~inside[sl]
        for b in np.unique(sub[touch]):
            if b <= a: continue
            op = np.count_nonzero(touch & (sub == b))
            cut = nd.binary_dilation(touch & (sub == b), structure=d, iterations=2)
            if np.count_nonzero(nearA & ~cut & nd.binary_dilation(sub == b, structure=d)) < 2 * op:
                par[find(b)] = find(a)
    _, root = np.unique([find(i) for i in range(len(par))], return_inverse=True)
    lab = root[lab]
    rest, _ = nd.label(inside & (lab == 0))
    lab[rest > 0] = rest[rest > 0] + lab.max()
    return lab

for n, (f, x0, y0, x1, y1, T, thick) in enumerate(CROPS, 1):
    im = Image.open(src + f).convert("L").crop((x0, y0, x1, y1))
    s = LONG / max(im.size)
    im = im.resize((round(im.width * s), round(im.height * s)), Image.LANCZOS)
    g = np.asarray(im).astype(np.int32)
    dark = g < T
    if thick: dark = nd.binary_dilation(dark, iterations=thick)
    lab, k = nd.label(nd.binary_dilation(dark, iterations=2), structure=np.ones((3, 3)))
    sizes = nd.sum(dark, lab, range(1, k + 1))
    main = lab == (1 + int(np.argmax(sizes)))
    yy, xx = np.mgrid[-9:10, -9:10]; disk = xx * xx + yy * yy <= 81
    sil = nd.binary_fill_holes(nd.binary_closing(np.pad(main, 12), structure=disk))[12:-12, 12:-12]
    line = dark & sil
    inner = sil & ~dark
    # drop interior specks under 60 px (become line)
    il, ik = nd.label(inner)
    isz = nd.sum(inner, il, range(1, ik + 1))
    tiny = np.isin(il, 1 + np.nonzero(isz < 60)[0])
    inner &= ~tiny; line |= tiny
    near = nd.binary_dilation(inner, iterations=10)
    d5 = (xx * xx + yy * yy <= 25)[4:-4, 4:-4]
    thick = nd.binary_dilation(nd.binary_opening(line, structure=d5), iterations=2)
    line &= near | thick
    rgba = np.zeros(g.shape + (4,), np.uint8)
    v = np.clip((g - 40) * 255 // max(1, T - 40), 0, 255).astype(np.uint8)
    rgba[line] = np.stack([np.zeros_like(v)] * 3 + [np.full_like(v, 255)], -1)[line]
    rgba[inner, :3] = 255; rgba[inner, 3] = 255
    ys, xs = np.nonzero(rgba[..., 3])
    rgba = rgba[ys.min():ys.max() + 1, xs.min():xs.max() + 1]
    Image.fromarray(rgba, "RGBA").save(f"{out}/car_{n:02d}.png", optimize=True)
    # Region map for CarPage, same inside rule as its fallback: id = R * 256 + G, 0 = line or outside.
    a = rgba.astype(int)
    lab = regions((a[..., 3] >= 128) & ((a[..., 0] * 3 + a[..., 1] * 6 + a[..., 2]) // 10 >= 128))
    rgb = np.zeros(lab.shape + (3,), np.uint8); rgb[..., 0] = lab >> 8; rgb[..., 1] = lab & 255
    Image.fromarray(rgb, "RGB").save(f"{maps}/car_{n:02d}.png", optimize=True)
    print(n, rgba.shape[1], rgba.shape[0], "regions", lab.max())
