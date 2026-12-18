# Grab HUD (auto kira RM/km bila job card masuk)

Service Accessibility baca teks pada app Grab (nama pakej bermula com.grab). Bila nampak tambang
dan dua jarak (ambil, hantar), HUD muncul di atas skrin: RM/km besar berwarna, RM/jam, untung bersih
dan penilaian. HUD tak boleh disentuh jadi tak halang butang Grab, dan hilang sendiri lepas job card hilang.

## Dapatkan APK
1. Upload projek ke repo GitHub (termasuk folder .github), tab Actions > Build APK > muat turun artifact.
2. Install app-debug.apk di fon.

## Hidupkan
1. Buka app, isi sasaran, tekan butang 1.
2. Butang 2 > Grab HUD > hidupkan. Android 13+: Tetapan > Apps > Grab HUD > titik tiga > Allow restricted settings dulu.

## Kalau tak keluar HUD
Hidupkan Mod debug, tunggu job masuk, buka app > "Tunjuk teks terakhir yang dibaca".
Kalau teks kosong, Grab tak dedahkan teks kepada Accessibility (perlu OCR). Kalau ada teks tapi format lain, hantar teks itu untuk laras parser.

## Had
Kelajuan purata dianggar (tetapan) kerana kad job tiada masa. Parser agak tekaan berdasarkan screenshot: fare = RM atau "RM + RM", dua jarak "x km" pertama = ambil dan hantar.
