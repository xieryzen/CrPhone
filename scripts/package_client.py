#!/usr/bin/env python3
"""Create a portable ZIP with a Modrinth-importable pack and manual installer."""
import hashlib, json, pathlib, urllib.request, zipfile, sys
ROOT=pathlib.Path(__file__).resolve().parents[1]
version=json.loads((ROOT/'resources/fabric.mod.json').read_text())['version']
jar=ROOT/'build/libs'/f'CrPhone-{version}+mc1.21.11.jar'
out=ROOT/'build/libs'
def fetch_json(url):
    request=urllib.request.Request(url,headers={'User-Agent':'xieryzen/CrPhone-pack (github.com/xieryzen/CrPhone)'})
    with urllib.request.urlopen(request, timeout=30) as response:
        return json.load(response)
api='https://api.modrinth.com/v2'
svc=fetch_json(api+'/version/arpQQSyx')
from urllib.parse import urlencode
versions=fetch_json(api+'/project/fabric-api/version?'+urlencode({'loaders':'["fabric"]','game_versions':'["1.21.11"]'}))
fabric=next(v for v in versions if v['version_number']=='0.141.4+1.21.11')
files=[]
for mod in (svc,fabric):
    assert '1.21.11' in mod['game_versions'] and 'fabric' in mod['loaders']
    f=next(x for x in mod['files'] if x['primary'])
    assert f['url'].startswith('https://cdn.modrinth.com/')
    assert '/' not in f['filename'] and '\\' not in f['filename']
    files.append({'path':'mods/'+f['filename'],'hashes':{'sha1':f['hashes']['sha1'],'sha512':f['hashes']['sha512']},'env':{'client':'required','server':'required'},'downloads':[f['url']],'fileSize':f['size']})
index={'formatVersion':1,'game':'minecraft','versionId':version,'name':'CrPhone by Xiero','summary':'CrPhone + Fabric API + Simple Voice Chat','files':files,'dependencies':{'minecraft':'1.21.11','fabric-loader':'0.18.4'}}
pack=out/f'CrPhone-{version}.mrpack'
with zipfile.ZipFile(pack,'w',zipfile.ZIP_DEFLATED) as z:
    z.writestr('modrinth.index.json',json.dumps(index,indent=2))
    z.write(jar,'overrides/mods/'+jar.name)
readme='''CrPhone by Xiero — Minecraft Java 1.21.11 / Fabric / Java 21
1. Extract this ZIP.
2. Import the included .mrpack into Modrinth App or Prism Launcher. It installs Fabric, Fabric API and Simple Voice Chat from official sources.
3. For manual installation, put the included CrPhone JAR in your mods folder and run install-dependencies.ps1 (Windows) or install-dependencies.py (Python 3).
   Select the actual instance mods directory. Install Fabric Loader 0.18.4 or newer if needed.
4. The server needs the same three mods. Configure Simple Voice Chat UDP (default 24454).
5. Remove old versions manually before launching, after backing up. Do not mix versions.
Simple Voice Chat by henkelmax is fetched from Modrinth, not redistributed here.
'''
py='''import hashlib,json,pathlib,urllib.request
base=pathlib.Path(__file__).resolve().parent
target=pathlib.Path(input("Path to instance mods folder: ").strip().strip('"')).expanduser()
target.mkdir(parents=True,exist_ok=True)
for entry in json.loads((base/"dependencies.json").read_text()):
    name=pathlib.PurePosixPath(entry["path"]).name
    if name!=entry["path"].split("/")[-1]: raise ValueError("Invalid path")
    url=entry["downloads"][0]
    if not url.startswith("https://cdn.modrinth.com/"): raise ValueError("Untrusted URL")
    with urllib.request.urlopen(url,timeout=60) as r: data=r.read(entry["fileSize"]+1)
    if len(data)!=entry["fileSize"] or hashlib.sha512(data).hexdigest()!=entry["hashes"]["sha512"]: raise ValueError("Checksum mismatch: "+name)
    dst=target/name
    if dst.exists() and dst.read_bytes()!=data: raise FileExistsError(dst)
    dst.write_bytes(data)
    print("Verified:",name)
'''
ps=r'''$ErrorActionPreference = "Stop"
$target = Read-Host "Path to instance mods folder"
New-Item -ItemType Directory -Force -Path $target | Out-Null
$entries = Get-Content (Join-Path $PSScriptRoot "dependencies.json") -Raw | ConvertFrom-Json
foreach ($entry in $entries) {
  $name = Split-Path $entry.path -Leaf
  $url = $entry.downloads[0]
  if (-not $url.StartsWith("https://cdn.modrinth.com/")) { throw "Untrusted URL" }
  $temp = New-TemporaryFile
  try {
    Invoke-WebRequest -Uri $url -OutFile $temp.FullName
    if ((Get-Item $temp.FullName).Length -ne $entry.fileSize -or (Get-FileHash $temp.FullName -Algorithm SHA512).Hash -ne $entry.hashes.sha512) { throw "Checksum mismatch: $name" }
    $dest = Join-Path $target $name
    if (Test-Path $dest) { if ((Get-FileHash $dest -Algorithm SHA512).Hash -ne $entry.hashes.sha512) { throw "Existing file differs: $dest" } } else { Copy-Item $temp.FullName $dest }
    Write-Host "Verified: $name"
  } finally { Remove-Item $temp.FullName -ErrorAction SilentlyContinue }
}
'''
bundle=out/f'CrPhone-{version}-Complete.zip'
with zipfile.ZipFile(bundle,'w',zipfile.ZIP_DEFLATED) as z:
    z.write(jar,jar.name)
    z.write(pack,pack.name)
    z.writestr('INSTALL.txt',readme)
    z.writestr('dependencies.json',json.dumps(files,indent=2))
    z.writestr('install-dependencies.py',py)
    z.writestr('install-dependencies.ps1',ps)
print(bundle,pack)
