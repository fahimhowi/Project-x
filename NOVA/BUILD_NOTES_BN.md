# NOVA AI — Build ও বাস্তব ডিভাইস সীমাবদ্ধতা

## বর্তমান ভিত্তি
এই প্রজেক্টটি Android/Kotlin + Jetpack Compose অ্যাপ। এতে launcher-style home, app drawer, Nova AI overlay, browser, camera/gallery, contacts/calendar, settings, store এবং eSIM UI আছে।

## Firebase / AI
- `app/google-services.json`-এ `com.aistudio.novaultra.kxzmpq`-এর client entry আছে।
- Nova assistant বর্তমানে Firebase AI Logic SDK (`Firebase.ai`) ব্যবহার করে; এই পথে আলাদা `GEMINI_API_KEY` সরাসরি Kotlin-এ বসানো হয় না। Firebase Console-এ Firebase AI Logic/Vertex AI integration সক্রিয় এবং সঠিক Firebase project ব্যবহৃত হতে হবে।
- `FIREBASE_APPCHECK_DEBUG_TOKEN` কেবল debug build-এর জন্য Gradle process-এর environment variable হিসেবে দিন। Firebase Console → App Check-এ ওই debug token register করতে হবে।
- Debug token release APK-তে ঢোকে না। Debug APK বা token কাউকে প্রকাশ্যে শেয়ার করবেন না।

## Build
Android Studio-তে এই directory খুলুন, Gradle Sync করুন, তারপর Build > Build APK(s)।
লোকাল Gradle build-এর জন্য Android SDK, JDK এবং Gradle dependency download প্রয়োজন। এই পরিবেশে সম্পূর্ণ Android build সফলভাবে যাচাই করা হয়নি।

## বাস্তব ফোনের বৈশিষ্ট্য
একটি সাধারণ Android অ্যাপ নিজে থেকে OS/firmware, SIM/eSIM hardware, carrier profile, বা Play Store-এর সব অ্যাপ সরবরাহ করতে পারে না।
- Call: ACTION_DIAL দিয়ে dialer খোলা যায়; সরাসরি call-এর জন্য CALL_PHONE permission ও user consent দরকার।
- SMS: system messaging app-এ draft খোলা যায়; default SMS role ও policy ছাড়া নীরবে SMS পাঠানো যাবে না।
- Wi-Fi/Hotspot: Android version অনুযায়ী system settings panel/API ও user approval দরকার।
- eSIM: শুধু eSIM-সমর্থিত device/carrier-এ Android Euicc APIs এবং carrier authorization দিয়ে কাজ সম্ভব।
- App installation: Play Store বা Android package installer ব্যবহার করতে হবে; arbitrary app bypass বা “no restrictions” নিশ্চিত করা যায় না।
- Phone-as-a-phone করতে launcher ছাড়াও dialer/SMS default roles, runtime permissions, device hardware, carrier support ও Android OS integration প্রয়োজন।
