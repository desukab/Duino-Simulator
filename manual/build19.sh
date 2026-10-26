#!/bin/bash
# Manual APK build (Gradle daemon IPC is broken in this sandbox).
# aapt2 + kotlinc (Compose plugin) + d8 + zipalign + apksigner, debug only.
set -e
SDK=/home/hatch/workspace/android-sdk
BT=$SDK/build-tools/34.0.0
PROJ=/home/hatch/workspace/learn-arduino-app
M=$PROJ/manual
JDK=$SDK/jdk-17
export JAVA_HOME=$JDK PATH=$JDK/bin:$PATH

echo "== 1. extract AARs"
rm -rf $M/extract $M/flat $M/gen $M/gen-classes $M/kt-classes $M/dex-out $M/linked
mkdir -p $M/extract $M/flat $M/gen
EXTRA=""
for aar in $(python3 - "$M/deps19-snap" << 'PYEOF'
import os, sys, re
from collections import defaultdict
d = sys.argv[1]
groups = defaultdict(list)
for f in os.listdir(d):
    if not f.endswith(".aar"): continue
    base = f[:-4]
    # name format: group__artifact__version
    parts = base.rsplit("__", 1)
    groups[parts[0]].append((parts[1], os.path.join(d, f)))
for g, vs in groups.items():
    def vt(v):
        return tuple(int(x) if x.isdigit() else 0 for x in re.split(r"[.-]", v))
    vs.sort(key=lambda t: vt(t[0]))
    print(vs[-1][1])
PYEOF
); do
  name=$(basename "$aar" .aar)
  d=$M/extract/$name; mkdir -p $d
  (cd $d && unzip -qo "$aar" "classes.jar" "AndroidManifest.xml" "res/*" "R.txt" 2>/dev/null || true)
  if [ -d "$d/res" ] && [ -n "$(ls -A $d/res 2>/dev/null)" ]; then
    $BT/aapt2 compile -o $M/flat/$name.zip --dir $d/res 2>/dev/null || echo "compile skip $name"
    pkg=$(python3 -c "import re,sys; t=open('$d/AndroidManifest.xml',errors='ignore').read(); m=re.search(r'package=\"([^\"]+)\"',t); print(m.group(1) if m else '')" 2>/dev/null || true)
    if [ -n "$pkg" ]; then EXTRA="$EXTRA --extra-packages $pkg"; fi
  fi
