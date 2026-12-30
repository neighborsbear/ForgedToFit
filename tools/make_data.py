"""Writes the repetitive files: models, names, recipes, tags, enchantments. Run: python3 tools/make_data.py"""
import json
import os
import shutil

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src/main/resources')
ID = 'forgedtofit'
TIERS = {'wooden': ('Wooden', '나무', '#minecraft:planks'), 'stone': ('Stone', '돌', '#minecraft:stone_tool_materials'), 'iron': ('Iron', '철', 'minecraft:iron_ingot'),
         'golden': ('Golden', '금', 'minecraft:gold_ingot'), 'diamond': ('Diamond', '다이아몬드', 'minecraft:diamond'), 'netherite': ('Netherite', '네더라이트', None)}
METALS = [t for t in TIERS if t not in ('wooden', 'stone')]
ALL = list(TIERS)
KINDS = {'dagger': (ALL, 'Dagger', '단검'), 'gauntlet': (METALS, 'Gauntlet', '건틀릿'), 'rapier': (METALS, 'Rapier', '레이피어'),
         'scythe': (ALL, 'Scythe', '낫'), 'hammer': (ALL, 'Hammer', '망치')}
SHIELDS = {'wooden': ('Wooden Shield', '나무 방패'), 'golden': ('Golden Shield', '금 방패'), 'copper': ('Copper Shield', '구리 방패'),
           'diamond': ('Diamond Shield', '다이아몬드 방패'), 'netherite': ('Netherite Shield', '네더라이트 방패')}
COLORS = {'white': '하얀색', 'orange': '주황색', 'magenta': '자홍색', 'light_blue': '하늘색', 'yellow': '노란색', 'lime': '연두색', 'pink': '분홍색', 'gray': '회색',
          'light_gray': '회백색', 'cyan': '청록색', 'purple': '보라색', 'blue': '파란색', 'brown': '갈색', 'green': '초록색', 'red': '빨간색', 'black': '검은색'}


def write(path, data):
    path = os.path.join(ROOT, path)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w', encoding='utf-8') as file:
        json.dump(data, file, ensure_ascii=False, indent=2)
        file.write('\n')


def ours(*names):
    return [f'{ID}:{name}' for name in names]


def of(kind):
    return ours(*(f'{tier}_{kind}' for tier in KINDS[kind][0]))


# ---------------------------------------------------------------- models

def display(rotation, translation, scale):
    return {'rotation': rotation, 'translation': translation, 'scale': [scale] * 3 if isinstance(scale, (int, float)) else scale}


def models():
    def model(name, data):
        write(f'assets/{ID}/models/item/{name}.json', data)

    def flat(name, parent='minecraft:item/handheld', texture=None):
        model(name, {'parent': parent, 'textures': {'layer0': f'{ID}:item/{texture or name}'}})

    # Long weapons: larger in the hand, held further down.
    model('long', {'parent': 'minecraft:item/handheld', 'display': {
        'thirdperson_righthand': display([0, -90, 55], [0, 7, 1], 1.35), 'thirdperson_lefthand': display([0, 90, -55], [0, 7, 1], 1.35),
        'firstperson_righthand': display([0, -90, 25], [1.13, 5.0, -1.0], 0.85), 'firstperson_lefthand': display([0, 90, -25], [1.13, 5.0, -1.0], 0.85)}})
    # Its head is off to the side, so it is held higher to be seen.
    model('scythe', {'parent': f'{ID}:item/long', 'display': {
        'firstperson_righthand': display([0, -90, 40], [1.13, 7.5, -1.5], 0.9), 'firstperson_lefthand': display([0, 90, -40], [1.13, 7.5, -1.5], 0.9)}})
    # The gauntlets are drawn on the arms, so the item itself is not in the hand.
    hidden = display([0, 0, 0], [0, 0, 0], 0)
    model('worn', {'parent': 'minecraft:item/generated', 'display': {'thirdperson_righthand': hidden, 'thirdperson_lefthand': hidden}})
    for kind, (tiers, _, _) in KINDS.items():
        parent = {'gauntlet': f'{ID}:item/worn', 'scythe': f'{ID}:item/scythe'}.get(kind, 'minecraft:item/handheld')
        for tier in tiers:
            flat(f'{tier}_{kind}', parent)
    for name in ('staff', 'adamant_staff'):
        flat(name, f'{ID}:item/long')
    flat('reaper', f'{ID}:item/scythe')
    flat('holy_sword')
    flat('pillow')
    flat('dagger_sheath', 'minecraft:item/generated')
    flat('paper_cartridge', 'minecraft:item/generated')
    model('spear_shadow', {'parent': 'minecraft:builtin/entity', 'gui_light': 'front', 'textures': {'particle': 'minecraft:item/trident'}})
    for name in SHIELDS | {'warding': 0}:
        particle = {'golden': 'gold_block', 'copper': 'copper_block', 'diamond': 'diamond_block', 'netherite': 'netherite_block', 'warding': 'gold_block'}.get(name, 'oak_planks')
        model(f'{name}_shield', {'parent': 'minecraft:item/shield', 'textures': {'particle': f'minecraft:block/{particle}'},
                                 'overrides': [{'predicate': {'blocking': 1}, 'model': f'{ID}:item/{name}_shield_blocking'}]})
        model(f'{name}_shield_blocking', {'parent': 'minecraft:item/shield_blocking', 'textures': {'particle': f'minecraft:block/{particle}'}})
    bow = {'parent': 'minecraft:item/bow', 'textures': {'layer0': f'{ID}:item/sky_bow'},
           'overrides': [{'predicate': {'pulling': 1} | ({'pull': pull} if pull else {}), 'model': f'{ID}:item/sky_bow_pulling_{i}'} for i, pull in enumerate((0, 0.65, 0.9))]}
    model('sky_bow', bow)
    for i in range(3):
        flat(f'sky_bow_pulling_{i}', f'{ID}:item/sky_bow')
        flat(f'ballista_pulling_{i}', f'{ID}:item/ballista')
    flat('ballista_arrow', f'{ID}:item/ballista')
    flat('ballista_firework', f'{ID}:item/ballista')
    model('ballista', {'parent': 'minecraft:item/crossbow', 'textures': {'layer0': f'{ID}:item/ballista_standby'}, 'overrides':
          [{'predicate': {'pulling': 1} | ({'pull': pull} if pull else {}), 'model': f'{ID}:item/ballista_pulling_{i}'} for i, pull in enumerate((0, 0.58, 1.0))]
          + [{'predicate': {'charged': 1}, 'model': f'{ID}:item/ballista_arrow'}, {'predicate': {'charged': 1, 'firework': 1}, 'model': f'{ID}:item/ballista_firework'}]})
    model('musket', musket())


