require recipes-core/images/core-image-minimal.bb

IMAGE_FEATURES += "ssh-server-dropbear debug-tweaks"
IMAGE_INSTALL:append = " nftables kernel-modules iproute2 ssh-keys-root dropbear-config"
DISTRO_FEATURES_BACKFILL_CONSIDERED:append = " sysvinit"