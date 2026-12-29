"""The logo: a dagger, still glowing from the forge, on an anvil.

python3 tools/make_logo.py <folder with anvil.png, anvil_top.png and ascii.png from the game> [big.png]
"""
import sys
import numpy as np
from PIL import Image, ImageFilter

TEXTURES = sys.argv[1]
W = 1600  # drawn this large and scaled down once, so that slanted edges are smooth and pixels stay square


def turn(axis, degrees):
    c, s = np.cos(np.radians(degrees)), np.sin(np.radians(degrees))
    return np.array({'x': [[1, 0, 0], [0, c, -s], [0, s, c]], 'y': [[c, 0, s], [0, 1, 0], [-s, 0, c]], 'z': [[c, -s, 0], [s, c, 0], [0, 0, 1]]}[axis])


class Scene:
    def __init__(self, view, scale, centre):
        self.view, self.scale, self.centre = view, scale, np.array(centre)
        self.color = np.zeros((W, W, 3), np.uint8)
        self.depth = np.full((W, W), -np.inf)
        self.light = np.array([-0.25, 0.62, 0.75])

    def quad(self, corners, color, glow):
        p = corners @ self.view.T
        normal = np.cross(p[1] - p[0], p[3] - p[0])
        if normal[2] <= 1e-9:
            return
        normal /= np.linalg.norm(normal)
        shade = 1 if glow else 0.62 + 0.78 * max(0, normal @ self.light)
        xy = p[:, :2] * [self.scale, -self.scale] + self.centre
        lo, hi = np.maximum(np.floor(xy.min(0)).astype(int), 0), np.minimum(np.ceil(xy.max(0)).astype(int) + 1, W)
        if (hi <= lo).any():
            return
        xs, ys = np.meshgrid(np.arange(lo[0], hi[0]) + 0.5, np.arange(lo[1], hi[1]) + 0.5)
        a, b = xy[1] - xy[0], xy[3] - xy[0]
        det = a[0] * b[1] - a[1] * b[0]
        dx, dy = xs - xy[0][0], ys - xy[0][1]
        u, v = (dx * b[1] - dy * b[0]) / det, (dy * a[0] - dx * a[1]) / det
        z = p[0][2] + u * (p[1][2] - p[0][2]) + v * (p[3][2] - p[0][2])
        box = np.s_[lo[1]:hi[1], lo[0]:hi[0]]
        e = 0.004
        hit = (u >= -e) & (u <= 1 + e) & (v >= -e) & (v <= 1 + e) & (z > self.depth[box])
        self.depth[box][hit] = z[hit]
        self.color[box][hit] = np.clip(np.array(color) * shade, 0, 255)

    def voxels(self, cells, place, glow=False):
        """cells: {(x, y, z): colour}; place: turns a corner of that grid into a point of the scene."""
        for (x, y, z), color in cells.items():
            for side, a, b in (((1, 0, 0), (0, 1, 0), (0, 0, 1)), ((0, 1, 0), (0, 0, 1), (1, 0, 0)), ((0, 0, 1), (1, 0, 0), (0, 1, 0))):
                for way in (1, -1):
                    if (x + side[0] * way, y + side[1] * way, z + side[2] * way) in cells:
                        continue
                    a_, b_ = (np.array(a), np.array(b)) if way > 0 else (np.array(b), np.array(a))
                    at = np.array([x, y, z]) + (np.array(side) if way > 0 else 0)
                    self.quad(np.array([place(at), place(at + a_), place(at + a_ + b_), place(at + b_)], float), color, glow)

    def image(self):
        solid = Image.fromarray(np.where(np.isfinite(self.depth), 255, 0).astype(np.uint8))
        return Image.fromarray(self.color), solid


def pixels(name):
    image = np.array(Image.open(f'{TEXTURES}/{name}.png').convert('RGBA'))
    return {(x, y): tuple(int(c) for c in image[y, x, :3]) for y in range(image.shape[0]) for x in range(image.shape[1]) if image[y, x, 3] > 60}


view = turn('x', 24) @ turn('y', -32)
SCALE = 38

# The anvil, one cube for each pixel of the game's own model, in the colours of its texture.
side, top = pixels('anvil'), pixels('anvil_top')
anvil = {}
for (x0, y0, z0), (x1, y1, z1) in (((2, 0, 2), (14, 4, 14)), ((4, 4, 3), (12, 5, 13)), ((6, 5, 4), (10, 10, 12)), ((3, 10, 0), (13, 16, 16))):
    for x in range(x0, x1):
        for y in range(y0, y1):
            for z in range(z0, z1):
                base = top.get((x, z)) if y == 15 else None
                anvil[(z, y, x)] = tuple(min(255, int(c * 1.25) + 12) for c in base or side.get((z, 15 - y), (68, 68, 68)))
