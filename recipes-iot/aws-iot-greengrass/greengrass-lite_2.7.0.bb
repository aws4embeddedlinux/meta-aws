SUMMARY = "AWS IoT Greengrass lite"
DESCRIPTION = "AWS IoT Greengrass runtime for constrained devices"
HOMEPAGE = "https://github.com/aws-greengrass/aws-greengrass-lite"
LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://LICENSE;md5=34400b68072d710fecd0a2940a0d1658"

DEPENDS += "\
    curl \
    libevent \
    libyaml \
    openssl \
    sdbus-c++-libsystemd \
    sqlite3 \
    util-linux-libuuid \
    uriparser \
    libzip \
    "

DEPENDS:append:libc-musl = " argp-standalone"
LDFLAGS:append:libc-musl = " -largp"

### enable CLANG instead of GCC
#TOOLCHAIN = "clang"

###
# Use this for development to specify a local folder as source dir (cloned repo)
# inherit externalsrc
# EXTERNALSRC = "${TOPDIR}/../../aws-greengrass-lite"
# EXTERNALSRC_BUILD = "${EXTERNALSRC}/build/${DEVICE}_${IMAGE}"
###

# THIS IS DISABLED IF exernalsrc is enabled
SRC_URI = "\
    git://github.com/aws-greengrass/aws-greengrass-lite.git;protocol=https;branch=main;name=ggl \
    ${@'' if d.getVar('DISABLE_FETCHCONTENT') else 'git://github.com/FreeRTOS/coreMQTT.git;protocol=https;branch=main;name=mqtt;destsuffix=${S}/thirdparty/core_mqtt'} \
    ${@'' if d.getVar('DISABLE_FETCHCONTENT') else 'git://github.com/aws/SigV4-for-AWS-IoT-embedded-sdk.git;protocol=https;branch=main;name=sigv4;destsuffix=${S}/thirdparty/aws_sigv4'} \
    ${@'' if d.getVar('DISABLE_FETCHCONTENT') else 'git://github.com/aws-greengrass/aws-greengrass-component-sdk.git;protocol=https;nobranch=1;name=sdk;destsuffix=${S}/thirdparty/gg_sdk'} \
    ${@'' if d.getVar('DISABLE_FETCHCONTENT') else 'git://github.com/ThrowTheSwitch/Unity.git;protocol=https;branch=master;name=unity;destsuffix=${S}/thirdparty/unity'} \
    file://001-disable_strip.patch \
    file://greengrass-lite.yaml \
    file://run-ptest \
    ${@bb.utils.contains('PACKAGECONFIG','localdeployment','file://ggl.local-deployment.service','',d)} \
    ${@bb.utils.contains('PACKAGECONFIG','localdeployment','file://ggl-deploy-image-components','',d)} \
    ${@bb.utils.contains('PACKAGECONFIG','fleetprovisioning','file://ggl.gg_pre-fleetprovisioning.service','',d)} \
    ${@bb.utils.contains('PACKAGECONFIG','fleetprovisioning','file://ggl.gg_fleetprovisioning.service','',d)} \
    ${@bb.utils.contains('PACKAGECONFIG','fleetprovisioning','file://ggl.core.tesd.service.d-fleet-provisioning.conf','',d)} \
    ${@bb.utils.contains('PACKAGECONFIG','fleetprovisioning','file://ggl.aws.greengrass.TokenExchangeService.service.d-fleet-provisioning.conf','',d)} \
"

SRCREV_ggl = "8552acf7b23f4be953386a59804ce188e8c6d9a9"

# Only vX.Y.Z tags are releases (the repo also has old date tags such as 2024-11-26)
UPSTREAM_CHECK_GITTAGREGEX = "v(?P<pver>\d+(\.\d+)+)"

# must match fc_deps.json

# nooelint: oelint.vars.specific
SRCREV_mqtt = "bda794aa54785aa96224f19e37d2e19e66bcd7ab"
# nooelint: oelint.vars.specific
SRCREV_sigv4 = "v1.3.1"
# nooelint: oelint.vars.specific
SRCREV_sdk = "cdb3a2871d6a3db7f67444ff9f4c05da38d6f2d9"
# nooelint: oelint.vars.specific
SRCREV_unity = "cbcd08fa7de711053a3deec6339ee89cad5d2697"