done
echo "== 2. compile app resources"
$BT/aapt2 compile -o $M/flat/app.zip --dir $PROJ/app/src/main/res
echo "== 3. link"
$BT/aapt2 link -o $M/linked.apk -I $SDK/platforms/android-34/android.jar \
  --manifest $PROJ/app/src/main/AndroidManifest.xml \
  --java $M/gen --min-sdk-version 26 --target-sdk-version 34 \
  --version-code 1 --version-name 1.0 --auto-add-overlay $EXTRA \
  $M/flat/*.zip
echo "== 4. kotlin compiler (download once)"
KC=$M/kotlin-compiler-embeddable-1.9.25.jar
CCP=$M/compose-compiler-1.5.15.jar
[ -f "$KC" ] || curl -sL -o "$KC" https://repo.maven.apache.org/maven2/org/jetbrains/kotlin/kotlin-compiler-embeddable/2.0.21/kotlin-compiler-embeddable-2.0.21.jar
[ -f "$CCP" ] || curl -sL -o "$CCP" https://repo.maven.apache.org/maven2/org/jetbrains/kotlin/kotlin-compose-compiler-plugin-embeddable/2.0.21/kotlin-compose-compiler-plugin-embeddable-2.0.21.jar
ls -lh "$KC" "$CCP"
echo "== 5. compile R.java with javac"
mkdir -p $M/gen-classes
find $M/gen -name "R.java" > $M/r-sources.txt
wc -l $M/r-sources.txt
python3 - "$M/deps19-snap" > $M/cp-jars.txt << 'PYEOF'
import os, sys, re
from collections import defaultdict
d = sys.argv[1]
groups = defaultdict(list)
for f in os.listdir(d):
    if not f.endswith(".jar"): continue
    base = f[:-4]
    parts = base.rsplit("__", 1)
    groups[parts[0]].append((parts[1], os.path.join(d, f)))
for g, vs in groups.items():
    def vt(v):
        return tuple(int(x) if x.isdigit() else 0 for x in re.split(r"[.-]", v))
    vs.sort(key=lambda t: vt(t[0]))
    print(vs[-1][1])
PYEOF
CP=$(find $M/extract -name "classes.jar" | tr '\n' ':')$(cat $M/cp-jars.txt | tr '\n' ':')$SDK/platforms/android-34/android.jar
$JDK/bin/javac -nowarn -cp "$CP" -d $M/gen-classes @$M/r-sources.txt
echo "== 6. compile Kotlin with Compose plugin"
mkdir -p $M/kt-classes
find $PROJ/app/src/main/java -name "*.kt" > $M/kt-sources.txt
wc -l $M/kt-sources.txt
$JDK/bin/java -cp "$M/kotlin-compiler-embeddable-1.9.25.jar:$M/deps19-snap/org.jetbrains.kotlin__kotlin-stdlib__1.9.25.jar:$M/trove4j-1.0.20200330.jar:$M/deps19-snap/org.jetbrains.kotlinx__kotlinx-coroutines-core-jvm__1.8.1.jar:$M/deps19-snap/org.jetbrains__annotations__23.0.0.jar" org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -jvm-target 17 -no-stdlib -no-reflect \
  -Xplugin="$M/compose-compiler-1.5.15.jar" \
  -cp "$CP:$M/gen-classes" -d $M/kt-classes @$M/kt-sources.txt
echo "== 7. dex with d8"
mkdir -p $M/dex-out
(cd $M/kt-classes && $JDK/bin/jar --create --file $M/kt.jar . 2>/dev/null || (cd $M/kt-classes && zip -qr $M/kt.jar .))
(cd $M/gen-classes && $JDK/bin/jar --create --file $M/gen.jar . 2>/dev/null || (cd $M/gen-classes && zip -qr $M/gen.jar .))
$BT/d8 --min-api 26 --output $M/dex-out $M/kt.jar $M/gen.jar $(find $M/extract -name "classes.jar") $(grep -vE 'stdlib-jdk7|stdlib-jdk8|stdlib-common|annotation-jvm' $M/cp-jars.txt)
ls -lh $M/dex-out/
echo "== 8. assemble, align, sign (debug only)"
rm -rf $M/apk-dir && mkdir -p $M/apk-dir && (cd $M/apk-dir && unzip -qo $M/linked.apk)
cp $M/dex-out/classes*.dex $M/apk-dir/ 2>/dev/null || cp $M/dex-out/*.dex $M/apk-dir/
# Android 30+ install rule: resources.arsc must be STORED (not deflated) and 4-byte aligned.
# zipalign alone does not un-compress it, so pack arsc stored, everything else deflated.
(cd $M/apk-dir && zip -qr $M/unaligned.apk . -x resources.arsc && zip -q0 $M/unaligned.apk resources.arsc)
$BT/zipalign -f 4 $M/unaligned.apk $M/app-debug.apk
if [ ! -f $M/debug.keystore ]; then
  $JDK/bin/keytool -genkeypair -v -keystore $M/debug.keystore -storepass android -alias androiddebugkey -keypass android -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Android Debug,O=Android,C=US" 2>/dev/null
fi
$BT/apksigner sign --ks $M/debug.keystore --ks-pass pass:android --key-pass pass:android --out $M/app-debug-signed.apk $M/app-debug.apk
cp $M/app-debug-signed.apk $PROJ/app-debug.apk
echo "== 9. verify"
ls -lh $PROJ/app-debug.apk
$BT/aapt2 dump badging $PROJ/app-debug.apk | head -20
