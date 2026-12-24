SUMMARY = "YAML parser/emitter"
DESCRIPTION = "YAML parser/emitter that supports roundtrip preservation of comments, seq/map flow style, and map key order."
HOMEPAGE = "https://pypi.org/project/ruamel.yaml.clib/"

LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://LICENSE;md5=40323d21fb440c36bfd8e28c280977de"

PYPI_PACKAGE = "ruamel.yaml.clib"
# the sdist is called ruamel_yaml_clib-<ver> since 0.2.15
PYPI_ARCHIVE_NAME = "ruamel_yaml_clib-${PV}.${PYPI_PACKAGE_EXT}"

inherit pypi setuptools3 native

SRC_URI[sha256sum] = "46e4cc8c43ef6a94885f72512094e482114a8a706d3c555a34ed4b0d20200600"

RDEPENDS:${PN} += "\
    ${PYTHON_PN}-shell \
    ${PYTHON_PN}-datetime \
    ${PYTHON_PN}-netclient \
"

do_install:prepend() {
    export RUAMEL_NO_PIP_INSTALL_CHECK=1
}

BBCLASSEXTEND = "native"
