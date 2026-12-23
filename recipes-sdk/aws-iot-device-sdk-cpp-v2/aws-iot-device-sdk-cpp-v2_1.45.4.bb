SUMMARY = "AWS IoT Device SDK for C++ v2"
DESCRIPTION = "The AWS IoT Device SDK for C++ v2 provides MQTT APIs for C++ applications"
HOMEPAGE = "https://github.com/aws/aws-iot-device-sdk-cpp-v2"
LICENSE = "Apache-2.0"

LIC_FILES_CHKSUM = "file://documents/LICENSE;md5=f91e61641e7a96835dea6926a65f4702"

# With build-deps disabled (the default) the SDK links the standalone CRT
# libraries instead of building its own copies from git submodules.
SDK_SYSTEM_CRT_DEPENDS = "aws-crt-cpp aws-c-auth aws-c-cal aws-c-common \
    aws-c-compression aws-c-event-stream aws-c-http aws-c-io aws-c-iot \
    aws-c-mqtt aws-c-s3 aws-c-sdkutils aws-checksums s2n"
DEPENDS += "${@bb.utils.contains('PACKAGECONFIG', 'build-deps', 'openssl', '${SDK_SYSTEM_CRT_DEPENDS}', d)}"

PROVIDES += "aws/aws-iot-device-sdk-cpp-v2"

require aws-iot-device-sdk-cpp-v2-version.inc

SRC_URI:append = " \
    file://run-ptest \
    "

S = "${WORKDIR}/git"

inherit cmake pkgconfig ptest

UPSTREAM_CHECK_GITTAGREGEX = "v(?P<pver>\d+\.\d+(\.\d+)*)"

CXXFLAGS:append = " -fPIC"
LDFLAGS:append = " -Wl,-Bsymbolic"

EXTRA_OECMAKE += "\
    -DCMAKE_MODULE_PATH=${STAGING_LIBDIR}/cmake \
    -DCMAKE_PREFIX_PATH="${STAGING_DIR_HOST}${prefix};${STAGING_LIBDIR}/cmake;${STAGING_LIBDIR}" \
    -DBUILD_TESTING=OFF \
    -DCMAKE_BUILD_TYPE=Release \
    -DUSE_OPENSSL=ON  \
"

# Notify that libraries are not versioned
SOLIBS = "*.so"
FILES_SOLIBSDEV = ""

# enable PACKAGECONFIG = "static" to build static instead of shared libs
PACKAGECONFIG[static] = "-DBUILD_SHARED_LIBS=OFF,-DBUILD_SHARED_LIBS=ON"

# build-deps builds the aws-c-iot lib (and its dependencies) from the git submodules instead of using the
# standalone recipes. It is disabled by default: the bundled libraries install the same files as the
# standalone aws-c-*, aws-checksums and s2n packages, so the two cannot be installed together.
PACKAGECONFIG[build-deps] = "-DBUILD_DEPS=ON,-DBUILD_DEPS=OFF"

PACKAGECONFIG ??= ""

FILES:${PN} += "${@bb.utils.contains('PACKAGECONFIG', 'build-deps', '/usr/lib/*', '', d)}"
FILES:${PN} += "${libdir}/lib*.so.*"
FILES:${PN}-dev += "\
    ${libdir}/*/cmake \
    ${libdir}/pkgconfig/*.pc \
    ${libdir}/libaws-c-common.so \
    ${libdir}/libs2n.so \
    ${libdir}/libaws-c-sdkutils.so \
    ${libdir}/libaws-c-io.so \
    ${libdir}/libaws-c-cal.so \
    ${libdir}/libaws-c-compression.so \
    ${libdir}/libaws-c-http.so \
    ${libdir}/libaws-c-auth.so \
    ${libdir}/libaws-c-mqtt.so \
    ${libdir}/libaws-checksums.so \
    ${libdir}/libaws-c-event-stream.so \
    ${libdir}/libaws-c-s3.so \
    ${libdir}/libaws-c-iot.so \
"

RCONFLICTS:${PN} = "${@bb.utils.contains('PACKAGECONFIG', 'build-deps', 'aws-c-iot', '', d)}"

# nooelint: oelint.vars.insaneskip:INSANE_SKIP
INSANE_SKIP:${PN} += "${@bb.utils.contains('PACKAGECONFIG', 'build-deps', 'ldflags', '', d)}"

RDEPENDS:${PN}-ptest:prepend = "\
    aws-iot-device-sdk-cpp-v2-samples-fleet-provisoning \
    "

BBCLASSEXTEND = "native nativesdk"

EXTRA_OECMAKE:append = " -DCMAKE_BUILD_TYPE=RelWithDebInfo"
