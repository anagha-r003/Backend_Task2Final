package com.rapidrise.task2_jwt_crud_api.controller;

import com.rapidrise.task2_jwt_crud_api.service.FileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/files")
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;

    @PostMapping("/upload")
    public ResponseEntity<?> uploadFile(@RequestParam MultipartFile file) throws IOException {

        return fileService.uploadFile(file);
    }

    @GetMapping("/{id}/download-link")
    public ResponseEntity<?> generateDownloadLink(@PathVariable Long id){
        return fileService.generateDownloadLink(id);
    }

    @GetMapping("/download/{id}")
    public ResponseEntity<?> downloadFile(@PathVariable Long id) throws IOException {

        return fileService.downloadFile(id);
    }

    @GetMapping
    public ResponseEntity<?> getUserFiles(){

        return fileService.listUserFiles();
    }

}
