SUMMARY = "AWS IoT FleetWise Edge Agent"
DESCRIPTION = "AWS IoT FleetWise is a service that makes it easy for Automotive OEMs, Fleet operators, Independent Software vendors (ISVs) to collect, store, organize, and monitor data from vehicles at scale."
HOMEPAGE = "https://github.com/aws/aws-iot-fleetwise-edge"
LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://LICENSE;md5=34400b68072d710fecd0a2940a0d1658"

# nooelint: oelint.vars.dependsordered
DEPENDS = "\
    abseil-cpp \
    aws-sdk-cpp \
    boost \
    jsoncpp \
    protobuf \
    protobuf-native \
    snappy \
    jq-native \
    "

# nooelint: oelint.file.patchsignedoff
SRC_URI = "\
    git://github.com/aws/aws-iot-fleetwise-edge.git;protocol=https;branch=main \
    file://001-remove-cxx-standard.patch \
    file://002-fix-abseil-linking.patch \
    file://003-fix-openssl-4-const-x509-name.patch \
    file://ptest_result.py \
    file://run-ptest \
    "

SRCREV = "d5933ee25f097f95f991fb66b243f88637705ddc"

inherit cmake systemd ptest pkgconfig

# depends on aws-sdk-cpp, which is not available on arm (32-bit)
# nooelint: oelint.vars.specific
COMPATIBLE_HOST:arm = "null"

FILES:${PN} += "${systemd_system_unitdir}"

PACKAGECONFIG ?= "\
    ${@('with-tests' if bb.utils.to_boolean(d.getVar('PTEST_ENABLED'), False) else '')} \
    "

PACKAGECONFIG:append:x86-64 = " ${@('sanitize' if bb.utils.to_boolean(d.getVar('PTEST_ENABLED'), False) else '')}"

PACKAGECONFIG[pulseaudio] = "-DPULSEAUDIO=TRUE, -DPULSEAUDIO=FALSE, pulseaudio"

# CMAKE_CROSSCOMPILING=OFF will enable build of unit tests
PACKAGECONFIG[with-tests] = "-DBUILD_TESTING=ON,-DBUILD_TESTING=OFF, googlebenchmark googletest"

RDEPENDS:${PN} = "protobuf"

EXTRA_OECMAKE += "-DFWE_AWS_SDK_SHARED_LIBS=ON"

# 001-remove-cxx-standard.patch drops upstream's C++14; pin C++17 because the code
# relies on C++17 aggregate rules and GCC 16 defaults to C++20
EXTRA_OECMAKE += "-DCMAKE_CXX_STANDARD=17"

EXTRA_OECMAKE:append = " -DCMAKE_BUILD_TYPE=RelWithDebInfo"

# Link against abseil libraries required by protobuf
LDFLAGS:append = " -labsl_log_internal_check_op -labsl_log_internal_message"

SYSTEMD_SERVICE:${PN} = "fwe@.service"
SYSTEMD_AUTO_ENABLE:${PN} = "disable"

# Default values for configure-fwe
CERTIFICATE_FILE ?= "/etc/aws-iot-fleetwise/certificate.pem"
PRIVATE_KEY_FILE ?= "/etc/aws-iot-fleetwise/private-key.key"
LOG_LEVEL ?= "Info"
LOG_COLOR ?= "Auto"
PERSISTENCY_PATH ?= "/var/aws-iot-fleetwise/"
TOPIC_PREFIX ?= "\$aws/iotfleetwise/"
CONNECTION_TYPE ?= "iotCore"

# Non-default parameters needed to be configured
CERTIFICATE ?= "-----BEGIN-----\nXXXXX\n-----END-----\n"
PRIVATE_KEY ?= "-----BEGIN-----\nXXXXX\n-----END-----\n"
VEHICLE_NAME ?= "v1"
ENDPOINT_URL ?= "xxx.iot.region.amazonaws.com"
CAN_BUS ?= "vcan0"

do_configure:append() {

    # Execute the script with arguments to generate the file
    ${S}/tools/configure-fwe.sh \
        --input-config-file ${S}/configuration/static-config.json \
        --output-config-file ${UNPACKDIR}/config-0.json \
        --connection-type ${CONNECTION_TYPE} \
        --vehicle-name ${VEHICLE_NAME} \
        --endpoint-url ${ENDPOINT_URL} \
        --can-bus0 ${CAN_BUS} \
        --certificate-file ${CERTIFICATE_FILE} \
        --certificate ${CERTIFICATE} \
        --private-key ${PRIVATE_KEY} \
        --private-key-file ${PRIVATE_KEY_FILE} \
        --persistency-path ${PERSISTENCY_PATH}  \
        --topic-prefix ${TOPIC_PREFIX} \
        --log-level ${LOG_LEVEL} \
        --log-color ${LOG_COLOR}
}

do_install() {
    install -d ${D}${bindir}
    install -m 0755 ${B}/aws-iot-fleetwise-edge ${D}${bindir}
    install -m 0755 ${S}/tools/deploy/run-fwe.sh ${D}${bindir}
    install -d ${D}${systemd_system_unitdir}
    install -m 0755 ${S}/tools/deploy/fwe@.service ${D}${systemd_system_unitdir}
    install -d ${D}${sysconfdir}/aws-iot-fleetwise
    install -m 0755 ${UNPACKDIR}/config-0.json ${D}${sysconfdir}/aws-iot-fleetwise
    install -d ${D}${localstatedir}/aws-iot-fleetwise
}

do_install_ptest() {
    install -d ${D}${PTEST_PATH}/tests
    install -m 0755 ${UNPACKDIR}/ptest_result.py ${D}${PTEST_PATH}/
    install -m 0755 ${UNPACKDIR}/config-0.json ${D}${PTEST_PATH}/config-0.json
    install -m 0755 ${B}/fwe-gtest ${D}${PTEST_PATH}/tests/
    install -m 0755 ${B}/fwe-benchmark ${D}${PTEST_PATH}/tests/
}

RDEPENDS:${PN}-ptest += "\
    python3 \
"

# nooelint: oelint.vars.insaneskip:INSANE_SKIP
INSANE_SKIP:${PN}-ptest += "buildpaths"

# nooelint: oelint.vars.insaneskip:INSANE_SKIP - -fsanitize=address does cause this
INSANE_SKIP:${PN} += "${@bb.utils.contains('PACKAGECONFIG', 'sanitize', 'buildpaths', '', d)}"

PACKAGECONFIG[sanitize] = ",,gcc-sanitizers"
OECMAKE_CXX_FLAGS += "${@bb.utils.contains('PACKAGECONFIG', 'sanitize', '-fsanitize=address -fno-omit-frame-pointer', '', d)}"
