package ac.id.stis.learninghub.service;

import ac.id.stis.learninghub.dto.*;
import ac.id.stis.learninghub.entity.*;
import ac.id.stis.learninghub.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final CourseSessionRepository sessionRepository;
    private final EnrollmentRepository enrollmentRepository;

    @Transactional
    public ReviewResponse createReview(String username, CreateReviewRequest request) {
        User student = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User tidak ditemukan"));

        CourseSession session = sessionRepository.findById(request.getSessionId())
                .orElseThrow(() -> new RuntimeException("Sesi tidak ditemukan"));

        boolean isEnrolled = enrollmentRepository.existsByStudentIdAndCourseId(
                student.getId(),
                session.getCourse().getId()
        );
        if (!isEnrolled) {
            throw new RuntimeException("Anda tidak terdaftar di kelas ini");
        }

        if (session.getScheduledDate().isAfter(LocalDateTime.now())) {
            throw new RuntimeException("Sesi belum berlangsung");
        }

        if (reviewRepository.existsByStudentIdAndSessionId(student.getId(), session.getId())) {
            throw new RuntimeException("Anda sudah memberikan ulasan untuk sesi ini");
        }

        Review review = new Review();
        review.setStudent(student);
        review.setSession(session);
        review.setRating(request.getRating());
        review.setComment(request.getComment());
        review.setStatus(Review.ReviewStatus.PUBLISHED);

        Review savedReview = reviewRepository.save(review);
        return mapToReviewResponse(savedReview);
    }

    public List<ReviewResponse> getReviewsByCourse(Long courseId) {
        return reviewRepository.findBySessionCourseId(courseId)
                .stream()
                .filter(review -> review.getStatus() == Review.ReviewStatus.PUBLISHED)
                .map(this::mapToReviewResponse)
                .collect(Collectors.toList());
    }

    public List<ReviewResponse> getReviewsBySession(Long sessionId) {
        return reviewRepository.findBySessionId(sessionId)
                .stream()
                .filter(review -> review.getStatus() == Review.ReviewStatus.PUBLISHED)
                .map(this::mapToReviewResponse)
                .collect(Collectors.toList());
    }
    
    public List<ReviewResponse> getMyReviews(String username) {
        User student = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User tidak ditemukan"));
        
        return reviewRepository.findByStudentId(student.getId())
                .stream()
                .map(this::mapToReviewResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public void hideReview(Long reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Review tidak ditemukan"));

        review.setStatus(Review.ReviewStatus.HIDDEN);
        reviewRepository.save(review);
    }

    @Transactional
    public void deleteReview(Long reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Review tidak ditemukan"));

        review.setStatus(Review.ReviewStatus.DELETED);
        reviewRepository.save(review);
    }

    private ReviewResponse mapToReviewResponse(Review review) {
        ReviewResponse response = new ReviewResponse();
        response.setId(review.getId());
        response.setSessionId(review.getSession().getId()); // Include session ID
        response.setStudentName(review.getStudent().getFullName());
        response.setSessionNumber(review.getSession().getSessionNumber());
        response.setSessionTopic(review.getSession().getTopic());
        response.setRating(review.getRating());
        response.setComment(review.getComment());
        response.setStatus(review.getStatus().name());
        response.setCreatedAt(review.getCreatedAt());
        return response;
    }
}