PATCH = {'steel': (0, 0), 'dark': (8, 0), 'wood': (0, 4), 'darkwood': (8, 4), 'brass': (0, 8), 'black': (8, 8), 'paper': (0, 12)}


def box(start, end, material, rotation=None):
    """One cuboid. Each side takes as many pixels as it is long, from the patch of its material."""
    u, v = PATCH[material]
    size = [abs(b - a) for a, b in zip(start, end)]

    def uv(w, h):
        return [u, v, u + min(8, max(0.5, w / 2)), v + min(4, max(0.5, h / 2))]
    faces = {'north': uv(size[0], size[1]), 'south': uv(size[0], size[1]), 'east': uv(size[2], size[1]), 'west': uv(size[2], size[1]),
             'up': uv(size[2], size[0]), 'down': uv(size[2], size[0])}
    element = {'from': start, 'to': end, 'faces': {side: {'uv': area, 'texture': '#all'} | ({'rotation': 90} if side in ('up', 'down') else {}) for side, area in faces.items()}}
    if rotation:
        element['rotation'] = rotation
    return element


def musket():
    def tilt(angle, origin):
        return {'angle': angle, 'axis': 'x', 'origin': origin}
    elements = [
        box([7, 8, -9], [9, 10, 10], 'steel'),
        box([6.75, 7.75, -10.5], [9.25, 10.25, -8.5], 'dark'),
        box([7.5, 8.5, -10.6], [8.5, 9.5, -10.5], 'black'),
        box([7.25, 6.5, -5], [8.75, 8, 10], 'wood'),
        box([7.6, 6.9, -8.5], [8.4, 7.7, -5], 'steel'),
        box([6.7, 6.3, -4], [9.3, 10.3, -3], 'brass'),
        box([6.7, 6.3, 1], [9.3, 10.3, 2], 'brass'),
        box([6.7, 6.3, 6], [9.3, 10.3, 7], 'brass'),
        box([7.75, 10, -8], [8.25, 11, -7], 'dark'),
        box([6.75, 6.25, 9], [9.25, 10, 14], 'darkwood'),
        box([9.25, 7.25, 9.5], [9.75, 9.25, 13.5], 'dark'),
        box([9.0, 9.0, 11.5], [9.75, 11.75, 12.5], 'steel', tilt(22.5, [9.4, 9, 12])),
        box([9.0, 9.25, 9.5], [9.75, 11, 10.25], 'steel'),
        box([7.6, 5, 10.5], [8.4, 5.5, 13.5], 'brass'),
        box([7.75, 5.25, 11.75], [8.25, 6.5, 12.25], 'dark'),
        box([7, 5.25, 13], [9, 9, 18], 'wood', tilt(22.5, [8, 8, 13])),
        box([6.9, 2.5, 17], [9.1, 7.5, 23], 'wood', tilt(0, [8, 5, 17])),
        box([6.8, 2.4, 23], [9.2, 7.6, 23.75], 'brass'),
        # A roll of cartridges strapped on top.
        box([7.1, 10.1, 2.5], [8.9, 11.6, 5.5], 'paper'),
        box([7.0, 10.0, 1.9], [9.0, 11.7, 2.5], 'brass'),
        box([7.0, 10.0, 5.5], [9.0, 11.7, 6.1], 'brass'),
    ]
    return {'gui_light': 'side', 'textures': {'all': f'{ID}:item/musket', 'particle': f'{ID}:item/musket'}, 'elements': elements, 'display': {
        'thirdperson_righthand': display([0, 0, 0], [0, 1.5, -3], 0.85), 'thirdperson_lefthand': display([0, 0, 0], [0, 1.5, -3], 0.85),
        'firstperson_righthand': display([0, 0, 0], [0, 2.5, -1], 0.75), 'firstperson_lefthand': display([0, 0, 0], [0, 2.5, -1], 0.75),
        'gui': display([65.6, -37, 58.8], [-0.7, -0.7, 0], 0.62), 'ground': display([0, 0, 0], [0, 2, 0], 0.5),
        'fixed': display([0, 90, 0], [0, 0, 0], 0.7), 'head': display([0, 0, 0], [0, 10, 0], 0.8)}}


