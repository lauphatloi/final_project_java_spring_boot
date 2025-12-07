package com.example.admin.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Document(collection = "posts")
@Data
public class Post {
    @Id
    private String id;
    private String title;
    private String shortDescription;
    private String content;
    private String imageUrl;
    private String category;
    private String authorName;
    private Date createdAt;
}
