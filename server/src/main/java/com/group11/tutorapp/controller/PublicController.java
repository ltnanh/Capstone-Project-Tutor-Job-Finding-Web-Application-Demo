package com.group11.tutorapp.controller;

import com.group11.tutorapp.model.*;
import com.group11.tutorapp.repository.*;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api/public")
public class PublicController {
    private final TutoringRequestRepository requestRepo;
    private final PromotionalPostRepository postRepo;
    private final TutorProfileRepository profileRepo;
    private final TutorRepository tutorRepo;
    private final UserRepository userRepo;
    private final ReviewRepository reviewRepo;

    public PublicController(TutoringRequestRepository requestRepo, PromotionalPostRepository postRepo,
                            TutorProfileRepository profileRepo, TutorRepository tutorRepo,
                            UserRepository userRepo, ReviewRepository reviewRepo) {
        this.requestRepo = requestRepo;
        this.postRepo = postRepo;
        this.profileRepo = profileRepo;
        this.tutorRepo = tutorRepo;
        this.userRepo = userRepo;
        this.reviewRepo = reviewRepo;
    }

    // V_Homepage
    @GetMapping("/homepage")
    public Map<String, Object> getHomepage() {
        List<TutoringRequest> openRequests = requestRepo.findByStatusOrderByCreatedAtDesc("Open");
        List<Map<String, Object>> featuredPosts = postRepo
                .findByStatusOrderByIsFeaturedDescCreatedAtDesc("Published")
                .stream().limit(6).map(this::enrichPost).toList();
        return Map.of(
            "latestRequests", openRequests.stream().limit(6).toList(),
            "featuredPosts", featuredPosts
        );
    }

    // SP7: Browse Tutor Posts & Search Tutors
    @GetMapping("/posts")
    public List<Map<String, Object>> searchPosts(
            @RequestParam(required = false, defaultValue = "") String keyword,
            @RequestParam(required = false, defaultValue = "") String subject,
            @RequestParam(required = false, defaultValue = "") String area,
            @RequestParam(required = false, defaultValue = "0") double minRating) {
        String kw = keyword.toLowerCase().trim();
        String subj = subject.toLowerCase().trim();
        String ar = area.toLowerCase().trim();

        return postRepo.findByStatusOrderByIsFeaturedDescCreatedAtDesc("Published")
                .stream()
                .map(this::enrichPost)
                .filter(p -> {
                    String blob = (p.get("title") + " " + p.get("qualifications") + " " + p.get("services")
                            + " " + p.get("tutorName") + " " + p.get("subjects")).toLowerCase();
                    if (!kw.isEmpty() && !blob.contains(kw)) return false;
                    if (!subj.isEmpty() && !blob.contains(subj)) return false;
                    if (!ar.isEmpty() && !String.valueOf(p.get("preferredAreas")).toLowerCase().contains(ar)
                            && !String.valueOf(p.get("services")).toLowerCase().contains(ar)) return false;
                    double rating = ((BigDecimal) p.get("averageRating")).doubleValue();
                    return rating >= minRating;
                })
                .toList();
    }

    // SP7: Tutor Detail + Reviews
    @GetMapping("/tutors/{tutorId}")
    public Map<String, Object> getTutorDetail(@PathVariable String tutorId) {
        User u = userRepo.findById(tutorId).orElseThrow(() -> new IllegalArgumentException("Không tìm thấy gia sư."));
        Tutor t = tutorRepo.findById(tutorId).orElse(new Tutor());
        TutorProfile tp = profileRepo.findByTutorId(tutorId).orElse(new TutorProfile());
        List<Map<String, Object>> reviews = reviewRepo.findByTutorIdOrderByCreatedAtDesc(tutorId).stream().map(r -> {
            Map<String, Object> rm = new LinkedHashMap<>();
            rm.put("reviewId", r.getReviewId());
            rm.put("rating", r.getRating());
            rm.put("feedback", r.getFeedback());
            rm.put("createdAt", r.getCreatedAt());
            rm.put("reviewerName", userRepo.findById(r.getStudentParentId()).map(User::getFullName).orElse("Học viên"));
            return rm;
        }).toList();

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("tutorId", tutorId);
        res.put("fullName", u.getFullName());
        res.put("location", u.getLocation());
        res.put("averageRating", t.getAverageRating());
        res.put("totalReviews", t.getTotalReviews());
        res.put("profile", tp);
        res.put("reviews", reviews);
        return res;
    }

    private Map<String, Object> enrichPost(PromotionalPost p) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("postId", p.getPostId());
        m.put("tutorId", p.getTutorId());
        m.put("title", p.getTitle());
        m.put("qualifications", p.getQualifications());
        m.put("experience", p.getExperience());
        m.put("achievements", p.getAchievements());
        m.put("services", p.getServices());
        m.put("isFeatured", p.getIsFeatured());
        m.put("status", p.getStatus());
        m.put("createdAt", p.getCreatedAt());

        User u = userRepo.findById(p.getTutorId()).orElse(null);
        Tutor t = tutorRepo.findById(p.getTutorId()).orElse(null);
        TutorProfile tp = profileRepo.findByTutorId(p.getTutorId()).orElse(null);
        m.put("tutorName", u != null ? u.getFullName() : "Gia sư");
        m.put("averageRating", t != null ? t.getAverageRating() : BigDecimal.ZERO);
        m.put("totalReviews", t != null ? t.getTotalReviews() : 0);
        m.put("subjects", tp != null ? tp.getSubjects() : "");
        m.put("preferredAreas", tp != null ? tp.getPreferredAreas() : "");
        m.put("availability", tp != null ? tp.getAvailability() : "");
        m.put("verificationStatus", tp != null ? tp.getVerificationStatus() : "Pending");
        return m;
    }
}
