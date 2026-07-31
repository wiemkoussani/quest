package com.africinvest.erp.domain.forum;


import lombok.Data;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Data
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private String name;


    @Column
    private int commentCount;

    @Column
    private String lastComment;

    @OneToMany(targetEntity = Post.class)
    private List<Post> posts;

}