# ---------------------------------------------------------------- names

FEATURES = {
    'dagger': ('Daggers', '단검', '우클릭으로 던지는 단검, 쌍단검, 단검집'),
    'gauntlet': ('Gauntlets', '건틀릿', '아주 빠른 연타, 우클릭으로 피해 반감'),
    'rapier': ('Rapiers', '레이피어', '상대가 두꺼운 갑옷을 입을수록 더 많이 뚫음'),
    'scythe': ('Scythes', '낫', '앞의 적을 모두 벰, 풀과 작물 3x3 베기'),
    'staff': ('Staves', '봉', '우클릭으로 돌려 사방을 밀어냄'),
    'hammer': ('Hammers', '망치', '만들 수 있는, 철퇴보다 약한 무기'),
    'pillow': ('Pillow', '베개', '피해 없이 치기만 함'),
    'shields': ('Shields', '방패 종류', '나무, 금, 구리, 다이아몬드, 네더라이트 방패'),
    'gun': ('Musket', '머스킷', '여러 발을 장전해 원할 때 쏨'),
    'hidden_weapons': ('Hidden weapons', '숨은 무기', '찾아야만 얻는 무기'),
    'knives': ("Farmer's Delight knives", 'Farmer\'s Delight 식칼', '식칼을 던질 수 있고 공격 사거리가 2칸이 됨'),
    'crossbow_breaks_shields': ('Crossbows break shields', '석궁이 방패를 뚫음', '도끼처럼 방패를 잠시 못 쓰게 하고 피해 절반이 들어감'),
    'spears': ('Spears and tridents as one', '창과 삼지창 통합', '창을 던지고, 삼지창으로 찌르고 돌격함. 창을 추가하는 모드가 필요함'),
    'riptide_sneak': ('Riptide when sneaking', '급류는 쉬프트를 누를 때만', '누르지 않으면 그냥 던짐'),
    'channeling_levels': ('Channeling levels', '집전 단계', '뇌우, 비, 마른하늘의 3단계'),
    'oblige': ('Oblige', '책무', '던진 창으로 날아가는 인챈트'),
    'impact': ('Impact', '타격', '둔기의 날카로움'),
    'backstabbing': ('Backstabbing', '암습', '뒤에서 때리면 피해 증가'),
    'frost': ('Frost and Frost Aspect', '냉기와 빙결', '가루눈처럼 얼리는 인챈트'),
    'ranged_enchantments': ('Crossbow enchantments', '석궁 인챈트', '석궁에 무한과 화염'),
    'infinite_buckets': ('Endless buckets', '무한 양동이', '모루에서 양동이에 무한을 붙임'),
    'shield_thorns': ('Thorns on shields', '방패에 가시', '막은 공격을 되돌려 줌'),
    'combine_enchantments': ('Combine enchantments', '인챈트 함께 붙이기', '강타, 살충, 찌르기만 하나씩'),
    'other_mods': ('Weapons of other mods', '다른 모드의 무기', '이름이 낫, 단검, 레이피어인 다른 모드의 무기도 같은 방식으로 싸움. 태그에 넣은 무기는 항상 적용'),
    'anvil_cost': ('Gentle anvils', '모루 비용', '쓸수록 비싸지지 않고 한도가 없음'),
}


