package com.ai.analyzer.service;

import com.ai.analyzer.entity.LogFile;
import com.ai.analyzer.entity.User;
import com.ai.analyzer.repository.LogFileRepository;
import com.ai.analyzer.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LogFileService {
    
    private final LogFileRepository logFileRepository;
    private final UserRepository userRepository;
    private static final String UPLOAD_DIR = "uploads";
    
    @Transactional
    public LogFile saveFile(MultipartFile file, Long userId) throws IOException {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Create upload directory if it doesn't exist
        Path uploadPath = Paths.get(UPLOAD_DIR);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        
        // Generate unique filename
        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename != null && originalFilename.contains(".") 
            ? originalFilename.substring(originalFilename.lastIndexOf(".")) 
            : "";
        String uniqueFilename = UUID.randomUUID().toString() + extension;
        Path filePath = uploadPath.resolve(uniqueFilename);
        
        // Save file
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
        
        // Save metadata
        LogFile logFile = new LogFile();
        logFile.setFilename(originalFilename);
        logFile.setFileSize(file.getSize());
        logFile.setFilePath(filePath.toString());
        logFile.setContentType(file.getContentType());
        logFile.setUser(user);
        logFile.setStatus(LogFile.FileStatus.UPLOADED);
        
        return logFileRepository.save(logFile);
    }
    
    public List<LogFile> getUserFiles(Long userId) {
        return logFileRepository.findByUserIdOrderByUploadedAtDesc(userId);
    }
    
    public LogFile getFileById(Long fileId, Long userId) {
        LogFile logFile = logFileRepository.findById(fileId)
            .orElseThrow(() -> new RuntimeException("File not found"));
        
        if (!logFile.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized access");
        }
        
        return logFile;
    }
    
    @Transactional
    public void updateFileStatus(Long fileId, LogFile.FileStatus status) {
        LogFile logFile = logFileRepository.findById(fileId)
            .orElseThrow(() -> new RuntimeException("File not found"));
        logFile.setStatus(status);
        logFileRepository.save(logFile);
    }
}










