"""Hojas XSLT oficiales del SAT empaquetadas con catalogmx.

Sirven para generar la cadena original de un CFDI (Anexo 20) y la del Timbre
Fiscal Digital sin depender de la red. Los archivos se guardan con la misma
estructura que su URL oficial (``www.sat.gob.mx/sitio_internet/...``), así que
un resolver XSLT puede mapear cada ``xsl:include`` remoto a la copia local.

La copia canónica vive en ``packages/shared-data/sat/xsd/resources``; la
empaquetada se mantiene idéntica (lo verifica la suite de pruebas).
"""

from __future__ import annotations

from pathlib import Path

__all__ = [
    "CADENA_ORIGINAL_CFDI",
    "CADENA_ORIGINAL_TFD",
    "xslt_path",
    "xslt_root",
]

_ROOT = Path(__file__).resolve().parent / "data" / "sat" / "xslt"

#: Hoja de cadena original del comprobante, por versión de CFDI.
CADENA_ORIGINAL_CFDI: dict[str, str] = {
    "4.0": "www.sat.gob.mx/sitio_internet/cfd/4/cadenaoriginal_4_0/cadenaoriginal_4_0.xslt",
    "3.3": "www.sat.gob.mx/sitio_internet/cfd/3/cadenaoriginal_3_3/cadenaoriginal_3_3.xslt",
}

#: Hoja de cadena original del Timbre Fiscal Digital, por versión del TFD.
CADENA_ORIGINAL_TFD: dict[str, str] = {
    "1.1": "www.sat.gob.mx/sitio_internet/cfd/TimbreFiscalDigital/cadenaoriginal_TFD_1_1.xslt",
    "1.0": "www.sat.gob.mx/sitio_internet/timbrefiscaldigital/cadenaoriginal_TFD_1_0.xslt",
}


def xslt_root() -> Path:
    """Directorio raíz de las hojas empaquetadas (contiene ``www.sat.gob.mx/``)."""
    return _ROOT


def xslt_path(ref: str) -> Path:
    """Ruta local de una hoja oficial.

    ``ref`` puede ser la URL oficial (``http://www.sat.gob.mx/...xslt``, con o
    sin esquema) o la ruta relativa equivalente. Lanza ``FileNotFoundError`` si
    la hoja no está empaquetada y ``ValueError`` si la ruta intenta salir del
    directorio raíz.
    """
    relative = ref.split("://", 1)[-1].lstrip("/")
    parts = relative.split("/")
    if not relative or any(part in ("", ".", "..") for part in parts):
        raise ValueError(f"Ruta XSLT inválida: {ref!r}")
    path = _ROOT.joinpath(*parts)
    if not path.is_file():
        raise FileNotFoundError(f"XSLT oficial no empaquetado en catalogmx: {relative}")
    return path