EXTRA_OECMAKE:append = " \
    ${@'' if d.getVar('DISABLE_FETCHCONTENT') else '-DFETCHCONTENT_SOURCE_DIR_CORE_MQTT=${S}/thirdparty/core_mqtt'} \
    ${@'' if d.getVar('DISABLE_FETCHCONTENT') else '-DFETCHCONTENT_SOURCE_DIR_AWS_SIGV4=${S}/thirdparty/aws_sigv4'} \
    ${@'' if d.getVar('DISABLE_FETCHCONTENT') else '-DFETCHCONTENT_SOURCE_DIR_GG_SDK=${S}/thirdparty/gg_sdk'} \
    ${@'' if d.getVar('DISABLE_FETCHCONTENT') else '-DFETCHCONTENT_SOURCE_DIR_UNITY=${S}/thirdparty/unity'} \
    ${@'-DFETCHCONTENT_FULLY_DISCONNECTED=OFF' if d.getVar('DISABLE_FETCHCONTENT') else ''} \
    "

SRCREV_FORMAT .= "_ggl_core_mqtt_aws_sigv4_gg_sdk_unity"

do_configure:prepend() {
    # verify that all dependencies have correct version
    grep -q ${SRCREV_mqtt} ${S}/fc_deps.json || bbfatal "ERROR: dependency version mismatch, please update 'SRCREV_mqtt'!"
    grep -q ${SRCREV_sigv4} ${S}/fc_deps.json || bbfatal "ERROR: dependency version mismatch, please update 'SRCREV_sigv4'!"
    grep -q ${SRCREV_sdk} ${S}/fc_deps.json || bbfatal "ERROR: dependency version mismatch, please update 'SRCREV_sdk'!"
    if grep -q '"unity"' ${S}/fc_deps.json 2>/dev/null; then
        grep -q ${SRCREV_unity} ${S}/fc_deps.json || bbfatal "ERROR: dependency version mismatch, please update 'SRCREV_unity'!"
    fi
}

do_configure[network] = "${@'True' if d.getVar('DISABLE_FETCHCONTENT') else 'False'}"

# Fleet provisioning configuration - overwrite in your local config, e.g. IOT_DATA_ENDPOINT:pn-greengrass-lite = "xxx"
IOT_DATA_ENDPOINT ?= ""
IOT_CRED_ENDPOINT ?= ""
FLEET_PROVISIONING_TEMPLATE ?= ""
CLAIM_CERT_PATH  ?= ""
CLAIM_KEY_PATH ?= ""
ROOT_CA_PATH ?= ""
IOT_ROLE_ALIAS ?= ""
AWS_REGION ?= ""

FILES:${PN}:append = " \
    ${systemd_unitdir}/system/greengrass-lite.service \
    ${@bb.utils.contains('PACKAGECONFIG','localdeployment','${systemd_unitdir}/system/ggl.local-deployment.service','',d)} \
    ${@bb.utils.contains('PACKAGECONFIG','localdeployment','${bindir}/ggl-deploy-image-components','',d)} \
    ${@bb.utils.contains('PACKAGECONFIG','fleetprovisioning','${systemd_unitdir}/system/ggl.gg_fleetprovisioning.service','',d)} \
    ${@bb.utils.contains('PACKAGECONFIG','fleetprovisioning','${systemd_unitdir}/system/ggl.gg_pre-fleetprovisioning.service','',d)} \
    ${@bb.utils.contains('PACKAGECONFIG','fleetprovisioning','${systemd_unitdir}/system/ggl.core.tesd.service.d/fleet-provisioning.conf','',d)} \
    ${@bb.utils.contains('PACKAGECONFIG','fleetprovisioning','${systemd_unitdir}/system/ggl.aws.greengrass.TokenExchangeService.service.d/fleet-provisioning.conf','',d)} \
    /usr/components/* \
    /usr/share/greengrass-image-components/* \
    ${sysconfdir}/sudoers.d/${BPN} \
    /usr/lib/* \
    ${gg_workingdir} \
    ${sysconfdir}/greengrass/certs/* \
    "

# Runtime dependencies
RDEPENDS:${PN} += "bash"

REQUIRED_DISTRO_FEATURES = "systemd"

PACKAGECONFIG ?= "\
    ${@('with-tests' if bb.utils.to_boolean(d.getVar('PTEST_ENABLED'), False) else '')} \
    "

# this is to make the PACKAGECONFIG QA check happy
PACKAGECONFIG[fleetprovisioning] = ""
PACKAGECONFIG[localdeployment] = ""

PACKAGECONFIG[with-tests] = "-DBUILD_TESTING=ON -DBUILD_EXAMPLES=ON,-DBUILD_TESTING=OFF,"

# default is stripped, we wanna do this by yocto
EXTRA_OECMAKE:append = " -DCMAKE_BUILD_TYPE=RelWithDebInfo -DGGL_RELEASE=ON"
# EXTRA_OECMAKE:append = " -DCMAKE_BUILD_TYPE=MinSizeRel"

EXTRA_OECMAKE:append = " -DGG_LOG_LEVEL=INFO"

