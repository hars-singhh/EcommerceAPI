package E_Commerce_website.E_commerce.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;

@Service
public class FileStorageService {

    @Value("${file.upload-dir}")
    private String uploadDir;

    public String saveFile(MultipartFile file, String subFolder) throws IOException {
        String folderPath = uploadDir + subFolder + "/";
        Files.createDirectories(Paths.get(folderPath));

        String fileName = file.getOriginalFilename();
        Path filePath = Paths.get(folderPath, fileName);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        return fileName; // Save only filename in DB
    }
}

