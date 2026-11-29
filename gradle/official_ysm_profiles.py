"""Generate NeoForge 1.21.1 startup targets from the unmodified official YSM 2.6.5 JAR.

Usage: python gradle/official_ysm_profiles.py path/to/official-ysm.jar [--write]
The release JARs are development inputs only and are never bundled with RYSM.
"""
import argparse
import json
from pathlib import Path
import zipfile

ROOT = Path(__file__).resolve().parents[1]
MOD = "Lnet/neoforged/fml/common/Mod;"
SUBSCRIBER = "Lnet/neoforged/fml/common/EventBusSubscriber;"
PLUGIN = "com.elfmcys.yesstevemodel.mixin.plugin.MixinTweaker"
EXTENSIONS = {"Lsnownee/jade/api/WailaPlugin;": "jade"}


class Reader:
    def __init__(self, data):
        self.data, self.pos = data, 0

    def read(self, count):
        value = self.data[self.pos:self.pos + count]
        self.pos += count
        return value

    def number(self, size):
        return int.from_bytes(self.read(size), "big")


def class_annotations(data):
    """Read class-level annotations without loading or initializing official classes."""
    r = Reader(data)
    assert r.number(4) == 0xCAFEBABE
    r.read(4)
    cp, count = [None], r.number(2)
    while len(cp) < count:
        tag = r.number(1)
        if tag == 1:
            cp.append(r.read(r.number(2)).decode("utf-8", errors="replace"))
        elif tag in (7, 8, 16, 19, 20):
            cp.append(r.number(2))
        elif tag in (3, 4, 9, 10, 11, 12, 17, 18):
            cp.append(r.read(4))
        elif tag in (5, 6):
            cp.extend([r.read(8), None])
        elif tag == 15:
            cp.append(r.read(3))
        else:
            raise ValueError(f"Unknown constant pool tag {tag}")
    r.read(4)
    super_name = cp[cp[r.number(2)]]
    r.read(2 * r.number(2))

    def attributes(reader):
        return [(cp[reader.number(2)], reader.read(reader.number(4)))
                for _ in range(reader.number(2))]

    for _ in range(2):  # fields, then methods
        for _ in range(r.number(2)):
            r.read(6)
            attributes(r)

    def value(a):
        tag = chr(a.number(1))
        if tag in "BCDFIJSZsc":
            return cp[a.number(2)]
        if tag == "e":
            return (cp[a.number(2)], cp[a.number(2)])
        if tag == "@":
            return annotation(a)
        if tag == "[":
            return [value(a) for _ in range(a.number(2))]
        raise ValueError(tag)

    def annotation(a):
        name = cp[a.number(2)]
        return name, {cp[a.number(2)]: value(a) for _ in range(a.number(2))}

    annotations = {}
    for name, payload in attributes(r):
        if name in ("RuntimeVisibleAnnotations", "RuntimeInvisibleAnnotations"):
            a = Reader(payload)
            annotations.update(annotation(a) for _ in range(a.number(2)))
    return super_name, annotations


def neoforge_profile(jar):
    with zipfile.ZipFile(jar) as z:
        targets, entrypoints, client_only, optional = [], [], [], {}
        for name in z.namelist():
            if not name.endswith(".class"):
                continue
            parent, annotations = class_annotations(z.read(name))
            classname = name[:-6].replace("/", ".")
            is_mod = annotations.get(MOD, {}).get("value") == "yes_steve_model"
            if is_mod:
                entrypoints.append(classname)
            extension = next((mod for annotation, mod in EXTENSIONS.items() if annotation in annotations), None)
            if is_mod or SUBSCRIBER in annotations or extension or classname in (PLUGIN, "com.elfmcys.yesstevemodel.YesSteveModel"):
                assert parent == "java/lang/Object", (classname, parent)
                targets.append(classname)
                if extension:
                    optional[classname] = extension
                subscriber_sides = annotations.get(SUBSCRIBER, {}).get("value", [])
                if subscriber_sides == [("Lnet/neoforged/api/distmarker/Dist;", "CLIENT")] or annotations.get("Lnet/neoforged/api/distmarker/OnlyIn;", {}).get("value", (None, None))[1] == "CLIENT":
                    client_only.append(classname)
        assert len(entrypoints) == 1 and PLUGIN in targets
        return {"entrypoint": entrypoints[0], "targets": sorted(targets), "clientOnly": sorted(client_only), "optional": optional}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("jar", type=Path)
    parser.add_argument("--write", action="store_true")
    args = parser.parse_args()
    with zipfile.ZipFile(args.jar) as archive:
        import tomllib
        metadata = tomllib.loads(archive.read("META-INF/neoforge.mods.toml").decode("utf-8"))
        official = next(mod for mod in metadata["mods"] if mod["modId"] == "yes_steve_model")
        assert official["version"] == "2.6.5-neoforge+mc1.21.1", "Unsupported official YSM release"
    candidate = neoforge_profile(args.jar)
    profile = {"versions": {"2.6.5": candidate}, "targets": candidate["targets"]}
    output = ROOT / "neoforge/src/main/resources/rysm-official-neoforge.json"
    if args.write:
        output.write_text(json.dumps(profile, indent=2) + "\n", encoding="utf-8")
    else:
        assert json.loads(output.read_text(encoding="utf-8")) == profile, "Official startup layout changed"
    print("Verified official NeoForge 2.6.5:", len(candidate["targets"]), "startup targets")


if __name__ == "__main__":
    main()
