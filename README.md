# Locate My Phone

Agar phone kho jaye ya chori ho jaye, ek doosre number se secret code wala SMS
bhejo — ye app turant us SMS bhejne wale number ko Google Maps link ke saath
apni current location wapas bhej deta hai.

## APK banana — GitHub se (bina Android Studio ke)

Is folder mein `.github/workflows/build-apk.yml` already daala hua hai, jo
GitHub ka apna free build-server use karke khud APK bana deta hai.

1. GitHub pe ek naya repository banao (ya apna "Prishaapps" repo use karo).
2. Is poori `LocateMyPhone` folder ko us repo mein upload karo (GitHub website
   pe "Add file → Upload files" se, ya `git push` se) aur commit/push kar do.
3. Repo ke upar **Actions** tab pe jao — "Build APK" workflow khud-ba-khud
   chalna shuru ho jayega (1-2 minute lagte hain).
4. Jab green tick ✅ aa jaye, usi run ko kholo, neeche **Artifacts** section
   mein `LocateMyPhone-debug-apk` milega — usko download karo, andar
   `app-debug.apk` hogi.
5. Us APK file ko phone mein bhejo (WhatsApp/Drive/USB), kholo aur install
   kar lo (pehli baar "Install from unknown sources" allow karna padega).

## Setup (Android Studio ke through bhi kar sakte ho)

1. Android Studio khol kar **Open** → is `LocateMyPhone` folder ko select karo.
   (Gradle sync automatic ho jayega, internet chahiye pehli baar.)
2. App install/run karo apne phone pe (USB debugging ya APK bana kar).
3. App kholo:
   - Ek secret code likho (jaise `FINDME123`) aur **Save Code** dabao.
   - **Grant SMS + Location Permissions** dabao — sare popups allow karo
     (location ke liye "While using the app" ke baad ek dusra popup "Allow
     all the time" bhi aayega, use bhi allow karna, warna background mein
     location kaam nahi karegi).
   - **Allow Background (Ignore Battery Optimization)** dabao — isse app
     background mein zinda rahega, battery-saver usse band nahi karega.
   - **Enable (Armed)** switch ON karo.

## Use karna

Apne doosre phone/number se is phone ke number par exactly wahi secret code
SMS karo jo tumne save kiya hai (jaise `FINDME123`). Kuch second mein isi
number par ek reply SMS aayega jisme Google Maps link hoga — us link pe tap
karte hi phone ki location map pe khul jayegi.

## Important notes (zaroor padhna)

- **Recents se swipe karna safe hai** — app background mein kaam karta rahega,
  kyunki SMS receiver manifest mein register hai (Android khud is app ko
  jagata hai jab matching SMS aata hai), aur battery optimization already
  ignore kiya hua hai.
- **Settings → Apps → Locate My Phone → "Force Stop"** karne se app pura band
  ho jayega aur phir SMS se kaam nahi karega — tabhi dobara kaam karega jab
  tum khud app khologe. Isliye Force Stop kabhi mat karo, sirf Recents se
  swipe karna theek hai.
- Kuch phones (Xiaomi/MIUI, Oppo, Vivo, Realme) apne alag "Autostart" /
  "Battery saver" settings rakhte hain jo Android ki settings se upar hoti
  hain. Agar background mein kaam na kare, to:
  - Settings → Apps → Locate My Phone → Battery → "No restrictions" /
    "Unrestricted" karo
  - Settings → Apps → Autostart management mein is app ko ON karo
- App ka naam aur launcher icon pehle se set hai (nila shield + location pin).
