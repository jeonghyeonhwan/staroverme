package starsoverme.domain.post.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;
import starsoverme.exceptions.BusinessException;
import starsoverme.exceptions.ErrorCode;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

// 게시글 사진 파일 저장
@Slf4j
@Component
public class PostPhotoStorage {

    private static final String UPLOAD_ROOT = "uploads";
    private static final List<String> ALLOWED_EXTENSION_LIST = List.of("jpg", "jpeg", "png", "webp");

    // 게시글 사진 저장 (uploads/posts)
    public String store(MultipartFile file) {
        return store(file, "posts");
    }

    // 사진 파일을 uploads 아래의 지정한 폴더에 저장하고, 브라우저에서 접근할 경로를 돌려줌
    public String store(MultipartFile file, String rootFolder) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ErrorCode.EMPTY_PHOTO);
        }

        String extension = getExtension(file.getOriginalFilename());
        if (!ALLOWED_EXTENSION_LIST.contains(extension)) {
            throw new BusinessException(ErrorCode.INVALID_PHOTO_EXTENSION);
        }

        // 날짜별 폴더 + 겹치지 않는 파일 이름
        LocalDate today = LocalDate.now();
        String folder = String.format("%s/%d/%02d", rootFolder, today.getYear(), today.getMonthValue());
        String fileName = UUID.randomUUID() + "." + extension;

        try {
            Path directory = Paths.get(UPLOAD_ROOT, folder);
            Files.createDirectories(directory);
            file.transferTo(directory.resolve(fileName).toAbsolutePath());
        } catch (IOException e) {
            log.error("[사진 저장 실패] 파일명 : {}", file.getOriginalFilename(), e);
            throw new BusinessException(ErrorCode.FAILED_PHOTO_UPLOAD);
        }

        String url = "/" + UPLOAD_ROOT + "/" + folder + "/" + fileName;
        log.info("[사진 저장 성공] 원본 : {}, 저장 경로 : {}", file.getOriginalFilename(), url);
        return url;
    }

    // 파일 이름에서 확장자만 소문자로 꺼냄
    private String getExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase();
    }

    // 사진 파일 삭제
    public void deleteAfterCommit(String filePath) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                delete(filePath);
            }
        });
    }

    private void delete(String filePath) {
        try {
            Files.deleteIfExists(Paths.get(filePath.substring(1)));
            log.info("[사진 삭제 성공] 경로 : {}", filePath);
        } catch (IOException e) {
            log.error("[사진 삭제 실패] 경로 : {}", filePath, e);
        }
    }
}