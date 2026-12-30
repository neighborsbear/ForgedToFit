"""Draws every texture of the mod. Run from the repository: python3 tools/make_textures.py"""
import os
import random
from PIL import Image

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src/main/resources/assets/forgedtofit/textures')

# Outline, dark, middle, light, shine
METAL = {
    'wooden': ('#2c1e0e', '#4f3a1c', '#6e5328', '#8f6f3a', '#ad8a4e'),
    'stone': ('#333333', '#565656', '#787878', '#979797', '#b4b4b4'),
    'iron': ('#3a3a3a', '#7d7d7d', '#b0b0b0', '#d8d8d8', '#ffffff'),
    'golden': ('#5f3a0a', '#b26411', '#e0a02a', '#f8d64e', '#fff6a5'),
    'diamond': ('#0c3a38', '#1a8a80', '#33c0b2', '#6eeadb', '#d3fff8'),
    'netherite': ('#1b181a', '#312c30', '#4a4248', '#625860', '#85787f'),
    'copper': ('#4e2415', '#98472d', '#c4643f', '#e28a63', '#fbc29f'),
}
WOOD = ('#281a0b', '#49341a', '#684c26', '#896a36')
LEATHER = ('#33180c', '#5b2f18', '#7d4526', '#a0623b')

# a-e: the metal, 1-4: the wood, p-s: leather, others: see EXTRA
EXTRA = {'w': '#ffffff', 'v': '#e6e6ee', 'u': '#c3c4d3', 't': '#9698ae', 'k': '#6a6c80',
         'G': '#f8d64e', 'g': '#d2952a', 'y': '#fff6a5', 'o': '#7a4a10',
         'R': '#b3372e', 'x': '#7c1f1d', 'B': '#7fa6c9'}

ART = {
'dagger': '''
..............a.
.............aea
............adea
............acea
...........adca.
..........adcea.
.........accea..
......a.accea...
.....acacbcea...
....1accbcea....
...131abcea.....
..1321.adea.....
.ab21..aaa......
.acb............
.aa.............
................''',
'rapier': '''
..............ae
.............ada
............ada.
...........ada..
..........ada...
.........ada....
........ada.....
..aaa..ada......
.acdcaada.......
.ad..aca........
.ac.aabca.......
.aaaa1acca......
...131..ca......
..131.aaca......
.aa1..aaa.......
.aa.............''',
'scythe': '''
...aaaaaa.......
..addddddaa.....
.addccbbbccaa31.
.adca....aabb31.
adca.......131..
aca.......131...
ada......131....
aa......131.....
a......131......
......131.......
.....131........
....1331........
...131.1........
..131...........
.121............
.11.............''',
'hammer': '''
......aaa.......
.....adeaa......
....adeddca.....
...adeddccba....
...aaddccccba...
....aacccccbba..
......acccbbbba.
.....131cbbbbba.
....131.abbbba..
...131...abba...
..131.....aa....
.131............
131.............
121.............
11..............
................''',
'gauntlet': '''
................
.....aa.aa......
....adeadeaa....
...aadeadeadea..
...adcadcadcda..
...acbacbacbca..
...accccccccaa..
.aaaccdddcccba..
adeacdeedccba...
adccccddcccba...
.accccccccba....
..aabcccbba.....
...aaaaaaa......
...addddcba.....
..adeedddcba....
..aaaaaaaaaa....''',
}
STAFF = '''
.............11.
............1431
...........14321
..........14321.
.........14321..
........1pqp1...
.......1qrq1....
......1pqp1.....
.....1qrq1......
....1pqp1.......
...14321........
..14321.........
.14321..........
14321...........
1321............
.11.............'''
PILLOW = '''
................
................
..kk........kk..
.kvwkk....kkwvk.
.kwwwwkkkkwwwwk.
..kwwwwwwwwwwk..
..kwwwwwwwwwvk..
.kwwvwwwwwvwwuk.
.kwwwwwwwwwwvuk.
..kwwwwwwwwvuk..
..kwwwwwwwvvuk..
.kwwwvvvvvvvuuk.
.kvvukkkkkkutuk.
..kk........kk..
................
................'''
SHEATH = '''
..aa...aa...aa..
..ada..ada..ada.
..aba..aba..aba.
.aabaaaabaaaaba.
..121..121..121.
.pppppppppppppp.
.psssssssssssqp.
.psrrrrrrrrrrqp.
.poGgpppppoGgpp.
.psogrrrrrrogqp.
.psrrrrrrrrrqqp.
.pssrrrrrrrrqqp.
..psrrrrrrrqqp..
...psrrrrqqqp...
....pqqqqqpp....
.....ppppp......'''
CARTRIDGE = '''
................
................
..........oo....
.........oGgo...
........kGGgo...
.......kvugo....
......kwvuk.....
.....kwwuk......
....kwRuk.......
...kwRxk........
...kvuk.........
..kvvk..........
..kkk...........
................
................
................'''
HOLY = '''
.............yyy
............ywwy
...........ywvG.
..........ywvG..
.........ywvG...
........ywvG....
.g.....ywvG.....
.gG...ywvG......
..gGgywvG.......
...gGwvG........
...oBgG.........
..o31oGgg.......
.o31o..gGg......
oGgo.....g......
oGo.............
.o..............'''
STAFF_ADAMANT = STAFF.replace('p', 'o').replace('q', 'g').replace('r', 'G')
REAPER = '''
...aaaaaaaa.....
..aeeddddddaa...
.aeddccbbbccaa1.
.adca...aaabRb1.
adda......a1b1..
aca......a131a..
adda.....131....
aca.....131.....
aa.....131......
ada...131.......
aa...131........
a...1331........
...131.1........
..131...........
.bRb............
.bb.............'''
BOW = ['''
..........1111..
........11GGg1..
.......14gg11k..
......1431..k...
.....143...k....
....143...k.....
...143...k......
...14...k.......
..143..k........
..14..k.........
.1G3.k..........
.1Gg1...........
.1g1k...........
.111............
................
................''']


