SUMMARY = "AWS libcrypto (AWS-LC)"
DESCRIPTION = "AWS-LC is a general-purpose cryptographic library maintained by the AWS Cryptography team for AWS and their customers. It іs based on code from the Google BoringSSL project and the OpenSSL project."

HOMEPAGE = "https://github.com/awslabs/aws-lc"

LICENSE = "Apache-2.0 AND BSD-3-Clause AND CC0-1.0 AND ISC AND MIT"
LIC_FILES_CHKSUM = "file://LICENSE;md5=b58b83bc75a25020526fc275c80fc77f"

PROVIDES += "aws/lc"

BRANCH ?= "main"

SRC_URI = "\
    git://github.com/awslabs/aws-lc.git;protocol=https;branch=${BRANCH} \
    file://run-ptest \
    "
SRCREV = "99ba05918ab9a80159d7404f8aefc2c21fb668ed"
UPSTREAM_CHECK_GITTAGREGEX = "v(?P<pver>.*)"

# nooelint: oelint.vars.specific

inherit cmake ptest pkgconfig

# nooelint: oelint.vars.specific
COMPATIBLE_HOST:arm = "null"

PACKAGECONFIG ??= "\
    ${@('with-tests' if bb.utils.to_boolean(d.getVar('PTEST_ENABLED'), False) else '')} \
    "

# CMAKE_CROSSCOMPILING=ON will disable building the tests
PACKAGECONFIG[with-tests] = "-DBUILD_TESTING=ON -DCMAKE_CROSSCOMPILING=OFF,-DBUILD_TESTING=OFF,"

# enable PACKAGECONFIG = "static" to build static instead of shared libs
# this will conflict with PTESTS, do disable them in your local.conf
# by setting
# PTEST_ENABLED:pn-aws-lc = "0"
PACKAGECONFIG[static] = "-DBUILD_SHARED_LIBS=OFF,-DBUILD_SHARED_LIBS=ON"

do_install_ptest () {
   install -d ${D}${PTEST_PATH}/tests
   cp -r ${B}/libboringssl_gtest.so ${D}${PTEST_PATH}/tests/
   install -m 0755 ${B}/ssl/ssl_test ${D}${PTEST_PATH}/tests/
}

EXTRA_OECMAKE += "\
    -DDISABLE_PERL=ON \
    -DDISABLE_GO=ON \
    -DENABLE_DIST_PKG=ON \
"

EXTRA_OECMAKE += "-DCMAKE_C_FLAGS='${CFLAGS}'"

CXXFLAGS += "-Wno-ignored-attributes"

FILES:${PN} += "\
    ${libdir}/libcrypto-awslc.so.* \
    ${libdir}/libssl-awslc.so.* \
    ${libdir}/libdecrepit.so \
    "

FILES:${PN}-dev += "${libdir}/*/cmake ${includedir}/aws-lc"

# also test depend-on-us packages build
RDEPENDS:${PN}-ptest = "\
    aws-c-auth \
    aws-c-cal \
    aws-c-compression \
    aws-c-io \
    aws-c-s3 \
    aws-checksums \
    "

# ENABLE_DIST_PKG enables SONAME versioning, so standard OE library
# packaging works correctly (unversioned .so symlinks go to -dev).

# ENABLE_DIST_PKG creates a symlink ${includedir}/openssl -> aws-lc/openssl
# for source-level OpenSSL compatibility. This conflicts with the real OpenSSL
# headers. We don't need it: s2n and the SDK chain find aws-lc via CMake
# config mode, not header path fallback.
do_install:append() {
    rm -f ${D}${includedir}/openssl
}

BBCLASSEXTEND = "native nativesdk"
