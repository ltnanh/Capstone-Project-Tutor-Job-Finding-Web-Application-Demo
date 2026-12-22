package com.group11.tutorapp.controller;

import com.group11.tutorapp.model.*;
import com.group11.tutorapp.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@RestController
@RequestMapping("/api/tutor")
public class TutorController {
    private final TutorProfileRepository profileRepo;
    private final TutorRepository tutorRepo;
    private final TutoringRequestRepository requestRepo;
    private final TutorApplicationRepository appRepo;
    private final PromotionalPostRepository postRepo;
    private final WalletRepository walletRepo;
    private final TransactionRepository txRepo;
    private final PaymentSessionRepository sessionRepo;
    private final UserRepository userRepo;
    private final NotificationRepository notifRepo;
    private final BigDecimal brokerageFeeRate;
    private final BigDecimal featuredAdFee;

    public TutorController(TutorProfileRepository profileRepo, TutorRepository tutorRepo,
                           TutoringRequestRepository requestRepo, TutorApplicationRepository appRepo,
                           PromotionalPostRepository postRepo, WalletRepository walletRepo,
                           TransactionRepository txRepo, PaymentSessionRepository sessionRepo,
                           UserRepository userRepo, NotificationRepository notifRepo,
                           @Value("${app.brokerage.fee-rate}") BigDecimal brokerageFeeRate,
                           @Value("${app.ad.featured-fee}") BigDecimal featuredAdFee) {
        this.profileRepo = profileRepo;
        this.tutorRepo = tutorRepo;
        this.requestRepo = requestRepo;
        this.appRepo = appRepo;
        this.postRepo = postRepo;
        this.walletRepo = walletRepo;
        this.txRepo = txRepo;
        this.sessionRepo = sessionRepo;
        this.userRepo = userRepo;
        this.notifRepo = notifRepo;
        this.brokerageFeeRate = brokerageFeeRate;
        this.featuredAdFee = featuredAdFee;
    }

    // T1: Manage Tutor Profile & CV
    @GetMapping("/profile")
    public Map<String, Object> getProfile(Authentication auth) {
        String tutorId = (String) auth.getPrincipal();
        TutorProfile tp = profileRepo.findByTutorId(tutorId).orElseGet(() -> {
            TutorProfile p = new TutorProfile();
            p.setTutorId(tutorId);
            return profileRepo.save(p);
        });
        Tutor tutor = tutorRepo.findById(tutorId).orElse(new Tutor());
        return Map.of("profile", tp, "averageRating", tutor.getAverageRating(), "totalReviews", tutor.getTotalReviews());
    }

    @PutMapping("/profile")
    @Transactional
    public TutorProfile updateProfile(Authentication auth, @RequestBody Map<String, Object> body) {
        String tutorId = (String) auth.getPrincipal();
        TutorProfile tp = profileRepo.findByTutorId(tutorId).orElseGet(() -> {
            TutorProfile p = new TutorProfile();
            p.setTutorId(tutorId);
            return p;
        });
        tp.setSubjects(str(body.get("subjects")));
        tp.setQualifications(str(body.get("qualifications")));
        tp.setExperiences(str(body.get("experiences")));
        tp.setSkills(str(body.get("skills")));
        tp.setPreferredAreas(str(body.get("preferredAreas")));
        tp.setAvailability(str(body.get("availability")));
        if (body.containsKey("cvFiles") && !str(body.get("cvFiles")).isBlank()) {
            tp.setCvFiles(str(body.get("cvFiles")));
        }
        tp.setVerificationStatus("Pending");
        tp.setRejectionReason(null);
        profileRepo.save(tp);

        String tutorName = userRepo.findById(tutorId).map(User::getFullName).orElse("Gia sư");
        for (User admin : userRepo.findByRole("Administrator")) {
            notifyUser(admin.getUserId(), "Gia sư " + tutorName + " vừa cập nhật hồ sơ & CV, đang chờ xác minh.", "System", "/admin/verify");
        }
        return tp;
    }

