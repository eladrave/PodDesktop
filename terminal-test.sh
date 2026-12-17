#!/bin/bash
set -euo pipefail
d=$(mktemp -d)
trap 'touch "$d/stop"; wait; rm -rf "$d"' EXIT
javac -d "$d" app/{Keys,KeysTest,TerminalTest,Rfb,Viewport,ProtocolTest}.java
java -cp "$d" com.eladrave.poddesk.KeysTest
java -cp "$d" com.eladrave.poddesk.ProtocolTest
cat > "$d/read.sh" <<'SH'
touch "$XDG_RUNTIME_DIR/listening"
IFS= read -r line
printf %s "$line" > "$XDG_RUNTIME_DIR/result"
sleep 20
SH
bash app/assets/display.sh "$d" 195 xterm -title PodTest -e bash "$d/read.sh" &
pid=$!
for n in {1..100}; do
 [[ -f "$d/listening" ]] && break
 kill -0 "$pid"
 sleep .1
done
[[ -f "$d/listening" ]]
export DISPLAY=$(cat "$d/ready")
export XAUTHORITY="$d/auth"
xdotool search --onlyvisible --name '^PodTest$' windowfocus --sync
timeout 12 java -cp "$d" com.eladrave.poddesk.TerminalTest "$d"
touch "$d/stop"
wait "$pid"
