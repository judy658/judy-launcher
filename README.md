# Judycraft Launcher

Minecraft 26.1 icin Judycraft launcher'i ve oyun ici ozel sunucu eklentisi.

## Ozellikler

- Ust sekmeli arayuz: Oyna, Profil, Skin, Modlar, Profiller, Sunucular, Ayarlar
- Minecraft gorunumlu dugmeler, Minecraft piksel yazi tipi ve tik sesi
- Pencere simgesi (zumrut kristali)
- Oyun ici sunucu listesinin en ustunde sabit `judycraft` sunucusu
- Uzak sunucu bilgisi: launcher her acilista `serverInfoUrl` adresini okur (varsayilan: GitHub'daki `sunucu-bilgileri.properties`; sunucudaki API: `https://judy.com.tr/api/server-info`)
- Sunucular sekmesinde sunucu kapak gorseli ve kisa aciklama (`description` alani) ile canli durum: sunucu acik mi ve kac oyuncu var (API'den 30 saniyede bir yenilenir; oyuncu adlari web sitesinde gosterilir)
- Sunucu icin zorunlu mod eksikse launcher indirme izni ister; izin verilmezse sunucuya girilmez (sunucu oyun ici listede de gorunmez), modlu sunucu icin Fabric otomatik acilir
- Mod arama penceresi: mod kapaklari, kategori filtreleri (Performans, Yardimci, Gorsel...) ve siralama (Ilgi, Indirme, Yeni, Guncel); kurulu modlar "KURULU" etiketiyle isaretlenir
- Skin sekmesi: MineSkin'ten onerilen skinler, arama (ad veya etiket; or. zombie), tek tikla indirip kutuphaneye ekleme ve kullanma
- Skin kutuphanesi: indirilen skinler `run/skins/library` altinda bekler; Profil'deki "Kutuphane" dugmesiyle secilip uygulanir; kartin koshesindeki X ile silinir
- Coklu profil destegi
- Otomatik guncelleme: launcher acilista GitHub'daki `surum.properties` dosyasini kontrol eder

## Sunucu bilgilerini guncelleme

1. GitHub'da `sunucu-bilgileri.properties` dosyasini duzenleyin.
2. `name`, `address`, `description`, `modded`, `resourcepack`, `mods` alanlarini girin (`mods` ornegi: `9eGKb6K1:voicechat` = Simple Voice Chat). Oyun ici MOTD `server.properties` icindeki `motd` alaninda, sunucu ikonu `server/server-icon.png` dosyasindadir.
3. Launcher'i yeniden acin; bilgiler otomatik yenilenir.

Uzak dosya okunamazsa launcher `server/judycraft-requirements.properties` yedegini kullanir.

## Sunucu sitesi ve API'si

- Web sitesi: `https://judy.com.tr/` (canli durum, aktif oyuncular, CPU/RAM/disk, eklentiler; 5 saniyede bir yenilenir)
- Site Minecraft temali: Minecraft 26.1 panorama arka plani, launcher'daki Minecraft dugme dokulari, piksel yazi tipi ve tik sesi kullanilir (`tools/web/assets`, `python tools/prepare_web_assets.py` ile yeniden uretilir)
- API: `https://judy.com.tr` (ayni uclar port 80'de de calisir)
  - `GET /api/status`: canli durum (acik mi, surum, MOTD, oyuncu sayisi ve adlari)
  - `GET /api/players`: yalnizca aktif oyuncu sayisi ve adlari
  - `GET /api/system`: CPU, RAM, disk, calisma suresi, sunucu sureci bellegi
  - `GET /api/info`: sabit bilgiler ve eklenti listesi
  - `GET /api/server-info`: launcher'in okudugu `properties` bicimi

`serverInfoUrl` adresi `/api/server-info` ile biterse launcher durumu otomatik olarak `/api/status` adresinden okur.

## Launcher guncelleme

- Surum numarasi `launcher/src/JudycraftLauncher.java` icindeki `LAUNCHER_VERSION` alanindadir.
- Yeni surum cikarmak icin: surumu artirin, launcher'i derleyin, `launcher/JudycraftLauncher.jar` dosyasini repoya push edin ve `surum.properties` icindeki `version` degerini ayni numaraya getirin.
- Launcher acilista `surum.properties` dosyasini okur; yeni surum varsa Ayarlar sekmesinde "Guncelle ve Yeniden Baslat" dugmesi acilir.

## Derleme

Launcher:

```bash
mkdir -p launcher/classes
./tools/jdk-25.0.5.1+2/bin/javac.exe -encoding UTF-8 -d launcher/classes launcher/src/JudycraftLauncher.java
cp -r launcher/resources/. launcher/classes/
./tools/jdk-25.0.5.1+2/bin/jar.exe --create --file launcher/JudycraftLauncher.jar --main-class JudycraftLauncher -C launcher/classes .
rm -rf launcher/classes
```

`launcher/resources` icinde Minecraft'tan alinan dugme resimleri, piksel yazi tipi (`font/minecraft.ttf`), tik sesi (`ses/click.wav`) ve simge (`icon.png`) bulunur.

Oyun ici eklenti (overlay):

```bash
JAVA_HOME="$PWD/tools/jdk-25.0.5.1+2" ./tools/gradle-9.9.4/bin/gradle build --console=plain -q
```

Cikti: `build/libs/judycraft-26.1.jar`