def rgb(value):
    return tuple(int(value[i:i + 2], 16) for i in (1, 3, 5)) + (255,)


def draw(art, metal=METAL['iron'], wood=WOOD):
    rows = art.strip('\n').split('\n')
    assert len(rows) == 16, (len(rows), art)
    image = Image.new('RGBA', (16, 16))
    colors = dict(zip('abcde', metal)) | dict(zip('1234', wood)) | dict(zip('pqrs', LEATHER)) | EXTRA
    for y, row in enumerate(rows):
        assert len(row) == 16, (y, len(row), row, art)
        for x, char in enumerate(row):
            if char != '.':
                image.putpixel((x, y), rgb(colors[char]))
    return image


def save(image, path):
    path = os.path.join(OUT, path + '.png')
    os.makedirs(os.path.dirname(path), exist_ok=True)
    image.save(path)


def speckle(image, box, colors, seed):
    """Fills a box with grain, like the flat sides of vanilla models."""
    rnd = random.Random(seed)
    for y in range(box[1], box[3]):
        for x in range(box[0], box[2]):
            image.putpixel((x, y), rgb(rnd.choice(colors)))


def frame(image, box, color):
    x0, y0, x1, y1 = box
    for x in range(x0, x1):
        image.putpixel((x, y0), rgb(color))
        image.putpixel((x, y1 - 1), rgb(color))
    for y in range(y0, y1):
        image.putpixel((x0, y), rgb(color))
        image.putpixel((x1 - 1, y), rgb(color))


def gauntlet(metal, seed):
    a, b, c, d, e = metal
    image = Image.new('RGBA', (32, 32))
    # The glove: tops and bottoms first, then four sides of four by four.
    speckle(image, (4, 0, 12, 4), (c, d, c), seed)
    speckle(image, (0, 4, 16, 8), (c, c, d), seed + 1)
    for side in range(4):
        for x in range(4):
            image.putpixel((side * 4 + x, 4), rgb(d))
            image.putpixel((side * 4 + x, 6), rgb(b))
        image.putpixel((side * 4 + 1, 7), rgb(a if side % 2 else b))
        image.putpixel((side * 4 + 3, 5), rgb(b))
        image.putpixel((side * 4, 5), rgb(e))
    # The cuff.
    speckle(image, (4, 8, 12, 12), (b, c), seed + 2)
    for x in range(16):
        image.putpixel((x, 12), rgb(e if x % 4 == 0 else d))
        image.putpixel((x, 13), rgb(b if x % 2 else c))
    # The plate on the knuckles.
    speckle(image, (16, 0, 24, 5), (d, c, d), seed + 3)
    for x in range(16, 24):
        image.putpixel((x, 3), rgb(d))
        image.putpixel((x, 4), rgb(b))
    return image


