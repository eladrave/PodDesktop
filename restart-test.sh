#!/bin/bash
# Exercise the same display supervisor as the app, without Android or PRoot.
set -euo pipefail
work=$(mktemp -d)
trap 'for d in "$work"/*; do if [[ -d "$d" ]]; then touch "$d/stop"; fi; done; wait; rm -rf "$work"' EXIT
check_client(){
 python3 - "$1/rfb" <<'PY'
import socket,sys
with socket.socket(socket.AF_UNIX) as s:
 s.settimeout(4)
 s.connect(sys.argv[1])
 assert s.recv(12,socket.MSG_WAITALL)==b'RFB 003.008\n'
 s.sendall(b'RFB 003.008\n')
 assert 1 in s.recv(s.recv(1)[0],socket.MSG_WAITALL)
 s.sendall(b'\1')
 assert s.recv(4,socket.MSG_WAITALL)==bytes(4)
 s.sendall(b'\1')
 assert s.recv(4,socket.MSG_WAITALL)==bytes.fromhex('05a0032a')
PY
}
launch(){
 local d="$work/$1"
 mkdir -m 700 "$d"
 bash app/assets/display.sh "$d" 73 bash -ec 'xsetroot -solid red; touch "$XDG_RUNTIME_DIR/drawn"; exec sleep 60' &
 pid=$!
 for i in {1..100}; do
  [[ -f "$d/drawn" && -s "$d/ready" ]] && break
  kill -0 "$pid"
  sleep .1
 done
 [[ -f "$d/drawn" ]]
 check_client "$d"
}
launch original
first=$pid
a=$(cat "$work/original/ready")
check_client "$work/original"
for step in second third; do
 launch "$step"
 b=$(cat "$work/$step/ready")
 [[ "$a" != "$b" ]]
 touch "$work/$step/stop"
 wait "$pid"
 [[ ! -e "$work/$step/rfb" && ! -e /tmp/.X11-unix/X${b#:} ]]
 check_client "$work/original"
done
touch "$work/original/stop"
wait "$first"
launch reopened
[[ $(cat "$work/reopened/ready") == "$a" ]]
touch "$work/reopened/stop"
wait "$pid"
echo 'Live display collision, reconnect, stop and reopen passed'