scene = Scene(view, SCALE, (W * 0.5, W * 0.51))
scene.voxels(anvil, lambda p: (p[0] - 8, p[1] - 14.5, p[2] - 8))

# The dagger, point down. The blade is hot, most of all at the point.
image = np.array(Image.open('src/main/resources/assets/forgedtofit/textures/item/iron_dagger.png').convert('RGBA'))
dagger = {(x, 15 - y): tuple(int(c) for c in image[y, x, :3]) for y in range(16) for x in range(16) if image[y, x, 3] > 60}
far = max(x + y for x, y in dagger)
hot, cold = {}, {}
for (x, y), color in dagger.items():
    heat = np.clip((x + y - 13) / (far - 13), 0, 1)
    bright = 0.75 + 0.45 * sum(color) / 765
    if heat > 0:
        glow = np.array([225, 60, 20]) * (1 - heat) + np.array([255, 214, 90]) * heat
        mix = min(1, heat * 2.2)
        color = tuple(np.clip((np.array(color) * (1 - mix) + glow * mix) * bright, 0, 255))
    (hot if heat > 0.25 else cold)[(x, y, 0)] = color
half = 0.5 ** 0.5
SIZE = 1.25


def standing(p):
    along, across = (p[0] + p[1]) * half, (p[0] - p[1]) * half
    return across * SIZE + 0.2, 1.3 + ((far + 2) * half - along) * SIZE, (p[2] - 0.5) * 1.6


scene.voxels(cold, standing)
scene.voxels(hot, standing, glow=True)

# Sparks from the point.
rng = np.random.default_rng(5)
for i in range(16):
    angle, reach = rng.uniform(0.1, np.pi - 0.1), rng.uniform(3.5, 9)
    x, y, size = np.cos(angle) * reach * 1.15, 1.6 + np.sin(angle) * reach * 0.62, rng.uniform(0.35, 0.75)
    scene.voxels({(0, 0, 0): ((255, 226, 110), (255, 170, 50), (255, 110, 30))[i % 3]}, lambda p: (x + p[0] * size, y + p[1] * size, 3 + p[2] * size), glow=True)

# Behind it all: the dark of a smithy, lit from the point of the blade.
ys, xs = np.mgrid[0:W, 0:W] / W
t = np.clip(np.hypot(xs - 0.5, ys - 0.5) / 0.75, 0, 1)[..., None]
wall = np.array([176, 74, 52]) * (1 - t) + np.array([74, 26, 34]) * t
light = np.exp(-((xs - 0.5) ** 2 + (ys - 0.42) ** 2) / (2 * 0.2 ** 2))[..., None] * 0.8
img = Image.fromarray((wall * (1 - light) + np.array([255, 176, 74]) * light).astype(np.uint8))


def put(image, solid, blur=26, drop=(-14, 30)):
    shade = Image.new('L', (W, W), 0)
    shade.paste(solid, drop)
    img.paste((36, 10, 14), (0, 0), shade.filter(ImageFilter.GaussianBlur(blur)).point(lambda v: v * 6 // 10))
    img.paste(image, (0, 0), solid)


put(*scene.image())

# The name in the game's own letters, with the light from above.
sheet = np.array(Image.open(f'{TEXTURES}/ascii.png').convert('RGBA'))[..., 3] > 0


def letter(char):
    row, column = ord(char) // 16 * 8, ord(char) % 16 * 8
    dots = sheet[row:row + 7, column:column + 8]
    return dots[:, :np.nonzero(dots.any(0))[0].max() + 1]


def write(text, scale, y, top, bottom):
    name = Scene(turn('x', 14), scale, (W * 0.5, W * y))
    glyphs = [letter(c) if c != ' ' else np.zeros((7, 3), bool) for c in text]
    left = -(sum(g.shape[1] + 1 for g in glyphs) - 1) / 2
    for dots in glyphs:
        cells = {(x, 6 - row, 0): tuple(int(b + (t - b) * (6 - row) / 6) for t, b in zip(top, bottom)) for row, x in zip(*np.nonzero(dots))}
        name.voxels(cells, lambda p: (left + p[0], p[1] - 3.5, (p[2] - 0.5) * 1.8))
        left += dots.shape[1] + 1
    image, solid = name.image()
    put(Image.new('RGB', (W, W), (52, 16, 22)), solid.filter(ImageFilter.MaxFilter(25)), 16, (0, 16))
    img.paste(image, (0, 0), solid)


write('FORGED', 34, 0.775, (255, 232, 96), (240, 120, 30))
write('TO FIT', 26, 0.92, (255, 255, 255), (214, 206, 204))

img.resize((400, 400), Image.LANCZOS).save('src/main/resources/logo.png')
if len(sys.argv) > 2:
    img.resize((800, 800), Image.LANCZOS).save(sys.argv[2])
