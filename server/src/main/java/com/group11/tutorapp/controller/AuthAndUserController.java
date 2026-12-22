package com.group11.tutorapp.controller;

import com.group11.tutorapp.model.*;
import com.group11.tutorapp.repository.*;
import com.group11.tutorapp.security.JwtUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.nio.file.*;
import java.util.*;

@RestController
@RequestMapping("/api")
public class AuthAndUserController {
    private final UserRepository userRepo;
    private final TutorRepository tutorRepo;
    private final StudentParentRepository spRepo;
    private final TutorProfileRepository profileRepo;
    private final WalletRepository walletRepo;
    private final ComplaintRepository complaintRepo;
    private final NotificationRepository notifRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final Path uploadDir;

    public AuthAndUserController(UserRepository userRepo, TutorRepository tutorRepo,
                                 StudentParentRepository spRepo, TutorProfileRepository profileRepo,
                                 WalletRepository walletRepo, ComplaintRepository complaintRepo,
                                 NotificationRepository notifRepo, PasswordEncoder passwordEncoder,
                                 JwtUtil jwtUtil, @Value("${app.upload.dir}") String uploadDirStr) {
        this.userRepo = userRepo;
        this.tutorRepo = tutorRepo;
        this.spRepo = spRepo;
        this.profileRepo = profileRepo;
        this.walletRepo = walletRepo;
        this.complaintRepo = complaintRepo;
        this.notifRepo = notifRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.uploadDir = Paths.get(uploadDirStr).toAbsolutePath().normalize();
        try { Files.createDirectories(this.uploadDir); } catch (Exception ignored) {}
    }

    // U1: Register
    @PostMapping("/auth/register")
    @Transactional
    public Map<String, Object> register(@RequestBody Map<String, Object> body) {
        String fullName = str(body.get("fullName"));
        String email = str(body.get("email")).toLowerCase();
        String password = str(body.get("password"));
        String role = str(body.get("role"));

        if (fullName.isBlank() || email.isBlank() || password.length() < 6) {
            throw new IllegalArgumentException("Vui lòng nhập đầy đủ Họ tên, Email và Mật khẩu (tối thiểu 6 ký tự).");
        }
        if (!List.of("Student", "Parent", "Tutor").contains(role)) {
            throw new IllegalArgumentException("Vai trò đăng ký hợp lệ: Student, Parent hoặc Tutor.");
        }
        if (userRepo.existsByEmail(email)) {
            throw new IllegalStateException("Email này đã được đăng ký trước đó.");
        }

        User user = new User();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);
        user.setStatus("Active");
        userRepo.save(user);

        if ("Tutor".equals(role)) {
            Tutor t = new Tutor();
            t.setTutorId(user.getUserId());
            tutorRepo.save(t);

            TutorProfile tp = new TutorProfile();
            tp.setTutorId(user.getUserId());
            tp.setVerificationStatus("Pending");
            profileRepo.save(tp);

            Wallet w = new Wallet();
            w.setTutorId(user.getUserId());
            w.setAvailableBalance(BigDecimal.ZERO);
            w.setReservedBalance(BigDecimal.ZERO);
            walletRepo.save(w);
        } else {
            StudentParent sp = new StudentParent();
            sp.setStudentParentId(user.getUserId());
            spRepo.save(sp);
        }

