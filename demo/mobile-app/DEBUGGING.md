# Debugging Steps - Connection Failed

## Current Issue:
- App: "failed to connect to /192.168.1.6 (port 8080)"
- Kotlin daemon crash (not critical, just warning)

## Step-by-Step Troubleshooting:

### ✅ Step 1: Verify Backend is Running
**Di IntelliJ IDEA:**
- Cek apakah `LearningHubApplication` masih running
- Lihat console, harus ada: `Started LearningHubApplication in X seconds`
- Kalau expired/stopped, **Run ulang backend**

### ✅ Step 2: Test Backend dari Browser HP
**Di HP kamu, buka browser Chrome/Firefox:**
```
http://192.168.1.6:8080/swagger-ui.html
```

**Hasil yang diharapkan:**
- ✅ Muncul Swagger UI → Backend OK
- ❌ "Can't reach this page" → Backend bermasalah

### ✅ Step 3: Check Windows Firewall
**Di komputer, buka CMD sebagai Administrator:**
```cmd
netsh advfirewall firewall add rule name="Spring Boot 8080" dir=in action=allow protocol=TCP localport=8080
```

Ini membuka port 8080 di Firewall Windows.

### ✅ Step 4: Fix Kotlin Daemon (Optional)
**Di Android Studio, buka Terminal:**
```bash
cd mobile-app
gradlew --stop
```

Lalu **File → Invalidate Caches → Just Restart**

### ✅ Step 5: Rebuild & Test Lagi
- Clean Project
- Uninstall app dari HP
- Run ulang dari Android Studio
- Coba register

---

## Quick Test Command:

**Di CMD komputer:**
```cmd
curl http://192.168.1.6:8080/api/courses/public
```

Harusnya return JSON courses kalau backend OK.

---

**PALING PENTING: CEK STEP 2 DULU!**
Buka browser di HP → `http://192.168.1.6:8080/swagger-ui.html`
