package ac.id.stis.learninghub.repository;

import ac.id.stis.learninghub.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CourseSessionRepository extends JpaRepository<CourseSession, Long> {
    List<CourseSession> findByCourseIdOrderBySessionNumberAsc(Long courseId);
    Optional<CourseSession> findByCourseIdAndSessionNumber(Long courseId, Integer sessionNumber);
    void deleteByCourseId(Long courseId);
}