        String token = jwtUtil.generateToken(user.getUserId(), user.getEmail(), user.getRole());
        return Map.of("token", token, "user", safeUser(user));
    }

    // U2: Login
    @PostMapping("/auth/login")
    public Map<String, Object> login(@RequestBody Map<String, Object> body) {
        String email = str(body.get("email")).toLowerCase();
        String password = str(body.get("password"));

        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Email hoặc mật khẩu không chính xác."));
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new IllegalArgumentException("Email hoặc mật khẩu không chính xác.");
        }
        if (!"Active".equals(user.getStatus())) {
            throw new IllegalStateException("Tài khoản hiện đang bị khóa hoặc chưa kích hoạt.");
        }

        String token = jwtUtil.generateToken(user.getUserId(), user.getEmail(), user.getRole());
        return Map.of("token", token, "user", safeUser(user));
    }

    // U4: Get & Update Personal Information
    @GetMapping("/user/profile")
    public Map<String, Object> getProfile(Authentication auth) {
        String userId = (String) auth.getPrincipal();
        User user = userRepo.findById(userId).orElseThrow();
        Map<String, Object> data = new LinkedHashMap<>(safeUser(user));
        if ("Student".equals(user.getRole()) || "Parent".equals(user.getRole())) {
            spRepo.findById(userId).ifPresent(sp -> {
                data.put("gradeLevel", sp.getGradeLevel());
                data.put("schoolName", sp.getSchoolName());
            });
        }
        return data;
    }

    @PutMapping("/user/profile")
    @Transactional
    public Map<String, Object> updateProfile(Authentication auth, @RequestBody Map<String, Object> body) {
        String userId = (String) auth.getPrincipal();
        User user = userRepo.findById(userId).orElseThrow();
        if (body.containsKey("fullName") && !str(body.get("fullName")).isBlank()) {
            user.setFullName(str(body.get("fullName")));
        }
        if (body.containsKey("phoneNumber")) user.setPhoneNumber(str(body.get("phoneNumber")));
        if (body.containsKey("location")) user.setLocation(str(body.get("location")));
        userRepo.save(user);

        if ("Student".equals(user.getRole()) || "Parent".equals(user.getRole())) {
            StudentParent sp = spRepo.findById(userId).orElseGet(() -> {
                StudentParent s = new StudentParent();
                s.setStudentParentId(userId);
                return s;
            });
            if (body.containsKey("gradeLevel")) sp.setGradeLevel(str(body.get("gradeLevel")));
            if (body.containsKey("schoolName")) sp.setSchoolName(str(body.get("schoolName")));
            spRepo.save(sp);
        }
        return getProfile(auth);
    }

    // V_ChangePassword
    @PutMapping("/user/password")
    @Transactional
    public Map<String, Object> changePassword(Authentication auth, @RequestBody Map<String, Object> body) {
        String userId = (String) auth.getPrincipal();
        User user = userRepo.findById(userId).orElseThrow();
        String oldPass = str(body.get("currentPassword"));
        String newPass = str(body.get("newPassword"));
        if (!passwordEncoder.matches(oldPass, user.getPassword())) {
            throw new IllegalArgumentException("Mật khẩu hiện tại không đúng.");
        }
        if (newPass.length() < 6) {
            throw new IllegalArgumentException("Mật khẩu mới phải có ít nhất 6 ký tự.");
        }
        user.setPassword(passwordEncoder.encode(newPass));
        userRepo.save(user);
        return Map.of("message", "Đổi mật khẩu thành công.");
    }

    // U5: Submit & Track Complaint (Regular Users: Student, Parent, Tutor)
    @GetMapping("/user/complaints")
    public List<Complaint> getMyComplaints(Authentication auth) {
        String userId = (String) auth.getPrincipal();
        return complaintRepo.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @PostMapping("/user/complaints")
    @Transactional
    public Complaint submitComplaint(Authentication auth, @RequestBody Map<String, Object> body) {
        String userId = (String) auth.getPrincipal();
        User user = userRepo.findById(userId).orElseThrow();
        if ("Administrator".equals(user.getRole())) {
            throw new SecurityException("Quản trị viên không gửi khiếu nại.");
        }
        String details = str(body.get("details"));
        if (details.isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập nội dung khiếu nại.");
        }
        Complaint c = new Complaint();
        c.setUserId(userId);
        String relReq = str(body.get("relatedRequestId"));
        c.setRelatedRequestId(relReq.isBlank() ? null : relReq);
        c.setDetails(details);
        String evidence = str(body.get("evidenceFiles"));
        c.setEvidenceFiles(evidence.isBlank() ? null : evidence);
        c.setStatus("Pending");
        complaintRepo.save(c);

        for (User admin : userRepo.findByRole("Administrator")) {
            Notification n = new Notification();
            n.setUserId(admin.getUserId());
            n.setContent("Khiếu nại mới từ " + user.getFullName() + " (" + user.getRole() + ").");
            n.setType("Complaint");
            n.setTargetUrl("/admin/complaints");
            notifRepo.save(n);
        }
        return c;
    }

    // Notifications (V_Notification)
    @GetMapping("/notifications")
    public Map<String, Object> getNotifications(Authentication auth) {
        String userId = (String) auth.getPrincipal();
        return Map.of(
            "items", notifRepo.findByUserIdOrderByCreatedAtDesc(userId),
            "unreadCount", notifRepo.countByUserIdAndIsReadFalse(userId)
        );
    }

    @PutMapping("/notifications/{id}/read")
    @Transactional
    public Map<String, Object> markRead(Authentication auth, @PathVariable String id) {
        String userId = (String) auth.getPrincipal();
        Notification n = notifRepo.findById(id).orElseThrow();
        if (!n.getUserId().equals(userId)) throw new SecurityException("Không có quyền.");
        n.setIsRead(true);
        notifRepo.save(n);
        return Map.of("ok", true);
    }

    @PutMapping("/notifications/read-all")
    @Transactional
    public Map<String, Object> markAllRead(Authentication auth) {
        String userId = (String) auth.getPrincipal();
        List<Notification> list = notifRepo.findByUserIdOrderByCreatedAtDesc(userId);
        for (Notification n : list) {
            if (!Boolean.TRUE.equals(n.getIsRead())) {
                n.setIsRead(true);
                notifRepo.save(n);
            }
        }
        return Map.of("ok", true);
    }

    // File Upload & Download (CV, certificates, complaint evidence)
    @PostMapping("/files/upload")
    public Map<String, String> uploadFile(@RequestParam("file") MultipartFile file) throws Exception {
        if (file.isEmpty()) throw new IllegalArgumentException("File rỗng.");
        String original = file.getOriginalFilename() == null ? "file" : file.getOriginalFilename().replaceAll("[^a-zA-Z0-9._-]", "_");
        String stored = System.currentTimeMillis() + "_" + original;
        Files.copy(file.getInputStream(), uploadDir.resolve(stored), StandardCopyOption.REPLACE_EXISTING);
        return Map.of("filename", stored, "url", "/api/files/" + stored);
    }

    @GetMapping("/files/{filename}")
    public ResponseEntity<Resource> serveFile(@PathVariable String filename) throws Exception {
        Path file = uploadDir.resolve(filename).normalize();
        if (!Files.exists(file)) {
            return ResponseEntity.notFound().build();
        }
        Resource res = new UrlResource(file.toUri());
        String contentType = Files.probeContentType(file);
        if (filename.endsWith(".pdf")) contentType = "application/pdf";
        else if (filename.endsWith(".txt")) contentType = "text/plain; charset=UTF-8";
        else if (contentType == null) contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                .body(res);
    }

    private Map<String, Object> safeUser(User u) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("userId", u.getUserId());
        m.put("fullName", u.getFullName());
        m.put("email", u.getEmail());
        m.put("phoneNumber", u.getPhoneNumber());
        m.put("location", u.getLocation());
        m.put("role", u.getRole());
        m.put("status", u.getStatus());
        m.put("createdAt", u.getCreatedAt());
        return m;
    }

    private String str(Object o) {
        return o == null ? "" : o.toString().trim();
    }
}
