# বাংলা ব্রিজ (BanglaBridge) — Android APK

**প্রজেক্ট:** BanglaBridge 1.0.0  
**Build:** GitHub Actions  
**ভাষা:** Java + Android SDK  
**ন্যূনতম Android:** 6.0 (API 23); Android 13-এ চলার জন্য তৈরি  
**Target SDK:** 35  
**Gemini Model default:** `gemini-3.8-flash`

> এটি একটি প্রাথমিক, ব্যবহারযোগ্য starter project। এখানে Translator, Gemini API call, image prompt, API settings, copy/paste, Android Share/Process Text এবং floating bubble আছে। সব ধরনের Chat App থেকে স্বয়ংক্রিয়ভাবে মেসেজ পড়া বা নিজে নিজে পাঠানো নেই। Android অনুমতি ও অ্যাপের সীমাবদ্ধতার কারণে তা আলাদা Accessibility integration এবং ব্যবহারকারীর স্পষ্ট অনুমতি ছাড়া করা উচিত নয়।

## ১. GitHub-এ নতুন Repository তৈরি

1. https://github.com খুলে লগইন করো।
2. ডান পাশের `+` → `New repository` চাপো।
3. Repository name দাও: `BanglaBridge`
4. Description: `Bengali Arabic English AI Translator for Android`
5. `Public` অথবা `Private` নির্বাচন করো। ব্যক্তিগত কোড হলে Private ভালো।
6. `Add a README file` টিক না দিলেও হবে।
7. `.gitignore` হিসেবে `Android` বেছে নিতে পারো, License ঐচ্ছিক।
8. `Create repository` চাপো।

## ২. ZIP থেকে ফাইল বসানো

1. এই ZIP ফাইল Extract করো।
2. Extract করা `BanglaBridge` ফোল্ডার খুলে ভেতরের সব ফাইল/ফোল্ডার নির্বাচন করো।
3. GitHub Repository → `Add file` → `Upload files` চাপো।
4. `app`, `.github`, `build.gradle`, `settings.gradle`, `gradle.properties`, `README-BN.md`—সব আপলোড করো।
5. খেয়াল করো `.github/workflows/android.yml` যেন ঠিক ওই path-এই থাকে।
6. নিচে `Commit changes` চাপো।

**সতর্কতা:** ZIP-এর ভেতরের `BanglaBridge` ফোল্ডারকে আবার `BanglaBridge/BanglaBridge` হিসেবে আপলোড কোরো না। Root-এ সরাসরি `app`, `.github`, `build.gradle` থাকবে।

## ৩. GitHub Actions দিয়ে APK Build

1. Repository-এর `Actions` ট্যাবে যাও।
2. বাম পাশে `Build BanglaBridge APK` workflow দেখবে।
3. প্রথমবার `I understand my workflows, go ahead and enable them` দেখালে চাপো।
4. `Run workflow` → সবুজ `Run workflow` চাপো।
5. Build চলবে। সবুজ টিক চিহ্ন এলে workflow খুলে নিচের Artifacts অংশে যাও।
6. `BanglaBridge-debug-apk` ডাউনলোড করো।
7. ZIP Extract করে `app-debug.apk` ফোনে ইনস্টল করো।
8. Android যদি অনুমতি চায়, `Install unknown apps` অনুমতি দাও।

`main` branch-এ নতুন commit করলেও workflow স্বয়ংক্রিয়ভাবে চলবে।

## ৪. Gemini API Key তৈরি

1. https://aistudio.google.com/apikey খোলো।
2. Google Account দিয়ে প্রবেশ করো।
3. `Create API key` চাপো।
4. Key কপি করো।
5. অ্যাপ খুলে `Settings` → Gemini API Key-তে পেস্ট করো।
6. Model ID-তে `gemini-3.8-flash` রাখো।
7. `API Key Save করুন` চাপো।
8. `API Key Test করুন` চাপো।

API Key কখনো GitHub-এ commit করবে না। এই অ্যাপের API Key ফোনে রাখা হয়, তাই APK reverse engineer করলে Key বের হওয়ার ঝুঁকি আছে। অন্যদের মধ্যে বিতরণের জন্য server-side proxy ব্যবহার করা উচিত। API usage, quota ও billing Google AI Studio-তে দেখে নিও।

## ৫. অন্য Chat App-এ ব্যবহার

### কপি-পেস্ট পদ্ধতি
1. WhatsApp/Messenger/Telegram-এ মেসেজ কপি করো।
2. Floating bubble চাপো অথবা BanglaBridge খোলো।
3. মেসেজ পেস্ট করো।
4. অনুবাদ করো।
5. ফলাফল কপি করে চ্যাটে পাঠাও।

