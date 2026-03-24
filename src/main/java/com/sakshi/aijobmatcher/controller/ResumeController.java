package com.sakshi.aijobmatcher.controller;

import com.sakshi.aijobmatcher.dto.ResumeUploadResponse;
import com.sakshi.aijobmatcher.enums.Section;
import com.sakshi.aijobmatcher.service.ResumeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * REST controller for all resume-related endpoints.
 *
 * <p>Follows strict MVC: this controller contains NO business logic.
 * Every operation is delegated entirely to {@link ResumeService}.
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/resumes")
public class ResumeController {

    private final ResumeService resumeService;

    // ─────────────────────────────────────────────────────────────────────────
    // Primary endpoint
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Upload a resume file for a given user.
     *
     * <p><strong>Flow:</strong>
     * <ol>
     *   <li>Accept {@code userId} and {@code file} from the multipart form.</li>
     *   <li>Delegate to {@link ResumeService#processResume(Long, MultipartFile)}.</li>
     *   <li>Return the {@link ResumeUploadResponse} DTO on success.</li>
     * </ol>
     *
     * <p>Error responses are handled automatically by the custom exception classes:
     * <ul>
     *   <li>{@code 404} — user not found</li>
     *   <li>{@code 500} — Tika/IO failure</li>
     * </ul>
     *
     * @param userId ID of the user who owns this resume
     * @param file   the resume file (PDF, DOCX, etc.)
     * @return HTTP 200 with {@link ResumeUploadResponse}
     */
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ResumeUploadResponse> uploadResume(
            @RequestParam("userId") Long userId,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "resumeName", required = false) String resumeName) {

        log.info("POST /resumes/upload — userId={}, fileName={}", userId, file.getOriginalFilename());

        // fallback if name not provided
        if (resumeName == null || resumeName.isBlank()) {
            resumeName = file.getOriginalFilename();
        }

        ResumeUploadResponse response = resumeService.processResume(userId, file, resumeName);

        return ResponseEntity.ok(response);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Debug / development endpoint (kept for testing during development)
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Parse a resume and return the raw structured sections WITHOUT persisting
     * anything to the database. Useful during development and debugging.
     *
     * @param file the resume file
     * @return HTTP 200 with a map of section name → content
     */
    @PostMapping(value = "/parse", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Object>> parseResume(
            @RequestParam("file") MultipartFile file) {

        log.info("POST /resumes/parse — fileName={}", file.getOriginalFilename());

        Map<Section, Object> sections = resumeService.parseResumeOnly(file);

        // Convert enum keys to strings for clean JSON serialization
        Map<String, Object> response = new LinkedHashMap<>();
        sections.forEach((k, v) -> response.put(k.name(), v));

        return ResponseEntity.ok(response);
    }
}