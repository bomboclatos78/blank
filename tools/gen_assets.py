import zlib, struct, json, random, os
R = 'src/main/resources/'
A = R + 'assets/spiritstands/'
D = R + 'data/spiritstands/recipe/'

def png(path, w, h, px):
    raw = b''.join(b'\x00' + b''.join(bytes(px[y][x]) for x in range(w)) for y in range(h))
    def ch(t, d):
        return struct.pack('>I', len(d)) + t + d + struct.pack('>I', zlib.crc32(t + d) & 0xffffffff)
    open(path, 'wb').write(b'\x89PNG\r\n\x1a\n' + ch(b'IHDR', struct.pack('>IIBBBBB', w, h, 8, 6, 0, 0, 0))
                           + ch(b'IDAT', zlib.compress(raw, 9)) + ch(b'IEND', b''))

# id: (base, accent, extra, eye)  -- ozgun renk paletleri (yer tutucu skin'ler)
STANDS = {
 'chronos': ((45,150,165),(200,120,60),(190,195,205),(250,230,120)),
 'chronos_ascendant': ((225,225,235),(70,110,200),(180,190,210),(20,20,30)),
 'verdant_genesis': ((120,190,90),(230,150,60),(90,60,40),(255,240,150)),
 'genesis_zero': ((210,235,200),(240,200,70),(255,255,255),(120,220,160)),
 'astral_titan': ((60,70,150),(200,200,215),(25,25,50),(255,255,255)),
 'crimson_eclipse': ((110,30,50),(30,20,30),(200,170,60),(255,120,60)),
 'blast_specter': ((150,200,240),(40,40,60),(250,140,40),(255,255,120)),
 'ember_talon': ((50,60,70),(255,150,30),(255,220,90),(255,90,30)),
 'emerald_weaver': ((180,120,200),(230,235,240),(100,60,140),(120,240,200)),
 'pale_serpent': ((170,180,160),(40,60,50),(110,130,100),(255,60,60)),
 'lunar_inverter': ((30,30,45),(120,200,230),(200,220,240),(120,230,255)),
 'zenith_rush': ((245,240,225),(210,60,80),(120,120,130),(255,200,80)),
 'parallel_hare': ((235,200,150),(60,160,140),(255,255,255),(250,80,120)),
 'parallel_hare_ascended': ((200,160,230),(250,210,90),(255,255,255),(90,220,240)),
}
BOXES = {'head':(0,0,8,8,8),'body':(16,16,8,12,4),'rarm':(40,16,4,12,4),
         'rleg':(0,16,4,12,4),'larm':(32,48,4,12,4),'lleg':(16,48,4,12,4)}

def faces(u, v, w, h, d):
    return {'top':(u+d,v,w,d),'bottom':(u+d+w,v,w,d),'right':(u,v+d,d,h),
            'front':(u+d,v+d,w,h),'left':(u+d+w,v+d,d,h),'back':(u+2*d+w,v+d,w,h)}

def skin(name, base, accent, extra, eye):
    px = [[(0,0,0,0)]*64 for _ in range(64)]
    def rect(x, y, w, h, c):
        for yy in range(y, y+h):
            for xx in range(x, x+w):
                px[yy][xx] = (*c, 255)
    for key, (u,v,w,h,d) in BOXES.items():
        f = faces(u,v,w,h,d)
        for fx, fy, fw, fh in f.values(): rect(fx, fy, fw, fh, base)
        sides = ['right','front','left','back']
        if key in ('rleg','lleg'):
            for s in sides: x,y,fw,fh = f[s]; rect(x, y+fh-3, fw, 3, accent)
        if key in ('rarm','larm'):
            for s in sides:
                x,y,fw,fh = f[s]; rect(x, y+fh-3, fw, 3, extra); rect(x, y, fw, 2, accent)
        if key == 'body':
            for s in sides: x,y,fw,fh = f[s]; rect(x, y+fh-2, fw, 2, accent)
            x,y,fw,fh = f['front']; rect(x+3, y+3, 2, 2, accent); rect(x, y+6, fw, 1, extra)
        if key == 'head':
            x,y,fw,fh = f['top']; rect(x, y, fw, fh, extra)
            for s in sides: x,y,fw,fh = f[s]; rect(x, y, fw, 2, extra)
            x,y,fw,fh = f['front']
            rect(x+1, y+3, 2, 1, eye); rect(x+5, y+3, 2, 1, eye); rect(x+3, y+6, 2, 1, accent)
    rnd = random.Random(name)
    for y in range(64):
        for x in range(64):
            r,g,b,a = px[y][x]
            if a:
                j = rnd.randint(-7, 7)
                px[y][x] = (max(0,min(255,r+j)), max(0,min(255,g+j)), max(0,min(255,b+j)), 255)
    png(A + 'textures/entity/%s.png' % name, 64, 64, px)

