package ac.id.stis.learninghub.controller;

import ac.id.stis.learninghub.dto.*;
import ac.id.stis.learninghub.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    @PreAuthorize("hasRole('MAHASISWA')")
    public ResponseEntity<ApiResponse<ReviewResponse>> createReview(
            Authentication authentication,
            @Valid @RequestBody CreateReviewRequest request) {
        try {
            ReviewResponse review = reviewService.createReview(authentication.getName(), request);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Ulasan berhasil dibuat", review));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/course/{courseId}")
    public ResponseEntity<ApiResponse<List<ReviewResponse>>> getReviewsByCourse(@PathVariable Long courseId) {
        List<ReviewResponse> reviews = reviewService.getReviewsByCourse(courseId);
        return ResponseEntity.ok(ApiResponse.success("Berhasil mengambil ulasan mata kuliah", reviews));
    }

    @GetMapping("/session/{sessionId}")
    public ResponseEntity<ApiResponse<List<ReviewResponse>>> getReviewsBySession(@PathVariable Long sessionId) {
        List<ReviewResponse> reviews = reviewService.getReviewsBySession(sessionId);
        return ResponseEntity.ok(ApiResponse.success("Berhasil mengambil ulasan pertemuan", reviews));
    }
    
    @GetMapping("/my-reviews")
    @PreAuthorize("hasRole('MAHASISWA')")
    public ResponseEntity<ApiResponse<List<ReviewResponse>>> getMyReviews(Authentication authentication) {
        List<ReviewResponse> reviews = reviewService.getMyReviews(authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("Berhasil mengambil ulasan saya", reviews));
    }

    @PutMapping("/{id}/hide")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> hideReview(@PathVariable Long id) {
        try {
            reviewService.hideReview(id);
            return ResponseEntity.ok(ApiResponse.success("Ulasan berhasil disembunyikan", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteReview(@PathVariable Long id) {
        try {
            reviewService.deleteReview(id);
            return ResponseEntity.ok(ApiResponse.success("Ulasan berhasil dihapus", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
}