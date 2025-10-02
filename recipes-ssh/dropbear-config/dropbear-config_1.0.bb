SUMMARY = "Systemd hardening for Dropbear (no file conflicts)"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"


inherit systemd

RDEPENDS:${PN} += "dropbear"

SRC_URI = " \
    file://dropbear.service \
    file://10-hardening.conf \
"

S = "${WORKDIR}"

do_install() {
    # Admin override for the service (optional, if you need a full unit)
    install -d ${D}${sysconfdir}/systemd/system
    install -m 0644 ${WORKDIR}/dropbear.service \
        ${D}${sysconfdir}/systemd/system/dropbear.service

    # Drop-in override (safe way to change ExecStart and flags)
    install -d ${D}${sysconfdir}/systemd/system/dropbear.service.d
    install -m 0644 ${WORKDIR}/10-hardening.conf \
        ${D}${sysconfdir}/systemd/system/dropbear.service.d/10-hardening.conf

    # Mask vendor socket to avoid socket activation and avoid conflicts at runtime
    ln -sf /dev/null ${D}${sysconfdir}/systemd/system/dropbear.socket
}

SYSTEMD_SERVICE:${PN} = "dropbear.service"
SYSTEMD_AUTO_ENABLE:${PN} = "enable"

FILES:${PN} += " \
    ${sysconfdir}/systemd/system/dropbear.service \
    ${sysconfdir}/systemd/system/dropbear.service.d/10-hardening.conf \
    ${sysconfdir}/systemd/system/dropbear.socket \
"