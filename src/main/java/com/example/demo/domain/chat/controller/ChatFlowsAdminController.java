package com.example.demo.domain.chat.controller;

import com.example.demo.domain.chat.dto.admin.ChatFlowsAdminCreateRequest;
import com.example.demo.domain.chat.dto.admin.ChatFlowsAdminResponse;
import com.example.demo.domain.chat.dto.admin.ChatFlowsAdminUpdateRequest;
import com.example.demo.domain.chat.service.ChatFlowsAdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/chatTalk/admin/flows")
@PreAuthorize("hasAnyAuthority('ROLE_ADMIN_COUNSEL','ROLE_ADMIN_MASTER')")
public class ChatFlowsAdminController {

    private final ChatFlowsAdminService chatFlowsAdminService;

    @GetMapping("/node-types")
    public ResponseEntity<List<String>> nodeTypes() {
        return ResponseEntity.ok(chatFlowsAdminService.getNodeTypes());
    }

    @GetMapping("/root")
    public ResponseEntity<List<ChatFlowsAdminResponse>> root() {
        return ResponseEntity.ok(chatFlowsAdminService.getRoot());
    }

    @GetMapping("/children/{parentId}")
    public ResponseEntity<List<ChatFlowsAdminResponse>> children(@PathVariable Long parentId) {
        return ResponseEntity.ok(chatFlowsAdminService.getChildren(parentId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ChatFlowsAdminResponse> get(@PathVariable Long id) {
        return ResponseEntity.ok(chatFlowsAdminService.getOne(id));
    }

    @PostMapping
    public ResponseEntity<ChatFlowsAdminResponse> create(@Valid @RequestBody ChatFlowsAdminCreateRequest req) {
        return ResponseEntity.ok(chatFlowsAdminService.create(req));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ChatFlowsAdminResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody ChatFlowsAdminUpdateRequest req
    ) {
        return ResponseEntity.ok(chatFlowsAdminService.update(id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        chatFlowsAdminService.delete(id);
        return ResponseEntity.noContent().build();
    }
}