SUMMARY = "linux-webrtc-reference-for-amazon-kinesis-video-streams"
DESCRIPTION = "Pure C WebRTC Client for Amazon Kinesis Video Streams - with minimal dependencies - This repository is currently in development and not recommended for production use."
HOMEPAGE = "https://github.com/awslabs/linux-webrtc-reference-for-amazon-kinesis-video-streams"
LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://LICENSE;md5=34400b68072d710fecd0a2940a0d1658"

DEPENDS += "\
  libwebsockets \
  "

# default is stripped, we wanna do this by yocto
EXTRA_OECMAKE:append = " -DCMAKE_BUILD_TYPE=RelWithDebInfo"

# set log level
OECMAKE_C_FLAGS:append = " -DLIBRARY_LOG_LEVEL=LOG_INFO"

###
# Use this for development to specify a local folder as source dir (cloned repo)
# inherit externalsrc
# EXTERNALSRC = "${THISDIR}/../../.."

# this will force recipe to always rebuild
# SSTATE_SKIP_CREATION = '1'
###
# SRC_URI = "\
#    file://run-ptest \
# "

# nooelint: oelint.vars.specific
CFLAGS:append:arm = " -Wno-error=format="
CFLAGS:append = " -Wno-error=discarded-qualifiers"

SRC_URI = "\
     gitsm://github.com/awslabs/linux-webrtc-reference-for-amazon-kinesis-video-streams.git;protocol=https;branch=main \
     file://run-ptest \
     file://001-libwebsockets-cmake-3-5.patch \
     file://002-usrsctp-cmake-3-5.patch \
"

SRCREV = "e84e54774f4d1f021bd195a66a0c2457faea7346"

UPSTREAM_CHECK_COMMITS = "1"

S = "${WORKDIR}/git"

PACKAGECONFIG:append:x86-64 = " ${@bb.utils.contains('PTEST_ENABLED', '1', 'sanitize', '', d)}"

PACKAGECONFIG[sanitize] = ",, gcc-sanitizers"

# h264 gst plugin require setting: LICENSE_FLAGS_ACCEPTED += "commercial"
# and enable opus codec
# PACKAGECONFIG:append:pn-gstreamer1.0-plugins-base = " opus"
# and enable x264 codec
# PACKAGECONFIG:append:pn-gstreamer1.0-plugins-ugly = " x264"

PACKAGECONFIG:append = " ${@bb.utils.contains("LICENSE_FLAGS_ACCEPTED", "commercial", "gstreamer", "", d)}"

PACKAGECONFIG[gstreamer] = ",,\
  gstreamer1.0 \
  gstreamer1.0-plugins-base \
  gstreamer1.0-plugins-good \
  gstreamer1.0-plugins-bad \
  gstreamer1.0-plugins-ugly \
  ,\
  gstreamer1.0 \
  gstreamer1.0-plugins-base \
  gstreamer1.0-plugins-good \
  gstreamer1.0-plugins-bad \
  gstreamer1.0-plugins-ugly \
  gstreamer1.0-plugins-base-apps \
  "

RDEPENDS:${PN} += "ca-certificates"

# TODO: fix ptest
# amazon-kvs-webrtc-sdk

RDEPENDS:${PN}-ptest += "\
    coreutils \
    util-linux \
"

# overwrite these variables to use your own AWS credentials in your local.conf
AWS_REGION ?= "eu-central-1"
AWS_KVS_CHANNEL_NAME ?= "test-channel"
AWS_ACCESS_KEY_ID ?= ""
AWS_SECRET_ACCESS_KEY ?= ""
AWS_SESSION_TOKEN ?= ""
AWS_CA_CERT_PATH ?= "/etc/cert.pem"

# this can be used for key based authentication
do_configure:append() {
  cp ${S}/examples/demo_config/demo_config_template.h ${S}/examples/demo_config/demo_config.h
  sed -i '/#define AWS_REGION "us-west-2"/d' ${S}/examples/demo_config/demo_config.h
  sed -i '/#define AWS_KVS_CHANNEL_NAME ""/d' ${S}/examples/demo_config/demo_config.h
  sed -i '/#define AWS_CA_CERT_PATH "cert\/cert.pem"/d' ${S}/examples/demo_config/demo_config.h
  sed -i '/^#if defined( AWS_ACCESS_KEY_ID ) && defined( AWS_IOT_THING_ROLE_ALIAS )/i\
#define AWS_REGION "${AWS_REGION}"\
#define AWS_KVS_CHANNEL_NAME "${AWS_KVS_CHANNEL_NAME}"\
#define AWS_ACCESS_KEY_ID "${AWS_ACCESS_KEY_ID}"\
#define AWS_SECRET_ACCESS_KEY "${AWS_SECRET_ACCESS_KEY}"\
#define AWS_SESSION_TOKEN "${AWS_SESSION_TOKEN}"\
#define AWS_CA_CERT_PATH "${AWS_CA_CERT_PATH}"\
  ' ${S}/examples/demo_config/demo_config.h
}

