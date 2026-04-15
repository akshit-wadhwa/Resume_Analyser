package com.resumeanalyser.backend.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.resumeanalyser.backend.dto.AnalysisResultDto;
import com.resumeanalyser.backend.dto.AnalysisStatusResponse;
import com.resumeanalyser.backend.model.User;
import com.resumeanalyser.backend.service.AdminService;
import com.resumeanalyser.backend.service.AnalysisService;
import com.resumeanalyser.backend.service.AnalysisState;
import com.resumeanalyser.backend.service.AnalysisStatus;
import com.resumeanalyser.backend.service.AuthService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/web")
public class WebMvcController {

    private static final String SESSION_USER_EMAIL = "userEmail";

    private final AuthService authService;
    private final AnalysisService analysisService;
    private final AdminService adminService;

    public WebMvcController(AuthService authService, AnalysisService analysisService, AdminService adminService) {
        this.authService = authService;
        this.analysisService = analysisService;
        this.adminService = adminService;
    }

    @GetMapping({"", "/"})
    public String rootRedirect() {
        return "redirect:/web/login";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam("email") String email,
            @RequestParam("password") String password,
            HttpSession session,
            Model model) {
        try {
            User user = authService.login(email, password);
            session.setAttribute(SESSION_USER_EMAIL, user.getEmail());
            return "redirect:/web/dashboard";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", "Invalid email or password.");
            return "login";
        }
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam("email") String email,
            @RequestParam("password") String password,
            HttpSession session,
            Model model) {
        try {
            User user = authService.register(email, password);
            session.setAttribute(SESSION_USER_EMAIL, user.getEmail());
            return "redirect:/web/dashboard";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            return "register";
        }
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        User user = requireUser(session);
        if (user == null) {
            return "redirect:/web/login";
        }

        List<AnalysisResultDto> history = analysisService.getUserAnalysisHistory(user.getId());
        model.addAttribute("user", user);
        model.addAttribute("historyCount", history.size());
        model.addAttribute("adminSummary", adminService.summary());
        return "dashboard";
    }

    @GetMapping("/upload")
    public String uploadPage(HttpSession session) {
        return requireUser(session) == null ? "redirect:/web/login" : "upload";
    }

    @PostMapping("/analyze")
    public String analyze(@RequestParam("resume") MultipartFile resume,
            @RequestParam(value = "jobFile", required = false) MultipartFile jobFile,
            @RequestParam(value = "jobText", required = false) String jobText,
            HttpSession session,
            Model model) {
        User user = requireUser(session);
        if (user == null) {
            return "redirect:/web/login";
        }

        try {
            String analysisId = analysisService.startAnalysis(user, resume, jobFile, jobText);
            return "redirect:/web/analyzing/" + analysisId;
        } catch (Exception ex) {
            model.addAttribute("error", ex.getMessage());
            return "upload";
        }
    }

    @GetMapping("/analyzing/{analysisId}")
    public String analyzing(@PathVariable("analysisId") String analysisId, HttpSession session, Model model) {
        if (requireUser(session) == null) {
            return "redirect:/web/login";
        }
        model.addAttribute("analysisId", analysisId);
        return "analyzing";
    }

    @GetMapping("/status/{analysisId}")
    public org.springframework.http.ResponseEntity<AnalysisStatusResponse> status(@PathVariable("analysisId") String analysisId,
            HttpSession session) {
        if (requireUser(session) == null) {
            return org.springframework.http.ResponseEntity.status(401).build();
        }

        AnalysisState state = analysisService.getStatus(analysisId);
        if (state == null) {
            return org.springframework.http.ResponseEntity.notFound().build();
        }

        AnalysisResultDto result = null;
        if (state.getStatus() == AnalysisStatus.COMPLETED) {
            result = state.getResult();
        }

        return org.springframework.http.ResponseEntity.ok(new AnalysisStatusResponse(
                state.getStatus().name(),
                result,
                state.getErrorMessage()));
    }

    @GetMapping("/history")
    public String history(HttpSession session, Model model) {
        User user = requireUser(session);
        if (user == null) {
            return "redirect:/web/login";
        }

        model.addAttribute("history", analysisService.getUserAnalysisHistory(user.getId()));
        return "history";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/web/login";
    }

    private User requireUser(HttpSession session) {
        Object userEmail = session.getAttribute(SESSION_USER_EMAIL);
        if (userEmail == null) {
            return null;
        }
        try {
            return authService.getUserByEmail(String.valueOf(userEmail));
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }
}
