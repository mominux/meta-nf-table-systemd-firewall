# meta-nf-table-systemd-firewall

This Yocto layer provides a **systemd-integrated nftables firewall** and a minimal image recipe including Dropbear SSH.  
It is a companion layer to demonstrate **embedded firewall hardening** with nftables in QEMU ARM64 targets.

```
meta-nf-table-systemd-firewall
├── conf
│   └── layer.conf
├── COPYING.MIT
├── README.md
├── recipes-core
│   └── images
│       └── nf-table-systemd-firewall-image.bb
├── recipes-extended
│   └── nftables
│       ├── files
│       │   ├── modules-load.conf
│       │   ├── nftables.conf
│       │   └── nft-apply.service
│       └── nftables_%.bbappend
└── recipes-kernel
    └── linux
        ├── files
        │   └── nftables.cfg
        └── linux-yocto_%.bbappend

9 directories, 10 files
```

## What this layer does

- Installs a baseline **nftables firewall ruleset** with:  
  - Default `DROP` on inbound  
  - Allow loopback  
  - Stateful conntrack (`established`, `related`)  
  - SSH (port 22) allowed  
  - ICMP echo-request (ping) rate-limited  

- Provides a **systemd service** (`nft-apply.service`) to load `/etc/nftables.conf` at boot.  
- Supplies an **image recipe** that pulls in:  
  - `systemd` (init manager)  
  - `dropbear` (lightweight SSH server)  
  - `nftables` (firewall tool)  

---

# Build and run

Build the custom image:

```bash
bitbake nf-table-systemd-firewall-image
```

Run in QEMU (slirp mode):

```bash
runqemu qemuarm64 nographic slirp
```

Login: `root`

On the host, connect via SSH:

```bash
ssh -p 2222 root@127.0.0.1
```

---

## Verify firewall

Inside the guest:

```bash
systemctl status nft-apply
nft list ruleset
```

Expected inbound chain:

```nft
chain inbound {
  type filter hook input priority filter; policy drop;
  iif "lo" accept
  ct state vmap { invalid : drop, established : accept, related : accept }
  tcp dport 22 accept
  icmp type echo-request limit rate 5/second burst 5 packets accept
}
```

---

## Notes

- This layer provides a **baseline IP firewall** for embedded Linux.  
- Dropbear is included as SSH server (lightweight alternative to OpenSSH).  
- The firewall ruleset is intentionally minimal for demonstration — extend as needed.  
- For production hardening:  
  - Disable password logins in Dropbear, use keys only.
---