### Share / Process Text
1. অন্য অ্যাপে কোনো লেখা Select করো।
2. Share অথবা Android-এর More/Translate/Process Text তালিকায় BanglaBridge পাওয়া গেলে সেটি বেছে নাও।
3. BanglaBridge-এ লেখা চলে আসবে।
4. অনুবাদ করে কপি করো।

সব অ্যাপ Android Process Text অপশন দেখায় না। সে ক্ষেত্রে Copy/Paste ব্যবহার করো।

### Floating Bubble
1. Settings → `Overlay Permission দিন` চাপো।
2. `Allow display over other apps` চালু করো।
3. অ্যাপে ফিরে `Floating আইকন চালু করুন` চাপো।
4. স্ক্রিনের ভাসমান `ব` আইকন চাপলে অ্যাপ খুলবে।
5. বন্ধ করতে Settings-এর `Floating আইকন বন্ধ করুন` চাপো।

## ৬. ছবি অনুবাদ / পড়া

1. `AI Chat` ট্যাব খোলো।
2. `ছবি নির্বাচন করুন` চাপো।
3. গ্যালারি থেকে ছবি বেছে নাও।
4. প্রশ্ন লিখো, যেমন: `ছবির আরবি লেখাগুলো বাংলায় অনুবাদ করো।`
5. `Gemini-কে পাঠান` চাপো।

ছবি API-তে পাঠানো হয়। ব্যক্তিগত/সংবেদনশীল ছবি পাঠানোর আগে ভেবে নিও। বড় ছবি পাঠানোর আগে অ্যাপটি ছোট করে, তবে API খরচ ও নেটওয়ার্ক ডেটা লাগতে পারে।

## ৭. বাংলা ফন্ট

প্রজেক্টে **Lohit Bengali** ফন্ট ফাইল আগে থেকেই যুক্ত আছে:

`app/src/main/assets/fonts/Lohit-Bengali.ttf`

অ্যাপের লেখা, বাটন ও ইনপুটে এই ফন্ট ব্যবহার করা হয়েছে। ফন্টটি Android APK-এর সঙ্গেই build হবে, আলাদা করে কিছু ডাউনলোড করতে হবে না। চাইলে পরে Noto Sans Bengali দিয়ে বদলাতে পারো।

## ৮. ফোল্ডার কাঠামো

```text
BanglaBridge/
├── .github/
│   └── workflows/
│       └── android.yml
├── app/
│   ├── build.gradle
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/banglabridge/translator/
│       │   ├── MainActivity.java
│       │   ├── GeminiClient.java
│       │   └── FloatingService.java
│       ├── assets/fonts/
│       │   └── Lohit-Bengali.ttf
│       └── res/values/
│           ├── styles.xml
│           └── strings.xml
├── build.gradle
├── gradle.properties
├── settings.gradle
└── README-BN.md
```

## ৯. সমস্যা হলে

- **API_KEY_INVALID / 400:** Key ঠিক আছে কি না দেখো, বাড়তি স্পেস মুছে আবার Save করো।
- **404 Model not found:** Model ID-তে `gemini-3.8-flash` আছে কি না এবং তোমার API project-এ মডেলটি চালু আছে কি না যাচাই করো।
- **429:** Rate limit বা quota শেষ হতে পারে। কিছুক্ষণ পরে চেষ্টা করো; AI Studio-তে Usage দেখো।
- **Network error:** ইন্টারনেট পরীক্ষা করো।
- **Overlay bubble আসে না:** Android Settings → Apps → Special app access → Display over other apps-এ অনুমতি দাও।
- **GitHub build fail:** Actions → ব্যর্থ job → `Build debug APK` log খুলে প্রথম `* What went wrong` অংশ দেখো।
- **APK install হয় না:** আগের ভিন্ন signature-এর সংস্করণ আনইনস্টল করে আবার ইনস্টল করো।

## ১০. ভবিষ্যৎ সংস্করণের জন্য পরিকল্পনা

পরবর্তী সংস্করণে যোগ করা যেতে পারে:
- Chat history সংরক্ষণ ও conversation list (বর্তমান সংস্করণে চলতি session-এর কথোপকথন ধরে রাখে; অ্যাপ বন্ধ/নতুন করে খুললে history reset হয়)
- Arabic/English auto-detect আরও উন্নত করা
- Translation history ও Favorites
- Clipboard detect করে ঐচ্ছিক quick translate
- Floating window-এর ভেতরেই অনুবাদ
- Voice input ও text-to-speech
- Encrypted local API Key storage
- Backend proxy ও usage limit
- Signed release APK / AAB

প্রথমে এই starter build করে ফোনে পরীক্ষা করো। এরপর প্রয়োজন অনুযায়ী নতুন feature যোগ করা যাবে।
