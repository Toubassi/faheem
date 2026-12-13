package com.axsos.faheem.services;

import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import com.axsos.faheem.repositories.CurriculumFileRepository;

@Service
public class CurriculumMaterialService {
    private final CurriculumFileRepository curriculumFileRepo;

    public CurriculumMaterialService(CurriculumFileRepository curriculumFileRepo) {
        this.curriculumFileRepo = curriculumFileRepo;
    }

    // Attach the authorized subject's actual PDF and image bytes to the model request.
    public List<Map<String, Object>> attachments(Long subjectId) {
        var attachments = new ArrayList<Map<String, Object>>();
        for (var file : curriculumFileRepo.findBySubjectIdOrderByIdAsc(subjectId)) {
            attachments.add(Map.of("inlineData", Map.of("mimeType", file.getMediaType(),
                    "data", Base64.getEncoder().encodeToString(file.getContent()))));
        }
        return attachments;
    }
}