    // T2: Search & Filter Tutoring Jobs
    @GetMapping("/jobs")
    public List<Map<String, Object>> searchJobs(
            Authentication auth,
            @RequestParam(required = false, defaultValue = "") String keyword,
            @RequestParam(required = false, defaultValue = "") String subject,
            @RequestParam(required = false, defaultValue = "") String format,
            @RequestParam(required = false, defaultValue = "") String location,
            @RequestParam(required = false, defaultValue = "0") double minBudget) {
        String tutorId = (String) auth.getPrincipal();
        TutorProfile tp = profileRepo.findByTutorId(tutorId).orElse(null);
        String tutorSubjects = tp != null ? tp.getSubjects().toLowerCase() : "";

        String kw = keyword.toLowerCase().trim();
        String subj = subject.toLowerCase().trim();
        String fmt = format.toLowerCase().trim();
        String loc = location.toLowerCase().trim();

        return requestRepo.findByStatusOrderByCreatedAtDesc("Open").stream()
                .filter(r -> {
                    String blob = (r.getSubject() + " " + r.getGrade() + " " + r.getAcademicLevel() + " " + r.getLocation() + " " + r.getDescription()).toLowerCase();
                    if (!kw.isEmpty() && !blob.contains(kw)) return false;
                    if (!subj.isEmpty() && !r.getSubject().toLowerCase().contains(subj)) return false;
                    if (!fmt.isEmpty() && !r.getLearningFormat().toLowerCase().equals(fmt)) return false;
                    if (!loc.isEmpty() && !r.getLocation().toLowerCase().contains(loc)) return false;
                    return r.getBudget().doubleValue() >= minBudget;
                })
                .map(r -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("request", r);
                    m.put("requiredBrokerageFee", calculateFee(r.getBudget()));
                    m.put("hasApplied", appRepo.existsByRequestIdAndTutorId(r.getRequestId(), tutorId));
                    m.put("applicantCount", appRepo.findByRequestId(r.getRequestId()).size());
                    boolean recommended = !tutorSubjects.isEmpty() && tutorSubjects.contains(r.getSubject().toLowerCase().split(" ")[0]);
                    m.put("isRecommended", recommended);
                    return m;
                }).toList();
    }

    // T3: Apply for Tutoring Job (ACID: verify profile + reserve brokerage fee)
    @PostMapping("/jobs/{requestId}/apply")
    @Transactional
    public Map<String, Object> applyForJob(Authentication auth, @PathVariable String requestId) {
        String tutorId = (String) auth.getPrincipal();
        TutorProfile tp = profileRepo.findByTutorId(tutorId)
                .orElseThrow(() -> new IllegalStateException("Vui lòng cập nhật hồ sơ gia sư trước khi ứng tuyển."));
        if (!"Verified".equals(tp.getVerificationStatus())) {
            throw new IllegalStateException("Hồ sơ gia sư của bạn chưa được xác minh (trạng thái hiện tại: " + tp.getVerificationStatus() + ").");
        }

        TutoringRequest req = requestRepo.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy yêu cầu tìm gia sư."));
        if (!"Open".equals(req.getStatus())) {
            throw new IllegalStateException("Yêu cầu này đã đóng hoặc đã ghép lớp.");
        }
        if (appRepo.existsByRequestIdAndTutorId(requestId, tutorId)) {
            throw new IllegalStateException("Bạn đã ứng tuyển vào lớp này rồi.");
        }

        BigDecimal fee = calculateFee(req.getBudget());
        Wallet wallet = walletRepo.findByTutorId(tutorId).orElseThrow();
        if (wallet.getAvailableBalance().compareTo(fee) < 0) {
            throw new IllegalStateException("Số dư khả dụng không đủ (cần " + fee.toPlainString() + "đ, hiện có " + wallet.getAvailableBalance().toPlainString() + "đ). Vui lòng nạp thêm tiền vào ví.");
        }

        // Reserve brokerage fee atomically
        wallet.setAvailableBalance(wallet.getAvailableBalance().subtract(fee));
        wallet.setReservedBalance(wallet.getReservedBalance().add(fee));
        walletRepo.save(wallet);

        TutorApplication app = new TutorApplication();
        app.setRequestId(requestId);
        app.setTutorId(tutorId);
        app.setStatus("Pending");
        app.setReservedFee(fee);
        appRepo.save(app);

        String tutorName = userRepo.findById(tutorId).map(User::getFullName).orElse("Gia sư");
        notifyUser(req.getStudentParentId(),
                "Gia sư " + tutorName + " vừa ứng tuyển vào yêu cầu " + req.getSubject() + " (" + req.getGrade() + ").",
                "Match", "/sp/requests");

        return Map.of("message", "Ứng tuyển thành công! Đã tạm giữ phí môi giới " + fee.toPlainString() + "đ.", "application", app, "wallet", wallet);
    }

    @GetMapping("/applications")
    public List<Map<String, Object>> getMyApplications(Authentication auth) {
        String tutorId = (String) auth.getPrincipal();
        return appRepo.findByTutorIdOrderByAppliedDateDesc(tutorId).stream().map(app -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("application", app);
            m.put("request", requestRepo.findById(app.getRequestId()).orElse(null));
            return m;
        }).toList();
    }

    // T4: Publish Promotional Post (Pre-moderation -> Pending)
    @GetMapping("/posts")
    public List<PromotionalPost> getMyPosts(Authentication auth) {
        String tutorId = (String) auth.getPrincipal();
        return postRepo.findByTutorIdOrderByCreatedAtDesc(tutorId);
    }

    @PostMapping("/posts")
    @Transactional
    public Map<String, Object> publishPost(Authentication auth, @RequestBody Map<String, Object> body) {
        String tutorId = (String) auth.getPrincipal();
        TutorProfile tp = profileRepo.findByTutorId(tutorId)
                .orElseThrow(() -> new IllegalStateException("Vui lòng hoàn thiện hồ sơ gia sư trước."));
        if (!"Verified".equals(tp.getVerificationStatus())) {
            throw new IllegalStateException("Chỉ gia sư đã xác minh (Verified) mới được đăng bài quảng cáo.");
        }

        String title = str(body.get("title"));
        String qualifications = str(body.get("qualifications"));
        String experience = str(body.get("experience"));
        String services = str(body.get("services"));
        boolean isFeatured = Boolean.parseBoolean(String.valueOf(body.getOrDefault("isFeatured", "false")));

        if (title.isBlank() || qualifications.isBlank() || services.isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập đầy đủ Tiêu đề, Trình độ và Dịch vụ giảng dạy.");
        }

        PromotionalPost post = new PromotionalPost();
        post.setTutorId(tutorId);
        post.setTitle(title);
        post.setQualifications(qualifications);
        post.setExperience(experience.isBlank() ? tp.getExperiences() : experience);
        post.setAchievements(str(body.get("achievements")));
        post.setServices(services);
        post.setIsFeatured(isFeatured);
        post.setStatus("Pending"); // Pre-moderation
        postRepo.save(post);

        if (isFeatured) {
            Wallet wallet = walletRepo.findByTutorId(tutorId).orElseThrow();
            if (wallet.getAvailableBalance().compareTo(featuredAdFee) < 0) {
                throw new IllegalStateException("Số dư ví không đủ để đăng bài nổi bật (phí " + featuredAdFee.toPlainString() + "đ).");
            }
            wallet.setAvailableBalance(wallet.getAvailableBalance().subtract(featuredAdFee));
            walletRepo.save(wallet);

            Transaction tx = new Transaction();
            tx.setWalletId(wallet.getWalletId());
            tx.setReferenceId(post.getPostId());
            tx.setAmount(featuredAdFee);
            tx.setType("AdFee");
            tx.setStatus("Completed");
            txRepo.save(tx);
        }

        String tutorName = userRepo.findById(tutorId).map(User::getFullName).orElse("Gia sư");
        for (User admin : userRepo.findByRole("Administrator")) {
            notifyUser(admin.getUserId(), "Bài quảng cáo mới từ " + tutorName + " đang chờ kiểm duyệt (Pending).", "System", "/admin/moderation");
        }

        return Map.of("message", "Bài quảng cáo đã được gửi và đang chờ quản trị viên kiểm duyệt (Pending).", "post", post);
    }

    // T5: Manage Wallet
    @GetMapping("/wallet")
    public Map<String, Object> getWallet(Authentication auth) {
        String tutorId = (String) auth.getPrincipal();
        Wallet wallet = walletRepo.findByTutorId(tutorId).orElseGet(() -> {
            Wallet w = new Wallet();
            w.setTutorId(tutorId);
            return walletRepo.save(w);
        });
        return Map.of(
            "wallet", wallet,
            "transactions", txRepo.findByWalletIdOrderByCreatedAtDesc(wallet.getWalletId()),
            "paymentSessions", sessionRepo.findByWalletIdOrderByCreatedAtDesc(wallet.getWalletId()),
            "featuredAdFee", featuredAdFee
        );
    }

    // T6: Deposit Money (Third-party Payment Gateway Simulation)
    @PostMapping("/wallet/deposit/initiate")
    @Transactional
    public PaymentSession initiateDeposit(Authentication auth, @RequestBody Map<String, Object> body) {
        String tutorId = (String) auth.getPrincipal();
        BigDecimal amount = new BigDecimal(String.valueOf(body.getOrDefault("amount", "0")));
        String gateway = str(body.get("gateway"));
        if (amount.compareTo(new BigDecimal("10000")) < 0) {
            throw new IllegalArgumentException("Số tiền nạp tối thiểu là 10.000đ.");
        }
        if (!List.of("VNPay", "MoMo", "Stripe").contains(gateway)) {
            gateway = "VNPay";
        }
        Wallet wallet = walletRepo.findByTutorId(tutorId).orElseThrow();
        PaymentSession session = new PaymentSession();
        session.setWalletId(wallet.getWalletId());
        session.setAmount(amount);
        session.setGateway(gateway);
        session.setStatus("Pending");
        return sessionRepo.save(session);
    }

    @PostMapping("/wallet/deposit/{sessionId}/confirm")
    @Transactional
    public Map<String, Object> confirmDeposit(Authentication auth, @PathVariable String sessionId) {
        String tutorId = (String) auth.getPrincipal();
        Wallet wallet = walletRepo.findByTutorId(tutorId).orElseThrow();
        PaymentSession session = sessionRepo.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy phiên thanh toán."));
        if (!session.getWalletId().equals(wallet.getWalletId())) throw new SecurityException("Không có quyền.");
        if (!"Pending".equals(session.getStatus())) throw new IllegalStateException("Phiên thanh toán đã được xử lý.");

        session.setStatus("Succeeded");
        sessionRepo.save(session);

        wallet.setAvailableBalance(wallet.getAvailableBalance().add(session.getAmount()));
        walletRepo.save(wallet);

        Transaction tx = new Transaction();
        tx.setWalletId(wallet.getWalletId());
        tx.setReferenceId(session.getSessionId());
        tx.setAmount(session.getAmount());
        tx.setType("Deposit");
        tx.setStatus("Completed");
        txRepo.save(tx);

        return Map.of("message", "Nạp " + session.getAmount().toPlainString() + "đ qua " + session.getGateway() + " thành công!", "wallet", wallet, "session", session);
    }

    @PostMapping("/wallet/deposit/{sessionId}/cancel")
    @Transactional
    public PaymentSession cancelDeposit(Authentication auth, @PathVariable String sessionId) {
        String tutorId = (String) auth.getPrincipal();
        Wallet wallet = walletRepo.findByTutorId(tutorId).orElseThrow();
        PaymentSession session = sessionRepo.findById(sessionId).orElseThrow();
        if (!session.getWalletId().equals(wallet.getWalletId())) throw new SecurityException("Không có quyền.");
        if ("Pending".equals(session.getStatus())) {
            session.setStatus("Failed");
            sessionRepo.save(session);
        }
        return session;
    }

    private BigDecimal calculateFee(BigDecimal budget) {
        return budget.multiply(brokerageFeeRate).setScale(0, RoundingMode.HALF_UP);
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
