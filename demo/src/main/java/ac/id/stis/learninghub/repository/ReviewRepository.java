package ac.id.stis.learninghub.repository;

import ac.id.stis.learninghub.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findBySessionId(Long sessionId);
    List<Review> findBySessionCourseId(Long courseId);
    List<Review> findByStudentId(Long studentId); // Get all reviews by student
    Optional<Review> findByStudentIdAndSessionId(Long studentId, Long sessionId);
    boolean existsByStudentIdAndSessionId(Long studentId, Long sessionId);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.session.course.id = ?1 AND r.status = 'PUBLISHED'")
    Double getAverageRatingByCourseId(Long courseId);
    
    void deleteBySessionCourseId(Long courseId);
}