# Backend Admin Endpoints - HARUS DITAMBAHKAN

## ⚠️ PENTING: Endpoint ini belum ada di backend!

Aplikasi Android sudah siap, tapi backend belum punya endpoint untuk admin kelola kelas & materi.

---

## 1️⃣ AdminCourseController.java

Buat file: `src/main/java/ac/id/polstat/stis/controller/AdminCourseController.java`

```java
package ac.id.polstat.stis.controller;

import ac.id.polstat.stis.dto.ApiResponse;
import ac.id.polstat.stis.dto.CourseDTO;
import ac.id.polstat.stis.dto.CreateCourseRequest;
import ac.id.polstat.stis.dto.UpdateCourseRequest;
import ac.id.polstat.stis.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/courses")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminCourseController {
    
    private final CourseService courseService;
    
    @GetMapping
    public ResponseEntity<ApiResponse<List<CourseDTO>>> getAllCourses() {
        List<CourseDTO> courses = courseService.getAllCoursesForAdmin();
        return ResponseEntity.ok(ApiResponse.success(courses, "Berhasil mengambil data kelas"));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CourseDTO>> getCourseDetail(@PathVariable Long id) {
        CourseDTO course = courseService.getCourseById(id);
        return ResponseEntity.ok(ApiResponse.success(course, "Berhasil mengambil detail kelas"));
    }
    
    @PostMapping
    public ResponseEntity<ApiResponse<CourseDTO>> createCourse(@RequestBody CreateCourseRequest request) {
        CourseDTO course = courseService.createCourse(request);
        return ResponseEntity.ok(ApiResponse.success(course, "Kelas berhasil dibuat"));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CourseDTO>> updateCourse(
            @PathVariable Long id,
            @RequestBody UpdateCourseRequest request) {
        CourseDTO course = courseService.updateCourse(id, request);
        return ResponseEntity.ok(ApiResponse.success(course, "Kelas berhasil diperbarui"));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCourse(@PathVariable Long id) {
        courseService.deleteCourse(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Kelas berhasil dihapus"));
    }
}
```

---

## 2️⃣ AdminSessionController.java

Buat file: `src/main/java/ac/id/polstat/stis/controller/AdminSessionController.java`

```java
package ac.id.polstat.stis.controller;

import ac.id.polstat.stis.dto.ApiResponse;
import ac.id.polstat.stis.dto.CourseSessionDTO;
import ac.id.polstat.stis.dto.CreateSessionRequest;
import ac.id.polstat.stis.dto.UpdateSessionRequest;
import ac.id.polstat.stis.service.CourseSessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminSessionController {
    
    private final CourseSessionService sessionService;
    
    @GetMapping("/courses/{courseId}/sessions")
    public ResponseEntity<ApiResponse<List<CourseSessionDTO>>> getCourseSessions(@PathVariable Long courseId) {
        List<CourseSessionDTO> sessions = sessionService.getSessionsByCourseId(courseId);
        return ResponseEntity.ok(ApiResponse.success(sessions, "Berhasil mengambil data sesi"));
    }
    
    @PostMapping("/courses/{courseId}/sessions")
    public ResponseEntity<ApiResponse<CourseSessionDTO>> createSession(
            @PathVariable Long courseId,
            @RequestBody CreateSessionRequest request) {
        CourseSessionDTO session = sessionService.createSession(courseId, request);
        return ResponseEntity.ok(ApiResponse.success(session, "Sesi berhasil dibuat"));
    }
    
    @PutMapping("/sessions/{sessionId}")
    public ResponseEntity<ApiResponse<CourseSessionDTO>> updateSession(
            @PathVariable Long sessionId,
            @RequestBody UpdateSessionRequest request) {
        CourseSessionDTO session = sessionService.updateSession(sessionId, request);
        return ResponseEntity.ok(ApiResponse.success(session, "Sesi berhasil diperbarui"));
    }
    
    @DeleteMapping("/sessions/{sessionId}")
    public ResponseEntity<ApiResponse<Void>> deleteSession(@PathVariable Long sessionId) {
        sessionService.deleteSession(sessionId);
        return ResponseEntity.ok(ApiResponse.success(null, "Sesi berhasil dihapus"));
    }
}
```

---

## 3️⃣ DTO Request Classes

### CreateCourseRequest.java
```java
package ac.id.polstat.stis.dto;

import lombok.Data;

@Data
public class CreateCourseRequest {
    private String name;
    private String description;
    private Double price;
    private String semester;
    private Integer maxStudents;
    private Long tutorId;
}
```

### UpdateCourseRequest.java
```java
package ac.id.polstat.stis.dto;

import lombok.Data;

@Data
public class UpdateCourseRequest {
    private String name;
    private String description;
    private Double price;
    private String semester;
    private Integer maxStudents;
    private Long tutorId;
    private String status; // ACTIVE, ARCHIVED
}
```

### CreateSessionRequest.java
```java
package ac.id.polstat.stis.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CreateSessionRequest {
    private Integer sessionNumber;
    private String topic;
    private LocalDateTime scheduledDate;
    private String materialLink;
    private String recordingLink;
}
```

