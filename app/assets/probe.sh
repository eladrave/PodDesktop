set -eu
cd /
test "$(/bin/pwd -P)" = /
cd /root
test "$(/bin/pwd -P)" = /root
mkdir -p /run/dbus /var/lib/dbus
tmp=$(mktemp -d /tmp/pod-check.XXXXXXXX)
trap 'rm -f "$tmp/item"; rmdir "$tmp"' EXIT
cd "$tmp"
printf test >item
test "$(cat item)" = test
test "$(/bin/pwd -P)" = "$tmp"
cd /
test "$(id -u)" = 0
dpkg --print-architecture | grep -qx arm64
echo POD_CHECK_OK