def names():
    en, ko = {}, {}

    def add(key, english, korean):
        en[key], ko[key] = english, korean
    add('itemGroup.forgedtofit', 'Forged to Fit', 'Forged to Fit')
    for kind, (tiers, english, korean) in KINDS.items():
        for tier in tiers:
            add(f'item.{ID}.{tier}_{kind}', f'{TIERS[tier][0]} {english}', f'{TIERS[tier][1]} {korean}')
    for name, (english, korean) in (SHIELDS | {'warding': ('Warding Shield', '수호방패')}).items():
        add(f'item.{ID}.{name}_shield', english, korean)
        for color, korean_color in COLORS.items():
            add(f'item.{ID}.{name}_shield.{color}', f'{color.replace("_", " ").title()} {english}', f'{korean_color} {korean}')
    for key, english, korean in (
            ('dagger_sheath', 'Dagger Sheath', '단검집'), ('staff', 'Staff', '봉'), ('pillow', 'Pillow', '베개'), ('musket', 'Musket', '머스킷'),
            ('paper_cartridge', 'Paper Cartridge', '종이 탄약'), ('holy_sword', 'Holy Sword', '성검'), ('sky_bow', 'Sky Bow', '천궁'), ('ballista', 'Ballista', '발리스타'),
            ('reaper', 'Reaper', '리퍼'), ('adamant_staff', 'Adamant Staff', '금강봉'), ('spear_shadow', 'Shadow of a Spear', '창의 그림자'),
            ('spear_shadow.of', 'Shadow of %s', '%s의 그림자'),
            ('dagger.tip', 'Right click to throw. One in each hand is faster', '우클릭으로 던집니다. 양손에 들면 더 빠릅니다'),
            ('gauntlet.tip', 'Hold right click to halve the damage taken', '우클릭을 누르고 있으면 받는 피해가 절반이 됩니다'),
            ('rapier.tip', 'Ignores more armor the more the target wears', '상대의 갑옷이 두꺼울수록 더 많이 뚫습니다'),
            ('scythe.tip', 'Hits everyone in front, but a shield stops it', '앞의 적을 모두 벱니다. 방패에는 막힙니다'),
            ('hammer.tip', 'Hits harder when falling', '떨어지며 때리면 더 셉니다'),
            ('staff.tip', 'Hold right click to push everyone away', '우클릭을 누르고 있으면 돌려서 사방을 밀어냅니다'),
            ('pillow.tip', 'Does not hurt anyone', '아무도 다치지 않습니다'),
            ('musket.tip', 'Sneak and right click to top up', '쉬프트와 우클릭으로 빈 만큼 채웁니다'),
            ('musket.shots', 'Loaded: %s/%s', '장전됨: %s/%s'),
            ('dagger_sheath.tip', 'Fills an empty hand after a throw', '던져서 빈 손을 다시 채웁니다'),
            ('dagger_sheath.wheel.tip', 'Scroll to choose which comes next', '휠로 다음에 나올 것을 고릅니다'),
            ('spear_shadow.tip', 'Right click to fly to it. Drop or move this to call it back', '우클릭하면 창으로 날아갑니다. 버리거나 옮기면 창이 돌아옵니다')):
        add(f'item.{ID}.{key}', english, korean)
    for key, english, korean in (('thrown_spear', 'Thrown Spear', '던져진 창'), ('thrown_blade', 'Thrown Dagger', '던져진 단검'), ('bullet', 'Bullet', '총알')):
        add(f'entity.{ID}.{key}', english, korean)
    for key, english, korean in (('impact', 'Impact', '타격'), ('backstabbing', 'Backstabbing', '암습'), ('full_charge', 'Full Charge', '추가 장전'),
                                 ('frost', 'Frost', '냉기'), ('frost_aspect', 'Frost Aspect', '빙결'), ('oblige', 'Oblige', '책무')):
        add(f'enchantment.{ID}.{key}', english, korean)
    add(f'effect.{ID}.freezing', 'Freezing', '얼어붙음')
    for key, english, korean in (('musket.shoot', 'Musket fires', '머스킷이 발사됨'), ('musket.load', 'Musket is loaded', '머스킷을 장전함'),
                                 ('musket.loaded', 'Musket clicks into place', '머스킷 장전이 끝남'), ('musket.click', 'Musket misfires', '머스킷이 불발됨'),
                                 ('dagger.throw', 'Dagger thrown', '단검이 던져짐'), ('dagger.hit', 'Dagger hits', '단검이 꽂힘'), ('dagger.backstab', 'Stab in the back', '등 뒤에서 찌름'),
                                 ('gauntlet.guard', 'Gauntlet blocks', '건틀릿으로 막음'), ('staff.spin', 'Staff whirls', '봉이 돌아감'), ('pillow.hit', 'Pillow whacks', '베개로 침')):
        add(f'subtitles.{ID}.item.{key}', english, korean)
    add(f'advancements.{ID}.throw_spear.title', 'Spear Thrower', '투창 명수')
    add(f'advancements.{ID}.throw_spear.description', 'Hit a mob with a thrown spear', '창을 던져서 몹을 맞히세요')
    add(f'{ID}.configuration.title', 'Forged to Fit', 'Forged to Fit')
    add(f'{ID}.configuration.section.forgedtofit.toml', 'Features', '기능')
    add(f'{ID}.configuration.section.forgedtofit.toml.title', 'Features', '기능')
    add(f'{ID}.configuration.features', 'Features', '기능 켜고 끄기')
    for key, (english, korean, tip) in FEATURES.items():
        add(f'{ID}.configuration.{key}', english, korean)
        ko[f'{ID}.configuration.{key}.tooltip'] = tip
    write(f'assets/{ID}/lang/en_us.json', en)
    write(f'assets/{ID}/lang/ko_kr.json', ko)


