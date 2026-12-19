# v2sat

کلاینت پروکسی اندروید بر پایه [v2rayNG](https://github.com/2dust/v2rayNG) (هسته Xray)، با تمرکز بر سادگی و مسیریابی ایران.
An Android proxy client built on v2rayNG (Xray core), focused on simplicity and Iran routing.

## امکانات / Features

- ورود با لینک اشتراک، نمایش ترافیک باقی‌مانده و تاریخ انقضا روی صفحه اصلی، به‌روزرسانی خودکار اشتراک
- مسیریابی ایران به‌صورت پیش‌فرض (سایت‌ها و IPهای ایرانی مستقیم، تبلیغات مسدود)، به‌روزرسانی هفتگی geo
- حالت ساده / پیشرفته (تنظیمات → رابط کاربری → «حالت ساده»)
- مرتب‌سازی خودکار سرورها بر اساس ping، نمایش سرعت زنده
- Reality، XHTTP و سایر transportهای Xray، fragment، mux، پشتیبانی از TV و root
- گزارش خطای محلی (چیزی خودکار ارسال نمی‌شود)، R8 فعال

## بیلد در GitHub (بدون نصب چیزی روی کامپیوتر)

1. همه محتویات این پوشه را در یک ریپوی GitHub آپلود کنید (شاخه `main`).
2. (برای نسخه نهایی) در **Settings → Secrets and variables → Actions → New repository secret** این ۴ مقدار را بسازید:

   | نام | مقدار |
   |---|---|
   | `APP_KEYSTORE_BASE64` | فایل keystore به‌صورت base64 |
   | `APP_KEYSTORE_PASSWORD` | رمز keystore |
   | `APP_KEYSTORE_ALIAS` | alias کلید |
   | `APP_KEY_PASSWORD` | رمز کلید |

   بدون این‌ها هم بیلد می‌شود، ولی با کلید موقت؛ هر بیلد امضای متفاوت دارد و روی نسخه قبلی آپدیت نمی‌شود.
3. تب **Actions → Build v2sat APK → Run workflow**. بعد از حدود ۱۰ تا ۲۰ دقیقه، APKها در بخش **Artifacts** (`v2sat-apks`) هستند.
   اگر در فیلد `release_tag` مثلاً `v1.0.0` بنویسید، یک Release هم با APKها ساخته می‌شود.

## قبل از انتشار باید عوض کنید

در `v2sat/app/src/main/java/app/sateya/v2sat/AppConfig.kt`:

- `APP_GITHUB_REPO` را با نام واقعی ریپو (`owner/name`) عوض کنید.
- ریپو خصوصی است؟ `UPDATE_MANIFEST_URL` را به یک فایل JSON عمومی بدهید (فرمت در همان فایل توضیح داده شده).
- `TG_CHANNEL_URL` را در صورت داشتن کانال پر کنید.

## به‌روزرسانی هسته

در `.github/workflows/build.yml` مقدار `XRAY_LIB_TAG` (هسته Xray) و `HEV_TAG` (تونل) را بالا ببرید. نسخه‌ها را از صفحه Releases ریپوهای `2dust/AndroidLibXrayLite` و `heiher/hev-socks5-tunnel` بردارید.

## نکات فنی

- Package: `app.sateya.v2sat`. کتابخانه تونل با `-DPKGNAME=app/sateya/v2sat/service` در `compile-hevtun.sh` ساخته می‌شود؛ اگر package عوض شود باید اینجا هم عوض شود.
- فایل‌های geo داخل اپ نسخه سبک ایران هستند. presetهای مسیریابی چین یا روسیه با آن‌ها کار نمی‌کنند.
- User-Agent دریافت اشتراک عمداً `v2rayNG/…` مانده تا پنل‌ها (Marzban، Remnawave و …) فرمت درست را بدهند.

## License

GPL-3.0 (مشتق از v2rayNG). با انتشار APK باید سورس هم در دسترس باشد. فایل `LICENSE` را نگه دارید.
