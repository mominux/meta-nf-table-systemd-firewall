require recipes-core/images/core-image-minimal.bb

DISTRO_FEATURES:append = " systemd usrmerge"
VIRTUAL-RUNTIME_init_manager = "systemd"
VIRTUAL-RUNTIME_initscripts = ""

IMAGE_FEATURES += "ssh-server-dropbear debug-tweaks"

IMAGE_INSTALL:append = " nftables kernel-modules iproute2"

DISTRO_FEATURES_BACKFILL_CONSIDERED:append = " sysvinit"