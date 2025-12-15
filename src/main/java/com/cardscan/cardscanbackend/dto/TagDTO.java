package com.cardscan.cardscanbackend.dto;

import com.cardscan.cardscanbackend.entity.TagCategory;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.UUID;

@Data
@AllArgsConstructor
public class TagDTO {
    private UUID tagId;
    private String name;
    private TagCategory category;
}