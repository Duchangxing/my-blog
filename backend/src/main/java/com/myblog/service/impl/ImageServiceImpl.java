package com.myblog.service.impl;

import com.aliyun.oss.OSS;
import com.myblog.model.Image;
import com.myblog.model.User;
import com.myblog.repository.ImageRepository;
import com.myblog.repository.UserRepository;
import com.myblog.service.ImageService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ImageServiceImpl implements ImageService {

    private final ImageRepository imageRepository;
    private final UserRepository userRepository;
    private final OSS ossClient;

    @Value("${aliyun.oss.bucketName}")
    private String bucketName;

    @Override
    @Transactional
    public Image uploadImage(MultipartFile file) {
        User currentUser = getCurrentUser();
        String filename = generateUniqueFilename(file.getOriginalFilename());
        
        try {
            // 上传文件到OSS
            ossClient.putObject(bucketName, filename, file.getInputStream());
            
            // 生成访问URL
            String url = String.format("https://%s.oss-cn-hangzhou.aliyuncs.com/%s", bucketName, filename);
            
            // 保存图片信息到数据库
            Image image = new Image();
            image.setFilename(filename);
            image.setUrl(url);
            image.setUploader(currentUser);
            
            return imageRepository.save(image);
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload image", e);
        }
    }

    @Override
    public Image getImage(Long id) {
        return imageRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Image not found"));
    }

    @Override
    public List<Image> getUserImages(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return imageRepository.findByUploader(user);
    }

    @Override
    @Transactional
    public void deleteImage(Long id) {
        Image image = imageRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Image not found"));

        User currentUser = getCurrentUser();
        if (!image.getUploader().equals(currentUser)) {
            throw new IllegalArgumentException("You don't have permission to delete this image");
        }

        // 从OSS删除文件
        ossClient.deleteObject(bucketName, image.getFilename());
        
        // 从数据库删除记录
        imageRepository.delete(image);
    }

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalStateException("Current user not found"));
    }

    private String generateUniqueFilename(String originalFilename) {
        String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        return UUID.randomUUID().toString() + extension;
    }
}