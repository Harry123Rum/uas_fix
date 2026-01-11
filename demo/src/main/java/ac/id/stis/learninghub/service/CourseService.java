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
public class CourseService {

    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final CourseSessionRepository sessionRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final ReviewRepository reviewRepository;

    public List<CourseResponse> getAllActiveCourses() {
        return courseRepository.findByStatus(Course.CourseStatus.ACTIVE)
                .stream()
                .map(this::mapToCourseResponse)
                .collect(Collectors.toList());
    }

    public List<CourseResponse> getAllCoursesForAdmin() {
        return courseRepository.findAll()
                .stream()
                .map(this::mapToCourseResponse)
                .collect(Collectors.toList());
    }

    public List<CourseResponse> getPopularCourses() {
        return courseRepository.findPopularCourses()
                .stream()
                .limit(5)
                .map(this::mapToCourseResponse)
                .collect(Collectors.toList());
    }

    public CourseResponse getCourseDetail(Long courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Mata kuliah tidak ditemukan"));
        return mapToCourseResponse(course);
    }

    public List<CourseSessionResponse> getCourseSessions(Long courseId, String username) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Mata kuliah tidak ditemukan"));

        User user = null;
        if (username != null) {
            user = userRepository.findByUsername(username).orElse(null);
        }

        List<CourseSession> sessions = sessionRepository.findByCourseIdOrderBySessionNumberAsc(courseId);

