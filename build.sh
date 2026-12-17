#!/bin/bash
set -eu
b=android-15
sdk=android-35/android.jar
mkdir -p out/classes
java -jar ecj.jar -1.8 -proc:none -classpath "$sdk:xz.jar" -d out/classes app/{Main,Root,Rfb,Screen,Compat,Keys,DesktopService,Viewport,Touch}.java
"$b/d8" --min-api 26 --lib "$sdk" --output out xz.jar out/classes/com/eladrave/poddesk/*.class
"$b/aapt" package -f -M app/AndroidManifest.xml -S app/res -A app/assets -I "$sdk" -F out/unsigned.apk
(cd out; zip -q unsigned.apk classes.dex)
"$b/zipalign" -f 4 out/unsigned.apk out/aligned.apk
if [ ! -e private.p12 ]; then
 keytool -genkeypair -storetype PKCS12 -keystore private.p12 -storepass "$PASS" -alias pod -dname "CN=Pod Desktop Experimental" -keyalg RSA -keysize 3072 -validity 7500
fi
"$b/apksigner" sign --ks private.p12 --ks-pass env:PASS --out PodDesktop-0.5.apk out/aligned.apk
"$b/apksigner" verify --verbose --print-certs PodDesktop-0.5.apk