def sounds():
    def event(subtitle, *names):
        return {'subtitle': f'subtitles.{ID}.item.{subtitle}', 'sounds': [{'name': name, 'type': 'event'} | extra for name, extra in names]}
    write(f'assets/{ID}/sounds.json', {
        'item.musket.shoot': event('musket.shoot', ('minecraft:entity.firework_rocket.large_blast', {'pitch': 0.6}), ('minecraft:entity.firework_rocket.blast', {'pitch': 0.5})),
        'item.musket.load': event('musket.load', ('minecraft:item.crossbow.loading_middle', {})),
        'item.musket.loaded': event('musket.loaded', ('minecraft:item.crossbow.loading_end', {'pitch': 0.8})),
        'item.musket.click': event('musket.click', ('minecraft:block.dispenser.fail', {})),
        'item.dagger.throw': event('dagger.throw', ('minecraft:item.trident.throw', {'pitch': 1.5, 'volume': 0.7})),
        'item.dagger.hit': event('dagger.hit', ('minecraft:item.trident.hit_ground', {'pitch': 1.6, 'volume': 0.8})),
        'item.dagger.backstab': event('dagger.backstab', ('minecraft:entity.player.attack.crit', {'pitch': 0.8})),
        'item.gauntlet.guard': event('gauntlet.guard', ('minecraft:item.shield.block', {'pitch': 1.4, 'volume': 0.7})),
        'item.staff.spin': event('staff.spin', ('minecraft:entity.player.attack.sweep', {'pitch': 1.3, 'volume': 0.6})),
        'item.pillow.hit': event('pillow.hit', ('minecraft:block.wool.hit', {'pitch': 0.9, 'volume': 2.0}))})


# ---------------------------------------------------------------- recipes

def on(feature):
    return [{'type': f'{ID}:feature', 'feature': feature}]


def ingredient(name):
    return {'tag': name[1:]} if name.startswith('#') else {'item': name}


def recipe(name, feature, data, unlock):
    write(f'data/{ID}/recipe/{name}.json', {'neoforge:conditions': on(feature)} | data)
    item = unlock if unlock.startswith('#') else [unlock]
    write(f'data/{ID}/advancement/recipes/{name}.json', {'neoforge:conditions': on(feature), 'parent': 'minecraft:recipes/root', 'criteria': {
        'has_ingredient': {'trigger': 'minecraft:inventory_changed', 'conditions': {'items': [{'items': item}]}},
        'has_the_recipe': {'trigger': 'minecraft:recipe_unlocked', 'conditions': {'recipe': f'{ID}:{name}'}}},
        'requirements': [['has_the_recipe', 'has_ingredient']], 'rewards': {'recipes': [f'{ID}:{name}']}})


def shaped(name, feature, pattern, keys, unlock, result=None, count=1):
    recipe(name, feature, {'type': 'minecraft:crafting_shaped', 'category': 'equipment', 'pattern': pattern,
                           'key': {key: ingredient(value) for key, value in keys.items()}, 'result': {'id': f'{ID}:{result or name}', 'count': count}}, unlock)


def netherite(name, feature):
    recipe(f'netherite_{name}', feature, {'type': 'minecraft:smithing_transform', 'template': {'item': 'minecraft:netherite_upgrade_smithing_template'},
           'base': {'item': f'{ID}:diamond_{name}'}, 'addition': {'item': 'minecraft:netherite_ingot'}, 'result': {'id': f'{ID}:netherite_{name}', 'count': 1}}, 'minecraft:netherite_ingot')


