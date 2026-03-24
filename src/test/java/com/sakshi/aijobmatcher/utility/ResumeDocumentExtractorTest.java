package com.sakshi.aijobmatcher.utility;


import com.sakshi.aijobmatcher.Utility.ResumeDocumentExtractor;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.*;

public class ResumeDocumentExtractorTest {

    @Test
    void shouldExtractTextFromResume() throws Exception {

        ClassPathResource resource = new ClassPathResource("SakshiSinhaResume.pdf");

        byte[] fileBytes;
        try (InputStream is = resource.getInputStream()) {
            fileBytes = is.readAllBytes();
        }

        String text = ResumeDocumentExtractor.extractContent(fileBytes);

        assertNotNull(text);
        assertFalse(text.isEmpty());

        System.out.println("Extracted Text:\n" + text);
    }

    @Test
    void shouldDetectFileType() throws Exception {

        ClassPathResource resource = new ClassPathResource("SakshiSinhaResume.pdf");

        byte[] fileBytes;
        try (InputStream is = resource.getInputStream()) {
            fileBytes = is.readAllBytes();
        }

        String type = ResumeDocumentExtractor.detectDocType(fileBytes);

        assertEquals("application/pdf", type);
    }
}