for n, p in STANDS.items(): skin(n, *p)

def icon(name, shape, c1, c2):
    px = [[(0,0,0,0)]*16 for _ in range(16)]
    def put(x, y, c):
        if 0 <= x < 16 and 0 <= y < 16: px[y][x] = (*c, 255)
    if shape == 'arrow':
        for i in range(12): put(2+i, 13-i, c1); put(3+i, 13-i, c1)
        for dx, dy in [(0,0),(-1,0),(0,1),(-2,0),(0,2),(-1,1)]: put(13+dx, 2+dy, c2)
        put(1,13,(200,40,40)); put(2,14,(200,40,40)); put(1,12,(200,40,40)); put(3,14,(200,40,40))
    elif shape == 'disc':
        for y in range(16):
            for x in range(16):
                d = (x-7.5)**2 + (y-7.5)**2
                if 4 < d < 40: put(x, y, c1)
                elif d <= 4: pass
        for x in range(4, 12): put(x, 3, c2)
    elif shape == 'ball':
        for y in range(16):
            for x in range(16):
                if (x-7.5)**2 + (y-7.5)**2 < 30: put(x, y, c1 if (x+y) % 5 else c2)
    elif shape == 'bone':
        for i in range(11): put(3+i, 12-i, c1); put(4+i, 12-i, c1)
        for dx, dy in [(2,13),(4,13),(2,11),(12,2),(14,2),(12,4)]: put(dx, dy, c2)
    else:  # gem
        for y in range(16):
            for x in range(16):
                if abs(x-7.5) + abs(y-7.5) < 7: put(x, y, c1 if x < 8 else c2)
    png(A + 'textures/item/%s.png' % name, 16, 16, px)

ITEMS = {
 'stand_arrow': ('arrow',(150,110,60),(240,200,60)),
 'ascension_arrow': ('arrow',(230,190,50),(170,60,220)),
 'chrono_core': ('ball',(45,150,165),(250,230,120)),
 'rift_relic': ('gem',(250,80,120),(200,60,100)),
 'serpent_seed': ('disc',(200,210,200),(255,60,60)),
 'zenith_shard': ('bone',(245,240,225),(210,60,80)),
}
for n, (s, c1, c2) in ITEMS.items():
    icon(n, s, c1, c2)
    json.dump({'parent': 'minecraft:item/generated', 'textures': {'layer0': 'spiritstands:item/' + n}},
              open(A + 'models/item/%s.json' % n, 'w'))

def recipe(name, ings):
    json.dump({'type': 'minecraft:crafting_shapeless', 'category': 'misc',
               'ingredients': [{'item': 'minecraft:' + i} for i in ings],
               'result': {'id': 'spiritstands:' + name, 'count': 1}}, open(D + name + '.json', 'w'), indent=1)
recipe('stand_arrow', ['arrow', 'gold_ingot', 'diamond', 'amethyst_shard'])
recipe('ascension_arrow', ['arrow', 'nether_star', 'amethyst_block'])
recipe('chrono_core', ['nether_star', 'clock', 'echo_shard'])
recipe('rift_relic', ['nether_star', 'ender_eye', 'amethyst_shard'])
recipe('serpent_seed', ['nether_star', 'slime_ball', 'spider_eye'])
recipe('zenith_shard', ['nether_star', 'bone_block', 'echo_shard'])

en = {'entity.spiritstands.stand': 'Stand',
      'item.spiritstands.stand_arrow': 'Stand Arrow', 'item.spiritstands.ascension_arrow': 'Ascension Arrow',
      'item.spiritstands.chrono_core': 'Chrono Core', 'item.spiritstands.rift_relic': 'Rift Relic',
      'item.spiritstands.serpent_seed': 'Serpent Seed', 'item.spiritstands.zenith_shard': 'Zenith Shard',
      'key.spiritstands.summon': 'Stand Çağır / Geri Çek', 'key.spiritstands.ability1': 'Stand Yeteneği 1',
      'key.spiritstands.ability2': 'Stand Yeteneği 2', 'key.spiritstands.ability3': 'Stand Yeteneği 3',
      'category.spiritstands': 'Spirit Stands'}
for lang in ('en_us', 'tr_tr'):
    json.dump(en, open(A + 'lang/%s.json' % lang, 'w'), ensure_ascii=False, indent=1)
print('assets ok')
