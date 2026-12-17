set -eu
java -jar ecj.jar -17 -d checks app/{DisplayTest,Rfb,Viewport}.java
export DISPLAY=:73 XAUTHORITY="$PWD/testauth"
touch "$XAUTHORITY"
chmod 600 "$XAUTHORITY"
xauth add :73 . "$(od -An -N16 -tx1 /dev/urandom | tr -d ' \n')"
v/usr/bin/Xtigervnc :73 -geometry 1440x810 -depth 24 -auth "$XAUTHORITY" -nolisten tcp -rfbport -1 -rfbunixpath "$PWD/pod.sock" -SecurityTypes None -extension MIT-SHM -extension GLX -noreset &
pid=$!
trap 'kill "$pid" || true' EXIT
sleep 1
xsetroot -solid red
timeout 6 java -cp checks com.eladrave.poddesk.DisplayTest "$PWD/pod.sock"
