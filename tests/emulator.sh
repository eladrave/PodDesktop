#!/bin/bash
set -euo pipefail
# Build a separate, disposable test app with the production viewer and a synthetic RFB stream.
work=$(mktemp -d)
cp -r app build.sh tests/FrameActivity.java "$work/"
cd "$work"
mv FrameActivity.java app/
sed -i 's/com.eladrave.poddesk.Main/com.eladrave.poddesk.FrameActivity/' app/AndroidManifest.xml
sed -i 's/,Touch}/,Touch,FrameActivity}/' build.sh
sed -i 's/PodDesktop-0.6.apk/test.apk/g' build.sh
ln -s "$ANDROID_HOME/build-tools/35.0.0" android-15
ln -s "$ANDROID_HOME/platforms/android-35" android-35
curl -fsSL --retry 2 https://repo.maven.apache.org/maven2/org/eclipse/jdt/ecj/3.40.0/ecj-3.40.0.jar -o ecj.jar
curl -fsSL --retry 2 https://repo.maven.apache.org/maven2/org/tukaani/xz/1.10/xz-1.10.jar -o xz.jar
sha256sum -c <<'SUMS'
05cc22a24e7982970f63a405fc6c820bc80b806f27f3c5a6236fc475f8f7152b  ecj.jar
95c63c1a55b22dd6453890a419cc1a640f790bbf7d8ae82db1e30aefefb08888  xz.jar
SUMS
export PASS=$(openssl rand -hex 20)
keytool -genkeypair -keystore private.p12 -storepass:env PASS -alias pod -dname "CN=Disposable CI" -keyalg RSA -validity 2
bash build.sh
adb install test.apk
adb shell input keyevent 82
adb logcat -c
adb shell am start -W -n com.eladrave.poddesktop/com.eladrave.poddesk.FrameActivity
for n in {1..24};do
 result=$(adb logcat -d -s PodFrame:I AndroidRuntime:E)
 if grep -q FIRST_FRAME_AND_ZOOM_PASS <<< "$result";then echo "$result";exit 0;fi
 if grep -Eq 'FAILED|FATAL EXCEPTION' <<< "$result";then break;fi
 sleep 1
done
echo "$result"
exit 1
