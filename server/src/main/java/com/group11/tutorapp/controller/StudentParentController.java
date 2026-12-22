package com.group11.tutorapp.controller;

import com.group11.tutorapp.model.*;
import com.group11.tutorapp.repository.*;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@RestController
@RequestMapping("/api/sp")
public class StudentParentController {
    private final TutoringRequestRepository requestRepo;
    private final TutorApplicationRepository appRepo;
    private final TutorProfileRepository profileRepo;
    private final TutorRepository tutorRepo;
    private final UserRepository userRepo;
    private final WalletRepository walletRepo;
    private final TransactionRepository txRepo;
    private final ReviewRepository reviewRepo;
    private final NotificationRepository notifRepo;

    public StudentParentController(TutoringRequestRepository requestRepo, TutorApplicationRepository appRepo,
                                   TutorProfileRepository profileRepo, TutorRepository tutorRepo,
                                   UserRepository userRepo, WalletRepository walletRepo,
                                   TransactionRepository txRepo, ReviewRepository reviewRepo,
                                   NotificationRepository notifRepo) {
        this.requestRepo = requestRepo;
        this.appRepo = appRepo;
        this.profileRepo = profileRepo;
        this.tutorRepo = tutorRepo;
        this.userRepo = userRepo;
        this.walletRepo = walletRepo;
        this.txRepo = txRepo;
        this.reviewRepo = reviewRepo;
        this.notifRepo = notifRepo;
    }

