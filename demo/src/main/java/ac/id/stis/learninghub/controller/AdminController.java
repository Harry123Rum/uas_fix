package ac.id.stis.learninghub.controller;

import ac.id.stis.learninghub.dto.*;
import ac.id.stis.learninghub.entity.User;
import ac.id.stis.learninghub.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Admin controller for user management and tutor approval
 * Course management is in AdminCourseController
 */
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final UserRepository userRepository;

    @GetMapping("/tutors/pending")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getPendingTutors() {
        List<User> pendingTutors = userRepository.findByRoleAndTutorStatus(
                User.Role.TUTOR,
                User.TutorStatus.PENDING
        );

        List<UserResponse> response = pendingTutors.stream()
                .map(this::mapToUserResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(ApiResponse.success("Berhasil mengambil daftar tutor pending", response));
    }

    @PutMapping("/tutors/{id}/approve")
    @Transactional
    public ResponseEntity<ApiResponse<UserResponse>> approveTutor(@PathVariable Long id) {
        try {
            User tutor = userRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Tutor tidak ditemukan"));

            if (tutor.getRole() != User.Role.TUTOR) {
                throw new RuntimeException("User bukan tutor");
            }

            tutor.setTutorStatus(User.TutorStatus.APPROVED);
            User updatedTutor = userRepository.save(tutor);

            return ResponseEntity.ok(ApiResponse.success(
                    "Tutor berhasil disetujui",
                    mapToUserResponse(updatedTutor)
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/tutors/{id}/reject")
    @Transactional
    public ResponseEntity<ApiResponse<UserResponse>> rejectTutor(@PathVariable Long id) {
        try {
            User tutor = userRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Tutor tidak ditemukan"));

            if (tutor.getRole() != User.Role.TUTOR) {
                throw new RuntimeException("User bukan tutor");
            }

            tutor.setTutorStatus(User.TutorStatus.REJECTED);
            User updatedTutor = userRepository.save(tutor);

            return ResponseEntity.ok(ApiResponse.success(
                    "Tutor ditolak",
                    mapToUserResponse(updatedTutor)
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers() {
        List<User> users = userRepository.findAll();
        List<UserResponse> response = users.stream()
                .map(this::mapToUserResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(ApiResponse.success("Berhasil mengambil semua user", response));
    }

    private UserResponse mapToUserResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setFullName(user.getFullName());
        response.setPhoneNumber(user.getPhoneNumber());
        response.setRole(user.getRole().name());
        response.setStatus(user.getStatus().name());
        response.setNim(user.getNim());
        response.setExpertise(user.getExpertise());
        response.setTutorStatus(user.getTutorStatus() != null ? user.getTutorStatus().name() : null);
        return response;
    }
}