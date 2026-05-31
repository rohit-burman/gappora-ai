package com.rohit.gappora.domain.dto;

import lombok.Data;

@Data
public class CommentRequest {
    private String postContent;
    private String tone;
    private String userDraft;

}
