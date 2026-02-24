package com.Discussion.Controller;

import com.Discussion.Model.ForumThread;
import com.Discussion.service.ThreadService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/forums/{forumsId}/threads")
@RequiredArgsConstructor
@Validated
@Slf4j
public class ThreadController {

    private final ThreadService threadService;

    @PostMapping
    public ResponseEntity<ForumThread> createThread(@PathVariable Long forumId, @Valid @RequestBody ForumThread forumThread) {
        return ResponseEntity.ok(threadService.createThread(forumId, forumThread));
    }

    @GetMapping
    public ResponseEntity<List<ForumThread>> getThread(@PathVariable Long forumId) {
        return ResponseEntity.ok(threadService.getThreadsByForum(forumId));
    }

    @GetMapping("/pinned")
    public ResponseEntity<List<ForumThread>> getPinnedThreads(@PathVariable Long forumId){
        return ResponseEntity.ok(threadService.getPinnedThreads(forumId));
    }


    @PostMapping("/{threadId}/like")
    public ResponseEntity<ForumThread> likeThread(
            @PathVariable Long threadId,
            @RequestParam Long userId) {
        return ResponseEntity.ok(threadService.likeThread(threadId, userId));
    }

    @PostMapping("/{threadId}/pin")
    public ResponseEntity<ForumThread> pinThread(
            @PathVariable Long threadId,
            @RequestParam Boolean pinned) {
        return ResponseEntity.ok(threadService.pinThread(threadId, pinned));
    }

    @PostMapping("/{threadId}/lock")
    public ResponseEntity<ForumThread> lockThread(
            @PathVariable Long threadId,
            @RequestParam Boolean locked) {
        return ResponseEntity.ok(threadService.lockThread(threadId, locked));
    }

    @GetMapping("/search")
    public ResponseEntity<List<ForumThread>> searchThreads(@RequestParam String query) {
        return ResponseEntity.ok(threadService.searchThreads(query));
    }
}
