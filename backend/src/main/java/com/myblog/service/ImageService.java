package com.myblog.service;

import com.myblog.model.Image;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ImageService {
    Image uploadImage(MultipartFile file);
    Image getImage(Long id);
    List<Image> getUserImages(Long userId);
    void deleteImage(Long id);
}