package com.naturefm.backend.controller;

import com.naturefm.backend.service.AudioUploadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/audio")
public class AudioController {
    @Autowired
    private AudioUploadService audioUploadService;

    /**
     * 上传音频文件
     */
    @PostMapping("/upload")
    public ResponseEntity<String> uploadAudio(@RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body("上传文件不能为空");
            }

            // 检查文件类型是否为音频
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("audio/")) {
                return ResponseEntity.badRequest().body("请上传音频文件");
            }

            String fileUrl = audioUploadService.uploadAudio(file);
            return ResponseEntity.ok().body(fileUrl);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("上传失败: " + e.getMessage());
        }
    }

    /**
     * 删除音频文件
     */
    @DeleteMapping("/{fileName}")
    public ResponseEntity<String> deleteAudio(@PathVariable String fileName) {
        try {
            audioUploadService.deleteAudio(fileName);
            return ResponseEntity.ok().body("删除成功");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("删除失败: " + e.getMessage());
        }
    }

    /**
     * 获取音频文件URL
     */
    @GetMapping("/{fileName}")
    public ResponseEntity<String> getAudioUrl(@PathVariable String fileName) {
        try {
            String fileUrl = audioUploadService.getAudioUrl(fileName);
            return ResponseEntity.ok().body(fileUrl);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("获取失败: " + e.getMessage());
        }
    }
}