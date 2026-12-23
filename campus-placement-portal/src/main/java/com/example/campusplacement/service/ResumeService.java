package com.example.campusplacement.service;

import com.example.campusplacement.entity.Resume;
import com.example.campusplacement.entity.Student;
import com.example.campusplacement.repository.ResumeRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.*;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ResumeService {

    private static final long MAX_FILE_SIZE = 5L * 1024L * 1024L; // 5 MB

    private final ResumeRepository resumeRepository;
    private final Path uploadDir;

    public ResumeService(ResumeRepository resumeRepository,
                         @Value("${app.upload.dir:uploads/resumes}") String uploadDirPath) {
        this.resumeRepository = resumeRepository;
        this.uploadDir = Paths.get(uploadDirPath).toAbsolutePath().normalize();
    }

    @Transactional
    public Resume storeResume(Student student, MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please select a PDF file to upload.");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("Resume file size must not exceed 5 MB.");
        }

        String originalName = StringUtils.cleanPath(
                file.getOriginalFilename() != null ? file.getOriginalFilename() : "resume.pdf"
        );
        if (!originalName.toLowerCase().endsWith(".pdf")) {
            throw new IllegalArgumentException("Only PDF files (.pdf) are allowed for resume upload.");
        }
        String contentType = file.getContentType();
        if (contentType != null && !contentType.equalsIgnoreCase("application/pdf")
                && !contentType.equalsIgnoreCase("application/octet-stream")) {
            throw new IllegalArgumentException("Invalid file content type. Please upload a valid PDF document.");
        }

        // Validate PDF magic header bytes (%PDF-) to prevent disguised executable/text uploads
        try (InputStream headerStream = file.getInputStream()) {
            byte[] header = new byte[5];
            int bytesRead = headerStream.read(header);
            String signature = bytesRead > 0 ? new String(header, 0, bytesRead, java.nio.charset.StandardCharsets.US_ASCII) : "";
            if (!signature.startsWith("%PDF-")) {
                throw new IllegalArgumentException("Uploaded file is not a valid PDF document.");
            }
        }

        Files.createDirectories(uploadDir);

        String storedName = "student_" + student.getId() + "_" + UUID.randomUUID() + ".pdf";
        Path targetPath = uploadDir.resolve(storedName).normalize();
        if (!targetPath.startsWith(uploadDir)) {
            throw new SecurityException("Invalid file destination path.");
        }

        try (InputStream in = file.getInputStream()) {
            Files.copy(in, targetPath, StandardCopyOption.REPLACE_EXISTING);
        }

        Resume resume = new Resume();
        resume.setStudent(student);
        resume.setFileName(originalName);
        resume.setStoredFileName(storedName);
        resume.setFilePath(targetPath.toString());
        resume.setFileSize(file.getSize());
        resume.setContentType("application/pdf");

        return resumeRepository.save(resume);
    }

    public Resource loadAsResource(Resume resume) throws MalformedURLException {
        Path filePath = uploadDir.resolve(resume.getStoredFileName()).normalize();
        if (!filePath.startsWith(uploadDir)) {
            throw new SecurityException("Invalid resume path.");
        }
        Resource resource = new UrlResource(filePath.toUri());
        if (!resource.exists() || !resource.isReadable()) {
            throw new IllegalArgumentException("Resume file could not be found on server storage.");
        }
        return resource;
    }

    public List<Resume> getStudentResumes(Long studentId) {
        return resumeRepository.findByStudentIdOrderByUploadedAtDesc(studentId);
    }

    public Optional<Resume> getLatestResume(Long studentId) {
        return resumeRepository.findFirstByStudentIdOrderByUploadedAtDesc(studentId);
    }

    public Optional<Resume> findById(Long id) {
        return resumeRepository.findById(id);
    }

    @Transactional
    public void deleteResume(Long resumeId, Student student) {
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new IllegalArgumentException("Resume not found."));
        if (!resume.getStudent().getId().equals(student.getId())) {
            throw new SecurityException("You are not authorized to delete this resume.");
        }
        try {
            Path filePath = uploadDir.resolve(resume.getStoredFileName()).normalize();
            if (filePath.startsWith(uploadDir)) {
                Files.deleteIfExists(filePath);
            }
        } catch (IOException ignored) {
            // Continue removing DB record even if file was already absent
        }
        resumeRepository.delete(resume);
    }
}
