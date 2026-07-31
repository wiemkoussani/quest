package com.africinvest.erp.dto.forum;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class CategoryDto {
    private Long id;

    private String name;

    private int commentCount;

    private String lastComment;

    private List<PostDto> posts;

}