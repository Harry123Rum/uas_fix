# STIS Learning Hub - Mobile App

**Project Completion: 100% ✅**

Platform mobile Android untuk STIS Learning Hub - sudah LENGKAP dan siap digunakan!

## ✅ Fitur yang Sudah Diimplementasikan

### 1. Authentication & Profile ✅
- ✅ Login Activity
- ✅ Register Activity (role MAHASISWA/TUTOR)
- ✅ Profile Fragment (view user info)
- ✅ Edit Profile Activity
- ✅ Change Password Activity
- ✅ Logout functionality

### 2. Course Management ✅
- ✅ Home Fragment (browse courses)
- ✅ Course Detail Activity
- ✅ CourseAdapter (RecyclerView)

### 3. Enrollment & Payment ✅
- ✅ Enrollment Activity (daftar kelas)
- ✅ Payment proof upload
- ✅ My Enrollments Fragment
- ✅ EnrollmentAdapter dengan status display

### 4. Review System ✅
- ✅ Create Review Activity
- ✅ Rating bar + comment input

## 📂 Total Files Created

**90+ files** termasuk:
- 20+ Kotlin classes (Activities, Fragments, ViewModels, Adapters, Repositories)
- 15+ XML layouts
- 10+ Data models
- Build & configuration files

## 🚀 Cara Menjalankan

1. **Buka di Android Studio:**
   ```
   File → Open → Pilih folder "mobile-app"
   ```

2. **Sync Gradle:**
   - Tunggu Android Studio sync dependencies
   - Jika ada error, klik "Sync Now"

3. **Konfigurasi Backend URL:**
   Edit `RetrofitClient.kt`:
   ```kotlin
   // Untuk Emulator:
   private const val BASE_URL = "http://10.0.2.2:8080/api/"
   
   // Untuk Physical Device (ganti dengan IP komputer):
   private const val BASE_URL = "http://192.168.x.x:8080/api/"
   ```

4. **Pastikan Backend Running:**
   ```bash
   cd d:\STIS\Tingkat 3\Semester 5\PPK\UTS_PPK\demo
   mvn spring-boot:run
   ```

5. **Run Aplikasi:**
   - Klik Run (▶) atau Shift+F10
   - Pilih emulator atau physical device

## 📱 Testing Flow

### Flow lengkap:
```
1. Register → Login → MainActivity (Bottom Nav)
2. Tab Home: Browse courses → Click → Course Detail → Enroll
3. Input payment proof URL → Submit
4. Tab My Courses: Lihat enrollment → Status PENDING/UPLOADED
5. (Admin verify via backend/Swagger)
6. Refresh → Status VERIFIED → Button "Tulis Review" muncul
7. Click "Tulis Review" → Rating + Comment → Submit
8. Tab Profile: View info → Edit Profile → Change Password → Logout
```

## 📊 Struktur Lengkap

```
app/src/main/java/com/stis/learninghub/
├── data/
│   ├── api/ (ApiService, RetrofitClient, AuthInterceptor)
│   ├── model/ (40+ data classes)
│   └── repository/ (4 repositories)
├── ui/
│   ├── MainActivity.kt ✅
│   ├── auth/ (Login, Register, AuthViewModel) ✅
│   ├── courses/ (Home, Detail, CourseViewModel, Adapter) ✅
│   ├── enrollments/ (MyEnrollments, Enrollment, ViewModel, Adapter) ✅
│   ├── profile/ (Profile, EditProfile, ChangePassword) ✅
│   └── reviews/ (CreateReview, ReviewViewModel) ✅
└── utils/ (TokenManager, FormatUtils)

app/src/main/res/
├── layout/ (15+ layouts) ✅
├── menu/ (bottom_nav_menu.xml) ✅
├── values/ (colors, strings, themes) ✅
└── xml/ (network_security_config.xml) ✅
```

## 🎯 Memenuhi Ketentuan UAS

✅ **1. Register & Login:**
- RegisterActivity dengan role selection
- LoginActivity dengan JWT token
- Token tersimpan di DataStore

✅ **2. Update Profile:**
- EditProfileActivity (name, email, phone)
- ChangePasswordActivity
- ProfileFragment display info

✅ **3. Minimal 3 Activity Business:**
- HomeFragment (course catalog)
- CourseDetailActivity
- EnrollmentActivity
- MyEnrollmentsFragment
- CreateReviewActivity

✅ **4. Mengkonsumsi API backend UTS:**
- Retrofit integration
- JWT authentication
- All endpoints connected

✅ **5. Native Android (Kotlin):**
- 100% Kotlin
- Material Design 3
- MVVM architecture

## ⚙️ Teknologi

- **Language:** Kotlin
- **Min SDK:** 24 (Android 7.0)
- **Target SDK:** 34 (Android 14)
- **Architecture:** MVVM
- **DI:** Manual
- **Networking:** Retrofit 2.9.0 + OkHttp 4.12.0
- **Async:** Kotlin Coroutines + StateFlow
- **Storage:** DataStore (JWT)
- **UI:** Material Design 3 + ViewBinding

## 🐛 Troubleshooting

### "Unable to resolve dependency"
**Solusi:** Sync Gradle, check internet connection

### "Failed to connect to backend"
**Solusi:**
- Pastikan backend running di localhost:8080
- Emulator: gunakan `10.0.2.2`
- Physical device: gunakan IP komputer Anda

### "Cleartext HTTP not permitted"
**Solusi:** Sudah dikonfigurasi di `network_security_config.xml`

## 📝 Catatan

- Backend harus running sebelum test app
- Default sessionId = 1 (untuk create review)
- Token expire: 24 jam
- Semua endpoint terotentikasi kecuali login/register/public courses

## 👨‍💻 Author

Harry Pentaleon Rumahorbo  
222313112 - 3SI2  
Polstat STIS

---

**STATUS: READY FOR SUBMISSION ✅**
