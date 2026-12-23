# file-copier-Docker

Bir dosyayı alıp başka bir yere kopyalayan küçük bir Java programı ve bu programı Docker içinde otomatik olarak derleyip test eden bir **Jenkins** hattı (pipeline).

Amaç, "dosya gerçekten kopyalandı mı?" sorusunu elle kontrol etmek yerine bu işi Jenkins hattına bırakmak.

## Program ne yapar?

- `source_file.txt` dosyasını `dest_file.txt` olarak kopyalar; hedefte aynı adda dosya varsa üzerine yazar.
- Kaynak dosya yoksa hata verir, kopyanın oluşup oluşmadığını ekrana yazar.
- Otomatik test, kopyanın içeriğinin asıl dosyayla aynı olduğunu doğrular.

## Docker burada ne işe yarıyor?

Projenin çalışması için gereken her şey (Java, Maven, Python, Scapy) Docker'dan gelir; Jenkins makinesine ayrıca kurulmaz. **İmaj**, programın ve ihtiyaç duyduğu araçların hazır paketidir; **konteyner** ise bu paketin çalışan hâlidir. Bu projede iki imaj ve iki konteyner kullanılır:

| Aşama | İmaj | Konteyner ne yapar? |
|---|---|---|
| Derleme ve test | Hazır Maven imajı (`maven:3.9-eclipse-temurin-17`) | Kodu derler, testi çalıştırır, `.jar` dosyasını üretir ve silinir |
| Çalıştırma | Projenin kendi imajı (`file-copier-with-docker`) | Jenkins hattında ağ denemesini yapar; tek başına başlatılınca dosyayı kopyalar |

Projenin kendi imajı `Dockerfile` ile oluşturulur: Java 17 üzerine Python ve Scapy kurulur, derlenen program içine konur.

## Jenkins hattı

1. **Derleme ve test:** Program, Maven konteynerinde derlenir ve test edilir.
2. **İmaj oluşturma:** Derlenen programdan projenin Docker imajı oluşturulur.
3. **İmajı gönderme:** İmaj Docker Hub'a yüklenir.
4. **Dağıtım:** Program dosyası sunucudaki klasöre kopyalanır.
5. **Kontrol:** Dosyanın gerçekten orada olduğuna bakılır; yoksa hat hata verip durur.
6. **Ağ denemesi:** İmajdan bir konteyner başlatılır; içindeki Python (Scapy) betiği 10 ağ paketi yakalayıp gösterir.
7. **Temizlik:** Kullanılmayan eski imajlar silinir.

`RUN_STAGE` seçeneğiyle hattın hepsi ya da yalnız bir bölümü çalıştırılabilir.

## Jenkins ve Docker nasıl bağlanıyor?

Jenkins işi yönetir, Docker işi yapar. Ayrı bir Jenkins-Docker eklentisi kullanılmaz; bağlantı `Jenkinsfile` içindeki komutlarla kurulur:

- **Komutlar:** Jenkins, `docker run`, `docker build` ve `docker push` komutlarını kendi makinesindeki Docker'a verir. Komut hata verirse hat o adımda durur.
- **Ortak klasör:** Jenkins'in indirdiği proje klasörü `-v $PWD:/usr/src/app` ile Maven konteynerine bağlanır. Konteyner silinse de ürettiği `.jar` dosyası Jenkins'in klasöründe kalır; imaj oluşturma ve dağıtım adımları bu dosyayı kullanır.
- **Kütüphane deposu:** Maven'in indirdiği kütüphaneler `maven_cache` adlı Docker biriminde saklanır; her çalıştırmada yeniden indirilmez.
- **Giriş bilgileri:** Docker Hub kullanıcı adı ve şifresini Jenkins saklar, yalnız gönderme adımında Docker'a verir.

Hattı kendi Jenkins'inizde çalıştırmak için:

1. Jenkins'in kurulu olduğu Linux makineye Docker kurun ve `jenkins` kullanıcısına Docker izni verin: `sudo usermod -aG docker jenkins`. Ardından Jenkins'i yeniden başlatın.
2. Jenkins'e `docker_hub_cred` adıyla, "Username with password" türünde Docker Hub giriş bilgilerinizi ekleyin.
3. Dağıtım için `/var/lib/jenkins/deploy` klasörünü oluşturun; `jenkins` kullanıcısı bu klasöre yazabilmeli.
4. "Pipeline script from SCM" seçeneğiyle bu repoyu gösteren bir Pipeline işi oluşturun.

## Docker ile deneme

Yalnız Docker'ın kurulu olması yeterli. Komutlar proje klasöründe, PowerShell ya da Linux/macOS terminalinde çalıştırılır.

1. `ornek` adında bir klasör açıp içine `source_file.txt` adlı bir dosya koyun.
2. Programı derleyip test edin:

   ```
   docker run --rm -v "${PWD}:/usr/src/app" -w /usr/src/app maven:3.9-eclipse-temurin-17 mvn clean install
   ```

3. İmajı oluşturun:

   ```
   docker build -t file-copier-with-docker .
   ```

4. Konteyneri başlatın:

   ```
   docker run --rm -v "${PWD}/ornek:/app/src/test/resources" file-copier-with-docker
   ```

`ornek` klasöründe `dest_file.txt` adlı kopya oluşur.

## Dosyalar

| Dosya | Ne işe yarar? |
|---|---|
| `FileCopier.java` | Kopyalama programı |
| `FileCopierTest.java` | Otomatik test |
| `Dockerfile` | Projenin kendi imajının tarifi |
| `Jenkinsfile` | Jenkins hattının adımları |
| `scapy_test.py` | Ağ paketi yakalama denemesi |
| `SSHHelper.java` | SSH ile başka bir makinede komut çalıştırmak ve oraya dosya göndermek için yazılmış yardımcı sınıf; program ve hat şu an bunu kullanmaz |

## Teknolojiler

Java 17 · Maven · JUnit 5 · Docker · Jenkins · Python (Scapy)

Proje Linux üzerinde geliştirildi.

---

Aynı programın Docker kullanmayan sürümü: [file-copier](https://github.com/bahadir-aktas/file-copier)
