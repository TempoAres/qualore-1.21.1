"""Build exact-version Fabric artifacts from the same Qualore catalog and assets."""
import argparse
import hashlib
import io
import json
import os
from pathlib import Path
import shutil
import subprocess
import tempfile
import zipfile

from package import package
from sources import generate, HERE
from verify import verify

TARGETS = json.loads((HERE / 'targets.json').read_text())
FABRIC = 'https://maven.fabricmc.net/'
ROOT = HERE.parent / 'build' / 'releases'
CACHE = HERE.parent / '.gradle' / 'qualore'
LOADER = '0.20.1'


def download(file, url, digest=None):
    if not file.exists():
        file.parent.mkdir(parents=True, exist_ok=True)
        tmp = file.with_suffix(file.suffix+'.part')
        subprocess.run(['curl','-fsSL','--retry','3',url,'-o',tmp],check=True)
        tmp.replace(file)
    if digest:
        algo = {40:'sha1',64:'sha256',128:'sha512'}[len(digest)]
        if hashlib.new(algo,file.read_bytes()).hexdigest() != digest:
            raise ValueError(f'Checksum mismatch for {file}')
    return file


def maven(coord, repo=FABRIC, digest=None):
    group, artifact, version = coord.split(':')
    name = f'{artifact}-{version}.jar'
    return download(CACHE/'lib'/name,repo+group.replace('.','/')+f'/{artifact}/{version}/{name}',digest)


def classpath(paths):
    return os.pathsep.join(map(str,paths))


def remap(src, dest, mappings, source, target, *libraries):
    asm = ['asm','asm-util','asm-tree','asm-analysis','asm-commons']
    deps = [maven(f'org.ow2.asm:{a}:9.6','https://repo.maven.apache.org/maven2/') for a in asm]
    deps += [maven('net.fabricmc:tiny-remapper:0.10.3'),maven('net.fabricmc:mapping-io:0.6.1')]
    subprocess.run(['java','-Xmx1G','-cp',classpath(deps),'net.fabricmc.tinyremapper.Main',
                    src,dest,mappings,source,target,*libraries,'--ignoreConflicts'],check=True)


def prepare(folder):
    version = folder.name
    cfg = TARGETS[version]
    info = json.loads(download(folder/'info.json',cfg['metadata'],cfg['sha1']).read_text())
    client = info['downloads']['client']
    mc = download(folder/'client.jar',client['url'],client['sha1'])
    api = download(folder/'api.jar',cfg['api'],cfg['api_sha512'])
    fab = folder/'fapi.jar'
    # Only use the API modules needed for compilation. Players install Fabric API separately.
    modules = ('api-base','item-group','creative-tab','blockrender','rendering-v1','object-builder','block-api')
    if not fab.exists():
        with zipfile.ZipFile(api) as bundle, zipfile.ZipFile(fab,'w') as out:
            for n in bundle.namelist():
                if n.endswith('.jar') and any(part in n for part in modules):
                    with zipfile.ZipFile(io.BytesIO(bundle.read(n))) as inner:
                        for member in inner.namelist():
                            if member.endswith('.class'):
                                out.writestr(member,inner.read(member))
    if 'yarn' in cfg:
        for name,artifact,tag in [('inter','intermediary',version),('yarn','yarn',cfg['yarn'])]:
            url = f'{FABRIC}net/fabricmc/{artifact}/{tag}/{artifact}-{tag}-v2.jar'
            archive = download(folder/(name+'.jar'),url,cfg[name+'_sha256'])
            with zipfile.ZipFile(archive) as z:
                (folder/(name[0]+'.tiny')).write_bytes(z.read('mappings/mappings.tiny'))
        mid = folder/'mid.jar'
        if not mid.exists():
            remap(mc,mid,folder/'i.tiny','official','intermediary')
        if not (folder/'mc.jar').exists():
            remap(mid,folder/'mc.jar',folder/'y.tiny','intermediary','named')
        if not (folder/'fab.jar').exists():
            remap(fab,folder/'fab.jar',folder/'y.tiny','intermediary','named',mid)
        mc, fab = folder/'mc.jar', folder/'fab.jar'
    profile = download(CACHE/'loader.json',
        f'https://meta.fabricmc.net/v2/versions/loader/26.4/{LOADER}/server/json')
    loader = [maven(d['name'],d['url'],d.get('sha1')) for d in json.loads(profile.read_text())['libraries']]
    required = {'datafixerupper','guava','brigadier','authlib','slf4j-api','fastutil','gson','joml',
                'jspecify','log4j-api','failureaccess','annotations','commons-lang3'}
    libs = []
    for entry in info['libraries']:
        dep = entry['downloads'].get('artifact')
        if dep and entry['name'].split(':')[1] in required:
            libs.append(download(CACHE/'lib'/Path(dep['path']).name,dep['url'],dep['sha1']))
    return info,[mc,fab,*loader,*libs],loader


def build(version, smoke):
    folder = CACHE / version
    folder.mkdir(parents=True,exist_ok=True)
    info, cp, loader = prepare(folder)
    level = str(info['javaVersion']['majorVersion'])
    with tempfile.TemporaryDirectory(dir=folder) as temp:
        stage = Path(temp)/version
        stage.mkdir()
        catalog = generate(stage)
        classes = stage/'classes'
        subprocess.run(['javac','-proc:none','--release',level,'-cp',classpath(cp),'-d',classes,
                        *sorted((stage/'src').glob('*.java'))],check=True)
        dev = stage/'dev.jar'
        with zipfile.ZipFile(dev,'w') as jar:
            for f in classes.rglob('*.class'):
                jar.write(f,f.relative_to(classes).as_posix())
        prod = folder/'prod.jar'
        if version.startswith('1.'):
            remap(dev,stage/'prod.jar',folder/'y.tiny','named','intermediary',*cp[:2])
            (stage/'prod.jar').replace(prod)
        else:
            dev.replace(prod)
        package(folder,ROOT)
        verify(version,ROOT/f"qualore-1.0.0+mc{version}-fabric.jar",folder/"client.jar")
        if smoke:
            server = info['downloads']['server']
            game = download(folder/'server.jar',server['url'],server['sha1'])
            mods = stage/'mods'
            mods.mkdir()
            shutil.copy(folder/'api.jar',mods)
            shutil.copy(ROOT/f'qualore-1.0.0+mc{version}-fabric.jar',mods)
            if 'yarn' in TARGETS[version]:
                loader.append(folder/'inter.jar')
            runtime = os.environ.get('JAVA_'+level,'java')
            result = subprocess.run([runtime,'-Xmx1500m','-Dlog4j2.formatMsgNoLookups=true',
                '-cp',classpath([*loader,game]),'net.fabricmc.loader.impl.launch.knot.KnotServer',
                '--initSettings'],cwd=stage,stdout=subprocess.PIPE,stderr=subprocess.STDOUT,text=True,timeout=600)
            (ROOT/f'{version}.log').write_text(result.stdout)
            result.check_returncode()
            if f'[Qualore] Registered {len(catalog)} blocks and items' not in result.stdout:
                raise RuntimeError(f'Missing registration marker for {version}')


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('versions',nargs='+',choices=list(TARGETS)+['all'])
    parser.add_argument('--smoke',action='store_true')
    args = parser.parse_args()
    for target in TARGETS if 'all' in args.versions else args.versions:
        build(target,args.smoke)
