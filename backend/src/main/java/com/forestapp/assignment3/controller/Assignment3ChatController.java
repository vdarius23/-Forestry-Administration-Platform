package com.forestapp.assignment3.controller;

import com.forestapp.assignment3.dto.ChatMessageResponse;
import com.forestapp.assignment3.dto.ChatPostRequest;
import com.forestapp.assignment3.dto.ChatPresenceResponse;
import com.forestapp.assignment3.service.Assignment3ChatService;
import com.forestapp.security.SecurityUtils;
import java.util.List;
import javax.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chat")
@PreAuthorize("hasAuthority('PERMISSION_ACCESS_GLOBAL_CHAT')")
public class Assignment3ChatController {

    private final Assignment3ChatService assignment3ChatService;

    public Assignment3ChatController(Assignment3ChatService assignment3ChatService) {
        this.assignment3ChatService = assignment3ChatService;
    }

    @GetMapping("/messages")
    public ResponseEntity<List<ChatMessageResponse>> getMessages(@RequestParam(defaultValue = "40") int limit) {
        return ResponseEntity.ok(assignment3ChatService.getRecentMessages(limit, SecurityUtils.currentUser()));
    }

    @GetMapping("/presence")
    public ResponseEntity<ChatPresenceResponse> getPresence() {
        return ResponseEntity.ok(assignment3ChatService.getPresence(SecurityUtils.currentUser()));
    }

    @PostMapping("/messages")
    public ResponseEntity<ChatMessageResponse> postMessage(@Valid @RequestBody ChatPostRequest request) {
        return ResponseEntity.ok(assignment3ChatService.postMessage(request, SecurityUtils.currentUser()));
    }
}
