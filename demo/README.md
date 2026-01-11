# STIS Learning Hub - Backend API

**Nama:** Harry Pentaleon Rumahorbo  
**NIM:** 222313112  
**Kelas:** 3SI2  
**Mata Kuliah:** Pemrograman Web Service  
**Dosen:** Ibnu Santoso, S.S.T., M.T.

---

## 📋 Deskripsi Project

Platform web service untuk sistem bimbingan belajar mata kuliah di Polstat-STIS. Menyediakan fitur manajemen pengguna, pendaftaran kelas, pembayaran, dan sistem review untuk setiap pertemuan.

---

## 🛠️ Tech Stack

- **Language:** Java 17
- **Framework:** Spring Boot 3.2.0
- **Database:** MySQL 8.0
- **Security:** Spring Security + JWT
- **Build Tool:** Maven
- **Documentation:** Swagger/OpenAPI

---

## ✅ Fitur Utama

### 1. Manajemen Pengguna (Sesuai Soal UTS)
- Register
- Login
- Get Profile
- Update Profile
- Change Password
- Delete Account

### 2. Bisnis Proses Utama
- Katalog Mata Kuliah
- Pendaftaran Kelas (Enrollment)
- Upload Bukti Pembayaran
- Verifikasi Pembayaran (Admin)
- Sistem Review per Pertemuan
- Approval Tutor (Admin)
- Manajemen Mata Kuliah (Admin)

### 3. Role-Based Access
- **Mahasiswa:** Enroll, upload payment, review
- **Tutor:** View courses, view reviews
- **Admin:** Manage all resources

---

## 🚀 Cara Menjalankan Project

### Prerequisites
- Java 17 atau lebih baru
- MySQL Server 8.0+
- Maven (bundled dengan IntelliJ)
- Postman (untuk testing API)

### 1. Setup Database

Buka MySQL dan jalankan:

```sql
CREATE DATABASE stis_learning_hub;
```

### 2. Konfigurasi Database

Edit file `src/main/resources/application.properties`:

```properties
spring.datasource.username=root
spring.datasource.password=
```

### 3. Insert Data Awal

Jalankan script SQL yang tersedia di folder `database/data-awal.sql` untuk membuat user admin dan data sample.

**Login Credentials:**
- **Admin:** username: `admin`, password: `admin`
- **Mahasiswa:** username: `budi_mhs`, password: `mahasiswa123`
- **Tutor:** username: `tutor_andi`, password: `tutor123`

### 4. Run Application

**Via IntelliJ:**
```
Klik Run pada LearningHubApplication.java
```

**Via Command Line:**
```bash
mvn spring-boot:run
```

Application akan running di: `http://localhost:8080`

---

## 📚 Dokumentasi API

### Swagger UI
Akses dokumentasi interaktif di:
```
http://localhost:8080/swagger-ui.html
```

### Endpoint Summary

**Authentication (Public):**
- `POST /api/auth/register` - Registrasi user
- `POST /api/auth/login` - Login

**User Management (Authenticated):**
- `GET /api/auth/profile` - Get profile
- `PUT /api/auth/profile` - Update profile
- `PUT /api/auth/change-password` - Change password
- `DELETE /api/auth/account` - Delete account

**Courses (Public):**
- `GET /api/courses/public/all` - Get all courses
- `GET /api/courses/public/{id}` - Get course detail
- `GET /api/courses/public/{id}/sessions` - Get course sessions

**Admin Endpoints:**
- `GET /api/admin/tutors/pending` - Get pending tutors
- `PUT /api/admin/tutors/{id}/approve` - Approve tutor
- `POST /api/courses` - Create course
- `PUT /api/enrollments/{id}/verify` - Verify payment

**Mahasiswa Endpoints:**
- `POST /api/enrollments` - Enroll course
- `PUT /api/enrollments/{id}/payment` - Upload payment proof
- `POST /api/reviews` - Create review

Lihat dokumentasi lengkap di Swagger UI.

---

## 🧪 Testing

### Menggunakan Postman

1. Import collection dari `postman/STIS-Learning-Hub.postman_collection.json`
2. Set base URL: `http://localhost:8080/api`
3. Test flow:
    - Login → Get token
    - Set token di header `Authorization: Bearer <token>`
    - Test endpoints sesuai role

### Testing Scenario

**Flow Mahasiswa:**
1. Register → Login
2. Browse courses
3. Enroll course
4. Upload payment proof
5. (Wait admin verification)
6. Create review after session

**Flow Admin:**
1. Login as admin
2. Approve pending tutors
3. Create course & sessions
4. Verify student payments

---

## 📁 Struktur Project

```
src/main/java/ac/id/stis/learninghub/
├── config/          # Security & Swagger config
├── controller/      # REST API endpoints
├── dto/             # Request/Response objects
├── entity/          # JPA entities
├── repository/      # Data access layer
├── security/        # JWT utilities
└── service/         # Business logic
```

---

## 🔐 Security

- **Authentication:** JWT Token-based
- **Authorization:** Role-based (ADMIN, TUTOR, MAHASISWA)
- **Password Encryption:** BCrypt
- **Token Expiration:** 24 hours

---

## 📊 Database Schema

Tables:
- `users` - User data dengan role
- `courses` - Mata kuliah
- `course_sessions` - Jadwal pertemuan
- `enrollments` - Pendaftaran & pembayaran
- `reviews` - Rating & feedback

Schema auto-generated oleh Hibernate (`ddl-auto=update`)

---

## 🐛 Troubleshooting

### Error: "Access denied for user"
**Solusi:** Cek username & password MySQL di `application.properties`

### Error: "Port 8080 already in use"
**Solusi:** Ganti port di `application.properties`: `server.port=8081`

### Error: "Table doesn't exist"
**Solusi:** Pastikan `spring.jpa.hibernate.ddl-auto=update`

---

## 📝 Catatan UTS

Project ini dibuat untuk memenuhi UTS Pemrograman Web Service dengan ketentuan:
1. Layanan web berhubungan dengan proses bisnis STIS
2. Manajemen pengguna lengkap (register, login, profile, edit, change password, delete)
3. Bisnis proses sesuai topik (enrollment, payment, review)
4. Token-based authentication (JWT)
5. Dibuat dengan Java & Spring Boot
6. Terdapat dokumentasi (README + Swagger)

---

## 👨‍💻 Author

**Harry Pentaleon Rumahorbo**  
NIM: 222313112  
Politeknik Statistika STIS  
Email: 222313112@student.stis.ac.id

---

**© 2025 STIS Learning Hub - UTS Pemrograman Web Service**