### UpdateSessionRequest.java ⭐ PALING PENTING
```java
package ac.id.polstat.stis.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UpdateSessionRequest {
    private String topic;
    private LocalDateTime scheduledDate;
    private String materialLink;      // ⭐ LINK GOOGLE DRIVE
    private String recordingLink;     // ⭐ LINK ZOOM/YOUTUBE
}
```

---

## 4️⃣ Service Methods (tambahkan di CourseService & CourseSessionService)

### Di CourseService.java
```java
public List<CourseDTO> getAllCoursesForAdmin() {
    return courseRepository.findAll().stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
}

public CourseDTO createCourse(CreateCourseRequest request) {
    Course course = new Course();
    course.setName(request.getName());
    course.setDescription(request.getDescription());
    course.setPrice(request.getPrice());
    course.setSemester(request.getSemester());
    course.setMaxStudents(request.getMaxStudents());
    course.setStatus(CourseStatus.ACTIVE);
    
    User tutor = userRepository.findById(request.getTutorId())
            .orElseThrow(() -> new RuntimeException("Tutor tidak ditemukan"));
    course.setTutor(tutor);
    
    course = courseRepository.save(course);
    return convertToDTO(course);
}

public CourseDTO updateCourse(Long id, UpdateCourseRequest request) {
    Course course = courseRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Kelas tidak ditemukan"));
    
    if (request.getName() != null) course.setName(request.getName());
    if (request.getDescription() != null) course.setDescription(request.getDescription());
    if (request.getPrice() != null) course.setPrice(request.getPrice());
    if (request.getSemester() != null) course.setSemester(request.getSemester());
    if (request.getMaxStudents() != null) course.setMaxStudents(request.getMaxStudents());
    if (request.getStatus() != null) course.setStatus(CourseStatus.valueOf(request.getStatus()));
    if (request.getTutorId() != null) {
        User tutor = userRepository.findById(request.getTutorId())
                .orElseThrow(() -> new RuntimeException("Tutor tidak ditemukan"));
        course.setTutor(tutor);
    }
    
    course = courseRepository.save(course);
    return convertToDTO(course);
}

public void deleteCourse(Long id) {
    Course course = courseRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Kelas tidak ditemukan"));
    course.setStatus(CourseStatus.ARCHIVED);
    courseRepository.save(course);
}
```

### Di CourseSessionService.java ⭐ YANG PALING PENTING
```java
public CourseSessionDTO updateSession(Long sessionId, UpdateSessionRequest request) {
    CourseSession session = sessionRepository.findById(sessionId)
            .orElseThrow(() -> new RuntimeException("Sesi tidak ditemukan"));
    
    if (request.getTopic() != null) {
        session.setTopic(request.getTopic());
    }
    if (request.getScheduledDate() != null) {
        session.setScheduledDate(request.getScheduledDate());
    }
    
    // ⭐⭐⭐ INI YANG PALING PENTING - UPLOAD LINK MATERI & REKAMAN
    if (request.getMaterialLink() != null) {
        session.setMaterialLink(request.getMaterialLink());
    }
    if (request.getRecordingLink() != null) {
        session.setRecordingLink(request.getRecordingLink());
    }
    
    session = sessionRepository.save(session);
    return convertToDTO(session);
}

public void deleteSession(Long sessionId) {
    sessionRepository.deleteById(sessionId);
}
```

---

## 5️⃣ Cara Test

### Test dengan Postman:

1. **Login sebagai Admin**
```
POST http://localhost:8080/api/auth/login
{
  "username": "admin",
  "password": "admin123"
}
```

2. **Get All Courses (Admin)**
```
GET http://localhost:8080/api/admin/courses
Authorization: Bearer <token>
```

3. **Get Sessions**
```
GET http://localhost:8080/api/admin/courses/1/sessions
Authorization: Bearer <token>
```

4. **Update Session (Upload Link) ⭐**
```
PUT http://localhost:8080/api/admin/sessions/1
Authorization: Bearer <token>
{
  "topic": "Limit dan Kontinuitas",
  "scheduledDate": "2025-10-01T14:00:00",
  "materialLink": "https://drive.google.com/file/d/xxxxx",
  "recordingLink": "https://zoom.us/rec/xxxxx"
}
```

---

## 6️⃣ Setelah Backend Siap

Di `CourseManagementActivity.kt`, uncomment line ini:
```kotlin
// TODO: ENABLE THIS AFTER BACKEND READY
loadCourses()  // ← Uncomment ini
```

---

## 📝 Checklist Backend

- [ ] Buat AdminCourseController.java
- [ ] Buat AdminSessionController.java
- [ ] Tambah DTO classes (CreateCourseRequest, UpdateCourseRequest, CreateSessionRequest, UpdateSessionRequest)
- [ ] Implementasi service methods di CourseService & CourseSessionService
- [ ] Test endpoint dengan Postman
- [ ] Pastikan @PreAuthorize("hasRole('ADMIN')") bekerja
- [ ] Uncomment loadCourses() di Android app

---

**Setelah semua endpoint backend siap, aplikasi Android akan langsung bisa digunakan!**
