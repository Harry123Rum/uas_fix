package ac.id.stis.learninghub.controller;

import ac.id.stis.learninghub.dto.*;
import ac.id.stis.learninghub.service.CourseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;

    @GetMapping("/public/all")
    public ResponseEntity<ApiResponse<List<CourseResponse>>> getAllCourses() {
        List<CourseResponse> courses = courseService.getAllActiveCourses();
        return ResponseEntity.ok(ApiResponse.success("Berhasil mengambil data mata kuliah", courses));
    }

    @GetMapping("/public/popular")
    public ResponseEntity<ApiResponse<List<CourseResponse>>> getPopularCourses() {
        List<CourseResponse> courses = courseService.getPopularCourses();
        return ResponseEntity.ok(ApiResponse.success("Berhasil mengambil mata kuliah populer", courses));
    }

    @GetMapping("/public/{id}")
    public ResponseEntity<ApiResponse<CourseResponse>> getCourseDetail(@PathVariable Long id) {
        try {
            CourseResponse course = courseService.getCourseDetail(id);
            return ResponseEntity.ok(ApiResponse.success("Berhasil mengambil detail mata kuliah", course));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/{id}/sessions")
    public ResponseEntity<ApiResponse<List<CourseSessionResponse>>> getCourseSessions(
            @PathVariable Long id,
            Authentication authentication) {
        String username = authentication != null ? authentication.getName() : null;
        List<CourseSessionResponse> sessions = courseService.getCourseSessions(id, username);
        return ResponseEntity.ok(ApiResponse.success("Berhasil mengambil jadwal pertemuan", sessions));
    }

    @GetMapping("/tutor/my-courses")
    @PreAuthorize("hasRole('TUTOR')")
    public ResponseEntity<ApiResponse<List<CourseResponse>>> getMyCourses(Authentication authentication) {
        List<CourseResponse> courses = courseService.getCoursesByTutor(authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("Berhasil mengambil mata kuliah yang diampu", courses));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CourseResponse>> createCourse(@Valid @RequestBody CreateCourseRequest request) {
        try {
            CourseResponse course = courseService.createCourse(request);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Mata kuliah berhasil dibuat", course));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CourseResponse>> updateCourse(
            @PathVariable Long id,
            @Valid @RequestBody UpdateCourseRequest request) {
        try {
            CourseResponse course = courseService.updateCourse(id, request);
            return ResponseEntity.ok(ApiResponse.success("Mata kuliah berhasil diupdate", course));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteCourse(@PathVariable Long id) {
        try {
            courseService.deleteCourse(id);
            return ResponseEntity.ok(ApiResponse.success("Mata kuliah berhasil diarsipkan", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/{id}/sessions")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CourseSessionResponse>> addSession(
            @PathVariable Long id,
            @Valid @RequestBody CreateSessionRequest request) {
        try {
            CourseSessionResponse session = courseService.addSession(id, request);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Jadwal pertemuan berhasil ditambahkan", session));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
}