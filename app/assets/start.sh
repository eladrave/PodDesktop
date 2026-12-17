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
exec /bin/bash /pod-display.sh "$1" "$((100 + RANDOM % 8000))" dbus-run-session -- xfce4-session