    // SP1: Manage Tutoring Requests
    @GetMapping("/requests")
    public List<Map<String, Object>> getMyRequests(Authentication auth,
                                                   @RequestParam(required = false, defaultValue = "") String keyword) {
        String spId = (String) auth.getPrincipal();
        String kw = keyword.toLowerCase().trim();
        return requestRepo.findByStudentParentIdOrderByCreatedAtDesc(spId).stream()
                .filter(r -> kw.isEmpty() || (r.getSubject() + " " + r.getGrade() + " " + r.getLocation()).toLowerCase().contains(kw))
                .map(r -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("request", r);
                    List<TutorApplication> apps = appRepo.findByRequestId(r.getRequestId());
                    m.put("applicantCount", apps.size());
                    m.put("hasReviewed", reviewRepo.existsByRequestId(r.getRequestId()));
                    apps.stream().filter(a -> "Matched".equals(a.getStatus())).findFirst().ifPresent(a -> {
                        m.put("matchedTutorId", a.getTutorId());
                        m.put("matchedTutorName", userRepo.findById(a.getTutorId()).map(User::getFullName).orElse(""));
                    });
                    return m;
                }).toList();
    }

    // SP2: Create Tutoring Request
    @PostMapping("/requests")
    @Transactional
    public TutoringRequest createRequest(Authentication auth, @RequestBody Map<String, Object> body) {
        String spId = (String) auth.getPrincipal();
        TutoringRequest r = new TutoringRequest();
        r.setStudentParentId(spId);
        applyRequestFields(r, body);
        r.setStatus("Open");
        return requestRepo.save(r);
    }

    // SP3: Update Tutoring Request
    @PutMapping("/requests/{id}")
    @Transactional
    public TutoringRequest updateRequest(Authentication auth, @PathVariable String id,
                                         @RequestBody Map<String, Object> body) {
        String spId = (String) auth.getPrincipal();
        TutoringRequest r = requestRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Không tìm thấy yêu cầu."));
        if (!r.getStudentParentId().equals(spId)) throw new SecurityException("Không có quyền chỉnh sửa.");
        if (!"Open".equals(r.getStatus())) throw new IllegalStateException("Chỉ có thể chỉnh sửa yêu cầu đang mở.");
        applyRequestFields(r, body);
        return requestRepo.save(r);
    }

    // SP4: Close Tutoring Request (release all reserved brokerage fees)
    @PostMapping("/requests/{id}/close")
    @Transactional
    public Map<String, Object> closeRequest(Authentication auth, @PathVariable String id) {
        String spId = (String) auth.getPrincipal();
        TutoringRequest r = requestRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Không tìm thấy yêu cầu."));
        if (!r.getStudentParentId().equals(spId)) throw new SecurityException("Không có quyền đóng yêu cầu.");
        if (!"Open".equals(r.getStatus())) throw new IllegalStateException("Yêu cầu không ở trạng thái Open.");

        r.setStatus("Closed");
        requestRepo.save(r);

        List<TutorApplication> apps = appRepo.findByRequestId(id);
        int releasedCount = 0;
        for (TutorApplication app : apps) {
            if ("Pending".equals(app.getStatus())) {
                app.setStatus("Rejected");
                appRepo.save(app);
                releaseReservedFee(app.getTutorId(), app.getReservedFee());
                notifyUser(app.getTutorId(),
                        "Yêu cầu " + r.getSubject() + " (" + r.getGrade() + ") đã đóng. Phí tạm giữ " + app.getReservedFee().toPlainString() + "đ đã được hoàn về số dư khả dụng.",
                        "Payment", "/tutor/wallet");
                releasedCount++;
            }
        }
        return Map.of("message", "Đã đóng yêu cầu và giải phóng phí tạm giữ cho " + releasedCount + " ứng viên.", "status", "Closed");
    }

    // SP5: View Applicant List
    @GetMapping("/requests/{id}/applicants")
    public List<Map<String, Object>> getApplicants(Authentication auth, @PathVariable String id) {
        String spId = (String) auth.getPrincipal();
        TutoringRequest r = requestRepo.findById(id).orElseThrow();
        if (!r.getStudentParentId().equals(spId)) throw new SecurityException("Không có quyền xem danh sách ứng viên.");

        return appRepo.findByRequestId(id).stream().map(app -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("application", app);
            User u = userRepo.findById(app.getTutorId()).orElse(null);
            Tutor t = tutorRepo.findById(app.getTutorId()).orElse(new Tutor());
            TutorProfile tp = profileRepo.findByTutorId(app.getTutorId()).orElse(new TutorProfile());
            m.put("tutorName", u != null ? u.getFullName() : "Gia sư");
            m.put("tutorEmail", u != null ? u.getEmail() : "");
            m.put("tutorPhone", u != null ? u.getPhoneNumber() : "");
            m.put("averageRating", t.getAverageRating());
            m.put("totalReviews", t.getTotalReviews());
            m.put("profile", tp);
            return m;
        }).toList();
    }

    // SP5: Accept Tutor Application (ACID: match, deduct accepted fee, release others, record transaction)
    @PostMapping("/requests/{requestId}/accept/{applicationId}")
    @Transactional
    public Map<String, Object> acceptApplicant(Authentication auth,
                                               @PathVariable String requestId,
                                               @PathVariable String applicationId) {
        String spId = (String) auth.getPrincipal();
        TutoringRequest r = requestRepo.findById(requestId).orElseThrow();
        if (!r.getStudentParentId().equals(spId)) throw new SecurityException("Không có quyền chấp nhận ứng viên.");
        if (!"Open".equals(r.getStatus())) throw new IllegalStateException("Yêu cầu này đã ghép lớp hoặc đã đóng.");

        TutorApplication accepted = appRepo.findById(applicationId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn ứng tuyển."));
        if (!accepted.getRequestId().equals(requestId) || !"Pending".equals(accepted.getStatus())) {
            throw new IllegalStateException("Đơn ứng tuyển không hợp lệ.");
        }

        // 1. Update accepted application & tutoring request
        accepted.setStatus("Matched");
        appRepo.save(accepted);

        r.setStatus("Matched");
        requestRepo.save(r);

        // 2. Deduct reserved fee from accepted tutor's wallet & log BrokerageFee transaction
        Wallet acceptedWallet = walletRepo.findByTutorId(accepted.getTutorId()).orElseThrow();
        acceptedWallet.setReservedBalance(acceptedWallet.getReservedBalance().subtract(accepted.getReservedFee()).max(BigDecimal.ZERO));
        walletRepo.save(acceptedWallet);

        Transaction tx = new Transaction();
        tx.setWalletId(acceptedWallet.getWalletId());
        tx.setReferenceId(requestId);
        tx.setAmount(accepted.getReservedFee());
        tx.setType("BrokerageFee");
        tx.setStatus("Completed");
        txRepo.save(tx);

        // 3. Release reserved fees for all other pending applicants
        for (TutorApplication other : appRepo.findByRequestId(requestId)) {
            if (!other.getApplicationId().equals(applicationId) && "Pending".equals(other.getStatus())) {
                other.setStatus("Rejected");
                appRepo.save(other);
                releaseReservedFee(other.getTutorId(), other.getReservedFee());
                notifyUser(other.getTutorId(),
                        "Yêu cầu " + r.getSubject() + " (" + r.getGrade() + ") đã chọn gia sư khác. Phí tạm giữ " + other.getReservedFee().toPlainString() + "đ đã hoàn về ví khả dụng.",
                        "Payment", "/tutor/wallet");
            }
        }

        // 4. Notify both matched parties
        String tutorName = userRepo.findById(accepted.getTutorId()).map(User::getFullName).orElse("Gia sư");
        notifyUser(accepted.getTutorId(),
                "Chúc mừng! Bạn đã được chấp nhận dạy lớp " + r.getSubject() + " (" + r.getGrade() + "). Phí môi giới " + accepted.getReservedFee().toPlainString() + "đ đã được khấu trừ.",
                "Match", "/tutor/wallet");
        notifyUser(spId,
                "Bạn đã ghép lớp thành công với gia sư " + tutorName + " cho môn " + r.getSubject() + ".",
                "Match", "/sp/requests");

        return Map.of("message", "Ghép lớp thành công với gia sư " + tutorName + "!", "requestStatus", "Matched");
    }

    // SP6: Review & Rate Tutor (1 review per matched request)
    @PostMapping("/reviews")
    @Transactional
    public Review submitReview(Authentication auth, @RequestBody Map<String, Object> body) {
        String spId = (String) auth.getPrincipal();
        String requestId = str(body.get("requestId"));
        int rating = Integer.parseInt(String.valueOf(body.getOrDefault("rating", "0")));
        String feedback = str(body.get("feedback"));

        if (rating < 1 || rating > 5) throw new IllegalArgumentException("Điểm đánh giá phải từ 1 đến 5 sao.");
        TutoringRequest r = requestRepo.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy yêu cầu đã ghép lớp."));
        if (!r.getStudentParentId().equals(spId) || !"Matched".equals(r.getStatus())) {
            throw new IllegalStateException("Bạn chỉ có thể đánh giá gia sư cho yêu cầu đã ghép lớp thành công.");
        }
        if (reviewRepo.existsByRequestId(requestId)) {
            throw new IllegalStateException("Bạn đã đánh giá gia sư cho lớp này rồi.");
        }

        TutorApplication matchedApp = appRepo.findByRequestId(requestId).stream()
                .filter(a -> "Matched".equals(a.getStatus()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Không tìm thấy gia sư đã ghép lớp."));

        Review rev = new Review();
        rev.setRequestId(requestId);
        rev.setTutorId(matchedApp.getTutorId());
        rev.setStudentParentId(spId);
        rev.setRating(rating);
        rev.setFeedback(feedback);
        reviewRepo.save(rev);

        // Recalculate Tutor averageRating & totalReviews
        List<Review> all = reviewRepo.findByTutorIdOrderByCreatedAtDesc(matchedApp.getTutorId());
        double avg = all.stream().mapToInt(Review::getRating).average().orElse(0.0);
        Tutor tutor = tutorRepo.findById(matchedApp.getTutorId()).orElseThrow();
        tutor.setTotalReviews(all.size());
        tutor.setAverageRating(BigDecimal.valueOf(avg).setScale(2, RoundingMode.HALF_UP));
        tutorRepo.save(tutor);

        notifyUser(matchedApp.getTutorId(),
                "Bạn vừa nhận được đánh giá " + rating + " sao cho lớp " + r.getSubject() + ".",
                "System", "/tutor/profile");
        return rev;
    }

    private void releaseReservedFee(String tutorId, BigDecimal fee) {
        walletRepo.findByTutorId(tutorId).ifPresent(w -> {
            w.setReservedBalance(w.getReservedBalance().subtract(fee).max(BigDecimal.ZERO));
            w.setAvailableBalance(w.getAvailableBalance().add(fee));
            walletRepo.save(w);
        });
    }

    private void notifyUser(String userId, String content, String type, String url) {
        Notification n = new Notification();
        n.setUserId(userId);
        n.setContent(content);
        n.setType(type);
        n.setTargetUrl(url);
        notifRepo.save(n);
    }

    private void applyRequestFields(TutoringRequest r, Map<String, Object> body) {
        String subject = str(body.get("subject"));
        String grade = str(body.get("grade"));
        String academicLevel = str(body.get("academicLevel"));
        String learningFormat = str(body.get("learningFormat"));
        String location = str(body.get("location"));
        String schedule = str(body.get("schedule"));
        if (subject.isBlank() || grade.isBlank() || schedule.isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập đầy đủ Môn học, Khối lớp và Lịch học.");
        }
        r.setSubject(subject);
        r.setGrade(grade);
        r.setAcademicLevel(academicLevel.isBlank() ? "Trung bình - Khá" : academicLevel);
        r.setLearningFormat(List.of("Online", "Offline", "Hybrid").contains(learningFormat) ? learningFormat : "Offline");
        r.setLocation(location.isBlank() ? "Hà Nội" : location);
        r.setBudget(new BigDecimal(String.valueOf(body.getOrDefault("budget", "200000"))));
        r.setSchedule(schedule);
        r.setDescription(str(body.get("description")));
    }

    private String str(Object o) { return o == null ? "" : o.toString().trim(); }
}
