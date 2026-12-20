# ريموت LG بالأشعة تحت الحمراء

تطبيق Android بسيط يتحكم في تلفاز LG بالأشعة تحت الحمراء (IR)،
مصنوع لهاتف POCO M3 (M2010J19CG) اللي فيه مرسل IR.
يستعمل `ConsumerIrManager` وصلاحية `TRANSMIT_IR`، بلا مكتبات خارجية.

الأزرار: Power، Vol + / -، Mute، CH + / -، Input، Home، Menu،
الأسهم، OK، Back.

تجرب التطبيق على POCO M3 مع تلفاز LG حقيقي وخدمت الأزرار،
بما فيها الصوت وتبديل القنوات.

## كيفاش تثبت

1. انسخ ملف `lg-ir-remote.apk` لهاتفك وافتحو.
2. إذا طلب الهاتف السماح بالتثبيت من هذا المصدر، وافق.
3. ثبت التطبيق وافتحو. لازم تبان رسالة «مرسل الأشعة تحت الحمراء موجود ✓».

## كيفاش تجرب زر واحد

1. شعل التلفاز بالريموت الأصلي.
2. وقف قدام التلفاز على بعد متر ولا زوج، ووجه أعلى الهاتف نحو التلفاز
   (مرسل IR في POCO M3 من الفوق).
3. اضغط **Vol +** مرة وحدة. إذا طلع الصوت، الاتصال خدام، جرب باقي الأزرار.
4. إذا ما صرا والو: قرب أكثر، نحي غطاء الهاتف إذا يغطي الفوق،
   وتأكد بلي ما كاين حتى حاجز بين الهاتف والتلفاز.

## حدود الأشعة تحت الحمراء

- لازم خط نظر مباشر: الإشارة ما تفوتش الحيطان وما تدورش في الزوايا.
- المسافة المفيدة عادة حتى حوالي 3-5 أمتار حسب قوة المرسل والإضاءة.
- الشمس القوية ولا إضاءة قوية تقدر تضعف الاستقبال.
- التطبيق يبعث أوامر برك، ما يستقبلش من التلفاز، فما يعرفش حالة الصوت ولا القناة.

## الأكواد

أكواد LG NEC، عنوان 0x04، تردد حوالي 38kHz:
Power ‏0x08، Vol+ ‏0x02، Vol- ‏0x03، Mute ‏0x09، CH+ ‏0x00، CH- ‏0x01،
Input ‏0x0B، Home ‏0x7C، Menu ‏0x43، Back ‏0x28، OK ‏0x44،
الأسهم: فوق 0x40، تحت 0x41، يسار 0x07، يمين 0x06.

المصادر: جدول أكواد IR في دليل LG «External Control Device Setup»،
وجدول أكواد المفاتيح في دعم LG، وأكواد ملتقطة من ريموت LG webOS
في مجتمعات ESPHome/Tasmota (صيغة 0x20DFxxxx). التفاصيل في `LgCodes.java`.

ملاحظة: زر Home يستعمل كود Smart/Home الجديد 0x7C، وزر Menu يستعمل
0x43 تاع الموديلات القديمة. إذا واحد ما خدمش، جرب الآخر.

## البناء من المصدر

يلزم JDK 17 وAndroid SDK (platform 34 وbuild-tools 34):

```bash
./gradlew assembleDebug
# APK يخرج في app/build/outputs/apk/debug/
```

ولا بلا Gradle، بسكربت البناء اليدوي (aapt2 + javac + d8 + apksigner):

```bash
export JAVA_HOME=/path/to/jdk17
export ANDROID_HOME=/path/to/android-sdk
./build-apk.sh
# يخرج lg-ir-remote.apk موقع بمفتاح debug
```

فحص الأكواد محلياً بلا هاتف:

```bash
javac -d /tmp/neccheck \
  app/src/main/java/com/hak78/lgirremote/NecPattern.java \
  app/src/main/java/com/hak78/lgirremote/LgCodes.java \
  tools/NecCheck.java
java -cp /tmp/neccheck NecCheck
```
