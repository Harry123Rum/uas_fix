package ac.id.stis.learninghub.controller;

import ac.id.stis.learninghub.dto.*;
import ac.id.stis.learninghub.service.EnrollmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/enrollments")
@RequiredArgsConstructor
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    @PostMapping
    @PreAuthorize("hasRole('MAHASISWA')")
    public ResponseEntity<ApiResponse<EnrollmentResponse>> enrollCourse(
            Authentication authentication,
            @Valid @RequestBody EnrollmentRequest request) {
        try {
            EnrollmentResponse enrollment = enrollmentService.enrollCourse(authentication.getName(), request);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Pendaftaran berhasil dibuat", enrollment));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/{id}/payment")
    @PreAuthorize("hasRole('MAHASISWA')")
    public ResponseEntity<ApiResponse<EnrollmentResponse>> uploadPaymentProof(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestBody UploadPaymentRequest request) {
        try {
            EnrollmentResponse enrollment = enrollmentService.uploadPaymentProof(
                    authentication.getName(), id, request
            );
            return ResponseEntity.ok(ApiResponse.success("Bukti pembayaran berhasil di-upload", enrollment));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('MAHASISWA')")
    public ResponseEntity<ApiResponse<List<EnrollmentResponse>>> getMyEnrollments(Authentication authentication) {
        List<EnrollmentResponse> enrollments = enrollmentService.getMyEnrollments(authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("Berhasil mengambil data pendaftaran", enrollments));
    }

    @GetMapping("/check/{courseId}")
    @PreAuthorize("hasRole('MAHASISWA')")
    public ResponseEntity<ApiResponse<Boolean>> checkEnrollment(
            Authentication authentication,
            @PathVariable Long courseId) {
        boolean isEnrolled = enrollmentService.isUserEnrolled(authentication.getName(), courseId);
        return ResponseEntity.ok(ApiResponse.success("Status pendaftaran", isEnrolled));
    }

    @GetMapping("/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<EnrollmentResponse>>> getPendingPayments() {
        List<EnrollmentResponse> enrollments = enrollmentService.getPendingPayments();
        return ResponseEntity.ok(ApiResponse.success("Berhasil mengambil pembayaran pending", enrollments));
    }

    @PutMapping("/{id}/verify")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<EnrollmentResponse>> verifyPayment(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestBody VerifyPaymentRequest request) {
        try {
            EnrollmentResponse enrollment = enrollmentService.verifyPayment(
                    authentication.getName(), id, request
            );
            return ResponseEntity.ok(ApiResponse.success("Pembayaran berhasil diverifikasi", enrollment));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
}