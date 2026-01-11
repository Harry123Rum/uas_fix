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
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;

    // Mahasiswa - Enroll to course
    @Transactional
    public EnrollmentResponse enrollCourse(String username, EnrollmentRequest request) {
        User student = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User tidak ditemukan"));

        if (student.getRole() != User.Role.MAHASISWA) {
            throw new RuntimeException("Hanya mahasiswa yang bisa mendaftar kelas");
        }

        Course course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new RuntimeException("Mata kuliah tidak ditemukan"));

        if (course.getStatus() != Course.CourseStatus.ACTIVE) {
            throw new RuntimeException("Mata kuliah tidak aktif");
        }

        if (course.getEnrolledStudents() >= course.getMaxStudents()) {
            throw new RuntimeException("Kelas sudah penuh");
        }

        // Cek sudah terdaftar atau belum
        if (enrollmentRepository.existsByStudentIdAndCourseId(student.getId(), course.getId())) {
            throw new RuntimeException("Anda sudah terdaftar di kelas ini");
        }

        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student);
        enrollment.setCourse(course);
        enrollment.setAmount(course.getPrice());
        enrollment.setPaymentStatus(Enrollment.PaymentStatus.PENDING);

        Enrollment savedEnrollment = enrollmentRepository.save(enrollment);
        return mapToEnrollmentResponse(savedEnrollment);
    }

    // Mahasiswa - Upload payment proof
    @Transactional
    public EnrollmentResponse uploadPaymentProof(String username, Long enrollmentId, UploadPaymentRequest request) {
        User student = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User tidak ditemukan"));

        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new RuntimeException("Pendaftaran tidak ditemukan"));

        if (!enrollment.getStudent().getId().equals(student.getId())) {
            throw new RuntimeException("Anda tidak memiliki akses ke pendaftaran ini");
        }

        if (enrollment.getPaymentStatus() == Enrollment.PaymentStatus.VERIFIED) {
            throw new RuntimeException("Pembayaran sudah diverifikasi");
        }

        enrollment.setPaymentProofUrl(request.getPaymentProofUrl());
        enrollment.setPaymentStatus(Enrollment.PaymentStatus.UPLOADED);

        Enrollment updatedEnrollment = enrollmentRepository.save(enrollment);
        return mapToEnrollmentResponse(updatedEnrollment);
    }

    // Mahasiswa - Get my enrollments
    public List<EnrollmentResponse> getMyEnrollments(String username) {
        User student = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User tidak ditemukan"));

        return enrollmentRepository.findByStudentId(student.getId())
                .stream()
                .map(this::mapToEnrollmentResponse)
                .collect(Collectors.toList());
    }

    // Mahasiswa - Check if user is enrolled in a course
    public boolean isUserEnrolled(String username, Long courseId) {
        User student = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User tidak ditemukan"));

        return enrollmentRepository.existsByStudentIdAndCourseId(student.getId(), courseId);
    }

    // Admin - Get pending payments
    public List<EnrollmentResponse> getPendingPayments() {
        return enrollmentRepository.findByPaymentStatus(Enrollment.PaymentStatus.UPLOADED)
                .stream()
                .map(this::mapToEnrollmentResponse)
                .collect(Collectors.toList());
    }

    // Admin - Verify payment
    @Transactional
    public EnrollmentResponse verifyPayment(String adminUsername, Long enrollmentId, VerifyPaymentRequest request) {
        User admin = userRepository.findByUsername(adminUsername)
                .orElseThrow(() -> new RuntimeException("User tidak ditemukan"));

        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new RuntimeException("Pendaftaran tidak ditemukan"));

        if (enrollment.getPaymentStatus() != Enrollment.PaymentStatus.UPLOADED) {
            throw new RuntimeException("Pembayaran belum di-upload atau sudah diverifikasi");
        }

        if ("VERIFIED".equals(request.getStatus())) {
            enrollment.setPaymentStatus(Enrollment.PaymentStatus.VERIFIED);
            enrollment.setVerifiedAt(LocalDateTime.now());
            enrollment.setVerifiedBy(admin);

            // Increment enrolled students count
            Course course = enrollment.getCourse();
            course.setEnrolledStudents(course.getEnrolledStudents() + 1);
            courseRepository.save(course);

        } else if ("REJECTED".equals(request.getStatus())) {
            enrollment.setPaymentStatus(Enrollment.PaymentStatus.REJECTED);
            enrollment.setRejectionReason(request.getRejectionReason());
        }

        Enrollment updatedEnrollment = enrollmentRepository.save(enrollment);
        return mapToEnrollmentResponse(updatedEnrollment);
    }

    private EnrollmentResponse mapToEnrollmentResponse(Enrollment enrollment) {
        EnrollmentResponse response = new EnrollmentResponse();
        response.setId(enrollment.getId());
        response.setCourseId(enrollment.getCourse().getId());
        response.setCourseName(enrollment.getCourse().getName());
        response.setTutorName(enrollment.getCourse().getTutor().getFullName());
        response.setAmount(enrollment.getAmount());
        response.setPaymentProofUrl(enrollment.getPaymentProofUrl());
        response.setPaymentStatus(enrollment.getPaymentStatus().name());
        response.setRejectionReason(enrollment.getRejectionReason());
        response.setCreatedAt(enrollment.getCreatedAt());
        response.setVerifiedAt(enrollment.getVerifiedAt());
        return response;
    }
}