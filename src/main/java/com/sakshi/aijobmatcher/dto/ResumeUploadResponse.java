package com.sakshi.aijobmatcher.dto;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

/**
 * DTO returned by POST /resumes/upload after a successful resume processing.
 * Carries a summary of the resume ID, owning user, and all matched skills.
 */
@Getter
@Builder
public class ResumeUploadResponse {

    /** ID of the saved Resume entity. */
    private Long resumeId;

    /** ID of the user this resume belongs to. */
    private Long userId;

    /** Total number of distinct skills matched from the resume text. */
    private int matchedSkillCount;

    /** Names of all skills that were matched (canonical DB names). */
    private List<String> matchedSkills;

    /** Human-readable status message. */
    private String message;
}
