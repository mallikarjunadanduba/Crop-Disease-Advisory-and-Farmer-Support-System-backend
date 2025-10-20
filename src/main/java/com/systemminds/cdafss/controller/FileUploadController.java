package com.systemminds.cdafss.controller;

import com.systemminds.cdafss.dto.ApiResponse;
import com.systemminds.cdafss.service.FileUploadService;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class FileUploadController {
    
    private final FileUploadService fileUploadService;
    
    @PostMapping("/upload")
    public ResponseEntity<ApiResponse<Map<String, Object>>> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam("type") String type) {
        try {
            String subDirectory = getSubDirectory(type);
            String filePath = fileUploadService.uploadFile(file, subDirectory);
            String fileUrl = fileUploadService.getFileUrl(filePath);
            
            Map<String, Object> response = new HashMap<>();
            response.put("filePath", filePath);
            response.put("fileUrl", fileUrl);
            response.put("originalName", file.getOriginalFilename());
            response.put("size", file.getSize());
            
            return ResponseEntity.ok(ApiResponse.success("File uploaded successfully", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Upload failed: " + e.getMessage()));
        }
    }
    
    @GetMapping("/{type}/{filename}")
    public ResponseEntity<Resource> getFile(
            @PathVariable String type,
            @PathVariable String filename) {
        try {
            String filePath = type + "/" + filename;
            byte[] fileContent = fileUploadService.getFile(filePath);
            ByteArrayResource resource = new ByteArrayResource(fileContent);
            
            String contentType = getContentType(filename);
            
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                    .body(resource);
        } catch (IOException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @DeleteMapping("/{type}/{filename}")
    public ResponseEntity<ApiResponse<Void>> deleteFile(
            @PathVariable String type,
            @PathVariable String filename) {
        try {
            String filePath = type + "/" + filename;
            boolean deleted = fileUploadService.deleteFile(filePath);
            
            if (deleted) {
                return ResponseEntity.ok(ApiResponse.success("File deleted successfully", null));
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Delete failed: " + e.getMessage()));
        }
    }
    
    @GetMapping("/exists/{type}/{filename}")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> fileExists(
            @PathVariable String type,
            @PathVariable String filename) {
        try {
            String filePath = type + "/" + filename;
            boolean exists = fileUploadService.fileExists(filePath);
            
            Map<String, Boolean> response = new HashMap<>();
            response.put("exists", exists);
            
            return ResponseEntity.ok(ApiResponse.success("File existence checked", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Check failed: " + e.getMessage()));
        }
    }
    
    private String getSubDirectory(String type) {
        switch (type.toLowerCase()) {
            case "query":
                return "queries";
            case "response":
                return "responses";
            case "post":
                return "posts";
            case "disease":
                return "diseases";
            case "crop":
                return "crops";
            case "profile":
                return "profiles";
            default:
                return "general";
        }
    }
    
    private String getContentType(String filename) {
        String extension = filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
        switch (extension) {
            case "jpg":
            case "jpeg":
                return "image/jpeg";
            case "png":
                return "image/png";
            case "gif":
                return "image/gif";
            case "bmp":
                return "image/bmp";
            case "webp":
                return "image/webp";
            default:
                return "application/octet-stream";
        }
    }
}
