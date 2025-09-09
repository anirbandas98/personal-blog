package com.example.post.controller;
import com.example.post.model.Post;
import com.example.post.repository.PostRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/posts")
public class PostController {
    @Autowired PostRepository repo;

    @GetMapping
    public List<Post> all() { return repo.findAll(); }

    @GetMapping("/{id}")
    public ResponseEntity<Post> get(@PathVariable String id){
        return repo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Post p, Principal principal){
        if (principal == null) return ResponseEntity.status(401).build();
        p.setAuthor(principal.getName());
        p.setCreatedAt(Instant.now());
        return ResponseEntity.ok(repo.save(p));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable String id, @RequestBody Post p, Principal principal){
        return repo.findById(id).map(existing -> {
            if (!existing.getAuthor().equals(principal.getName())) return ResponseEntity.status(403).build();
            existing.setTitle(p.getTitle());
            existing.setContent(p.getContent());
            repo.save(existing);
            return ResponseEntity.ok(existing);
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable String id, Principal principal){
        return repo.findById(id).map(existing -> {
            if (!existing.getAuthor().equals(principal.getName())) return ResponseEntity.status(403).build();
            repo.delete(existing);
            return ResponseEntity.ok(Map.of("message","deleted"));
        }).orElse(ResponseEntity.notFound().build());
    }
}
