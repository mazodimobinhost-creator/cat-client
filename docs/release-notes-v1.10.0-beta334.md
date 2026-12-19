# Cat Client v1.10.0-beta334 (Panel 6.94.0)

کشورهایی که واقعاً وصل می‌شوند، اسکنر غول پنل، ساب رایگان سالم.

## اپ
- Handshake-via / NAT64 در لینک `aether://` و ویرایشگر Cat Warp (هر ISO برای handshake؛ NAT64 فقط NL/GB/FI/US).
- هستهٔ native همان WhiteAesther **2.4.0** است. 1.19.0 بررسی شد و پین نشد (Aether 2.5 نیست؛ بدون NDK `.so` عوض نمی‌شود).
- سایفون: لیست کامل‌تر کشورها. ترکیه در سایفون نیست چون پاپ واقعی ندارد.
- ساب رایگان: بعد از دریافت، TCP روی همین خط؛ فقط سالم‌ها وارد می‌شوند.
- شکار اندپوینت WARP + پریست Amnezia.

## پنل 6.94.0
- کتابخانهٔ خروجی: همهٔ کشورهای ISO.
- دکمهٔ «اسکن غول · همه کشورها» با تست واقعی `/cdn-cgi/trace`.
- پلیسمنت Cloudflare کامل‌تر، از جمله `azure:turkeycentral`.
- سازندهٔ Aether: handshake-via و کشور سایفون از select کامل ISO.

## نصب
از GitHub Release `v1.10.0-beta334` فایل `CatClient-V1.10.0-beta334-arm64-v8a.apk` را بگیرید. پنل از همان ریلیز `catclient.worker.js` را آپدیت می‌کند.
