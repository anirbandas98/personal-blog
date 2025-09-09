package com.example.post.model;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.Instant;

@Data
@Document(collection = "posts")
public class Post {
    @Id private String id;
    private String title;
    private String content;
    private String author;
    private Instant createdAt;
    // getters/setters
}
