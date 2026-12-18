# Judycraft Launcher

Minecraft 26.1 icin Judycraft launcher'i ve oyun ici ozel sunucu eklentisi.

## Ozellikler

- Ust sekmeli arayuz: Oyna, Profil, Modlar, Profiller, Sunucular
- Oyun ici sunucu listesinin en ustunde sabit `judycraft` sunucusu
- Uzak sunucu bilgisi: launcher her acilista GitHub'daki `sunucu-bilgileri.properties` dosyasini okur
- Eksik modlar Modrinth'ten otomatik indirilir, modlu sunucu icin Fabric otomatik acilir
- Coklu profil destegi

## Sunucu bilgilerini guncelleme

1. GitHub'da `sunucu-bilgileri.properties` dosyasini duzenleyin.
2. `name`, `address`, `modded`, `resourcepack`, `mods` alanlarini girin.
3. Launcher'i yeniden acin; bilgiler otomatik yenilenir.

Uzak dosya okunamazsa launcher `server/judycraft-requirements.properties` yedegini kullanir.

## Derleme

Launcher:

```bash
mkdir -p launcher/classes
./tools/jdk-25.0.5.1+2/bin/javac.exe -encoding UTF-8 -d launcher/classes launcher/src/JudycraftLauncher.java
./tools/jdk-25.0.5.1+2/bin/jar.exe --create --file launcher/JudycraftLauncher.jar --main-class JudycraftLauncher -C launcher/classes .
rm -rf launcher/classes
```

Oyun ici eklenti (overlay):

```bash
JAVA_HOME="$PWD/tools/jdk-25.0.5.1+2" ./tools/gradle-9.9.4/bin/gradle build --console=plain -q
```

Cikti: `build/libs/judycraft-26.1.jar`