def recipes():
    patterns = {'dagger': [' M', 'S '], 'gauntlet': ['MMM', 'MLM'], 'rapier': ['  M', ' M ', 'S  '], 'scythe': ['MMM', '  S', '  S'], 'hammer': ['MMM', 'MSM', ' S ']}
    for kind, (tiers, _, _) in KINDS.items():
        for tier in tiers:
            if tier == 'netherite':
                netherite(kind, kind)
            else:
                material = TIERS[tier][2]
                keys = {'M': material} | ({'L': 'minecraft:leather'} if kind == 'gauntlet' else {'S': 'minecraft:stick'})
                shaped(f'{tier}_{kind}', kind, patterns[kind], keys, material)
    for name, center in (('wooden', None), ('golden', 'minecraft:gold_ingot'), ('copper', 'minecraft:copper_ingot'), ('diamond', 'minecraft:diamond')):
        shaped(f'{name}_shield', 'shields', ['PMP' if center else 'P P', 'PPP', ' P '], {'P': '#minecraft:planks'} | ({'M': center} if center else {}), center or '#minecraft:planks')
    netherite('shield', 'shields')
    write(f'data/{ID}/recipe/shield_pattern.json', {'type': f'{ID}:shield_pattern', 'category': 'equipment'})
    shaped('staff', 'staff', ['  S', ' S ', 'S  '], {'S': 'minecraft:stick'}, 'minecraft:stick')
    shaped('staff_from_bamboo', 'staff', ['  S', ' S ', 'S  '], {'S': 'minecraft:bamboo'}, 'minecraft:bamboo', 'staff')
    shaped('pillow', 'pillow', ['WFW', 'WFW'], {'W': '#minecraft:wool', 'F': 'minecraft:feather'}, '#minecraft:wool')
    shaped('dagger_sheath', 'dagger', ['SLS', 'LLL'], {'S': 'minecraft:string', 'L': 'minecraft:leather'}, 'minecraft:leather')
    shaped('musket', 'gun', ['III', 'PFP', 'P  '], {'I': 'minecraft:iron_ingot', 'P': '#minecraft:planks', 'F': 'minecraft:flint_and_steel'}, 'minecraft:gunpowder')
    recipe('paper_cartridge', 'gun', {'type': 'minecraft:crafting_shapeless', 'category': 'equipment', 'ingredients': [
        ingredient('minecraft:paper'), ingredient('minecraft:gunpowder'), ingredient('minecraft:iron_nugget')], 'result': {'id': f'{ID}:paper_cartridge', 'count': 3}}, 'minecraft:gunpowder')


# ---------------------------------------------------------------- tags

def tag(path, values, optional=False):
    write(f'data/{path}.json', {'values': [{'id': value, 'required': False} if optional or value.lstrip('#').split(':')[0] not in (ID, 'minecraft', 'c') else value for value in values]})


