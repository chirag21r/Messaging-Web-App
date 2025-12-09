package com.branch.messaging.controller;

import com.branch.messaging.service.CsvImportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/import")
@CrossOrigin(origins = "*")
public class CsvImportController {
    
    @Autowired
    private CsvImportService csvImportService;
    
    private static final String UPLOAD_DIR = "uploads";
    
    @PostMapping("/csv")
    public ResponseEntity<Map<String, Object>> importCsv(@RequestParam("file") MultipartFile file) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Create upload directory if it doesn't exist
            Path uploadPath = Paths.get(UPLOAD_DIR);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            
            // Save file
            Path filePath = uploadPath.resolve(file.getOriginalFilename());
            Files.write(filePath, file.getBytes());
            
            // Import messages
            int importedCount = csvImportService.importMessagesFromCsv(filePath.toString());
            
            // Delete temporary file
            Files.deleteIfExists(filePath);
            
            response.put("success", true);
            response.put("importedCount", importedCount);
            response.put("message", "Successfully imported " + importedCount + " messages");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error importing CSV: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    @PostMapping("/csv/path")
    public ResponseEntity<Map<String, Object>> importCsvFromPath(@RequestBody Map<String, String> request) {
        Map<String, Object> response = new HashMap<>();
        String csvPath = request.get("path");
        
        try {
            int importedCount = csvImportService.importMessagesFromCsv(csvPath);
            response.put("success", true);
            response.put("importedCount", importedCount);
            response.put("message", "Successfully imported " + importedCount + " messages");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error importing CSV: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}

