package com.myblog.service;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.myblog.config.OssProperties;
import com.myblog.exception.BadRequestException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Slf4j
@Service
public class OssService {

    @Autowired
    private OssProperties ossProperties;

    public String uploadImage(MultipartFile file) {
        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        
        // 生成文件路径：年/月/日/随机文件名
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String fileName = datePath + "/" + UUID.randomUUID().toString() + extension;

        OSS ossClient = new OSSClientBuilder().build(
            ossProperties.getEndpoint(),
            ossProperties.getAccessKeyId(),
            ossProperties.getAccessKeySecret()
        );

        try {
            ossClient.putObject(
                ossProperties.getBucketName(),
                fileName,
                file.getInputStream()
            );

            return ossProperties.getBucketDomain() + "/" + fileName;
        } catch (IOException e) {
            log.error("图片上传失败", e);
            throw new BadRequestException("图片上传失败");
        } finally {
            ossClient.shutdown();
        }
    }
}