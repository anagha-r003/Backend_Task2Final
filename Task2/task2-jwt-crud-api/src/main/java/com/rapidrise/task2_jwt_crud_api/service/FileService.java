package com.rapidrise.task2_jwt_crud_api.service;

import com.rapidrise.task2_jwt_crud_api.dto.ResponseStructure;
import com.rapidrise.task2_jwt_crud_api.entity.File;
import com.rapidrise.task2_jwt_crud_api.entity.User;
import com.rapidrise.task2_jwt_crud_api.exception.FileAccessDeniedException;
import com.rapidrise.task2_jwt_crud_api.exception.FileNotFoundException;
import com.rapidrise.task2_jwt_crud_api.exception.InvalidFileTypeException;
import com.rapidrise.task2_jwt_crud_api.repository.FileRepository;
import com.rapidrise.task2_jwt_crud_api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileService {

    private final FileRepository fileRepository;
    private final UserRepository userRepository;

    private final String uploadDir = "uploads/";

    private User getLoggedInUser(){

        String username = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public ResponseEntity<ResponseStructure<String>> uploadFile(MultipartFile file) throws IOException {

        User user = getLoggedInUser();

        if(file.isEmpty())
            throw new RuntimeException("File is empty");

        // file size limit (5MB)
        if(file.getSize() > 5 * 1024 * 1024)
            throw new RuntimeException("File size exceeds limit");

        // File type validation
        List<String> allowedTypes = List.of(
                "image/png",
                "image/jpeg",
                "application/pdf",
                "text/plain"
        );

        if(!allowedTypes.contains(file.getContentType())){
            throw new InvalidFileTypeException("Invalid file type");
        }

        String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();

        Path path = Paths.get(uploadDir + fileName);

        Files.createDirectories(path.getParent());
        Files.write(path, file.getBytes());

        File document = new File();

        document.setFileName(file.getOriginalFilename());
        document.setFileType(file.getContentType());
        document.setFileSize(file.getSize());
        document.setFilePath(path.toString());
        document.setUser(user);

        fileRepository.save(document);

        ResponseStructure<String> response = new ResponseStructure<>();
        response.setStatus(HttpStatus.CREATED.value());
        response.setMessage("File uploaded successfully");

        return new ResponseEntity<>(response,HttpStatus.CREATED);
    }

    public ResponseEntity<ResponseStructure<String>> generateDownloadLink(Long id){

        User user = getLoggedInUser();

        File document = fileRepository.findById(id)
                .orElseThrow(() -> new FileNotFoundException("File not found"));

        if(!document.getUser().getId().equals(user.getId()))
            throw new FileAccessDeniedException("Cannot access another user's file");

        String url = "http://localhost:8080/files/download/" + document.getId();

        ResponseStructure<String> response = new ResponseStructure<>();
        response.setStatus(HttpStatus.OK.value());
        response.setMessage("Download link generated");
        response.setData(url);

        return ResponseEntity.ok(response);
    }

    public ResponseEntity<Resource> downloadFile(Long id) throws IOException {

        User user = getLoggedInUser();

        File document = fileRepository.findById(id)
                .orElseThrow(() -> new FileNotFoundException("File not found"));

        if (!document.getUser().getId().equals(user.getId())) {
            throw new FileAccessDeniedException("You cannot download another user's file");
        }

        Path path = Paths.get(document.getFilePath());

        Resource resource = new UrlResource(path.toUri());

        if (!resource.exists()) {
            throw new RuntimeException("File not found in storage");
        }

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(document.getFileType()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" + document.getFileName() + "\"")
                .body(resource);
    }

    public ResponseEntity<ResponseStructure<List<File>>> listUserFiles(){

        User user = getLoggedInUser();

        List<File> files = fileRepository.findByUser(user);

        ResponseStructure<List<File>> response = new ResponseStructure<>();

        response.setStatus(HttpStatus.OK.value());
        response.setMessage("User files fetched");
        response.setData(files);

        return ResponseEntity.ok(response);
    }

}
