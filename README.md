# ISN Lexi Android – Debug APK

Bu klasör, cPanel üzerinde çalışan ISN Lexi PHP uygulamasını Android WebView uygulaması olarak paketler. Uygulama PHP/MySQL kodunu telefona gömmek yerine cPanel adresine güvenli bir WebView bağlantısı kurar; bu nedenle önce web uygulamasının cPanel’de kurulmuş olması gerekir.

## GitHub Actions ile debug APK

1. Bu klasörü bir GitHub repository’sine yükleyin.
2. GitHub’da **Actions → ISN Lexi Android Debug APK → Run workflow** seçin.
3. `base_url` alanına cPanel uygulama adresini girin. Örnek:

   `https://alanadiniz.com/isn-lexi/`

4. İşlem tamamlanınca workflow’un **Artifacts** bölümünden `isn-lexi-debug-apk` dosyasını indirin.
5. ZIP’i açın; içindeki `app-debug.apk` dosyasını Android telefona gönderip kurun.

`base_url` girilmeden de APK üretilebilir. Bu durumda uygulama ilk açılışta `http://` veya `https://` adresini kullanıcıdan ister ve cihazda kaydeder. HTTPS kullanılması önerilir.

## Telefona kurulum

Android’de bilinmeyen kaynaklardan uygulama yükleme izni verin, `app-debug.apk` dosyasını açın ve kurulum ekranını tamamlayın. İlk açılışta cPanel adresini eksiksiz girin. Uygulama oturum açma, çerezler ve WebView yerel depolamasını destekler.

## Yerelde derleme

Android SDK ve Gradle kurulu bir bilgisayarda:

```bash
gradle --no-daemon -PbaseUrl="https://alanadiniz.com/isn-lexi/" :app:assembleDebug
```

APK yolu:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Önemli notlar

- Debug APK imzası geliştirme/test içindir; Google Play yayını için ayrı release keystore gerekir.
- cPanel tarafında HTTPS kullanılması önerilir.
- `http://` adresleri desteklenir; ancak canlı kullanımda HTTPS kullanılması önerilir.
- Uygulama çevrimdışı PHP/MySQL çalıştırmaz; internet bağlantısı ve çalışan cPanel kurulumu gerekir.