# this can be used for iot cert based authentication
#do_configure:append() {
#  cp ${S}/examples/demo_config/demo_config_template.h ${S}/examples/demo_config/demo_config.h
#  sed -i '/^#if defined( AWS_ACCESS_KEY_ID ) && defined( AWS_IOT_THING_ROLE_ALIAS )/i\
#  #define AWS_CREDENTIALS_ENDPOINT ""\
#  #define AWS_IOT_THING_NAME ""\
#  #define AWS_IOT_THING_ROLE_ALIAS ""\
#  #define AWS_IOT_THING_CERT_PATH "certificate.pem"\
#  #define AWS_IOT_THING_PRIVATE_KEY_PATH "private.key"\
#  ' ${S}/examples/demo_config/demo_config.h
#}
#

inherit cmake pkgconfig ptest

do_install() {
  install -d ${D}${bindir}
  install -m 0755 ${B}/WebRTCLinuxApplicationMaster ${D}${bindir}
  ${@bb.utils.contains("PACKAGECONFIG", "gstreamer", "install -m 0755 ${B}/WebRTCLinuxApplicationGstMaster ${D}${bindir}", "", d)}

  install -d ${D}${bindir}/examples/app_media_source/samples/h264SampleFrames
  cp -r ${S}/examples/app_media_source/samples/h264SampleFrames/* ${D}${bindir}/examples/app_media_source/samples/h264SampleFrames/

  install -d ${D}${bindir}/examples/app_media_source/samples/opusSampleFrames
  cp -r ${S}/examples/app_media_source/samples/opusSampleFrames/* ${D}${bindir}/examples/app_media_source/samples/opusSampleFrames/

  install -d ${D}${sysconfdir}
  install -m 0664 ${S}/cert/cert.pem ${D}${sysconfdir}/
}

do_install_ptest:append() {
  install -d ${D}${sysconfdir}
  echo  "${AWS_ACCESS_KEY_ID}" > ${D}${sysconfdir}/AWS_ACCESS_KEY_ID
  echo  "${AWS_SECRET_ACCESS_KEY}" > ${D}${sysconfdir}/AWS_SECRET_ACCESS_KEY
  echo  "${AWS_KVS_CHANNEL_NAME}" > ${D}${sysconfdir}/CHANNEL_NAME
  echo  "${AWS_REGION}" > ${D}${sysconfdir}/AWS_REGION

  # cert based authentication
  if [ -f ${S}/cert/private.key ]; then
    install -m 0664 ${S}/cert/private.key ${D}${sysconfdir}/
  fi
  if [ -f ${S}/cert/certificate.pem ]; then
    install -m 0664 ${S}/cert/certificate.pem ${D}${sysconfdir}/
  fi
}

#TODO: add suport for cert based authentication
# do_install_ptest:append() {
#   install -d ${D}${sysconfdir}
#   install ${S}/tests/iot-credentials/THING_NAME ${D}${sysconfdir}/
#   install ${S}/tests/iot-credentials/CHANNEL_NAME ${D}${sysconfdir}/
#   install ${S}/tests/iot-credentials/ROLE_ALIAS ${D}${sysconfdir}/
#   install ${S}/tests/iot-credentials/CREDENTIALS_ENDPOINT ${D}${sysconfdir}/
#   install ${S}/tests/iot-credentials/AWS_REGION ${D}${sysconfdir}/
# }

OECMAKE_CXX_FLAGS += "${@bb.utils.contains('PACKAGECONFIG', 'sanitize', '-fsanitize=address,undefined -fno-omit-frame-pointer', '', d)}"

# nooelint: oelint.vars.insaneskip:INSANE_SKIP
INSANE_SKIP:${PN} += "buildpaths"

# nooelint: oelint.vars.insaneskip:INSANE_SKIP
INSANE_SKIP:${PN}-dbg += "buildpaths"


# Workaround (#17344): gitsm ignores "update = none" and fetches the nested
# submodule chain dcep -> test/CMock -> vendor/c_exception, which pins
# CException commit 37673b7. CException's history rewrite (2026-08-24) left
# that commit unreachable from any ref, and bitbake only fetches refs. GitHub
# still serves it by SHA: fetch it into bitbake's CException clone under a
# private ref first. Needed while the pinned chain references 37673b7.
CEXCEPTION_ORPHAN_REV = "37673b75954b33ebd593d180993c64d3bef45bc0"
python fetch_cexception_orphan() {
    import os
    rev = d.getVar("CEXCEPTION_ORPHAN_REV")
    url = "https://github.com/throwtheswitch/cexception.git"
    clonedir = os.path.join(d.getVar("DL_DIR"), "git2", "github.com.throwtheswitch.cexception.git")
    git = ["git", "-C", clonedir]
    if os.path.isdir(clonedir):
        try:
            bb.process.run(git + ["cat-file", "-e", rev + "^{commit}"])
            return
        except bb.process.ExecutionError:
            pass
    else:
        bb.utils.mkdirhier(os.path.dirname(clonedir))
        bb.process.run(["git", "clone", "--bare", "--mirror", url, clonedir])
    bb.process.run(git + ["fetch", url, "+%s:refs/meta-aws/cexception-orphan" % rev])
}
do_fetch[prefuncs] += "fetch_cexception_orphan"
