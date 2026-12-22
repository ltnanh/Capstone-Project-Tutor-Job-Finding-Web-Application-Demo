package com.group11.tutorapp.config;

import com.group11.tutorapp.model.*;
import com.group11.tutorapp.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public class DataSeeder implements CommandLineRunner {
    private final UserRepository userRepo;
    private final TutorRepository tutorRepo;
    private final StudentParentRepository spRepo;
    private final AdministratorRepository adminRepo;
    private final TutorProfileRepository profileRepo;
    private final TutoringRequestRepository requestRepo;
    private final TutorApplicationRepository appRepo;
    private final PromotionalPostRepository postRepo;
    private final ReviewRepository reviewRepo;
    private final NotificationRepository notifRepo;
    private final WalletRepository walletRepo;
    private final TransactionRepository txRepo;
    private final ComplaintRepository complaintRepo;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepo, TutorRepository tutorRepo, StudentParentRepository spRepo,
                      AdministratorRepository adminRepo, TutorProfileRepository profileRepo,
                      TutoringRequestRepository requestRepo, TutorApplicationRepository appRepo,
                      PromotionalPostRepository postRepo, ReviewRepository reviewRepo,
                      NotificationRepository notifRepo, WalletRepository walletRepo,
                      TransactionRepository txRepo, ComplaintRepository complaintRepo,
                      PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.tutorRepo = tutorRepo;
        this.spRepo = spRepo;
        this.adminRepo = adminRepo;
        this.profileRepo = profileRepo;
        this.requestRepo = requestRepo;
        this.appRepo = appRepo;
        this.postRepo = postRepo;
        this.reviewRepo = reviewRepo;
        this.notifRepo = notifRepo;
        this.walletRepo = walletRepo;
        this.txRepo = txRepo;
        this.complaintRepo = complaintRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepo.count() > 0) return;

        String hashed = passwordEncoder.encode("123456");

        // 1. Admin
        User adminUser = new User();
        adminUser.setFullName("Quản trị viên Hệ thống");
        adminUser.setEmail("admin@gmail.com");
        adminUser.setPassword(hashed);
        adminUser.setPhoneNumber("0900000001");
        adminUser.setLocation("Hà Nội");
        adminUser.setRole("Administrator");
        userRepo.save(adminUser);

        Administrator admin = new Administrator();
        admin.setAdminId(adminUser.getUserId());
        admin.setAdminLevel("SuperAdmin");
        adminRepo.save(admin);

        // 2. Parent
        User parentUser = new User();
        parentUser.setFullName("Trần Thị Lan");
        parentUser.setEmail("parent@gmail.com");
        parentUser.setPassword(hashed);
        parentUser.setPhoneNumber("0912345678");
        parentUser.setLocation("Cầu Giấy, Hà Nội");
        parentUser.setRole("Parent");
        userRepo.save(parentUser);

        StudentParent spParent = new StudentParent();
        spParent.setStudentParentId(parentUser.getUserId());
        spParent.setGradeLevel("Lớp 9");
        spParent.setSchoolName("THCS Cầu Giấy");
        spRepo.save(spParent);

        // 3. Student
        User studentUser = new User();
        studentUser.setFullName("Lê Minh Hoàng");
        studentUser.setEmail("student@gmail.com");
        studentUser.setPassword(hashed);
        studentUser.setPhoneNumber("0987654321");
        studentUser.setLocation("Hai Bà Trưng, Hà Nội");
        studentUser.setRole("Student");
        userRepo.save(studentUser);

        StudentParent spStudent = new StudentParent();
        spStudent.setStudentParentId(studentUser.getUserId());
        spStudent.setGradeLevel("Lớp 12");
        spStudent.setSchoolName("THPT Thăng Long");
        spRepo.save(spStudent);

        // 4. Verified Tutor 1
        User tutorUser1 = new User();
        tutorUser1.setFullName("Nguyễn Minh Anh");
        tutorUser1.setEmail("tutor@gmail.com");
        tutorUser1.setPassword(hashed);
        tutorUser1.setPhoneNumber("0934567890");
        tutorUser1.setLocation("Đống Đa, Hà Nội");
        tutorUser1.setRole("Tutor");
        userRepo.save(tutorUser1);

        Tutor tutor1 = new Tutor();
        tutor1.setTutorId(tutorUser1.getUserId());
        tutor1.setAverageRating(new BigDecimal("4.90"));
        tutor1.setTotalReviews(1);
        tutorRepo.save(tutor1);

        TutorProfile profile1 = new TutorProfile();
        profile1.setTutorId(tutorUser1.getUserId());
        profile1.setSubjects("Toán học, Vật lý");
        profile1.setQualifications("Cử nhân Sư phạm Toán - Đại học Sư phạm Hà Nội");
        profile1.setExperiences("3 năm giảng dạy, ôn thi vào lớp 10 và bồi dưỡng HSG cấp quận");
        profile1.setSkills("Giảng bài dễ hiểu, xây dựng lộ trình cá nhân hóa");
        profile1.setPreferredAreas("Cầu Giấy, Đống Đa, Thanh Xuân, Online");
        profile1.setAvailability("Thứ 2, 4, 6 (18:00-21:00), Thứ 7 & CN");
        profile1.setCvFiles("CV_NguyenMinhAnh_Sample.pdf");
        profile1.setVerificationStatus("Verified");
        profileRepo.save(profile1);

        Wallet wallet1 = new Wallet();
        wallet1.setTutorId(tutorUser1.getUserId());
        wallet1.setAvailableBalance(new BigDecimal("1500000.00"));
        wallet1.setReservedBalance(new BigDecimal("50000.00"));
        walletRepo.save(wallet1);

        Transaction tx1 = new Transaction();
        tx1.setWalletId(wallet1.getWalletId());
        tx1.setAmount(new BigDecimal("1600000.00"));
        tx1.setType("Deposit");
        tx1.setStatus("Completed");
        txRepo.save(tx1);

        // 5. Pending Tutor 2 (for Admin A1 verification demo)
        User tutorUser2 = new User();
        tutorUser2.setFullName("Trần Hoàng Nam");
        tutorUser2.setEmail("tutor2@gmail.com");
        tutorUser2.setPassword(hashed);
        tutorUser2.setPhoneNumber("0945678901");
        tutorUser2.setLocation("Ba Đình, Hà Nội");
        tutorUser2.setRole("Tutor");
        userRepo.save(tutorUser2);

        Tutor tutor2 = new Tutor();
        tutor2.setTutorId(tutorUser2.getUserId());
        tutorRepo.save(tutor2);

        TutorProfile profile2 = new TutorProfile();
        profile2.setTutorId(tutorUser2.getUserId());
        profile2.setSubjects("Tiếng Anh, IELTS");
        profile2.setQualifications("Cử nhân Ngôn ngữ Anh - IELTS 8.0");
        profile2.setExperiences("2 năm luyện thi IELTS Speaking & Writing 1-1");
        profile2.setSkills("Phát âm chuẩn, sửa bài chi tiết");
        profile2.setPreferredAreas("Ba Đình, Hoàn Kiếm, Online");
        profile2.setAvailability("Thứ 3, 5 (19:00-21:00), Chủ nhật");
        profile2.setCvFiles("CV_TranHoangNam_IELTS8.pdf");
        profile2.setVerificationStatus("Pending");
        profileRepo.save(profile2);

        Wallet wallet2 = new Wallet();
        wallet2.setTutorId(tutorUser2.getUserId());
        wallet2.setAvailableBalance(new BigDecimal("500000.00"));
        wallet2.setReservedBalance(BigDecimal.ZERO);
        walletRepo.save(wallet2);

        // 6. Tutoring Requests
        TutoringRequest req1 = new TutoringRequest();
        req1.setStudentParentId(parentUser.getUserId());
        req1.setSubject("Toán học");
        req1.setGrade("Lớp 9");
        req1.setAcademicLevel("Khá - Ôn thi vào lớp 10");
        req1.setLearningFormat("Offline");
        req1.setLocation("Cầu Giấy, Hà Nội");
        req1.setBudget(new BigDecimal("250000.00"));
        req1.setSchedule("Thứ 3 & Thứ 5 - 19:00");
        req1.setDescription("Cần gia sư nữ/nam có kinh nghiệm ôn thi vào 10, kiên nhẫn hệ thống lại kiến thức hình học.");
        req1.setStatus("Open");
        requestRepo.save(req1);

        TutoringRequest req2 = new TutoringRequest();
        req2.setStudentParentId(studentUser.getUserId());
        req2.setSubject("IELTS Speaking");
        req2.setGrade("Lớp 12");
        req2.setAcademicLevel("Mục tiêu IELTS 6.5+");
        req2.setLearningFormat("Online");
        req2.setLocation("Online (Google Meet)");
        req2.setBudget(new BigDecimal("300000.00"));
        req2.setSchedule("Thứ 7 & Chủ nhật - 09:00");
        req2.setDescription("Luyện phản xạ Speaking Part 2 & 3, sửa phát âm và từ vựng học thuật.");
        req2.setStatus("Open");
        requestRepo.save(req2);

        TutoringRequest req3 = new TutoringRequest();
        req3.setStudentParentId(parentUser.getUserId());
        req3.setSubject("Vật lý");
        req3.setGrade("Lớp 10");
        req3.setAcademicLevel("Trung bình - Cần lấy lại gốc");
        req3.setLearningFormat("Hybrid");
        req3.setLocation("Cầu Giấy, Hà Nội");
        req3.setBudget(new BigDecimal("200000.00"));
        req3.setSchedule("Thứ 2 & Thứ 6 - 18:30");
        req3.setDescription("Học sinh cần kèm phần cơ học và bài tập định luật Newton.");
        req3.setStatus("Matched");
        requestRepo.save(req3);

        // 7. Applications
        // Tutor 1 already applied to req1 (Pending, reserved 50,000 VND = 20% of 250,000)
        TutorApplication app1 = new TutorApplication();
        app1.setRequestId(req1.getRequestId());
        app1.setTutorId(tutorUser1.getUserId());
        app1.setStatus("Pending");
        app1.setReservedFee(new BigDecimal("50000.00"));
        appRepo.save(app1);

        // Tutor 1 matched on req3
        TutorApplication app3 = new TutorApplication();
        app3.setRequestId(req3.getRequestId());
        app3.setTutorId(tutorUser1.getUserId());
        app3.setStatus("Matched");
        app3.setReservedFee(new BigDecimal("40000.00"));
        appRepo.save(app3);

        Transaction txBrokerage = new Transaction();
        txBrokerage.setWalletId(wallet1.getWalletId());
        txBrokerage.setReferenceId(req3.getRequestId());
        txBrokerage.setAmount(new BigDecimal("40000.00"));
        txBrokerage.setType("BrokerageFee");
        txBrokerage.setStatus("Completed");
        txRepo.save(txBrokerage);

        // 8. Promotional Posts (1 Published, 1 Pending for Admin A2 pre-moderation demo)
        PromotionalPost post1 = new PromotionalPost();
        post1.setTutorId(tutorUser1.getUserId());
        post1.setTitle("Gia sư Toán lớp 6-12 ôn thi vào 10 tại Hà Nội");
        post1.setQualifications("Cử nhân Sư phạm Toán - 3 năm kinh nghiệm");
        post1.setExperience("Đã kèm hơn 20 học sinh đỗ nguyện vọng 1 các trường top Hà Nội");
        post1.setAchievements("Bồi dưỡng HSG cấp quận, điểm trung bình học sinh tăng 2-3 điểm");
        post1.setServices("Dạy kèm 1-1 Online/Offline - Học phí 200.000-250.000đ/buổi");
        post1.setIsFeatured(true);
        post1.setStatus("Published");
        postRepo.save(post1);

        PromotionalPost post2 = new PromotionalPost();
        post2.setTutorId(tutorUser1.getUserId());
        post2.setTitle("Kèm Vật lý mất gốc lớp 10-12 (Chờ duyệt mẫu)");
        post2.setQualifications("Cử nhân Sư phạm Toán - Lý");
        post2.setExperience("2 năm dạy kèm Vật lý THPT");
        post2.setAchievements("90% học sinh đạt từ 8.0 trở lên");
        post2.setServices("Học trực tiếp tại Hà Nội hoặc trực tuyến - 200.000đ/buổi");
        post2.setIsFeatured(true);
        post2.setStatus("Pending");
        postRepo.save(post2);

        // 9. Sample Complaint (Pending for Admin A3 demo)
        Complaint comp1 = new Complaint();
        comp1.setUserId(tutorUser1.getUserId());
        comp1.setRelatedRequestId(req3.getRequestId());
        comp1.setDetails("Tôi đã thanh toán phí môi giới 40.000đ cho lớp Vật lý lớp 10, nhưng phụ huynh thông báo tạm hoãn lịch học trước buổi đầu tiên. Đề nghị Admin kiểm tra và hoàn phí môi giới.");
        comp1.setEvidenceFiles("evidence_sample.txt");
        comp1.setStatus("Pending");
        complaintRepo.save(comp1);

        // 10. Sample Notifications
        Notification n1 = new Notification();
        n1.setUserId(parentUser.getUserId());
        n1.setContent("Gia sư Nguyễn Minh Anh đã ứng tuyển vào yêu cầu Toán học - Lớp 9 của bạn.");
        n1.setType("Match");
        n1.setTargetUrl("/sp/requests");
        notifRepo.save(n1);

        Notification n2 = new Notification();
        n2.setUserId(adminUser.getUserId());
        n2.setContent("Có 1 hồ sơ gia sư mới (Trần Hoàng Nam), 1 bài quảng cáo và 1 khiếu nại đang chờ xử lý.");
        n2.setType("System");
        n2.setTargetUrl("/admin/verify");
        notifRepo.save(n2);
    }
}
