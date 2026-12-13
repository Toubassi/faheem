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
import com.axsos.faheem.repositories.AssessmentRepository;
import com.axsos.faheem.repositories.CurriculumFileRepository;
import com.axsos.faheem.repositories.SubjectRepository;
import com.axsos.faheem.repositories.TeacherRepository;

@Service
/*
 * The teacher's own subjects: create, rename, delete and upload the
 * curriculum (PDF or pictures) that Gemini reads for practice and drafts.
 * Topics were removed: a subject is the smallest unit now.
 */
public class CurriculumService {
    private static final long MAX_BYTES = 20L * 1024 * 1024;
    private static final int MAX_FILES = 10;
    private final SubjectRepository subjectRepo;
    private final TeacherRepository teacherRepo;
    private final CurriculumFileRepository curriculumFileRepo;
    private final AssessmentRepository assessmentRepo;

    public CurriculumService(SubjectRepository subjectRepo, TeacherRepository teacherRepo,
            CurriculumFileRepository curriculumFileRepo, AssessmentRepository assessmentRepo) {
        this.subjectRepo = subjectRepo;
        this.teacherRepo = teacherRepo;
        this.curriculumFileRepo = curriculumFileRepo;
        this.assessmentRepo = assessmentRepo;
    }

    @Transactional
    public Subject create(Long teacherId, String name, String description, List<MultipartFile> uploads) {
        Subject subject = newSubject(teacherId, name, description);
        // The curriculum is optional when creating a subject.
        if (uploads.stream().anyMatch(file -> !file.isEmpty())) saveUploads(subject, uploads);
        return subject;
    }

    private Subject newSubject(Long teacherId, String name, String description) {
        var teacher = teacherRepo.findLockedById(teacherId).orElseThrow();
        Subject subject = new Subject();
        subject.useTeacherScopedName(availableName(teacherId, null, name));
        subject.setDescription(optional(description, 500, "Description"));
        subject.setTeacher(teacher);
        return subjectRepo.save(subject);
    }

    @Transactional
    public void edit(Long teacherId, Long subjectId, String name, String description) {
        teacherRepo.findLockedById(teacherId).orElseThrow();
        Subject subject = ownedSubject(teacherId, subjectId);
        subject.setDisplayName(availableName(teacherId, subjectId, name));
        subject.setDescription(optional(description, 500, "Description"));
    }

    // A teacher cannot have two subjects with the same name. subjectId is
    // the subject being renamed (null for a new one), so it is not compared
    // with itself.
    private String availableName(Long teacherId, Long subjectId, String name) {
        String cleaned = required(name, 80, "Subject name");
        if (subjectRepo.findByTeacherIdOrderByNameAsc(teacherId).stream().anyMatch(subject ->
                !subject.getId().equals(subjectId) && subject.getName().equalsIgnoreCase(cleaned))) {
            throw new IllegalArgumentException("You already have a subject with that name.");
        }
        return cleaned;
    }

    @Transactional
    public void delete(Long teacherId, Long subjectId) {
        teacherRepo.findLockedById(teacherId).orElseThrow();
        Subject subject = ownedSubject(teacherId, subjectId);
        if (!subject.getStudents().isEmpty() || assessmentRepo.existsBySubjectId(subjectId)) {
            throw new IllegalArgumentException("Subjects with student assignments or assessments cannot be deleted.");
        }
        curriculumFileRepo.deleteAll(curriculumFileRepo.findBySubjectIdOrderByIdAsc(subjectId));
        subjectRepo.delete(subject);
    }

    @Transactional
    public void upload(Long teacherId, Long subjectId, List<MultipartFile> uploads) {
        teacherRepo.findLockedById(teacherId).orElseThrow();
        Subject subject = ownedSubject(teacherId, subjectId);
        if (curriculumFileRepo.countBySubjectId(subjectId) != 0) {
            throw new IllegalArgumentException("This subject already has a curriculum.");
        }
        saveUploads(subject, uploads);
    }

    // the teacher's subjects, A-Z
    public List<Subject> subjectsOf(Long teacherId) {
        return subjectRepo.findByTeacherIdOrderByNameAsc(teacherId);
    }

    public long fileCount(Long subjectId) {
        return curriculumFileRepo.countBySubjectId(subjectId);
    }

    public Subject ownedSubject(Long teacherId, Long subjectId) {
        return subjectRepo.findByIdAndTeacherId(subjectId, teacherId)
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

    private void saveUploads(Subject subject, List<MultipartFile> uploads) {
        List<MultipartFile> selected = uploads.stream().filter(file -> !file.isEmpty()).toList();
        if (selected.isEmpty() || selected.size() > MAX_FILES
                || selected.stream().mapToLong(MultipartFile::getSize).sum() > MAX_BYTES) {
            throw new IllegalArgumentException("Upload 1 to 10 curriculum files, totaling at most 20 MB.");
        }
        for (MultipartFile upload : selected) {
            try {
                byte[] bytes = upload.getBytes();
                curriculumFileRepo.save(new CurriculumFile(subject, mediaType(bytes), bytes));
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
