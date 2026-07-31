package com.africinvest.erp.domain.forum;

import com.africinvest.erp.domain.chat.MessageDocument;
import com.africinvest.erp.domain.userManagement.AIUser;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.persistence.*;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity(name = "BlogComment")
@Data
@NoArgsConstructor
public class Comment {

    @ManyToMany(targetEntity = AIUser.class)
    private Set<AIUser> selectedMentionUser;
    @ElementCollection
    private List<CommentReaction> reactions;

    @ElementCollection
    private Set<MessageDocument> documents = new HashSet<>();

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "Text")
    private String content;

    @Column
    private Date dateTimeCreation;

    @OneToOne(mappedBy = "lastComment")
    private Post post;

    @ManyToOne(fetch = FetchType.LAZY)
    private AIUser author;

    @OneToMany(targetEntity = Comment.class, cascade = CascadeType.REMOVE, orphanRemoval = true)
    private List<Comment> replies;

    public Comment(String content, Date dateTimeCreation, Post post, AIUser author) {
        this.content = content;
        this.dateTimeCreation = dateTimeCreation;
        this.post = post;
        this.author = author;
    }
}