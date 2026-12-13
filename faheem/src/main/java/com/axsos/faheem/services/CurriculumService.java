package com.axsos.faheem.services;

import static java.nio.charset.StandardCharsets.US_ASCII;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.axsos.faheem.models.CurriculumFile;
import com.axsos.faheem.models.Subject;
import com.axsos.faheem.models.Topic;
import com.axsos.faheem.repositories.AssessmentRepository;
import com.axsos.faheem.repositories.CurriculumFileRepository;
import com.axsos.faheem.repositories.SubjectRepository;
import com.axsos.faheem.repositories.TeacherRepository;
import com.axsos.faheem.repositories.TopicRepository;

@Service
public class CurriculumService {
    private static final long MAX_BYTES = 20L * 1024 * 1024;
    private static final int MAX_FILES = 10;
    private final SubjectRepository subjects;
    private final TeacherRepository teachers;
    private final TopicRepository topics;
    private final CurriculumFileRepository files;
    private final AssessmentRepository assessments;

    public CurriculumService(SubjectRepository subjects, TeacherRepository teachers, TopicRepository topics,
            CurriculumFileRepository files, AssessmentRepository assessments) {
        this.subjects = subjects;
        this.teachers = teachers;
        this.topics = topics;
        this.files = files;
        this.assessments = assessments;
    }

    // Restored from master (88fe7b0): merge b15be04 had left create() half
    // merged and dropped reuse(), edit(), availableName() and delete(),
    // which TeacherCurriculumController still calls. Difficulty is left out,
    // since fce8313 removed it.
    @Transactional
    public Subject create(Long teacherId, String name, String description, List<MultipartFile> uploads) {
        Subject subject = newSubject(teacherId, name, description);
        // The curriculum is optional when creating a subject.
        if (uploads.stream().anyMatch(file -> !file.isEmpty())) saveUploads(subject, uploads);
        return subject;
    }

    // Copies another teacher's subject name and topic names into a new
    // subject owned by this teacher.
    @Transactional
    public Subject reuse(Long teacherId, Long sourceId) {
        Subject source = subjects.findById(sourceId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Subject not found."));
        Subject subject = newSubject(teacherId, source.getName(), "");
        for (Topic sourceTopic : topics.findBySubjectIdOrderByIdAsc(sourceId)) {
            Topic topic = new Topic();
            topic.setSubject(subject);
            topic.setName(sourceTopic.getName());
            topic.setDescription("");
            topics.save(topic);
        }
        return subject;
    }

    private Subject newSubject(Long teacherId, String name, String description) {
        var teacher = teachers.findLockedById(teacherId).orElseThrow();
        Subject subject = new Subject();
        subject.useTeacherScopedName(availableName(teacherId, null, name));
        subject.setDescription(optional(description, 500, "Description"));
        subject.setTeacher(teacher);
        return subjects.save(subject);
    }

    @Transactional
    public void edit(Long teacherId, Long subjectId, String name, String description) {
        teachers.findLockedById(teacherId).orElseThrow();
        Subject subject = ownedSubject(teacherId, subjectId);
        subject.setDisplayName(availableName(teacherId, subjectId, name));
        subject.setDescription(optional(description, 500, "Description"));
    }

    // A teacher cannot have two subjects with the same name. subjectId is
    // the subject being renamed (null for a new one), so it is not compared
    // with itself.
    private String availableName(Long teacherId, Long subjectId, String name) {
        String cleaned = required(name, 80, "Subject name");
        if (subjects.findByTeacherIdOrderByNameAsc(teacherId).stream().anyMatch(subject ->
                !subject.getId().equals(subjectId) && subject.getName().equalsIgnoreCase(cleaned))) {
            throw new IllegalArgumentException("You already have a subject with that name.");
        }
        return cleaned;
    }

    @Transactional
    public void delete(Long teacherId, Long subjectId) {
        teachers.findLockedById(teacherId).orElseThrow();
        Subject subject = ownedSubject(teacherId, subjectId);
        if (!subject.getStudents().isEmpty() || assessments.existsBySubjectId(subjectId)) {
            throw new IllegalArgumentException("Subjects with student assignments or assessments cannot be deleted.");
        }
        files.deleteAll(files.findBySubjectIdOrderByIdAsc(subjectId));
        subjects.delete(subject);
    }

    @Transactional
    public void addTopic(Long teacherId, Long subjectId, String name, String description) {
        teachers.findLockedById(teacherId).orElseThrow();
        Subject subject = ownedSubject(teacherId, subjectId);
        name = required(name, 100, "Topic name");
        if (topics.existsBySubjectIdAndNameIgnoreCase(subject.getId(), name)) {
            throw new IllegalArgumentException("This subject already has a topic with that name.");
        }
        Topic topic = new Topic();
        topic.setSubject(subject);
        topic.setName(name);
        topic.setDescription(optional(description, 500, "Description"));
        topics.save(topic);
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

    @Transactional
    public void editTopic(Long teacherId, Long subjectId, Long topicId, String name, String description) {
        teachers.findLockedById(teacherId).orElseThrow();
        ownedSubject(teacherId, subjectId);
        Topic topic = topicInSubject(subjectId, topicId);
        String cleaned = required(name, 100, "Topic name");
        if (topics.existsBySubjectIdAndNameIgnoreCaseAndIdNot(subjectId, cleaned, topicId)) {
            throw new IllegalArgumentException("This subject already has a topic with that name.");
        }
        topic.setName(cleaned);
        topic.setDescription(optional(description, 500, "Description"));
    }

    @Transactional
    public void deleteTopic(Long teacherId, Long subjectId, Long topicId) {
        teachers.findLockedById(teacherId).orElseThrow();
        Subject subject = ownedSubject(teacherId, subjectId);
        Topic topic = topicInSubject(subjectId, topicId);
        if (!topic.getQuestions().isEmpty()) {
            throw new IllegalArgumentException("Topics with questions cannot be deleted.");
        }
        subject.getTopics().remove(topic);
        topics.delete(topic);
    }

    private Topic topicInSubject(Long subjectId, Long topicId) {
        return topics.findByIdAndSubjectId(topicId, subjectId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Topic not found."));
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
