#!/bin/bash
# Private session directory, initial display number, then the desktop command.
set -eu
session=$1
number=$2
shift 2
umask 077
export XDG_RUNTIME_DIR="$session" XAUTHORITY="$session/auth" LIBGL_ALWAYS_SOFTWARE=1
socket="$session/rfb"
v=
desktop=
watcher=
cleanup() {
 trap - EXIT HUP INT TERM
 for child in "$v" "$desktop" "$watcher"; do
  if [[ -n $child ]]; then kill -TERM "$child" 2>/dev/null || :; fi
 done
 for child in "$v" "$desktop" "$watcher"; do
  if [[ -n $child ]]; then wait "$child" 2>/dev/null || :; fi
 done
 rm -f "$socket" "$XAUTHORITY" "$session/stop" "$session/ready"
 rmdir "$session" 2>/dev/null || :
}
trap cleanup EXIT
trap 'exit 0' HUP INT TERM
mkdir -p /tmp/.X11-unix
if [[ -O /tmp/.X11-unix ]]; then chmod 1777 /tmp/.X11-unix; fi
touch "$XAUTHORITY"
for attempt in {1..12}; do
 [[ ! -f "$session/stop" ]] || exit 0
 export DISPLAY=":$number"
 if [[ -e /tmp/.X$number-lock || -e /tmp/.X11-unix/X$number ]]; then
  echo "Display $DISPLAY is occupied"
  number=$((number+1))
  continue
 fi
 xauth add "$DISPLAY" . "$(od -An -N16 -tx1 /dev/urandom | tr -d ' \n')"
 echo "Starting local display $DISPLAY"
 Xtigervnc "$DISPLAY" -noreset -geometry 1440x810 -depth 24 -auth "$XAUTHORITY" -nolisten tcp -rfbport -1 -rfbunixpath "$socket" -SecurityTypes None -extension MIT-SHM -extension GLX &
 v=$!
 for n in {1..100}; do
  [[ ! -f "$session/stop" ]] || exit 0
  kill -0 "$v" 2>/dev/null || break
  if [[ -S "$socket" ]]; then break 2; fi
  sleep .1
 done
 if kill -0 "$v" 2>/dev/null; then echo 'Display startup timed out'; exit 1; fi
 wait "$v" || :
 v=
 rm -f "$socket"
 number=$((number+1))
done
[[ -n $v ]] || { echo 'No display could start'; exit 1; }
echo "Launching desktop on $DISPLAY"
"$@" &
desktop=$!
echo "$DISPLAY" > "$session/ready"
( while [[ ! -f "$session/stop" ]]; do sleep 1; done ) &
watcher=$!
wait -n "$v" "$desktop" "$watcher" || :
