SUMMARY = "Install root's SSH authorized_keys"
LICENSE = "CLOSED"
#LIC_FILES_CHKSUM = "file://LICENSE;md5=0"    # optional if you include a LICENSE

SRC_URI = "file://authorized_keys"

# Dropbear looks at ~/.ssh/authorized_keys per-user (same as OpenSSH)
do_install() {
    install -d -m 0700 ${D}/home/root/.ssh
    install -m 0600 ${WORKDIR}/authorized_keys ${D}/home/root/.ssh/authorized_keys
    chown -R root:root ${D}/home/root/.ssh

    #sed -i 's/^root:[^:]*:/root:!:/g' ${D}${sysconfdir}/shadow
}


FILES:${PN} = "/home/root/.ssh/authorized_keys"

RDEPENDS:${PN} += "dropbear"