# No warnings should be in the code
CFLAGS:append = " -Werror"
# Workaround: GCC 16 raises new warnings not yet fixed upstream (maybe-uninitialized via LTO)
CFLAGS:append = " -Wno-error=format-security -Wno-error=int-conversion -Wno-error=maybe-uninitialized"
# Workaround: OpenSSL 4 deprecates SSL_set1_host (used in modules/iotcored/src/tls.c)
CFLAGS:append = " -Wno-error=deprecated-declarations"
# Workaround: on 32-bit targets (e.g. arm/cortexa15t2hf-neon for qemuarm) Unity
# does not auto-enable 64-bit assertion support, so UNITY_DISPLAY_STYLE_INT64 /
# UNITY_DISPLAY_STYLE_UINT64 are undeclared and the bundled gg_sdk test helpers
# (thirdparty/gg_sdk/unity/gg_test) fail to compile. Force it on. Harmless on
# 64-bit where Unity already defines it (guarded by #ifndef UNITY_SUPPORT_64).
# Remove once the upstream aws-greengrass-component-sdk fix is in the pinned rev.
CFLAGS:append = " -DUNITY_SUPPORT_64"

# Disable -D_FORTIFY_SOURCE=2 as we set it to -D_FORTIFY_SOURCE=3
TARGET_CFLAGS:remove = "-D_FORTIFY_SOURCE=2"
OECMAKE_C_FLAGS:remove = "-D_FORTIFY_SOURCE=2"

SYSTEMD_SERVICE:${PN} = "\
    ggl.aws_iot_mqtt.socket \
    ggl.aws_iot_tes.socket \
    ggl.aws.greengrass.TokenExchangeService.service \
    ggl.core.gg-fleet-statusd.service \
    ggl.core.ggconfigd.service \
    ggl.core.ggdeploymentd.service \
    ggl.core.gghealthd.service \
    ggl.core.ggipcd.service \
    ggl.core.ggpubsubd.service \
    ggl.core.iotcored.service \
    ggl.core.tesd.service \
    ggl.gg_config.socket \
    ggl.gg_deployment.socket \
    ggl.gg_fleet_status.socket \
    ggl.gg_health.socket \
    ggl.gg_pubsub.socket \
    ggl.gg-ipc.socket.socket \
    ggl.ipc_component.socket \
    ${@bb.utils.contains('PACKAGECONFIG','localdeployment','ggl.local-deployment.service','',d)} \
    ${@bb.utils.contains('PACKAGECONFIG','fleetprovisioning','ggl.gg_fleetprovisioning.service ','',d)} \
    ${@bb.utils.contains('PACKAGECONFIG','fleetprovisioning','ggl.gg_pre-fleetprovisioning.service ','',d)} \
    greengrass-lite.target \
"

inherit systemd cmake pkgconfig useradd features_check ptest

gg_workingdir ?= "${localstatedir}/lib/greengrass"

# https://github.com/aws-greengrass/aws-greengrass-lite/blob/main/docs/INSTALL.md#usergroup
# user and group for greengrass itself
gg_user = "ggcore"
gg_group = "ggcore"

# default user and group for greengrass components
ggc_user = "gg_component"
ggc_group = "gg_component"

# set user and group for greengrass-lite itself
EXTRA_OECMAKE:append = " -DGGL_SYSTEMD_SYSTEM_USER=${gg_user}"
EXTRA_OECMAKE:append = " -DGGL_SYSTEMD_SYSTEM_GROUP=${gg_group}"
EXTRA_OECMAKE:append = " -DGGL_SYSTEMD_SYSTEM_DIR=${systemd_system_unitdir}"

