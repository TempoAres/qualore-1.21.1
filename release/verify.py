"""Check the packed resources against the selected vanilla client JAR."""
import json
from pathlib import Path
import re
import sys
import zipfile

from sources import catalog


def verify(version, artifact, client):
    v = tuple(map(int,version.split('.')))
    expected = catalog(version)
    suffix = 's' if v < (1,21) else ''
    with zipfile.ZipFile(artifact) as mod, zipfile.ZipFile(client) as vanilla:
        assert not mod.testzip()
        assert len(set(mod.namelist())) == len(mod.namelist())
        assert not any(n.startswith(('assets/minecraft/', 'net/minecraft/', '.cache/')) for n in mod.namelist())
        files = {k:json.loads(mod.read(k)) for k in mod.namelist() if k.endswith('.json')}
        meta = files['fabric.mod.json']
        assert meta['version'] == '1.0.0' and meta['depends']['minecraft'] == '=' + version
        for group in meta['entrypoints'].values():
            for entry in group:
                assert entry.replace('.','/')+'.class' in mod.NameToInfo
        for config in meta.get('mixins',[]):
            for mixin in files[config]['mixins']:
                path = files[config]['package'].replace('.','/')+'/'+mixin+'.class'
                assert path in mod.NameToInfo
        for path, obj in files.items():
            if not path.startswith('assets/qualore/'):
                continue
            for key, ns, ref in re.findall(r'"(model|parent|texture|all|top|bottom|side|wall|particle)"\s*:\s*"(minecraft|qualore):([^"]+)"',json.dumps(obj)):
                resource = ('models/'+ref+'.json' if key in ('model','parent') else 'textures/'+ref+'.png')
                name = 'assets/'+ns+'/'+resource
                assert name in (vanilla if ns == 'minecraft' else mod).NameToInfo, (path,name)
        for block in expected:
            assert f'assets/qualore/blockstates/{block}.json' in files
            assert f'assets/qualore/models/item/{block}.json' in files
            if v >= (1,21,4):
                assert f'assets/qualore/items/{block}.json' in files
            assert files['assets/qualore/lang/en_us.json']['block.qualore.'+block]
            loot = files[f'data/qualore/loot_table{suffix}/blocks/{block}.json']
            assert loot['pools'][0]['entries'][0]['name'] == 'qualore:'+block
            assert f'data/qualore/recipe{suffix}/{block}.json' in files
        for path, data in files.items():
            if path.startswith('data/minecraft/tags/'):
                assert all(i.removeprefix('qualore:') in expected for i in data['values'])
            if not path.startswith(f'data/qualore/recipe{suffix}/'):
                continue
            name = Path(path).stem
            unlock = files[f'data/qualore/advancement{suffix}/recipes/building_blocks/{name}.json']
            assert unlock['rewards']['recipes'] == ['qualore:'+name]
            assert list(unlock['criteria']['has_the_recipe']['conditions'].values()) == ['qualore:'+name]
            result = data['result']
            if isinstance(result,dict):
                result = result['id' if v >= (1,20,6) else 'item']
            assert result.startswith('qualore:') and result[8:] in expected, (name,result)
            inputs = data['key'].values() if 'key' in data else [data['ingredient']]
            for ingredient in inputs:
                item = ingredient if v >= (1,21,4) else ingredient['item']
                model = 'items' if v >= (1,21,4) else 'models/item'
                assert f'assets/minecraft/{model}/{item[10:]}.json' in vanilla.NameToInfo, (name,item)
    print(f'{version} passed archive checks')


if __name__ == '__main__':
    verify(*sys.argv[1:])
