package ru.hogwarts.school.service;

import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import ru.hogwarts.school.exceptions.PaginationException;
import ru.hogwarts.school.interfaces.AvatarService;
import ru.hogwarts.school.model.Avatar;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.repository.AvatarRepository;
import ru.hogwarts.school.repository.StudentsRepository;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static java.nio.file.StandardOpenOption.CREATE_NEW;

@Service
@Transactional
public class AvatarServiceImpl implements AvatarService {

    private static final Logger log = LoggerFactory.getLogger(AvatarServiceImpl.class);

    private final AvatarRepository avatarRepository;
    private final StudentsRepository studentsRepository;

    @Value("${path.to.avatars.folder}")
    private String avatarsDir;

    public AvatarServiceImpl(AvatarRepository avatarRepository,
                             StudentsRepository studentsRepository) {
        this.avatarRepository = avatarRepository;
        this.studentsRepository = studentsRepository;
    }

    public void uploadAvatar(Long studentId, MultipartFile avatarFile) throws IOException {
        log.info("Uploading avatar for studentId={}", studentId);
        log.debug("File name={}, size={}, contentType={}",
                avatarFile.getOriginalFilename(),
                avatarFile.getSize(),
                avatarFile.getContentType());

        Student student = studentsRepository.getReferenceById(studentId);

        Path filePath = Path.of(
                avatarsDir,
                studentId + "." + getExtensions(avatarFile.getOriginalFilename())
        );

        try {
            Files.createDirectories(filePath.getParent());
            Files.deleteIfExists(filePath);

            try (
                    InputStream is = avatarFile.getInputStream();
                    OutputStream os = Files.newOutputStream(filePath, CREATE_NEW);
                    BufferedInputStream bis = new BufferedInputStream(is, 1024);
                    BufferedOutputStream bos = new BufferedOutputStream(os, 1024);
            ) {
                bis.transferTo(bos);
            }

        } catch (IOException e) {
            log.error("Error while saving avatar file for studentId={}", studentId, e);
            throw e;
        }

        Avatar avatar = findAvatar(studentId);

        avatar.setStudent(student);
        avatar.setFilePath(filePath.toString());
        avatar.setFileSize(avatarFile.getSize());
        avatar.setMediaType(avatarFile.getContentType());
        avatar.setData(avatarFile.getBytes());

        avatarRepository.save(avatar);

        log.info("Avatar successfully uploaded for studentId={}", studentId);
    }

    private String getExtensions(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            log.warn("File name has no extension: {}", fileName);
            return "";
        }
        return fileName.substring(fileName.lastIndexOf(".") + 1);
    }

    @Override
    public Avatar findAvatar(Long id) {
        log.debug("Finding avatar for studentId={}", id);

        return avatarRepository.findByStudentId(id)
                .orElseGet(() -> {
                    log.warn("Avatar not found for studentId={}", id);
                    return new Avatar();
                });
    }

    @Override
    public Page<Avatar> findAvatarsPageable(Integer pageNumber, Integer pageSize) {
        log.debug("Fetching avatars page: pageNumber={}, pageSize={}", pageNumber, pageSize);
        checkPaginationParameters(pageNumber, pageSize);
        if (pageNumber == null) {
            List<Avatar> all = avatarRepository.findAll();
            log.info("Returning all avatars, count={}", all.size());
            return new PageImpl<>(all, Pageable.unpaged(), all.size());
        } else {
            PageRequest pageRequest = PageRequest.of(pageNumber, pageSize);
            Page<Avatar> page = avatarRepository.findAll(pageRequest);

            log.info("Returning avatars page {} with size {}", pageNumber, pageSize);

            return page;
        }
    }

    void checkPaginationParameters(Integer pageNumber, Integer pageSize) {
        if ((pageNumber == null && pageSize != null) ||
                (pageNumber != null && pageSize == null)) {

            log.error("Invalid pagination params: pageNumber={}, pageSize={}", pageNumber, pageSize);
            throw new PaginationException(
                    "pageNumber and pageSize need to be initialized together",
                    HttpStatus.BAD_REQUEST
            );
        }

        if (pageNumber == null) {
            return;
        }

        if (pageNumber < 0) {
            log.error("Invalid pageNumber: {}", pageNumber);
            throw new PaginationException(
                    "pageNumber can't be lower then 0",
                    HttpStatus.BAD_REQUEST
            );
        }

        if (pageSize <= 0) {
            log.error("Invalid pageSize: {}", pageSize);
            throw new PaginationException(
                    "pageSize can't be lower or equal 0",
                    HttpStatus.BAD_REQUEST
            );
        }
    }
}