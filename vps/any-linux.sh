#!/usr/bin/env bash
# Cat — any Debian/Ubuntu/Alpine VPS (paid Enzonic VPS, a cheap KVM, the 133-list leftovers…).
# This is WireGuard on YOUR box. Free PaaS (Enzonic Deploy, Altare, …) that bans VPN/proxy
# will suspend you; do not run this there.
set -euo pipefail
if [[ ${EUID:-$(id -u)} -ne 0 ]]; then
  echo "run as root" >&2
  exit 1
fi

PORT="${CAT_WG_PORT:-51820}"
CLIENT_ADDR="${CAT_WG_CLIENT:-10.88.0.2/32}"
SERVER_ADDR="${CAT_WG_SERVER:-10.88.0.1/24}"

install_pkgs() {
  if command -v apt-get >/dev/null 2>&1; then
    export DEBIAN_FRONTEND=noninteractive
    apt-get update -y
    apt-get install -y wireguard-tools iptables iproute2
  elif command -v apk >/dev/null 2>&1; then
    apk add --no-cache wireguard-tools iptables iproute2
  elif command -v dnf >/dev/null 2>&1; then
    dnf install -y wireguard-tools iptables iproute
  else
    echo "need apt, apk or dnf" >&2
    exit 1
  fi
}

install_pkgs
mkdir -p /etc/wireguard
umask 077
if [[ ! -f /etc/wireguard/server.key ]]; then
  wg genkey | tee /etc/wireguard/server.key | wg pubkey > /etc/wireguard/server.pub
fi
if [[ ! -f /etc/wireguard/client.key ]]; then
  wg genkey | tee /etc/wireguard/client.key | wg pubkey > /etc/wireguard/client.pub
fi
SERVER_PRIV=$(cat /etc/wireguard/server.key)
SERVER_PUB=$(cat /etc/wireguard/server.pub)
CLIENT_PRIV=$(cat /etc/wireguard/client.key)
CLIENT_PUB=$(cat /etc/wireguard/client.pub)
WAN_IF=$(ip -4 route show default 2>/dev/null | awk '{print $5; exit}')
WAN_IF=${WAN_IF:-eth0}
PUB_IP=$(curl -4 -fsS --max-time 8 https://ifconfig.me 2>/dev/null || curl -4 -fsS --max-time 8 https://api.ipify.org 2>/dev/null || hostname -I | awk '{print $1}')

cat > /etc/wireguard/wg0.conf <<EOF
[Interface]
Address = $SERVER_ADDR
ListenPort = $PORT
PrivateKey = $SERVER_PRIV
PostUp = iptables -t nat -A POSTROUTING -s ${SERVER_ADDR%/*}/24 -o $WAN_IF -j MASQUERADE
PostDown = iptables -t nat -D POSTROUTING -s ${SERVER_ADDR%/*}/24 -o $WAN_IF -j MASQUERADE

[Peer]
PublicKey = $CLIENT_PUB
AllowedIPs = ${CLIENT_ADDR}
EOF

echo 1 > /proc/sys/net/ipv4/ip_forward
if [[ -d /etc/sysctl.d ]]; then
  echo 'net.ipv4.ip_forward=1' > /etc/sysctl.d/99-cat-wg.conf
fi
wg-quick down wg0 2>/dev/null || true
wg-quick up wg0

CONF=/root/cat-wg-phone.conf
cat > "$CONF" <<EOF
[Interface]
PrivateKey = $CLIENT_PRIV
Address = $CLIENT_ADDR
DNS = 1.1.1.1

[Peer]
PublicKey = $SERVER_PUB
AllowedIPs = 0.0.0.0/0
Endpoint = ${PUB_IP}:$PORT
PersistentKeepalive = 25
EOF

echo "wrote $CONF — paste into Cat (WireGuard). UDP $PORT must be open."
echo "endpoint ${PUB_IP}:$PORT"
