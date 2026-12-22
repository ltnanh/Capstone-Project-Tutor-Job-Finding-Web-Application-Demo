package com.group11.tutorapp.controller;

import com.group11.tutorapp.model.*;
import com.group11.tutorapp.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final TutorProfileRepository profileRepo;
    private final PromotionalPostRepository postRepo;
    private final ComplaintRepository complaintRepo;
    private final UserRepository userRepo;
    private final WalletRepository walletRepo;
    private final TransactionRepository txRepo;
    private final TutoringRequestRepository requestRepo;
    private final TutorApplicationRepository appRepo;
    private final NotificationRepository notifRepo;
    private final BigDecimal featuredAdFee;

    public AdminController(TutorProfileRepository profileRepo, PromotionalPostRepository postRepo,
                           ComplaintRepository complaintRepo, UserRepository userRepo,
                           WalletRepository walletRepo, TransactionRepository txRepo,
                           TutoringRequestRepository requestRepo, TutorApplicationRepository appRepo,
                           NotificationRepository notifRepo,
                           @Value("${app.ad.featured-fee}") BigDecimal featuredAdFee) {
        this.profileRepo = profileRepo;
        this.postRepo = postRepo;
        this.complaintRepo = complaintRepo;
        this.userRepo = userRepo;
        this.walletRepo = walletRepo;
        this.txRepo = txRepo;
        this.requestRepo = requestRepo;
        this.appRepo = appRepo;
        this.notifRepo = notifRepo;
        this.featuredAdFee = featuredAdFee;
    }

    // A1: Verify Tutor Profile
    @GetMapping("/verifications")
    public List<Map<String, Object>> getTutorProfiles(@RequestParam(required = false, defaultValue = "") String status) {
        List<TutorProfile> list = status.isBlank() ? profileRepo.findAll() : profileRepo.findByVerificationStatus(status);
        return list.stream().map(tp -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("profile", tp);
            User u = userRepo.findById(tp.getTutorId()).orElse(null);
            m.put("tutorName", u != null ? u.getFullName() : "Gia sư");
            m.put("tutorEmail", u != null ? u.getEmail() : "");
            m.put("tutorPhone", u != null ? u.getPhoneNumber() : "");
            return m;
        }).toList();
    }

    @PostMapping("/verifications/{tutorId}")
    @Transactional
    public Map<String, Object> verifyTutor(@PathVariable String tutorId, @RequestBody Map<String, Object> body) {
        String decision = str(body.get("decision")); // Approve or Reject
        String reason = str(body.get("reason"));
        TutorProfile tp = profileRepo.findByTutorId(tutorId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy hồ sơ gia sư."));

        if ("Approve".equalsIgnoreCase(decision)) {
            tp.setVerificationStatus("Verified");
            tp.setRejectionReason(null);
            profileRepo.save(tp);
            notifyUser(tutorId, "Hồ sơ gia sư & CV của bạn đã được xác minh (Verified). Bạn đã có thể ứng tuyển lớp và đăng bài quảng cáo.", "System", "/tutor/profile");
        } else if ("Reject".equalsIgnoreCase(decision)) {
            tp.setVerificationStatus("Rejected");
            tp.setRejectionReason(reason.isBlank() ? "Hồ sơ chưa đầy đủ thông tin hoặc chứng chỉ chưa hợp lệ." : reason);
            profileRepo.save(tp);
            notifyUser(tutorId, "Hồ sơ gia sư của bạn bị từ chối. Lý do: " + tp.getRejectionReason(), "System", "/tutor/profile");
        } else {
            throw new IllegalArgumentException("Quyết định phải là Approve hoặc Reject.");
        }
        return Map.of("message", "Đã cập nhật trạng thái xác minh thành " + tp.getVerificationStatus(), "profile", tp);
    }

    // A2: Moderate Promotional Content (Pre-moderation + auto-refund featured ad fee if Rejected)
    @GetMapping("/posts")
    public List<Map<String, Object>> getPostsForModeration(@RequestParam(required = false, defaultValue = "") String status) {
        return postRepo.findAllByOrderByCreatedAtDesc().stream()
                .filter(p -> status.isBlank() || p.getStatus().equalsIgnoreCase(status))
                .map(p -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("post", p);
                    m.put("tutorName", userRepo.findById(p.getTutorId()).map(User::getFullName).orElse("Gia sư"));
                    return m;
                }).toList();
    }

    @PostMapping("/posts/{postId}/moderate")
    @Transactional
    public Map<String, Object> moderatePost(@PathVariable String postId, @RequestBody Map<String, Object> body) {
        String action = str(body.get("action")); // Approve or Reject
        String reason = str(body.get("reason"));
        PromotionalPost post = postRepo.findById(postId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy bài đăng."));

        if ("Approve".equalsIgnoreCase(action)) {
            post.setStatus("Published");
            post.setRejectionReason(null);
            postRepo.save(post);
            notifyUser(post.getTutorId(), "Bài quảng cáo \"" + post.getTitle() + "\" đã được duyệt và hiển thị công khai.", "System", "/tutor/posts");
            return Map.of("message", "Đã chấp thuận đăng bài quảng cáo.", "post", post);
        } else if ("Reject".equalsIgnoreCase(action)) {
            boolean wasPending = "Pending".equals(post.getStatus());
            post.setStatus("Rejected");
            post.setRejectionReason(reason.isBlank() ? "Nội dung chưa phù hợp quy định nền tảng." : reason);
            postRepo.save(post);

            String refundMsg = "";
            if (wasPending && Boolean.TRUE.equals(post.getIsFeatured())) {
                walletRepo.findByTutorId(post.getTutorId()).ifPresent(w -> {
                    w.setAvailableBalance(w.getAvailableBalance().add(featuredAdFee));
                    walletRepo.save(w);
                    Transaction tx = new Transaction();
                    tx.setWalletId(w.getWalletId());
                    tx.setReferenceId(post.getPostId());
                    tx.setAmount(featuredAdFee);
                    tx.setType("Refund");
                    tx.setStatus("Completed");
                    txRepo.save(tx);
                });
                refundMsg = " Đã tự động hoàn phí bài nổi bật " + featuredAdFee.toPlainString() + "đ về ví gia sư.";
            }

            notifyUser(post.getTutorId(),
                    "Bài quảng cáo \"" + post.getTitle() + "\" bị từ chối. Lý do: " + post.getRejectionReason() + refundMsg,
                    "System", "/tutor/posts");
            return Map.of("message", "Đã từ chối bài quảng cáo." + refundMsg, "post", post);
        } else {
            throw new IllegalArgumentException("Hành động phải là Approve hoặc Reject.");
        }
    }

    // A3: Resolve Complaints (+ optional brokerage fee refund)
    @GetMapping("/complaints")
    public List<Map<String, Object>> getComplaints(@RequestParam(required = false, defaultValue = "") String status) {
        return complaintRepo.findAllByOrderByCreatedAtDesc().stream()
                .filter(c -> status.isBlank() || c.getStatus().equalsIgnoreCase(status))
                .map(c -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("complaint", c);
                    User u = userRepo.findById(c.getUserId()).orElse(null);
                    m.put("reporterName", u != null ? u.getFullName() : "Người dùng");
                    m.put("reporterRole", u != null ? u.getRole() : "");
                    if (c.getRelatedRequestId() != null) {
                        m.put("relatedRequest", requestRepo.findById(c.getRelatedRequestId()).orElse(null));
                        m.put("relatedTransactions", txRepo.findByReferenceId(c.getRelatedRequestId()));
                    } else {
                        m.put("relatedRequest", null);
                        m.put("relatedTransactions", List.of());
                    }
                    return m;
                }).toList();
    }

    @PostMapping("/complaints/{id}/resolve")
    @Transactional
    public Map<String, Object> resolveComplaint(@PathVariable String id, @RequestBody Map<String, Object> body) {
        String action = str(body.get("action")); // Resolve or Reject
        String decision = str(body.get("decision"));
        boolean refundBrokerageFee = Boolean.parseBoolean(String.valueOf(body.getOrDefault("refundBrokerageFee", "false")));

        Complaint c = complaintRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy khiếu nại."));

        if ("Resolve".equalsIgnoreCase(action)) {
            c.setStatus("Resolved");
            c.setResolutionDecision(decision.isBlank() ? "Khiếu nại được chấp nhận và giải quyết." : decision);
            complaintRepo.save(c);

            String refundNote = "";
            if (refundBrokerageFee && c.getRelatedRequestId() != null) {
                Optional<TutorApplication> matched = appRepo.findByRequestId(c.getRelatedRequestId()).stream()
                        .filter(a -> "Matched".equals(a.getStatus()))
                        .findFirst();
                if (matched.isPresent()) {
                    TutorApplication app = matched.get();
                    Wallet w = walletRepo.findByTutorId(app.getTutorId()).orElseThrow();
                    w.setAvailableBalance(w.getAvailableBalance().add(app.getReservedFee()));
                    walletRepo.save(w);

                    Transaction tx = new Transaction();
                    tx.setWalletId(w.getWalletId());
                    tx.setReferenceId(c.getComplaintId());
                    tx.setAmount(app.getReservedFee());
                    tx.setType("Refund");
                    tx.setStatus("Completed");
                    txRepo.save(tx);
                    refundNote = " Đã hoàn phí môi giới " + app.getReservedFee().toPlainString() + "đ về ví gia sư.";
                }
            }
            notifyUser(c.getUserId(), "Khiếu nại của bạn đã được giải quyết (Resolved). Quyết định: " + c.getResolutionDecision() + refundNote, "Complaint", "/complaints");
            return Map.of("message", "Đã giải quyết khiếu nại." + refundNote, "complaint", c);
        } else if ("Reject".equalsIgnoreCase(action)) {
            c.setStatus("Rejected");
            c.setResolutionDecision(decision.isBlank() ? "Không đủ căn cứ để chấp nhận khiếu nại." : decision);
            complaintRepo.save(c);
            notifyUser(c.getUserId(), "Khiếu nại của bạn bị từ chối (Rejected). Lý do: " + c.getResolutionDecision(), "Complaint", "/complaints");
            return Map.of("message", "Đã từ chối khiếu nại.", "complaint", c);
        } else {
            throw new IllegalArgumentException("Hành động phải là Resolve hoặc Reject.");
        }
    }

    private void notifyUser(String userId, String content, String type, String url) {
        Notification n = new Notification();
        n.setUserId(userId);
        n.setContent(content);
        n.setType(type);
        n.setTargetUrl(url);
        notifRepo.save(n);
    }

    private String str(Object o) { return o == null ? "" : o.toString().trim(); }
}
