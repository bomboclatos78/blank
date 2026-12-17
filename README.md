# Spirit Stands (Fabric 1.21.1)

Derleme: Java 21 + Gradle (`gradle wrapper` ile wrapper üret, sonra `./gradlew build`).
Jar: build/libs/. Test: `./gradlew runClient`.

Tuslar: R cagir/geri cek, Z/X/C yetenekler. Komutlar: /stand give <oyuncu> <id>, /stand remove, /stand list, /standinfo
Stand Arrow'a sag tik -> rastgele temel Stand. Evrim esyalari ilgili Stand'e sag tikla.
Skin'ler tools/gen_assets.py ile uretilen yer tutuculardir; textures/entity/<id>.png dosyalarini kendi 64x64 skin'lerinle degistir.
