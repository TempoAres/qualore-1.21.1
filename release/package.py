"""Package the compiled mod with data matching each game's resource formats."""
import json
import re
import sys
import zipfile
from pathlib import Path
from sources import MAIN, catalog


def convert(data, key, v):
    if '/recipe/' in key:
        if v < (1,20,6):
            result = data['result']
            if 'ingredient' in data:
                data['result'] = result['id']
                data['count'] = result['count']
            else:
                result['item'] = result.pop('id')
                if v < (1,19,4):
                    data.pop('category',None)
        if v >= (1,21,4):
            if 'ingredient' in data:
                data['ingredient'] = data['ingredient']['item']
            else:
                data['key'] = {k:a['item'] for k,a in data['key'].items()}
    if '/advancement/' in key:
        for c in data['criteria'].values():
            cond = c['conditions']
            if 'items' in cond and v < (1,20,6):
                for it in cond['items']:
                    val = it.pop('items')
                    if v < (1,17):
                        it['item'] = val
                    else:
                        it['items'] = [val]
            if 'recipe' in cond and v >= (26,3):
                cond['recipes'] = cond.pop('recipe')
    if '/loot_table/' in key:
        pool = data['pools'][0]
        if v < (1,17):
            pool.pop('bonus_rolls',None)
            pool['rolls'] = 1
            if 'functions' in pool['entries'][0]:
                pool['entries'][0]['functions'][0]['count'] = 2
        if v >= (26,3):
            pool.pop('bonus_rolls',None)
            pool['rolls'] = 1
            entry = pool['entries'][0]
            if 'functions' in entry:
                del entry['functions']
                entry['modifier'] = [
                    {'type':'minecraft:set_count','count':2,'condition':{
                        'type':'minecraft:match_block','blocks':entry['name'],'state':{'type':'double'}}},
                    {'type':'minecraft:explosion_decay'}]
            else:
                pool.pop('conditions')
                pool['condition'] = {'type':'minecraft:survives_explosion'}
    return data


def package(d, dest):
    version = d.name
    v = tuple(map(int,version.split('.')))
    java = json.loads((d/'info.json').read_text())['javaVersion']['majorVersion']
    blocks = catalog(version)
    omitted = set(catalog('1.21.1')) - set(blocks)
    meta = json.loads((MAIN/'resources/fabric.mod.json').read_text())
    meta['version'] = '1.0.0'
    meta['entrypoints'] = {'main':['net.tempo.qualore.Qualore']}
    if v < (26,):
        meta['entrypoints']['client'] = ['net.tempo.qualore.Client']
    with zipfile.ZipFile(d/'api.jar') as api:
        dependency = json.loads(api.read('fabric.mod.json'))['id']
    meta['depends'] = {'fabricloader':'>=0.20.1','minecraft':'='+version,'java':'>='+str(java),dependency:'*'}
    payload = {}
    def put(key,obj):
        payload[key] = json.dumps(obj,ensure_ascii=False,indent=2).encode()
    if v >= (1,17):
        put('qualore.mixins.json',dict(required=True,package='net.tempo.qualore.mixin',
            mixins=['GateMining'],injectors={'defaultRequire':1}))
    else:
        meta.pop('mixins')
    put('fabric.mod.json',meta)
    payload['LICENSE'] = (MAIN.parents[1]/'LICENSE').read_bytes()
    with zipfile.ZipFile(d/'prod.jar') as prod:
        for k in prod.namelist():
            if k.endswith('.class') and k != 'net/tempo/qualore/GateMining.class':
                payload[k] = prod.read(k)
    for root in (MAIN/'generated',MAIN/'resources'):
        for p in root.rglob('*'):
            k = p.relative_to(root).as_posix()
            if not p.is_file() or not k.startswith(('data/','assets/qualore/')): continue
            if any(name in k for name in omitted): continue
            if p.suffix != '.json':
                payload[k] = p.read_bytes()
                continue
            data = json.loads(p.read_text())
            if '/lang/' in k:
                for name in omitted: data.pop('block.qualore.'+name)
                data['itemGroup.qualore.qualore'] = 'Qualore'
            if '/tags/' in k:
                if v < (1,17) and '/mineable/' in k: continue
                data['values'] = [s for s in data['values'] if s.split(':')[-1] in blocks]
                if k.endswith('/mineable/pickaxe.json'):
                    data['values'] = ['qualore:'+b for b in blocks]
            if '/models/item/' in k and v >= (1,21,4):
                put(k.replace('models/item/', 'items/'),{'model':{'type':'minecraft:model','model':data['parent']}})
            data = convert(data,k,v)
            if v < (1,21) and k.startswith('data/'):
                k = re.sub(r'/(recipe|loot_table|advancement|tags/block|tags/item)/',r'/\1s/',k)
            put(k,data)
    recipes = [k for k in payload if re.match('data/qualore/recipes?/',k)]
    rewards = [k for k in payload if re.match('data/qualore/advancements?/',k)]
    assert len(recipes) == len(rewards) == (74 if omitted else 82), len(recipes)
    for key in rewards:
        recipe = 'qualore:'+Path(key).stem
        assert json.loads(payload[key])['rewards']['recipes']==[recipe]
    assert set(blocks) == {Path(k).stem for k in payload if '/blockstates/' in k}
    assert not any('copper_wall' in k for k in payload)
    assert 'net/tempo/qualore/Qualore.class' in payload
    dest.mkdir(parents=True,exist_ok=True)
    file = dest/f'qualore-1.0.0+mc{version}-fabric.jar'
    with zipfile.ZipFile(file,'w') as archive:
        for k in sorted(payload):
            archive.writestr(zipfile.ZipInfo(k),payload[k],compress_type=zipfile.ZIP_DEFLATED)
    print(file.name, len(blocks), len(recipes))


if __name__ == '__main__':
    package(Path(sys.argv[1]).resolve(), Path(sys.argv[2]))
