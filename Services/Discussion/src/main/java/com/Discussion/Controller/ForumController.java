package com.Discussion.Controller;

import com.Discussion.Model.Forum;
import com.Discussion.service.ForumService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/forums")
@Validated
@Slf4j
public class ForumController {

    private final ForumService forumService;


    @PostMapping
    public ResponseEntity<Forum> createForum(@Valid @RequestBody Forum forum){
        return ResponseEntity.ok(forumService.createForum(forum));
    }

    @GetMapping
    public ResponseEntity<List<Forum>> getAllForums(){
        return ResponseEntity.ok(forumService.getAllForums());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Forum> getForum(@PathVariable Long id){
        return forumService.getForum(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Forum> updateForum(@PathVariable Long id, @Valid @RequestBody Forum forum){
        return ResponseEntity.ok(forumService.updateForum(id, forum));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteForum(@PathVariable Long id){
        forumService.deleteForum(id);
        return ResponseEntity.ok().build();
    }

}
