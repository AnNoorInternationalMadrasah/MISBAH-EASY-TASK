# MISBAH EASY TASK — GitHub-Ready Android Project

এই ফোল্ডারটি সঠিক Android Gradle স্ট্রাকচারে সাজানো এবং প্রয়োজনীয় সব সংশোধন করা হয়েছে:
- মিসিং `app/src/main/res/xml/file_paths.xml` যোগ করা হয়েছে
- `app/build.gradle.kts`-এ Java 17 (`compileOptions` ও `kotlinOptions`) সেট করা হয়েছে
- `logo.png` থেকে সব সাইজের অ্যাপ আইকন (`mipmap-*`) তৈরি করে `AndroidManifest.xml`-এ যুক্ত করা হয়েছে
- `ReminderScheduler.kt`-এ মূল কাজের সময় (**০ মিনিট / এখনই কাজের সময়**) ও Exact Alarm সাপোর্ট যোগ করা হয়েছে
- `AlarmReceiver.kt`-এ Android 8+ এর জন্য কাস্টম রিংটোন প্লেব্যাক ঠিক করা হয়েছে
- `app.js`-এ ব্যাকআপ রিস্টোর করলে ও কাজ আনডান করলে রিমাইন্ডার পুনরায় সিডিউল করার ব্যবস্থা যোগ করা হয়েছে
- `.github/workflows/build-apk.yml` আপডেট করা হয়েছে যাতে `gradlew` ছাড়াই Gradle 8.9 দিয়ে সরাসরি APK বিল্ড হয়

## ফোন থেকে APK তৈরি করার ধাপ
1. এই ZIP ফাইলটি **Extract** করুন।
2. GitHub-এ (`github.com`) `MISBAH-EASY-TASK` নামে একটি নতুন Repository খুলুন।
3. Extract করা `MISBAH_EASY_TASK` ফোল্ডারের **ভেতরের সব ফাইল ও ফোল্ডার** (`.github` সহ) Repository-তে আপলোড করুন।
4. GitHub-এর **Actions** ট্যাবে গিয়ে **Build Android APK** নির্বাচন করুন।
5. **Run workflow** চাপুন (অথবা `main` ব্রাঞ্চে পুশ হলে নিজেই শুরু হবে)।
6. বিল্ড সবুজ টিক (✓) হলে নিচে **Artifacts** থেকে `MISBAH_EASY_TASK_v1.0` ডাউনলোড করুন, ZIP খুলে APK ফোনে ইনস্টল করুন।
