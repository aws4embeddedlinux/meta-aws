SUMMARY = "Amazon Kinesis Video Streams DCEP (Data Channel Establishment Protocol)"
DESCRIPTION = "A library for establishing data channels in Amazon Kinesis Video Streams WebRTC"
HOMEPAGE = "https://github.com/awslabs/amazon-kinesis-video-streams-dcep"
LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://LICENSE;md5=34400b68072d710fecd0a2940a0d1658"

SRCREV = "7c7678d2e8aa2c051e4af65a5772f394b61d66e8"
SRC_URI = "git://github.com/awslabs/amazon-kinesis-video-streams-dcep.git;protocol=https;branch=main \
           file://run-ptest \
           file://endianness_test.c \
          "

inherit cmake ptest

# upstream has no release tags; follow main
UPSTREAM_CHECK_COMMITS = "1"

# nooelint: oelint.vars.dependsappend
DEPENDS = "openssl"

EXTRA_OECMAKE = ""

# Ensure main package exists even if empty
ALLOW_EMPTY:${PN} = "1"

FILES:${PN}-dev = "${includedir}/*"
FILES:${PN}-staticdev = "${libdir}/*.a"

# Skip QA check for buildpaths in ptest package
# nooelint: oelint.vars.insaneskip
INSANE_SKIP:${PN}-ptest += "buildpaths"
# nooelint: oelint.vars.insaneskip
INSANE_SKIP:${PN}-dbg += "buildpaths"

do_install_ptest() {
    install -d ${D}${PTEST_PATH}
    install -m 0755 ${UNPACKDIR}/run-ptest ${D}${PTEST_PATH}/
    
    # Compile and install the endianness test
    ${CC} ${CFLAGS} ${LDFLAGS} -o ${D}${PTEST_PATH}/endianness_test ${UNPACKDIR}/endianness_test.c
}

RDEPENDS:${PN}-ptest += "bash"
