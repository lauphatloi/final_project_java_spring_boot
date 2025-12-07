package com.example.admin.controller;

import com.example.admin.model.Category;
import com.example.admin.model.Post;
import com.example.admin.model.User;
import com.example.admin.repository.CategoryRepository;
import com.example.admin.repository.CommentRepository;
import com.example.admin.repository.PostRepository;
import com.example.admin.repository.UserRepository;
import com.example.admin.util.JwtUtil;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.Date;
import java.util.Map;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired private PostRepository postRepo;
    @Autowired private CategoryRepository categoryRepo;
    @Autowired private UserRepository userRepo;
    @Autowired private CommentRepository commentRepo;
    @Autowired private JwtUtil jwtUtil;

    // ==========================================
    // 1. AUTHENTICATION (Login/Logout)
    // ==========================================
    @GetMapping("/login")
    public String loginPage() {
        return "admin/login";
    }

    @PostMapping("/login")
    public String loginSubmit(@RequestParam String username, @RequestParam String password, HttpServletResponse response, Model model) {
        User user = userRepo.findByUsername(username);

        if (user != null && user.getPassword().equals(password)) {
            // 1. Generate Token
            String token = jwtUtil.generateToken(username);

            // 2. Put Token in Cookie
            Cookie cookie = new Cookie("Authorization", token);
            cookie.setPath("/");     // Available for entire site
            cookie.setHttpOnly(true); // Security flag
            cookie.setMaxAge(60 * 60 * 10); // Expire in 10 hours

            // 3. Add Cookie to Response
            response.addCookie(cookie);

            return "redirect:/admin/dashboard";
        }
        model.addAttribute("error", "Invalid Username or Password");
        return "admin/login";
    }

    @GetMapping("/logout")
    public String logout(HttpServletResponse response) {
        Cookie cookie = new Cookie("Authorization", null);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        response.addCookie(cookie);
        return "redirect:/admin/login";
    }

    // ==========================================
    // 2. DASHBOARD & POSTS
    // ==========================================
    @GetMapping("/dashboard")
    public String showDashboard(Model model) {
        model.addAttribute("posts", postRepo.findAll());
        return "admin/dashboard"; // Matches templates/admin/dashboard.html
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("post", new Post());
        model.addAttribute("categories", categoryRepo.findAll());
        return "admin/create-post"; // Matches templates/admin/create-post.html
    }

    @GetMapping("/edit/{id}")
    public String editPost(@PathVariable String id, Model model) {
        Post post = postRepo.findById(id).orElse(null);
        model.addAttribute("post", post);
        model.addAttribute("categories", categoryRepo.findAll());
        return "admin/create-post";
    }

    @PostMapping("/save")
    public String savePost(@ModelAttribute Post post,
                           @RequestParam("imageFile") MultipartFile imageFile) throws IOException {

        // --- FIX 1: HANDLE EMPTY ID ---
        // If ID is empty string "", set it to null.
        // This forces MongoDB to generate a new unique ID.
        if (post.getId() != null && post.getId().trim().isEmpty()) {
            post.setId(null);
        }

        // --- Logic to keep old image if editing ---
        if (post.getId() != null) {
            // This is an Edit. Fetch old post to check image.
            Post oldPost = postRepo.findById(post.getId()).orElse(null);
            if (oldPost != null && imageFile.isEmpty()) {
                // User didn't upload new image, keep the old one
                post.setImageUrl(oldPost.getImageUrl());
                // Also keep the old date
                if (post.getCreatedAt() == null) {
                    post.setCreatedAt(oldPost.getCreatedAt());
                }
            }
        }

        // --- Handle New Image Upload ---
        if (!imageFile.isEmpty()) {
            String fileName = System.currentTimeMillis() + "_" + imageFile.getOriginalFilename();

            // CHANGE THIS: Use relative path "uploads/"
            Path uploadPath = Paths.get("uploads");

            if (!Files.exists(uploadPath)) Files.createDirectories(uploadPath);
            Files.copy(imageFile.getInputStream(), uploadPath.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);

            post.setImageUrl("/uploads/" + fileName);
        }

        // --- Handle Date (For New Posts) ---
        if (post.getCreatedAt() == null) {
            post.setCreatedAt(new Date());
        }

        // --- Handle Author ---
        post.setAuthorName("Admin");

        postRepo.save(post);
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/delete/{id}")
    public String deletePost(@PathVariable String id) {
        // If ID is valid, this works.
        // If ID was empty (like before), this function is never called (404).
        postRepo.deleteById(id);
        return "redirect:/admin/dashboard";
    }

    // ==========================================
    // 3. CATEGORIES & COMMENTS
    // ==========================================
    @GetMapping("/categories")
    public String listCategories(Model model) {
        model.addAttribute("categories", categoryRepo.findAll());
        model.addAttribute("newCategory", new Category());
        return "admin/categories";
    }

    @PostMapping("/categories/save")
    public String saveCategory(@ModelAttribute Category category) {
        categoryRepo.save(category);
        return "redirect:/admin/categories";
    }

    @GetMapping("/comments")
    public String listComments(Model model) {
        model.addAttribute("comments", commentRepo.findAll());
        return "admin/comments"; // Make sure you have comments.html in admin folder
    }

    // ==========================================
    // 4. AI FEATURE (API)
    // ==========================================
    @GetMapping("/api/ai-suggest")
    @ResponseBody
    public Map<String, String> getAiSuggestion(@RequestParam String topic) {
        String idea = "Topic: " + topic + ". Suggestion: Focus on bold colors and eco-friendly materials for 2025.";
        return Map.of("suggestion", idea);
    }
    // ==========================================
    // 5. MANAGE ADMIN ACCOUNTS (New Feature)
    // ==========================================

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("newUser", new User());
        return "admin/register"; // Matches templates/admin/register.html
    }

    @PostMapping("/register")
    public String registerAdmin(@ModelAttribute User user, Model model) {
        // 1. Check if username already exists
        User existing = userRepo.findByUsername(user.getUsername());
        if (existing != null) {
            model.addAttribute("message", "Error: Username already exists!");
            model.addAttribute("newUser", user); // Keep the data they typed
            return "admin/register";
        }

        // 2. Set default role
        user.setRole("ADMIN");

        // 3. Save to MongoDB
        userRepo.save(user);

        // 4. Show success message
        model.addAttribute("message", "Success! New Admin '" + user.getUsername() + "' created.");
        model.addAttribute("newUser", new User()); // Clear form
        return "admin/register";
    }
}