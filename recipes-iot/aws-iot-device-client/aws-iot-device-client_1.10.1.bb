SUMMARY = "AWS IoT Device Client"
DESCRIPTION = "The AWS IoT Device Client is free, open-source, modular software written in C++ that you can compile and install on your Embedded Linux based IoT devices to access AWS IoT Core, AWS IoT Device Management, and AWS IoT Device Defender features by default."
HOMEPAGE = "https://github.com/awslabs/aws-iot-device-client"
LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://LICENSE;md5=3eb31626add6ada64ff9ac772bd3c653"

DEPENDS = "\
    ${@bb.utils.contains('PACKAGECONFIG', 'no-buildin-sdk', 'aws-iot-device-sdk-cpp-v2', '', d)} \
    openssl \
    "

PROVIDES = "aws/aws-iot-device-client"

BRANCH ?= "main"

# nooelint: oelint.file.patchsignedoff:Patch
SRC_URI = "\
    git://github.com/awslabs/aws-iot-device-client.git;protocol=https;branch=${BRANCH} \
    ${@bb.utils.contains('PACKAGECONFIG', 'no-buildin-sdk', '', 'gitsm://github.com/aws/aws-iot-device-sdk-cpp-v2.git;protocol=https;branch=main;name=aws-iot-device-sdk-cpp-v2;destsuffix=aws-iot-device-sdk-cpp-v2-src', d)} \
    git://github.com/google/googletest.git;protocol=https;branch=main;name=googletest;destsuffix=googletest-src \
    file://run-ptest \
    file://001-set-cmake-min-version-for-external-project-sdk-and-src-path.patch \
    "

# v1.10.1 does not build against aws-iot-device-sdk-cpp-v2 >= 1.4x (aws-c-io socket
# API change), and its bundled SDK v1.30.3 does not build with OpenSSL 4. Use upstream
# main ("Update aws-iot-device-sdk-cpp-v2 to v1.42.0") until there is a newer release
# (https://github.com/awslabs/aws-iot-device-client/issues/534).
PV = "1.10.1+git"
SRCREV = "2e20e2149673d0bab2ed3880a475cfaff3c53102"

# Bundled SDK: v1.45.4 instead of upstream main's v1.42.0, because v1.45.4 bundles
# s2n v1.7.14, the first series that builds with OpenSSL 4 (v1.42.0 has s2n v1.6.4).
# nooelint: oelint.vars.specific
SRCREV_aws-iot-device-sdk-cpp-v2 = "446a14a01f750ea4dc88773e76372cad4eda41bd"

# nooelint: oelint.vars.specific
SRCREV_googletest = "15460959cbbfa20e66ef0b5ab497367e47fc0a04"
# must match CMakeLists.txt.googletest (check is done through failing patch)
# this is always used as tests are not compatible with a recent version of googletest (https://github.com/awslabs/aws-iot-device-client/issues/404)

SRCREV_FORMAT .= "_aws-iot-device-sdk-cpp-v2_googletest"

inherit cmake systemd ptest

# not built for arm (32-bit) on master since the SDK moved to aws-lc; untested there
# nooelint: oelint.vars.specific
COMPATIBLE_HOST:arm = "null"

do_install() {
  install -d ${D}${base_sbindir}
  install -d ${D}${sysconfdir}
  install -d -m 0700 ${D}${sysconfdir}/aws-iot-device-client
  install -d ${D}${systemd_unitdir}/system

  install -m 0755 ${B}/aws-iot-device-client \
                  ${D}${base_sbindir}/aws-iot-device-client
  install -m 0644 ${S}/setup/aws-iot-device-client.service \
                  ${D}${systemd_system_unitdir}/aws-iot-device-client.service
}

EXTRA_OECMAKE += "\
    -DBUILD_TEST_DEPS=ON \
    -DCMAKE_BUILD_TYPE=RelWithDebInfo \
    -DCMAKE_VERBOSE_MAKEFILE=ON \
    -DCMAKE_CXX_FLAGS_RELEASE=-s \
    -DCMAKE_POLICY_VERSION_MINIMUM=3.5 \
"

CXXFLAGS += "-Wno-ignored-attributes"

PACKAGECONFIG ??= "dsn dsc ds st fp dd pubsub samples jobs"

# enable PACKAGECONFIG = "no-static" to build shared instead of static, this is the default as -DBUILD_SDK=ON is default,
# otherwise installing shared libs from this seems wrong. As other programs use different versions of the sdk maybe.
PACKAGECONFIG[no-static] = "-DBUILD_SHARED_LIBS=ON,-DBUILD_SHARED_LIBS=OFF,,"

# no-buildin-sdk - build against the aws-iot-device-sdk-cpp-v2 recipe instead of the
# bundled SDK. Not the default: device-client links OpenSSL statically, and the SDK
# recipe uses aws-lc, whose libcrypto exports the same (unprefixed) symbols; with both
# in one process it crashes at startup. The bundled SDK uses OpenSSL throughout.
# (Secure tunneling also broke with newer SDKs in the past:
# https://github.com/aws4embeddedlinux/meta-aws/issues/13012)
PACKAGECONFIG[no-buildin-sdk] = "-DBUILD_SDK=OFF,-DBUILD_SDK=ON,,"

PACKAGECONFIG[samples] = "-DEXCLUDE_SAMPLES=OFF,-DEXCLUDE_SAMPLES=ON,,"
PACKAGECONFIG[pubsub] = "-DEXCLUDE_PUBSUB=OFF,-DEXCLUDE_PUBSUB=ON,,"
PACKAGECONFIG[jobs] = "-DEXCLUDE_JOBS=OFF,-DEXCLUDE_JOBS=ON,,"
PACKAGECONFIG[dd] = "-DEXCLUDE_DD=OFF,-DEXCLUDE_DD=ON,,"
PACKAGECONFIG[st] = "-DEXCLUDE_ST=OFF,-DEXCLUDE_ST=ON,,"
PACKAGECONFIG[fp] = "-DEXCLUDE_FP=OFF,-DEXCLUDE_FP=ON,,"
PACKAGECONFIG[ds] = "-DEXCLUDE_SHADOW=OFF,-DEXCLUDE_SHADOW=ON,,"
PACKAGECONFIG[dsc] = "-DEXCLUDE_CONFIG_SHADOW=OFF,-DEXCLUDE_CONFIG_SHADOW=ON,,"
PACKAGECONFIG[dsn] = "-DEXCLUDE_SAMPLE_SHADOW=OFF,-DEXCLUDE_SAMPLE_SHADOW=ON,,"

FILES:${PN} += "${base_sbindir}/sbin/aws-iot-device-client"
FILES:${PN} += "${systemd_system_unitdir}/aws-iot-device-client.service"
FILES:${PN} += "${sysconfdir}/aws-iot-device-client.json"

RDEPENDS:${PN} = "\
    ${@bb.utils.contains('PACKAGECONFIG', 'no-buildin-sdk', 'aws-iot-device-sdk-cpp-v2', '', d)} \
    openssl \
    "

SYSTEMD_AUTO_ENABLE = "enable"
SYSTEMD_SERVICE:${PN} = "aws-iot-device-client.service"

# nooelint: oelint.vars.insaneskip:INSANE_SKIP
INSANE_SKIP:${PN} += "buildpaths"

# nooelint: oelint.vars.insaneskip:INSANE_SKIP
INSANE_SKIP:${PN}-dbg += "buildpaths"
