FILESEXTRAPATHS:prepend:aws-ec2 := "${THISDIR}/files:"

SRC_URI:append:aws-ec2 = " file://cloud.cfg"

# nooelint: oelint.func.specific
do_install:append:aws-ec2 () {
    # Adding cloud-init configuration with reasonable settings.
    install -T -m 0644 ${UNPACKDIR}/cloud.cfg ${D}${sysconfdir}/cloud/cloud.cfg
}

# nooelint: oelint.vars.noncoreoverride
SYSTEMD_PACKAGES = "${PN}-systemd"
SYSTEMD_SERVICE:${PN}-systemd = "cloud-init-local.service cloud-init-main.service cloud-init-network.service cloud-config.service cloud-final.service"
SYSTEMD_AUTO_ENABLE:${PN}-systemd = "enable"

inherit features_check
# nooelint: oelint.vars.noncoreoverride
REQUIRED_DISTRO_FEATURES = "virtualization"

# nooelint: oelint.func.specific
RDEPENDS:${PN}:append:aws-ec2 = " ${@bb.utils.contains('DISTRO_FEATURES', 'systemd', 'cloud-init-systemd', '', d)} rng-tools aws-cli e2fsprogs e2fsprogs-resize2fs e2fsprogs-tune2fs e2fsprogs-e2fsck e2fsprogs-mke2fs parted sudo sudo-sudo openssh-sftp-server iproute2"
