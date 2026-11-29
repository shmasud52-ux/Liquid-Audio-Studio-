# Liquid Audio Studio

Android native Kotlin + Jetpack Compose starter app for Android 8.0+ (tested target: Android 16 / API 36).

## কী কাজ করে
- Liquid Glass dark UI
- ফোন থেকে audio file বেছে নিয়ে অ্যাপের নিজস্ব player-এ চালানো
- Android device-এর Equalizer, BassBoost এবং Virtualizer effect পাওয়া গেলে ব্যবহার করা
- 10টি UI EQ band; ডিভাইসের Equalizer API-তে band সংখ্যা ভিন্ন হলে অতিরিক্ত band উপেক্ষা হতে পারে
- Balanced, Deep Bass, Vocal Clear ও Bright preset

## গুরুত্বপূর্ণ সীমাবদ্ধতা
- Android-এর Equalizer/BassBoost/Virtualizer সব ফোনে একইভাবে কাজ করে না।
- এই ভার্সনের EQ effect শুধু এই অ্যাপের নিজস্ব player-এর audio session-এ প্রয়োগ হয়; YouTube, Spotify বা সব অ্যাপের সাউন্ডে global effect নয়।
- এটি ANC নয়। KZ ZSN Pro X wired earphone-এ অ্যাপ দিয়ে আসল Active Noise Cancellation তৈরি করা যায় না।
- Mic noise suppression আলাদা recording/call pipeline-এর বিষয়; এই starter build-এ microphone ANC বা live noise-cancel monitoring চালু করা হয়নি।

## Build
1. Android Studio-তে project folder খুলুন।
2. Gradle sync সম্পন্ন করুন (JDK 17, Android SDK 36 লাগবে)।
3. ফোন USB debugging দিয়ে যুক্ত করে Run চাপুন অথবা Build > Build APK(s)।
4. APK ইনস্টল করে Files থেকে একটি local audio file খুলুন।

## Package
`com.masud.liquidaudio`

## Version
1.0 — source starter. Build করে ডিভাইসে পরীক্ষা করার পর hardware-specific tuning করা উচিত.

## Automated APK
GitHub Actions প্রতিবার `main` branch-এ push হলে অথবা Actions tab থেকে manual run করলে debug APK build করে artifact হিসেবে সংরক্ষণ করবে। Actions → latest run → Artifacts থেকে APK পাওয়া যাবে।
