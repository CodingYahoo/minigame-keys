#!/usr/bin/env bash
# Builds MinigameKeys-2.0.0.jar with javac. Needs a JDK 25, Python, the game (26.4.1) in .minecraft
# and the Fabric loader 0.20.1, for example from the Modrinth app. Both are only read.
# Set MINECRAFT and LIBRARIES if yours are somewhere else.
H="$(cd "$(dirname "${BASH_SOURCE[0]}")" && (pwd -W 2>/dev/null || pwd))"
export MINECRAFT="${MINECRAFT:-${APPDATA//\\//}/.minecraft}" LIBRARIES="${LIBRARIES:-${APPDATA//\\//}/ModrinthApp/meta/libraries}"
CP="$(python - <<'P'
import glob, json, os
mc, more, v = os.environ['MINECRAFT'], os.environ['LIBRARIES'], '26.4.1'
cp = [f'{mc}/versions/{v}/{v}.jar']
for l in json.load(open(f'{mc}/versions/{v}/{v}.json'))['libraries']:
    a = l['downloads'].get('artifact')
    if a: cp += [f for f in (f'{mc}/libraries/' + a['path'], f'{more}/' + a['path']) if os.path.exists(f)][:1]
for n in ('net/fabricmc/fabric-loader/0.20.1', 'net/fabricmc/sponge-mixin/*'): cp += glob.glob(f'{more}/{n}/*.jar')
print(os.pathsep.join(cp))
P
)"
rm -rf "$H/out"; mkdir -p "$H/out"
javac -nowarn -encoding UTF-8 -Xlint:-options -proc:none -source 21 -target 21 -cp "$CP" -d "$H/out" "$H"/src/minigamekeys/*.java "$H"/src/minigamekeys/mixin/*.java || exit 1
cp "$H"/resources/* "$H/LICENSE" "$H/out/"
printf 'Fabric-Mapping-Namespace: official\n' > "$H/manifest.txt"
jar --create --file "$H/MinigameKeys-2.0.0.jar" --manifest "$H/manifest.txt" --date 2026-01-01T00:00:00Z -C "$H/out" .
rm -rf "$H/out" "$H/manifest.txt"; echo "built MinigameKeys-2.0.0.jar"
