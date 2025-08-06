package com.naturefm.backend.service;

import org.springframework.web.multipart.MultipartFile;

public interface AudioUploadService {
    /**
     * 上传音频文件到MinIO
     * @param file 音频文件
     * @return 文件访问URL
     * @throws Exception 上传异常
     */
    String uploadAudio(MultipartFile file) throws Exception;

    /**
     * 从MinIO删除音频文件
     * @param fileName 文件名
     * @throws Exception 删除异常
     */
    void deleteAudio(String fileName) throws Exception;

    /**
     * 获取音频文件URL
     * @param fileName 文件名
     * @return 文件访问URL
     * @throws Exception 获取异常
     */
    String getAudioUrl(String fileName) throws Exception;
}