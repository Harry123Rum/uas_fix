package ac.id.stis.learninghub.repository;

import ac.id.stis.learninghub.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {
    List<Course> findByStatus(Course.CourseStatus status);
    List<Course> findByTutorId(Long tutorId);

    @Query("SELECT c FROM Course c ORDER BY c.enrolledStudents DESC")
    List<Course> findPopularCourses();
}