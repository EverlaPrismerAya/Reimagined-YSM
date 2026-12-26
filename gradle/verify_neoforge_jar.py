"""Check production packaging: python gradle/verify_neoforge_jar.py path/to/mod.jar."""
import io
import json
from pathlib import Path
import sys
import tomllib
import zipfile


def verify(path):
    with zipfile.ZipFile(path) as archive:
        assert archive.testzip() is None, "Corrupt JAR"
        names = set(archive.namelist())
        metadata = tomllib.loads(archive.read("META-INF/neoforge.mods.toml").decode())
        assert metadata["mods"][0]["modId"] == "rysm"
        assert not any(n.startswith("assets/yes_steve_model/builtin/") for n in names)
        assert not any(n.startswith("org/mozilla/classfile/") for n in names), "Unrelocated Rhino classfile package"
        for name in names:
            if name.startswith("net/everla/ysmJsLib/shaded/rhino/") and name.endswith(".class"):
                assert b"Lorg/mozilla/javascript/" not in archive.read(name), f"Unrelocated Rhino descriptor in {name}"
        assert "META-INF/mods.toml" not in names, "Legacy Forge metadata"
        for entry in metadata["mixins"]:
            config = json.loads(archive.read(entry["config"]))
            assert config["compatibilityLevel"] == "JAVA_21"
            for group in ("mixins", "client", "server"):
                for name in config.get(group, []):
                    assert (config["package"] + "." + name).replace(".", "/") + ".class" in names
        for entry in json.loads(archive.read("META-INF/jarjar/metadata.json"))["jars"]:
            with zipfile.ZipFile(io.BytesIO(archive.read(entry["path"]))) as nested:
                assert nested.testzip() is None
        for name in (
            "rip/ysm/imagestream/webp/WebpDecoder.class",
            "net/everla/ysmJsLib/shaded/rhino/Context.class",
            "net/everla/ysmJsLib/shaded/classfile/ClassFileWriter.class",
            "net/everla/ysmJsLib/shaded/compress/archivers/zip/ZipFile.class",
            "net/everla/ysmJsLib/shaded/xz/XZInputStream.class",
            "net/everla/ysmCompactLayer/disable_official.js",
            "META-INF/coremods.json",
            "rysm-official-neoforge.json",
        ):
            assert name in names, "Missing runtime entry: " + name
    print("NeoForge JAR packaging verified:", Path(path).name)


if __name__ == "__main__":
    verify(sys.argv[1])
