package ac.id.stis.learninghub.controller;

import ac.id.stis.learninghub.dto.*;
import ac.id.stis.learninghub.service.CourseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminCourseController {

    private final CourseService courseService;

    @GetMapping("/courses")
    public ResponseEntity<ApiResponse<List<CourseResponse>>> getAllCoursesAdmin() {
        List<CourseResponse> courses = courseService.getAllCoursesForAdmin();
        return ResponseEntity.ok(ApiResponse.success("Berhasil mengambil semua kelas", courses));
    }

    @GetMapping("/courses/{id}")
    public ResponseEntity<ApiResponse<CourseResponse>> getCourseDetailAdmin(@PathVariable Long id) {
        try {
            CourseResponse course = courseService.getCourseDetail(id);
            return ResponseEntity.ok(ApiResponse.success("Berhasil mengambil detail kelas", course));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/courses")
    public ResponseEntity<ApiResponse<CourseResponse>> createCourse(@Valid @RequestBody CreateCourseRequest request) {
        try {
            CourseResponse course = courseService.createCourse(request);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Kelas berhasil dibuat", course));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/courses/{id}")
    public ResponseEntity<ApiResponse<CourseResponse>> updateCourse(
            @PathVariable Long id,
            @Valid @RequestBody UpdateCourseRequest request) {
        try {
            CourseResponse course = courseService.updateCourse(id, request);
            return ResponseEntity.ok(ApiResponse.success("Kelas berhasil diperbarui", course));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @DeleteMapping("/courses/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCourse(@PathVariable Long id) {
        try {
            courseService.deleteCourse(id);
            return ResponseEntity.ok(ApiResponse.success("Kelas berhasil dihapus", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/courses/{courseId}/sessions")
    public ResponseEntity<ApiResponse<List<CourseSessionResponse>>> getCourseSessionsAdmin(@PathVariable Long courseId) {
        List<CourseSessionResponse> sessions = courseService.getCourseSessions(courseId, null);
        return ResponseEntity.ok(ApiResponse.success("Berhasil mengambil daftar sesi", sessions));
    }

    @PostMapping("/courses/{courseId}/sessions")
    public ResponseEntity<ApiResponse<CourseSessionResponse>> createSession(
            @PathVariable Long courseId,
            @Valid @RequestBody CreateSessionRequest request) {
        try {
            CourseSessionResponse session = courseService.addSession(courseId, request);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Sesi berhasil dibuat", session));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/sessions/{sessionId}")
    public ResponseEntity<ApiResponse<CourseSessionResponse>> updateSession(
            @PathVariable Long sessionId,
            @Valid @RequestBody UpdateSessionRequest request) {
        try {
            CourseSessionResponse session = courseService.updateSession(sessionId, request);
            return ResponseEntity.ok(ApiResponse.success("Sesi berhasil diperbarui (materi/rekaman uploaded)", session));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @DeleteMapping("/sessions/{sessionId}")
    public ResponseEntity<ApiResponse<Void>> deleteSession(@PathVariable Long sessionId) {
        try {
            courseService.deleteSession(sessionId);
            return ResponseEntity.ok(ApiResponse.success("Sesi berhasil dihapus", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
}