do_install:append() {

    install -d ${D}/${sysconfdir}/greengrass
    install -d -m 0755 ${D}/${sysconfdir}/greengrass/config.d

    install -m 0644 ${UNPACKDIR}/greengrass-lite.yaml ${D}/${sysconfdir}/greengrass/config.d
    sed -i -e 's,@GG_WORKING_DIR@,${gg_workingdir},g' \
            -e 's,@GG_USER@,${gg_user},g' \
            -e 's,@GG_GROUP@,${gg_group},g' \
            ${D}/${sysconfdir}/greengrass/config.d/greengrass-lite.yaml

    install -d ${D}/${gg_workingdir}
    chown ${gg_user}:${gg_group} ${D}/${gg_workingdir}

    # Local deployment service and script are installed conditionally via PACKAGECONFIG
    if ${@bb.utils.contains('PACKAGECONFIG','localdeployment','true','false',d)}; then
        install -m 0644 ${UNPACKDIR}/ggl.local-deployment.service ${D}${systemd_unitdir}/system/
        install -m 0755 ${UNPACKDIR}/ggl-deploy-image-components ${D}${bindir}/
    fi

    if ${@bb.utils.contains('PACKAGECONFIG','fleetprovisioning','true','false',d)}; then
        # Create ggcredentials directory for fleet provisioning
        install -m 0644 ${UNPACKDIR}/ggl.gg_pre-fleetprovisioning.service ${D}${systemd_unitdir}/system/
        install -m 0644 ${UNPACKDIR}/ggl.gg_fleetprovisioning.service ${D}${systemd_unitdir}/system/

        # Install systemd override for tesd service
        install -d ${D}${systemd_unitdir}/system/ggl.core.tesd.service.d/
        install -m 0644 ${UNPACKDIR}/ggl.core.tesd.service.d-fleet-provisioning.conf ${D}${systemd_unitdir}/system/ggl.core.tesd.service.d/fleet-provisioning.conf

        # Install systemd override for TokenExchangeService
        install -d ${D}${systemd_unitdir}/system/ggl.aws.greengrass.TokenExchangeService.service.d/
        install -m 0644 ${UNPACKDIR}/ggl.aws.greengrass.TokenExchangeService.service.d-fleet-provisioning.conf ${D}${systemd_unitdir}/system/ggl.aws.greengrass.TokenExchangeService.service.d/fleet-provisioning.conf

        # Replace variables in the config file using a temporary file to ensure proper expansion
        cat > ${D}/${sysconfdir}/greengrass/config.d/fleetprovisioning.yaml << EOF
---
system:
  thingName: ""
  privateKeyPath: ""
  certificateFilePath: ""
services:
  aws.greengrass.NucleusLite:
    componentType: "NUCLEUS"
    configuration:
      awsRegion: "${AWS_REGION}"
      iotCredEndpoint: ""
      iotDataEndpoint: ""
      iotRoleAlias: "${IOT_ROLE_ALIAS}"
      runWithDefault:
        posixUser: "${gg_user}:${gg_group}"
      greengrassDataPlanePort: "8443"
  aws.greengrass.fleet_provisioning:
    configuration:
      iotDataEndpoint: "${IOT_DATA_ENDPOINT}"
      iotCredEndpoint: "${IOT_CRED_ENDPOINT}"
      claimCertPath: "/etc/greengrass/certs/claim.cert.pem"
      claimKeyPath: "/etc/greengrass/certs/claim.key.pem"
      rootCaPath: "/etc/greengrass/certs/AmazonRootCA1.pem"
      templateName: "${FLEET_PROVISIONING_TEMPLATE}"
      templateParams:
        SerialNumber: "<unique>"
EOF
        # Create certificates directory
        install -d ${D}/${sysconfdir}/greengrass/certs

        # Install certificates only if CLAIM_CERT_PATH is set
        if [ "${CLAIM_CERT_PATH}" != "" ]; then
                # Install claim certificates from specified path
                install -m 0644 ${CLAIM_CERT_PATH} ${D}/${sysconfdir}/greengrass/certs/claim.cert.pem
                install -m 0600 ${CLAIM_KEY_PATH} ${D}/${sysconfdir}/greengrass/certs/claim.key.pem
                install -m 0644 ${ROOT_CA_PATH} ${D}/${sysconfdir}/greengrass/certs/AmazonRootCA1.pem

                # Ensure correct ownership
                chown -R ${gg_user}:${gg_group} ${D}/${sysconfdir}/greengrass/certs
        else
            bbwarn "CLAIM_CERT_PATH is not set. Fleet provisioning certificates will not be installed."
            bbwarn "You will need to provide the certificates manually at /etc/greengrass/certs/"
        fi
    fi

}

# watch for changed fleetprovisioning files to rebuild if they are changed
SSTATE_SCAN_FILES:append = " ${@' ${CLAIM_CERT_PATH} ${CLAIM_KEY_PATH} ${ROOT_CA_PATH}' if (bb.utils.contains('PACKAGECONFIG', 'fleetprovisioning', True, False, d)) else ''}"

USERADD_PACKAGES = "${PN}"
GROUPADD_PARAM:${PN} = "-r ${gg_group}; -r ${ggc_group}"
USERADD_PARAM:${PN} = "-r -M -N -g  ${gg_group} -s /bin/false ${gg_user}; -r -M -N -g  ${ggc_group} -s /bin/false ${ggc_user}"

# nooelint: oelint.vars.insaneskip:INSANE_SKIP
INSANE_SKIP:${PN}-dbg += "buildpaths"

# for testing you can add this to your local.conf to test the latest version from upstream git main branch
# SRCREV_ggl:pn-greengrass-lite = "${AUTOREV}"
# DISABLE_FETCHCONTENT:pn-greengrass-lite = "1"
