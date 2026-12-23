SUMMARY = "Universal Command Line Interface for Amazon Web Services v2"
DESCRIPTION = "Universal Command Line Interface for Amazon Web Services and ptest scripts v2"
HOMEPAGE = "https://github.com/aws/aws-cli/tree/v2"
LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://LICENSE.txt;md5=8ad764cee43b1595056063799f3f79a5"

DEPENDS += "\
    aws-crt-python-native \
    groff \
    openssl-native \
    python3-botocore \
    python3-colorama-native \
    python3-cryptography-native \
    python3-dateutil-native \
    python3-distro-native \
    python3-docutils-native \
    python3-flit-core \
    python3-jmespath-native \
    python3-native \
    python3-prompt-toolkit-native \
    python3-pyyaml-native \
    python3-rsa \
    python3-ruamel-yaml-clib-native \
    python3-ruamel-yaml-native \
    python3-s3transfer \
    python3-urllib3-native \
    python3-zipp-native \
"

SRC_URI = "\
    git://github.com/aws/aws-cli.git;protocol=https;branch=v2 \
    file://run-ptest \
"

SRCREV = "90d75044976e161aeddef84d1fb0e71b1265a7af"

# version 2.x
UPSTREAM_CHECK_GITTAGREGEX = "(?P<pver>2\.\d+(\.\d+)+)"

inherit python_pep517 python3native python3-dir setuptools3-base ptest

# depends on aws-crt-python, which is not available on arm (32-bit)
# nooelint: oelint.vars.specific
COMPATIBLE_HOST:arm = "null"

export CRYPTOGRAPHY_OPENSSL_NO_LEGACY = "true"

# this package also contains aws help
PACKAGES += "${PN}-examples"

FILES:${PN}-examples += "${libdir}/${PYTHON_DIR}/site-packages/awscli/examples"

RDEPENDS:${PN} += "\
    aws-crt-python \
    openssl \
    python3-botocore \
    python3-colorama \
    python3-compression \
    python3-core \
    python3-dateutil \
    python3-distro \
    python3-docutils \
    python3-elementpath \
    python3-io \
    python3-ipaddress \
    python3-jmespath \
    python3-json \
    python3-logging \
    python3-misc \
    python3-prompt-toolkit \
    python3-rsa \
    python3-ruamel-yaml \
    python3-sqlite3 \
    python3-unixadmin \
    python3-urllib3 \
    python3-zipp \
"

do_patch() {
    sed -i -E 's/(([a-zA-Z0-9_.-]+)(>=?[0-9.]+)?(,)?(<[0-9.]+\*|<=?[0-9.]+)?|([a-zA-Z0-9_.-]+)==[0-9.]+)/\2\3\6/' ${S}/pyproject.toml ${S}/requirements/bootstrap.txt

    # Patch awscli logger to handle CRT initialization errors
    sed -i '/def enable_crt_logging():/,/awscrt.io.init_logging/ {
        s/awscrt.io.init_logging/try:\n        awscrt.io.init_logging/
        /awscrt.io.init_logging/a\    except RuntimeError:\n        pass
    }' ${S}/awscli/logger.py

    sed -i '/def disable_crt_logging():/,/awscrt.io.init_logging/ {
        s/awscrt.io.init_logging/try:\n        awscrt.io.init_logging/
        /awscrt.io.init_logging/a\    except RuntimeError:\n        pass
    }' ${S}/awscli/logger.py
}

# nooelint: oelint.task.nocopy
do_install_ptest() {
        install -d ${D}${PTEST_PATH}/tests
        # just install some tests with low memory (less than 4GB) consumption
        cp -rf ${S}/tests/* ${D}${PTEST_PATH}/tests/
}

do_install_ptest:append() {
    # Patch test conftest to handle CRT initialization errors
    sed -i '/awscli.logger.disable_crt_logging()/c\    try:\n        awscli.logger.disable_crt_logging()\n    except RuntimeError:\n        pass' ${D}${PTEST_PATH}/tests/conftest.py
}

RDEPENDS:${PN}-ptest += "\
        bash \
        python3-mock \
        python3-pytest \
        python3-venv \
"

RDEPENDS:${PN}-examples += "\
        groff \
        less \
"

RRECOMMENDS:${PN} = "${PN}-examples"

# aws-cli-v2 and aws-cli (v1) install the same files and both provide the "aws" command
RPROVIDES:${PN} = "aws-cli"
RCONFLICTS:${PN} = "aws-cli"
RREPLACES:${PN} = "aws-cli"
