package com.aimarketplace.aimarketplace.controller.admin;

import com.aimarketplace.aimarketplace.entity.ModelUpload;
import com.aimarketplace.aimarketplace.repository.ModelUploadRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
public class AdminModelController {
    private final ModelUploadRepository uploads;

    public AdminModelController(ModelUploadRepository uploads) {
        this.uploads = uploads;
    }

    @GetMapping("/uploads")
    public List<ModelUpload> pending() {
        return uploads.findByStatus("UPLOADED");
    }

    @PostMapping("/uploads/{id}/approve")
    public ModelUpload approve(@PathVariable String id, Authentication auth) {
        ModelUpload m = waiting(id);
        m.setStatus("APPROVED");
        return saveReview(m, auth);
    }

    @PostMapping("/uploads/{id}/reject")
    public ModelUpload reject(@PathVariable String id,
                              @RequestBody Map<String, String> body,
                              Authentication auth) {
        String reason = body.get("reason");
        if (reason == null || reason.isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "reason is required");
        ModelUpload m = waiting(id);
        m.setStatus("REJECTED");
        m.setRejectReason(reason);
        return saveReview(m, auth);
    }

    private ModelUpload waiting(String id) {
        ModelUpload m = uploads.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!"UPLOADED".equals(m.getStatus()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Not waiting for review");
        return m;
    }

    private ModelUpload saveReview(ModelUpload m, Authentication auth) {
        m.setReviewedBy(auth.getName());
        m.setReviewedAt(Instant.now());
        return uploads.save(m);
    }
}