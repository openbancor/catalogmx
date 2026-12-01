"""Hojas XSLT oficiales del SAT empaquetadas (cadena original CFDI y TFD)."""

from __future__ import annotations

import fnmatch
from pathlib import Path

import pytest

from catalogmx import sat_xslt

PACKAGE_ROOT = Path(__file__).resolve().parents[1]
SHARED_RESOURCES = PACKAGE_ROOT.parent / "shared-data" / "sat" / "xsd" / "resources"


def _xslt_files(root: Path) -> dict[str, bytes]:
    return {p.relative_to(root).as_posix(): p.read_bytes() for p in root.rglob("*.xslt")}


def test_packaged_xslt_match_shared_data_exactly() -> None:
    packaged = _xslt_files(sat_xslt.xslt_root())
    canonical = _xslt_files(SHARED_RESOURCES)
    assert canonical, "shared-data sin XSLT"
    assert packaged.keys() == canonical.keys()
    assert [k for k in canonical if packaged[k] != canonical[k]] == []


def test_package_data_globs_cover_every_packaged_xslt() -> None:
    tomllib = pytest.importorskip("tomllib")
    pyproject = tomllib.loads((PACKAGE_ROOT / "pyproject.toml").read_text())
    globs = pyproject["tool"]["setuptools"]["package-data"]["catalogmx"]
    package_dir = PACKAGE_ROOT / "catalogmx"
    missing = [
        rel
        for rel in (
            p.relative_to(package_dir).as_posix() for p in sat_xslt.xslt_root().rglob("*.xslt")
        )
        if not any(fnmatch.fnmatch(rel, g.replace("**/", "*")) for g in globs)
    ]
    assert missing == []
    manifest = (PACKAGE_ROOT / "MANIFEST.in").read_text()
    assert "recursive-include catalogmx/data/sat/xslt *.xslt" in manifest


@pytest.mark.parametrize(
    "ref",
    [*sat_xslt.CADENA_ORIGINAL_CFDI.values(), *sat_xslt.CADENA_ORIGINAL_TFD.values()],
)
def test_declared_stylesheets_exist(ref: str) -> None:
    assert sat_xslt.xslt_path(ref).is_file()


@pytest.mark.parametrize(
    "ref",
    [
        "http://www.sat.gob.mx/sitio_internet/cfd/4/cadenaoriginal_4_0/cadenaoriginal_4_0.xslt",
        "https://www.sat.gob.mx/sitio_internet/cfd/4/cadenaoriginal_4_0/cadenaoriginal_4_0.xslt",
        "/www.sat.gob.mx/sitio_internet/cfd/4/cadenaoriginal_4_0/cadenaoriginal_4_0.xslt",
    ],
)
def test_xslt_path_accepts_official_urls(ref: str) -> None:
    assert sat_xslt.xslt_path(ref) == sat_xslt.xslt_path(sat_xslt.CADENA_ORIGINAL_CFDI["4.0"])


@pytest.mark.parametrize(
    "ref", ["", "/", "../pyproject.toml", "www.sat.gob.mx/../../x.xslt", "./a.xslt"]
)
def test_xslt_path_rejects_traversal_and_empty(ref: str) -> None:
    with pytest.raises(ValueError):
        sat_xslt.xslt_path(ref)


def test_xslt_path_missing_stylesheet() -> None:
    with pytest.raises(FileNotFoundError):
        sat_xslt.xslt_path("www.sat.gob.mx/sitio_internet/cfd/9/no_existe.xslt")


def test_cfdi_40_stylesheet_includes_resolve_locally() -> None:
    etree = pytest.importorskip("lxml.etree")
    root = sat_xslt.xslt_root()
    unresolved: list[str] = []

    class LocalResolver(etree.Resolver):
        def resolve(self, url, pubid, context):  # noqa: ANN001, ARG002
            if "sat.gob.mx" not in url or not url.startswith("http"):
                return None
            try:
                return self.resolve_filename(str(sat_xslt.xslt_path(url)), context)
            except (FileNotFoundError, ValueError):
                unresolved.append(url)
                return None

    parser = etree.XMLParser(no_network=True)
    parser.resolvers.add(LocalResolver())
    etree.XSLT(etree.parse(str(sat_xslt.xslt_path(sat_xslt.CADENA_ORIGINAL_CFDI["4.0"])), parser))
    assert unresolved == []
    assert root.is_dir()