def tags():
    item = f'{ID}/tags/item'
    group = lambda name: f'#{ID}:{name}'
    # Tags that other mods use for the same thing. Whatever is in them fights by the rules here too.
    def also(*names):
        return [f'#c:{folder}{name}' for name in names for folder in ('tools/', '')]

    def kind(path, own, *names):
        write(f'data/{item}/{path}.json', {'values': own + [{'id': name, 'required': False} for name in also(*names)]})
        write(f'data/c/tags/item/tools/{names[0]}.json', {'values': own})
    kind('daggers', of('dagger'), 'dagger', 'daggers')
    tag(f'{item}/sheathable', [group('daggers'), '#farmersdelight:tools/knives'])
    kind('gauntlets', of('gauntlet'), 'gauntlet', 'gauntlets')
    kind('rapiers', of('rapier'), 'rapier', 'rapiers')
    kind('scythes', of('scythe') + ours('reaper'), 'scythe', 'scythes')
    tag(f'{item}/hammers', of('hammer'))
    tag(f'{item}/staves', ours('staff', 'adamant_staff'))
    tag(f'{item}/pillows', ours('pillow'))
    write(f'data/{item}/keeps_own_rules.json', {'values': []})
    tag(f'{item}/guns', ours('musket'))
    tag(f'{item}/cartridges', ours('paper_cartridge'))
    tag(f'{item}/shields', ours(*(f'{name}_shield' for name in SHIELDS), 'warding_shield'))
    tag(f'{item}/enchantable/impact', [group('gauntlets'), group('staves'), group('hammers'), 'minecraft:mace'])
    tag(f'{item}/enchantable/backstabbing', [group('daggers'), '#farmersdelight:tools/knives'])
    tag(f'{item}/enchantable/gun', [group('guns')])
    tag(f'{item}/enchantable/frost', ['#minecraft:enchantable/bow', '#minecraft:enchantable/crossbow'])
    blades = [group('daggers'), group('rapiers'), group('scythes')]
    vanilla = 'minecraft/tags/item'
    tag(f'{vanilla}/swords', ours('holy_sword'))
    tag(f'{vanilla}/enchantable/sharp_weapon', blades)
    tag(f'{vanilla}/enchantable/sword', blades + [group('gauntlets'), group('staves')])
    tag(f'{vanilla}/enchantable/weapon', [group('gauntlets'), group('staves'), group('hammers')])
    tag(f'{vanilla}/enchantable/fire_aspect', [group('hammers')])
    tag(f'{vanilla}/enchantable/mace', [group('hammers')])
    tag(f'{vanilla}/enchantable/bow', ours('sky_bow'))
    tag(f'{vanilla}/enchantable/crossbow', ours('ballista'))
    tag(f'{vanilla}/enchantable/durability', blades + [group(n) for n in ('gauntlets', 'staves', 'hammers', 'pillows', 'guns', 'shields')] + ours('sky_bow', 'ballista'))
    tag(f'{vanilla}/piglin_loved', ours(*(f'golden_{kind}' for kind in KINDS), 'golden_shield'))
    tag('c/tags/item/tools/bow', ours('sky_bow'))
    tag('c/tags/item/tools/crossbow', ours('ballista'))
    tag('c/tags/item/tools/shield', [group('shields')])
    tag('c/tags/item/tools/mace', [group('hammers')])
    tag('c/tags/item/tools/knife', [group('daggers')])
    tag('c/tags/item/tools/melee_weapon', blades + [group('gauntlets'), group('staves'), group('hammers')] + ours('holy_sword'))
    tag('c/tags/item/tools/ranged_weapon', [group('guns')] + ours('sky_bow', 'ballista'))
    tag('farmersdelight/tags/item/straw_harvesters', [group('daggers')])
    tag('farmersdelight/tags/item/enchantable/knife', [group('daggers')])
    tag('curios/tags/item/hands', [group('gauntlets')])
    tag('minecolonies/tags/item/blacksmith_product', [group(n) for n in ('daggers', 'gauntlets', 'rapiers', 'scythes', 'hammers', 'guns', 'shields')])
    tag(f'{ID}/tags/block/scythe_cuts', [f'minecraft:{n}' for n in ('short_grass', 'fern', 'tall_grass', 'large_fern', 'dead_bush', 'crimson_roots', 'warped_roots', 'nether_sprouts')])
    tag(f'{ID}/tags/entity_type/thrown_weapons', ours('thrown_spear'))
    tag(f'{ID}/tags/entity_type/channeling_projectiles', ['minecraft:trident', group('thrown_weapons')])
    tag('minecraft/tags/entity_type/impact_projectiles', ours('thrown_spear', 'thrown_blade', 'bullet'))
    everything = ours('impact', 'backstabbing', 'full_charge', 'frost', 'frost_aspect', 'oblige')
    tag('minecraft/tags/enchantment/non_treasure', everything, True)
    exclusive = f'{ID}/tags/enchantment/exclusive'
    tag(f'{exclusive}/one_creature', ['minecraft:smite', 'minecraft:bane_of_arthropods', 'minecraft:impaling'])
    tag(f'{exclusive}/one_arrow_element', ['minecraft:flame'] + ours('frost'), True)
    tag(f'{exclusive}/one_melee_element', ['minecraft:fire_aspect'] + ours('frost_aspect'), True)
    tag(f'{exclusive}/one_sharpness', ['minecraft:sharpness'] + ours('impact'), True)
    tag(f'{exclusive}/one_return', ['minecraft:loyalty'] + ours('oblige'), True)
    tag('minecraft/tags/enchantment/exclusive_set/damage', ours('impact'), True)
    write(f'data/{ID}/curios/entities/player.json', {'entities': ['player'], 'slots': ['hands']})


# ---------------------------------------------------------------- enchantments

def linear(base, step):
    return {'type': 'minecraft:linear', 'base': base, 'per_level_above_first': step}


def cost(base, step):
    return {'base': base, 'per_level_above_first': step}


def enchantment(name, feature, supported, weight, levels, low, high, anvil, effects=None, exclusive=None, conditions=(), primary=None):
    data = {'neoforge:conditions': on(feature) + list(conditions), 'description': {'translate': f'enchantment.{ID}.{name}'}, 'supported_items': supported,
            'weight': weight, 'max_level': levels, 'min_cost': cost(*low), 'max_cost': cost(*high), 'anvil_cost': anvil, 'slots': ['mainhand']}
    if effects:
        data['effects'] = effects
    if exclusive:
        data['exclusive_set'] = f'#{ID}:exclusive/{exclusive}'
    if primary:
        data['primary_items'] = primary
    write(f'data/{ID}/enchantment/{name}.json', data)


