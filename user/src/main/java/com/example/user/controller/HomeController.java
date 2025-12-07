package com.example.user.controller;

import com.example.user.model.Category;
import com.example.user.model.Comment;
import com.example.user.model.Post;
import com.example.user.repository.CategoryRepository;
import com.example.user.repository.CommentRepository;
import com.example.user.repository.PostRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@Controller
public class HomeController {

    @Autowired private PostRepository postRepo;
    @Autowired private CategoryRepository categoryRepo;
    @Autowired private CommentRepository commentRepo;

    // Common method to load categories for the Navbar (Requirement B)
    @ModelAttribute
    public void addGlobalAttributes(Model model) {
        model.addAttribute("categories", categoryRepo.findAll());
    }

    // 1. HOME PAGE (List Public Posts)
    @GetMapping("/")
    public String home(Model model) {
        List<Post> posts = postRepo.findAll();
        model.addAttribute("posts", posts);

        // Editor's Pick (Just taking the first 3 for demo)
        model.addAttribute("featured", posts.stream().limit(3).toList());

        return "index";
    }

    // 2. SEARCH (Requirement A)
    @GetMapping("/search")
    public String search(@RequestParam String keyword, Model model) {
        List<Post> results = postRepo.findByTitleContainingIgnoreCase(keyword);
        model.addAttribute("posts", results);
        model.addAttribute("keyword", keyword);
        return "index"; // Reuse index to show results
    }

    // 3. FILTER BY CATEGORY (Requirement A & B)
    @GetMapping("/category/{name}")
    public String byCategory(@PathVariable String name, Model model) {
        List<Post> results = postRepo.findByCategory(name);
        model.addAttribute("posts", results);
        model.addAttribute("categoryName", name);
        return "index";
    }

    // 4. POST DETAIL & COMMENTS (Requirement A)
    @GetMapping("/post/{id}")
    public String postDetail(@PathVariable String id, Model model) {
        Post post = postRepo.findById(id).orElse(null);
        if(post == null) return "redirect:/";

        model.addAttribute("post", post);
        model.addAttribute("comments", commentRepo.findByPostId(id));
        model.addAttribute("newComment", new Comment());

        return "post-single"; // You need to create this template
    }

    // 5. SAVE COMMENT (Requirement A)
    @PostMapping("/post/{id}/comment")
    public String saveComment(@PathVariable String id, @ModelAttribute Comment comment) {
        comment.setPostId(id);
        comment.setCreatedAt(new Date());
        commentRepo.save(comment);
        return "redirect:/post/" + id;
    }
}