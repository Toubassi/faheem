package com.axsos.faheem.services;

import static java.nio.charset.StandardCharsets.US_ASCII;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.axsos.faheem.models.CurriculumFile;
import com.axsos.faheem.models.Difficulty;
import com.axsos.faheem.models.Subject;
import com.axsos.faheem.models.Topic;
import com.axsos.faheem.repositories.CurriculumFileRepository;
import com.axsos.faheem.repositories.SubjectRepository;
import com.axsos.faheem.repositories.TeacherRepository;
import com.axsos.faheem.repositories.TopicRepository;

@Service
public class CurriculumService {
    public static final List<String> TOPIC_CATALOG = List.of("Number sense", "Fractions and ratios", "Algebra",
            "Geometry", "Probability and statistics", "Cells and organisms", "Ecology", "Forces and motion",
            "Electricity", "Atoms and reactions", "Reading comprehension", "Grammar and writing",
            "World history", "Geography", "Algorithms and programming");
    private static final long MAX_BYTES = 20L * 1024 * 1024;
    private static final int MAX_FILES = 10;
    private final SubjectRepository subjects;
    private final TeacherRepository teachers;
    private final TopicRepository topics;
    private final CurriculumFileRepository files;

    public CurriculumService(SubjectRepository subjects, TeacherRepository teachers, TopicRepository topics,
            CurriculumFileRepository files) {
        this.subjects = subjects;
        this.teachers = teachers;
        this.topics = topics;
        this.files = files;
    }

    @Transactional
    public Subject create(Long teacherId, String name, String description, Set<String> selected, List<MultipartFile> uploads) {
        name = required(name, 80, "Subject name");
        description = optional(description, 500, "Description");
        checkCatalog(selected);
        var teacher = teachers.findLockedById(teacherId).orElseThrow();
        String subjectName = name;
        if (subjects.findByTeacherIdOrderByNameAsc(teacherId).stream()
                .anyMatch(subject -> subject.getName().equalsIgnoreCase(subjectName))) {
            throw new IllegalArgumentException("You already have a subject with that name.");
        }
        Subject subject = new Subject();
        subject.useTeacherScopedName(name);
        subject.setDescription(description);
        subject.setTeacher(teacher);
        subjects.save(subject);
        saveUploads(subject, uploads);
        saveCatalogTopics(subject, selected);
        return subject;
    }

    @Transactional
    public void addTopics(Long teacherId, Long subjectId, Set<String> selected, String customName, String description,
            Difficulty difficulty) {
        teachers.findLockedById(teacherId).orElseThrow();
        Subject subject = ownedSubject(teacherId, subjectId);
        checkCatalog(selected);
        saveCatalogTopics(subject, selected);
        if (!customName.isBlank()) {
            saveTopic(subject, required(customName, 100, "Topic name"),
                    optional(description, 500, "Description"), difficulty);
        }
        if (selected.isEmpty() && customName.isBlank()) throw new IllegalArgumentException("Choose or enter a topic.");
    }

    @Transactional
    public void upload(Long teacherId, Long subjectId, List<MultipartFile> uploads) {
        teachers.findLockedById(teacherId).orElseThrow();
        Subject subject = ownedSubject(teacherId, subjectId);
        if (files.countBySubjectId(subjectId) != 0) {
            throw new IllegalArgumentException("This subject already has a curriculum.");
        }
        saveUploads(subject, uploads);
    }

    public Subject ownedSubject(Long teacherId, Long subjectId) {
        return subjects.findByIdAndTeacherId(subjectId, teacherId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Subject not found."));
    }

    public static String required(String value, int max, String label) {
        String cleaned = optional(value, max, label);
        if (cleaned.isEmpty()) throw new IllegalArgumentException(label + " is required.");
        return cleaned;
    }

    public static String optional(String value, int max, String label) {
        String cleaned = value == null ? "" : value.strip();
        if (cleaned.length() > max) throw new IllegalArgumentException(label + " is too long.");
        return cleaned;
    }

    private void saveCatalogTopics(Subject subject, Set<String> selected) {
        TOPIC_CATALOG.stream().filter(selected::contains)
                .forEach(name -> saveTopic(subject, name, "", Difficulty.BEGINNER));
    }

    private void saveTopic(Subject subject, String name, String description, Difficulty difficulty) {
        if (topics.existsBySubjectIdAndNameIgnoreCase(subject.getId(), name)) return;
        Topic topic = new Topic();
        topic.setSubject(subject);
        topic.setName(name);
        topic.setDescription(description);
        topic.setDifficulty(difficulty);
        topics.save(topic);
    }

    private void checkCatalog(Set<String> selected) {
        if (!TOPIC_CATALOG.containsAll(selected)) throw new IllegalArgumentException("Choose topics from the catalog.");
    }

    private void saveUploads(Subject subject, List<MultipartFile> uploads) {
        List<MultipartFile> selected = uploads.stream().filter(file -> !file.isEmpty()).toList();
        if (selected.isEmpty() || selected.size() > MAX_FILES
                || selected.stream().mapToLong(MultipartFile::getSize).sum() > MAX_BYTES) {
            throw new IllegalArgumentException("Upload 1 to 10 curriculum files, totaling at most 20 MB.");
        }
        for (MultipartFile upload : selected) {
            try {
                byte[] bytes = upload.getBytes();
                files.save(new CurriculumFile(subject, mediaType(bytes), bytes));
            } catch (IOException exception) {
                throw new IllegalArgumentException("A curriculum file could not be read.");
            }
        }
    }

    private String mediaType(byte[] data) {
        if (startsWith(data, "%PDF-".getBytes(US_ASCII))) return "application/pdf";
        if (startsWith(data, new byte[]{(byte) 0xff, (byte) 0xd8, (byte) 0xff})) return "image/jpeg";
        if (startsWith(data, new byte[]{(byte) 0x89, 0x50, 0x4e, 0x47, 13, 10, 26, 10})) return "image/png";
        if (data.length >= 12 && startsWith(data, "RIFF".getBytes(US_ASCII))
                && Arrays.equals(data, 8, 12, "WEBP".getBytes(US_ASCII), 0, 4)) return "image/webp";
        throw new IllegalArgumentException("Curriculum files must be PDF, JPEG, PNG, or WebP.");
    }

    private boolean startsWith(byte[] data, byte[] signature) {
        return data.length >= signature.length
                && Arrays.equals(data, 0, signature.length, signature, 0, signature.length);
    }
}