def shield(rim, field, seed, boss=None, plain=False):
    """The vanilla layout: a plate of 12 by 22 by 1 at the corner, the handle at 26, 0."""
    a, b, c, d, e = rim
    image = Image.new('RGBA', (64, 64))
    speckle(image, (0, 0, 26, 23), (b, c), seed)
    front = (1, 1, 13, 23)
    speckle(image, front, field, seed + 1)
    back = (14, 1, 26, 23)
    speckle(image, back, WOOD[1:], seed + 2)
    for y in range(1, 23):
        for x in (4, 8):
            if not plain:
                image.putpixel((1 + x, y), rgb(field[0]))
            image.putpixel((14 + x, y), rgb(WOOD[0]))
    frame(image, front, c)
    frame(image, back, b)
    for x in range(1, 13):
        image.putpixel((x, 1), rgb(d))
        image.putpixel((x, 22), rgb(b))
    for x, y in ((1, 1), (12, 1), (1, 22), (12, 22)):
        image.putpixel((x, y), rgb(e))
    if boss:
        for y, row in enumerate(boss):
            for x, char in enumerate(row):
                if char != '.':
                    image.putpixel((7 - len(row) // 2 + x, 12 - len(boss) // 2 + y), rgb(dict(zip('abcde', rim))[char]))
    speckle(image, (26, 0, 42, 12), WOOD[1:3], seed + 3)
    return image


BOSS = ('.aaaa.', 'addcba', 'adecba', 'accbba', 'abbbba', '.aaaa.')
STAR = ('....aa....', '....ed....', '....ec....', '.a..ec..a.', 'aeeeedcccb', 'abdddcbbba', '.a..dc..a.', '....dc....', '....cb....', '....aa....')


def musket():
    """Patches the model picks its sides from: steel, dark steel, wood, dark wood, brass."""
    image = Image.new('RGBA', (32, 32))
    speckle(image, (0, 0, 16, 8), ('#8d8f94', '#a5a7ab', '#97999e', '#7f8186'), 1)
    speckle(image, (16, 0, 32, 8), ('#4d4f55', '#5c5e64', '#54565c'), 2)
    speckle(image, (0, 8, 16, 16), WOOD[1:4], 3)
    speckle(image, (16, 8, 32, 16), ('#3b2814', '#49341a', '#422e16'), 4)
    speckle(image, (0, 16, 16, 24), ('#e9b64a', '#f6d67c', '#d89c34'), 5)
    speckle(image, (16, 16, 32, 24), ('#1c1c1f', '#26262a'), 6)
    speckle(image, (0, 24, 16, 32), ('#ece2cb', '#dccfb2', '#e4d8be'), 7)
    return image


def effect():
    image = Image.new('RGBA', (18, 18))
    for i in range(3, 15):
        for x, y in ((i, 9), (9, i), (i, i), (i, 18 - i)):
            image.putpixel((x, y), rgb('#d9f3ff' if 5 < i < 13 else '#8fc8ec'))
    for x, y in ((7, 3), (11, 3), (7, 15), (11, 15), (3, 7), (3, 11), (15, 7), (15, 11), (8, 4), (10, 4), (8, 14), (10, 14)):
        image.putpixel((x, y), rgb('#8fc8ec'))
    return image


def shifted_string(image, pull):
    """The bow and the string drawn back, by one to three pixels."""
    result = image.copy()
    string = rgb(EXTRA['k'])
    points = [(x, y) for x in range(16) for y in range(16) if image.getpixel((x, y)) == string]
    for x, y in points:
        result.putpixel((x, y), (0, 0, 0, 0))
    ends = (min(points, key=lambda p: p[0]), max(points, key=lambda p: p[0]))
    corner = (8 + pull, 7 + pull)
    for end in ends:
        steps = max(abs(corner[0] - end[0]), abs(corner[1] - end[1]))
        for i in range(steps + 1):
            result.putpixel((round(end[0] + (corner[0] - end[0]) * i / steps), round(end[1] + (corner[1] - end[1]) * i / steps)), string)
    for i in range(3, 12):   # The arrow.
        x, y = corner[0] - i + 1, corner[1] - i + 1
        if 0 <= x < 16 and 0 <= y < 16:
            result.putpixel((x, y), rgb('#896a36' if i < 9 else '#d8d8d8'))
    return result


CROSSBOW = '''
..........1.....
....11111.31....
...1GGgg1131....
..1Gg...k131....
.1Gg...k131.....
.1g...k131......
.1g..k131.......
.1g.k131........
.11k131.k.......
..1131.k........
1..31g.....1....
.3131GgggGG1....
..11.1111111....
................
................
................'''


def ballista(stage):
    image = Image.new('RGBA', (16, 16))
    put = lambda x, y, c: image.putpixel((x, y), rgb(c)) if 0 <= x < 16 and 0 <= y < 16 else None
    # The tiller on the diagonal.
    for i in range(3, 15):
        put(i, i, WOOD[2])
        put(i + 1, i, WOOD[0])
        put(i, i + 1, WOOD[0])
    # The limbs, as wide as it goes.
    limbs = [(1, 13), (1, 12), (1, 11), (2, 10), (2, 9), (3, 8), (3, 7), (4, 6), (4, 5), (5, 4), (6, 4), (7, 3), (8, 3), (9, 2), (10, 2), (11, 1), (12, 1), (13, 1)]
    for n, (x, y) in enumerate(limbs):
        put(x, y, '#f8d64e' if n in (0, 1, 16, 17) else '#8fa3b8')
        put(x - 1, y - 1, '#3b4656')
    pull = (5, 7, 9, 10)[stage]
    for end in ((2, 13), (13, 2)):
        steps = max(abs(pull - end[0]), abs(pull - end[1]))
        for i in range(steps + 1):
            put(round(end[0] + (pull - end[0]) * i / steps), round(end[1] + (pull - end[1]) * i / steps), '#c3c4d3')
    return image


def with_bolt(image, tip):
    result = image.copy()
    for i in range(1, 10):
        result.putpixel((i, i), rgb(tip if i < 3 else '#b8c4d2'))
    return result


def main():
    tiers = ('wooden', 'stone', 'iron', 'golden', 'diamond', 'netherite')
    for kind in ('dagger', 'scythe', 'hammer'):
        for tier in tiers:
            save(draw(ART[kind], METAL[tier]), f'item/{tier}_{kind}')
    for number, tier in enumerate(tiers[2:]):
        save(draw(ART['rapier'], METAL[tier]), f'item/{tier}_rapier')
        save(draw(ART['gauntlet'], METAL[tier]), f'item/{tier}_gauntlet')
        save(gauntlet(METAL[tier], number * 10), f'entity/gauntlet/{tier}_gauntlet')
    save(draw(STAFF), 'item/staff')
    save(draw(STAFF_ADAMANT, wood=('#2b2140', '#4b3a70', '#6f5aa0', '#a48fd6')), 'item/adamant_staff')
    save(draw(PILLOW), 'item/pillow')
    save(draw(SHEATH), 'item/dagger_sheath')
    save(draw(CARTRIDGE), 'item/paper_cartridge')
    save(draw(HOLY), 'item/holy_sword')
    save(draw(REAPER, ('#17141f', '#3a3350', '#5e5480', '#8d83b5', '#cfc8ee'), ('#191316', '#33262b', '#4f3b42', '#6d535c')), 'item/reaper')
    bow = draw(BOW[0], wood=('#22314a', '#3a5a86', '#5b86ba', '#9cc7ee'))
    save(bow, 'item/sky_bow')
    for i in range(3):
        save(shifted_string(bow, i), f'item/sky_bow_pulling_{i}')
    save(ballista(0), 'item/ballista_standby')
    for i in range(3):
        save(ballista(i + 1), f'item/ballista_pulling_{i}')
    save(with_bolt(ballista(3), '#ffffff'), 'item/ballista_arrow')
    save(with_bolt(ballista(3), '#d8443c'), 'item/ballista_firework')
    save(musket(), 'item/musket')
    planks = ('#5f4a2b', '#9f844d', '#b8945f', '#a98a52')
    dark = ('#2f2219', '#4a3826', '#55412d', '#4f3b29')
    shields = {'wooden': (METAL['wooden'], planks, None), 'golden': (METAL['golden'], planks, BOSS), 'copper': (METAL['copper'], planks, BOSS),
               'diamond': (METAL['diamond'], dark, BOSS), 'netherite': (METAL['netherite'], dark, BOSS),
               'warding': (METAL['golden'], ('#26406e', '#2f4f86', '#345794', '#2b487b'), STAR)}
    for number, (name, (rim, field, boss)) in enumerate(shields.items()):
        save(shield(rim, field, number * 7, boss), f'entity/shield/{name}')
        save(shield(rim, field, number * 7), f'entity/shield/{name}_base')
    bullet = Image.new('RGBA', (8, 8))
    for y in range(8):
        for x in range(8):
            if (x - 3.5) ** 2 + (y - 3.5) ** 2 < 15:
                bullet.putpixel((x, y), rgb('#8a8c92' if x + y < 6 else '#55575d' if x + y < 9 else '#3a3b40'))
    save(bullet, 'entity/bullet')
    save(effect(), 'mob_effect/freezing')


if __name__ == '__main__':
    main()
