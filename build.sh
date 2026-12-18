#!/bin/bash
set -eu
SDK=${ANDROID_HOME:-/tmp/sdk}
T=${TOOLS:-$SDK/build-tools/35.0.0}
A=${PLATFORM:-$SDK/platforms/android-35/android.jar}
mkdir -p out/classes out/dex
"$T/aapt2" compile --dir res -o out/res.zip
"$T/aapt2" link -o out/base.apk -I "$A" --manifest AndroidManifest.xml -A assets out/res.zip
if [ -f "$SDK/ecj.jar" ]; then
 java -jar "$SDK/ecj.jar" -8 -proc:none -encoding UTF-8 -classpath "$A" -d out/classes src/*.java
else
 javac -source 8 -target 8 -encoding UTF-8 -cp "$A" -d out/classes src/*.java
fi
"$T/d8" --min-api 26 --lib "$A" --output out/dex $(find out/classes -name '*.class')
(cd out/dex; zip -q ../base.apk classes.dex)
"$T/zipalign" -f 4 out/base.apk out/aligned.apk
KEY=${KEY:-$HOME/.openvision-test.jks}
if [ ! -f "$KEY" ];then keytool -genkeypair -keystore "$KEY" -storepass android -keypass android -alias test -keyalg RSA -keysize 2048 -validity 5000 -dname "CN=OpenVision Test";fi
"$T/apksigner" sign --ks "$KEY" --ks-pass pass:android --out out/OpenVision-TV-0.1.apk out/aligned.apk
"$T/apksigner" verify --verbose out/OpenVision-TV-0.1.apk