        final User finalUser = user;
        return sessions.stream()
                .map(session -> mapToSessionResponse(session, finalUser))
                .collect(Collectors.toList());
    }

    @Transactional
    public CourseResponse createCourse(CreateCourseRequest request) {
        User tutor = userRepository.findById(request.getTutorId())
                .orElseThrow(() -> new RuntimeException("Tutor tidak ditemukan"));

        if (tutor.getRole() != User.Role.TUTOR || tutor.getTutorStatus() != User.TutorStatus.APPROVED) {
            throw new RuntimeException("User bukan tutor yang disetujui");
        }

        Course course = new Course();
        course.setName(request.getName());
        course.setDescription(request.getDescription());
        course.setTutor(tutor);
        course.setPrice(request.getPrice());
        course.setSemester(request.getSemester());
        course.setTotalSessions(request.getTotalSessions());
        course.setMaxStudents(request.getMaxStudents());
        course.setStatus(Course.CourseStatus.ACTIVE);

        Course savedCourse = courseRepository.save(course);
        return mapToCourseResponse(savedCourse);
    }

    @Transactional
    public CourseResponse updateCourse(Long courseId, UpdateCourseRequest request) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Mata kuliah tidak ditemukan"));

        if (request.getName() != null) course.setName(request.getName());
        if (request.getDescription() != null) course.setDescription(request.getDescription());
        if (request.getPrice() != null) course.setPrice(request.getPrice());
        if (request.getSemester() != null) course.setSemester(request.getSemester());
        if (request.getMaxStudents() != null) course.setMaxStudents(request.getMaxStudents());

        if (request.getTutorId() != null) {
            User newTutor = userRepository.findById(request.getTutorId())
                    .orElseThrow(() -> new RuntimeException("Tutor tidak ditemukan"));
            if (newTutor.getRole() != User.Role.TUTOR || newTutor.getTutorStatus() != User.TutorStatus.APPROVED) {
                throw new RuntimeException("User bukan tutor yang disetujui");
            }
            course.setTutor(newTutor);
        }

        if (request.getStatus() != null) {
            course.setStatus(Course.CourseStatus.valueOf(request.getStatus()));
        }

        Course updatedCourse = courseRepository.save(course);
        return mapToCourseResponse(updatedCourse);
    }

    @Transactional
    public void deleteCourse(Long courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Mata kuliah tidak ditemukan"));

        // Hard delete - hapus semua relasi dulu
        reviewRepository.deleteBySessionCourseId(courseId);
        sessionRepository.deleteByCourseId(courseId);
        enrollmentRepository.deleteByCourseId(courseId);
        
        // Hapus course
        courseRepository.delete(course);
    }

    @Transactional
    public CourseSessionResponse addSession(Long courseId, CreateSessionRequest request) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Mata kuliah tidak ditemukan"));

        CourseSession session = new CourseSession();
        session.setCourse(course);
        session.setSessionNumber(request.getSessionNumber());
        // Parse String to LocalDateTime (format: "YYYY-MM-DD HH:mm")
        session.setScheduledDate(LocalDateTime.parse(request.getScheduledDate().replace(" ", "T")));
        session.setTopic(request.getTopic());
        session.setMaterialLink(request.getMaterialLink());
        session.setRecordingLink(request.getRecordingLink());
        session.setStatus(CourseSession.SessionStatus.SCHEDULED);

        CourseSession savedSession = sessionRepository.save(session);
        return mapToSessionResponse(savedSession, null);
    }

    @Transactional
    public CourseSessionResponse updateSession(Long sessionId, UpdateSessionRequest request) {
        CourseSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Sesi tidak ditemukan"));

        if (request.getTopic() != null) {
            session.setTopic(request.getTopic());
        }
        if (request.getScheduledDate() != null) {
            session.setScheduledDate(LocalDateTime.parse(request.getScheduledDate().replace(" ", "T")));
        }
        if (request.getMaterialLink() != null) {
            session.setMaterialLink(request.getMaterialLink());
        }
        if (request.getRecordingLink() != null) {
            session.setRecordingLink(request.getRecordingLink());
        }

        CourseSession updatedSession = sessionRepository.save(session);
        return mapToSessionResponse(updatedSession, null);
    }

    @Transactional
    public void deleteSession(Long sessionId) {
        CourseSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Sesi tidak ditemukan"));
        sessionRepository.delete(session);
    }

    public List<CourseResponse> getCoursesByTutor(String username) {
        User tutor = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User tidak ditemukan"));

        return courseRepository.findByTutorId(tutor.getId())
                .stream()
                .filter(course -> course.getStatus() == Course.CourseStatus.ACTIVE)
                .map(this::mapToCourseResponse)
                .collect(Collectors.toList());
    }

    private CourseResponse mapToCourseResponse(Course course) {
        CourseResponse response = new CourseResponse();
        response.setId(course.getId());
        response.setName(course.getName());
        response.setDescription(course.getDescription());

        if (course.getTutor() != null) {
            TutorBasicInfo tutorInfo = new TutorBasicInfo();
            tutorInfo.setId(course.getTutor().getId());
            tutorInfo.setFullName(course.getTutor().getFullName());
            tutorInfo.setExpertise(course.getTutor().getExpertise());
            response.setTutor(tutorInfo);
        }

        response.setPrice(course.getPrice());
        response.setSemester(course.getSemester());
        response.setStatus(course.getStatus().name());
        response.setTotalSessions(course.getTotalSessions());
        response.setEnrolledStudents(course.getEnrolledStudents());
        response.setMaxStudents(course.getMaxStudents());
        response.setCreatedAt(course.getCreatedAt());

        Double avgRating = reviewRepository.getAverageRatingByCourseId(course.getId());
        response.setAverageRating(avgRating);

        return response;
    }

    private CourseSessionResponse mapToSessionResponse(CourseSession session, User user) {
        CourseSessionResponse response = new CourseSessionResponse();
        response.setId(session.getId());
        response.setSessionNumber(session.getSessionNumber());
        response.setScheduledDate(session.getScheduledDate());
        response.setTopic(session.getTopic());
        response.setMaterialLink(session.getMaterialLink());
        response.setRecordingLink(session.getRecordingLink());
        response.setStatus(session.getStatus().name());

        boolean canReview = false;
        if (user != null && session.getScheduledDate().isBefore(LocalDateTime.now())) {
            canReview = !reviewRepository.existsByStudentIdAndSessionId(user.getId(), session.getId());
        }
        response.setCanReview(canReview);

        return response;
    }
}