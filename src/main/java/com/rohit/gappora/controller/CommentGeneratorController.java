package com.rohit.gappora.controller;

import com.rohit.gappora.domain.dto.CommentRequest;
import com.rohit.gappora.service.CommentGeneratorService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(path ="api/v1/comment")
@AllArgsConstructor
@CrossOrigin(origins = "*")
public class CommentGeneratorController {

    private final CommentGeneratorService commentGeneratorService;

    @PostMapping("/generate")
    public ResponseEntity<String> generateComment(
            @RequestBody CommentRequest commentRequest){

        String res = commentGeneratorService.GenerateComment(commentRequest);
        return ResponseEntity.ok(res);
    }
}
