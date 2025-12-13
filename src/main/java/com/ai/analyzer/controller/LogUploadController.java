package com.ai.analyzer.controller;

import com.ai.analyzer.dto.LogFileDto;
import com.ai.analyzer.dto.UploadResponse;
import com.ai.analyzer.service.AuthService;
import com.ai.analyzer.service.LogFileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/upload")
@CrossOrigin(origins = "*")
public class LogUploadController {

    @Autowired
    private LogFileService logFileService;

    @Autowired
    private AuthService authService;

    @PostMapping
    public ResponseEntity<UploadResponse> uploadFile(
            @RequestParam("file") MultipartFile file,
            Authentication authentication) throws IOException {
        String email = ((UserDetails) authentication.getPrincipal()).getUsername();
        Long userId = authService.getUserByEmail(email).getId();

        UploadResponse response = logFileService.uploadFile(file, userId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/files")
    public ResponseEntity<List<LogFileDto>> getUserFiles(Authentication authentication) {
        String email = ((UserDetails) authentication.getPrincipal()).getUsername();
        Long userId = authService.getUserByEmail(email).getId();

        List<LogFileDto> files = logFileService.getUserFiles(userId);
        return ResponseEntity.ok(files);
    }
}