def enchantments():
    gauntlet = {'condition': 'minecraft:damage_source_properties', 'predicate': {'source_entity': {'equipment': {'mainhand': {'items': f'#{ID}:gauntlets'}}}}}
    enchantment('impact', 'impact', f'#{ID}:enchantable/impact', 10, 5, (1, 11), (21, 11), 1, {'minecraft:damage': [
        {'effect': {'type': 'minecraft:add', 'value': linear(1, 0.5)}, 'requirements': {'condition': 'minecraft:inverted', 'term': gauntlet}},
        {'effect': {'type': 'minecraft:add', 'value': linear(0.5, 0.25)}, 'requirements': gauntlet}]})
    enchantment('backstabbing', 'backstabbing', f'#{ID}:enchantable/backstabbing', 5, 3, (15, 9), (50, 8), 2,
                conditions=[{'type': 'neoforge:not', 'value': {'type': 'neoforge:mod_loaded', 'modid': 'farmersdelight'}}])
    enchantment('full_charge', 'gun', f'#{ID}:enchantable/gun', 3, 2, (12, 16), (50, 0), 4)

    def freeze(seconds):
        return {'enchanted': 'attacker', 'affected': 'victim', 'effect': {'type': f'{ID}:freeze', 'seconds': seconds}}
    direct = {'condition': 'minecraft:damage_source_properties', 'predicate': {'is_direct': True}}
    thrown = {'condition': 'minecraft:damage_source_properties', 'predicate': {'direct_entity': {'type': f'#{ID}:thrown_weapons'}}}
    arrow = {'condition': 'minecraft:damage_source_properties', 'predicate': {'direct_entity': {'type': '#minecraft:arrows'}}}
    enchantment('frost', 'frost', f'#{ID}:enchantable/frost', 2, 1, (20, 0), (50, 0), 4,
                {'minecraft:post_attack': [freeze(5.0) | {'requirements': arrow}]}, 'one_arrow_element')
    enchantment('frost_aspect', 'frost', '#minecraft:enchantable/fire_aspect', 2, 2, (10, 20), (60, 20), 4,
                {'minecraft:post_attack': [freeze(linear(4, 4)) | {'requirements': {'condition': 'minecraft:any_of', 'terms': [direct, thrown]}}]}, 'one_melee_element')
    enchantment('oblige', 'oblige', '#minecraft:enchantable/trident', 2, 1, (20, 0), (50, 0), 4, exclusive='one_return')


def pack(name):
    write(f'builtin/{name}/pack.mcmeta', {'pack': {'pack_format': 48, 'description': f'Forged to Fit: {name}'}})
    return f'builtin/{name}/data'


def channeling():
    """Level 1 in thunderstorms, 2 in rain as well, 3 always. Levels beyond, from commands, only hit harder."""
    def level(minimum):
        return {'condition': 'minecraft:value_check', 'value': {'type': 'minecraft:enchantment_level', 'amount': linear(1, 1)}, 'range': {'min': minimum}}
    weather = {'condition': 'minecraft:any_of', 'terms': [
        {'condition': 'minecraft:weather_check', 'thundering': True},
        {'condition': 'minecraft:all_of', 'terms': [{'condition': 'minecraft:weather_check', 'raining': True}, level(2)]}, level(3)]}
    bolt = {'type': 'minecraft:all_of', 'effects': [{'type': f'{ID}:lightning', 'damage': linear(5, 2)},
            {'type': 'minecraft:play_sound', 'sound': 'minecraft:item.trident.thunder', 'volume': 5.0, 'pitch': 1.0}]}
    projectile = {'type': f'#{ID}:channeling_projectiles'}
    sky = {'condition': 'minecraft:location_check', 'predicate': {'can_see_sky': True}}
    write(pack('channeling_levels') + '/minecraft/enchantment/channeling.json', {
        'description': {'translate': 'enchantment.minecraft.channeling'}, 'supported_items': '#minecraft:enchantable/trident', 'weight': 1, 'max_level': 3,
        'min_cost': cost(25, 8), 'max_cost': cost(50, 0), 'anvil_cost': 8, 'slots': ['mainhand'], 'effects': {
            'minecraft:post_attack': [{'enchanted': 'attacker', 'affected': 'victim', 'effect': bolt, 'requirements': {'condition': 'minecraft:all_of', 'terms': [weather,
                {'condition': 'minecraft:entity_properties', 'entity': 'this', 'predicate': {'location': {'can_see_sky': True}}},
                {'condition': 'minecraft:entity_properties', 'entity': 'direct_attacker', 'predicate': projectile}]}}],
            'minecraft:hit_block': [{'effect': bolt, 'requirements': {'condition': 'minecraft:all_of', 'terms': [weather,
                {'condition': 'minecraft:entity_properties', 'entity': 'this', 'predicate': projectile}, sky,
                {'condition': 'minecraft:block_state_property', 'block': 'minecraft:lightning_rod'}]}}]}})


def main():
    for folder in (f'assets/{ID}/models', f'assets/{ID}/lang', f'data/{ID}/recipe', f'data/{ID}/advancement/recipes', f'data/{ID}/tags', f'data/{ID}/enchantment',
                   'data/minecraft', 'data/c', 'data/farmersdelight', 'data/curios', 'data/minecolonies', 'builtin/channeling_levels'):
        shutil.rmtree(os.path.join(ROOT, folder), ignore_errors=True)
    models()
    names()
    sounds()
    recipes()
    tags()
    enchantments()
    channeling()


if __name__ == '__main__':
    main()
