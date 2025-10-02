# meta-nf-table-systemd-firewall

This Yocto layer provides a **systemd-integrated nftables firewall** and a minimal image recipe including a **hardened Dropbear SSH server**.  
It demonstrates **embedded firewall and SSH hardening** with nftables.

```
meta-nf-table-systemd-firewall
├── conf
│   ├── distro
│   │   └── nft-systemd-firewall.conf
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
├── recipes-kernel
│   └── linux
│       ├── files
│       │   └── nftables.cfg
│       └── linux-yocto_%.bbappend
├── recipes-security
│   └── ssh-keys
│       ├── files
│       │   └── authorized_keys
│       └── ssh-keys-root_1.0.bb
└── recipes-ssh
    └── dropbear-config
        ├── dropbear-config_1.0.bb
        └── files
            └── 10-hardening.conf
```

---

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

- Hardened **Dropbear systemd service** (`dropbear.service`) with override options:  
  - Password logins disabled (`-s`)  
  - Root password logins blocked (`-g`)  
  - Public key authentication only  
  - Idle timeout (300s) and keepalives (60s)  
  - Host keys auto-created on first boot (`-R`)  
  - `dropbear.socket` is masked to prevent socket activation  

---

## Build and run

Edit `conf/local.conf` to set:

```bash
DISTRO = "nft-systemd-firewall"
MACHINE ?= "qemuarm64"
```

Build the custom image:

```bash
bitbake nf-table-systemd-firewall-image
```

Run in QEMU (slirp mode):

```bash
runqemu qemuarm64 nographic slirp
```

Login: `root` (no password login allowed if keys are installed).

On the host, connect via SSH with your key:

```bash
ssh -i ~/.ssh/id_ed25519_nf-table-yocto     -o PubkeyAuthentication=yes     -o IdentitiesOnly=yes     root@192.168.7.2
```

---

## SSH keys

### Generate a key
```bash
ssh-keygen -t ed25519 -C "nf-table-systemd-firewall-ssh-key"   -f ~/.ssh/id_ed25519_nf-table-yocto
```

### Update the baked key
```bash
cat ~/.ssh/id_ed25519_nf-table-yocto.pub   > layers/meta-nf-table-systemd-firewall/recipes-security/ssh-keys/files/authorized_keys
```

Rebuild your image.

### Multiple keys
Put each pubkey on its own line in `authorized_keys`.

---

## Password login (manual)

If you want to test password login instead of key-based auth:

1. Remove the saved host key for your target:
```bash
ssh-keygen -f "$HOME/.ssh/known_hosts" -R "192.168.7.2"
```

2. Force SSH to use password authentication only:
```bash
ssh -o PreferredAuthentications=password -o PubkeyAuthentication=no root@192.168.7.2
```

3. Accept the fingerprint prompt and provide the password when asked.

**Note:** In the hardened config, password logins are disabled by default.  
You must remove `-s` (disable password) and `-g` (disable root password logins) from `10-hardening.conf` to allow password authentication.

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
- Dropbear is hardened by systemd override, enforcing **key-only auth** by default.  
- The firewall ruleset is intentionally minimal — extend as needed.  
- For production:  
  - Audit rules and services  
  - Consider restricting SSH further (IP allow-list, rate-limits, etc.)  