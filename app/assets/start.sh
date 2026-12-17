set -eu
cd /root
export DEBIAN_FRONTEND=noninteractive LANG=C.UTF-8
if [ ! -f /var/lib/pod-ready-v1 ]; then
 echo 'Preparing Ubuntu 24.04 LTS'
 printf '#!/bin/sh\nexit 101\n' >/usr/sbin/policy-rc.d
 chmod +x /usr/sbin/policy-rc.d
 printf 'APT::Sandbox::User "root";\nAcquire::Retries "3";\nAcquire::Languages "none";\n' >/etc/apt/apt.conf.d/99pod
 mkdir -p /run/dbus /var/lib/dbus
 dpkg --configure -a || apt-get -fy install
 apt-get update -o APT::Update::Error-Mode=any
 apt-get -y --no-install-recommends install xfce4 xfce4-terminal tigervnc-standalone-server xauth x11-xkb-utils xkb-data dbus-x11 fonts-dejavu-core adwaita-icon-theme ca-certificates nano
 dbus-uuidgen --ensure
 apt-get clean
 touch /var/lib/pod-ready-v1
fi
export DISPLAY=:73 XDG_RUNTIME_DIR=/tmp/pod-runtime XAUTHORITY=/root/.Xauthority LIBGL_ALWAYS_SOFTWARE=1
mkdir -p "$XDG_RUNTIME_DIR" /tmp/.X11-unix
chmod 700 "$XDG_RUNTIME_DIR"
chmod 1777 /tmp/.X11-unix
rm -f /tmp/.X73-lock /tmp/.X11-unix/X73 /tmp/pod.sock "$XAUTHORITY" "$XAUTHORITY"-{c,l}
touch "$XAUTHORITY"
chmod 600 "$XAUTHORITY"
xauth add :73 . "$(od -An -N16 -tx1 /dev/urandom | tr -d ' \n')"
echo 'Starting local display'
Xtigervnc :73 -noreset -geometry 1440x810 -depth 24 -auth "$XAUTHORITY" -nolisten tcp -rfbport -1 -rfbunixpath /tmp/pod.sock -SecurityTypes None -extension MIT-SHM -extension GLX &
v=$!
trap 'kill "$v" 2>/dev/null || true' EXIT
for n in {1..100}; do
 kill -0 "$v"
 [ -S /tmp/pod.sock ] && break
 sleep .1
done
[ -S /tmp/pod.sock ]
echo 'Launching XFCE'
dbus-run-session -- xfce4-session
