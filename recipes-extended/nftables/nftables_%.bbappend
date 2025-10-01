FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

# Add our rules + systemd unit + module autoload
SRC_URI:append = " file://nftables.conf file://nft-apply.service file://modules-load.conf"

inherit systemd

SYSTEMD_PACKAGES = "${PN}"
SYSTEMD_SERVICE:${PN} = "nft-apply.service"
SYSTEMD_AUTO_ENABLE:${PN} = "enable"

do_install:append() {
    # Ruleset
    install -d ${D}${sysconfdir}
    install -m 0644 ${WORKDIR}/nftables.conf ${D}${sysconfdir}/nftables.conf

    # Systemd unit
    install -d ${D}${systemd_system_unitdir}
    install -m 0644 ${WORKDIR}/nft-apply.service ${D}${systemd_system_unitdir}/nft-apply.service

    # Kernel modules autoload (only needed if you build these as modules)
    install -d ${D}${sysconfdir}/modules-load.d
    install -m 0644 ${WORKDIR}/modules-load.conf ${D}${sysconfdir}/modules-load.d/nftables.conf
}

