package starsoverme.domain.post.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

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

    // 사진 파일을 저장하고, 브라우저에서 접근할 경로를 돌려줌
    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "사진 파일이 비어 있습니다.");
        }

        String extension = getExtension(file.getOriginalFilename());
        if (!ALLOWED_EXTENSION_LIST.contains(extension)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "jpg, jpeg, png, webp 사진만 올릴 수 있습니다."
            );
        }

        // 날짜별 폴더 + 겹치지 않는 파일 이름
        LocalDate today = LocalDate.now();
        String folder = String.format("posts/%d/%02d", today.getYear(), today.getMonthValue());
        String fileName = UUID.randomUUID() + "." + extension;

        try {
            Path directory = Paths.get(UPLOAD_ROOT, folder);
            Files.createDirectories(directory);
            file.transferTo(directory.resolve(fileName).toAbsolutePath());
        } catch (IOException e) {
            log.error("[사진 저장 실패] 파일명 : {}", file.getOriginalFilename(), e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "사진 저장에 실패했습니다.");
        }

        String url = "/" + UPLOAD_ROOT + "/" + folder + "/" + fileName;
        log.info("[사진 저장 성공] 원본 : {}, 저장 경로 : {}", file.getOriginalFilename(), url);
        return url;
    }

    // 파일 이름에서 확장자만 소문자로 꺼냄 (없으면 빈 문자열)
    private String getExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase();
    }
}