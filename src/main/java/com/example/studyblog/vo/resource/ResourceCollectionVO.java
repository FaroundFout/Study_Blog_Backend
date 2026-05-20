package com.example.studyblog.vo.resource;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ResourceCollectionVO {

    private Long id;
    private String name;
    private String slug;
    private String description;
    private Integer sort;
    private Long itemCount;
    private LocalDateTime createdAt;
    private List<ResourceItemVO> items;
}
