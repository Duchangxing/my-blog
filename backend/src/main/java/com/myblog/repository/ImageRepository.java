package com.myblog.repository;

import com.myblog.model.Image;
import com.myblog.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ImageRepository extends JpaRepository<Image, Long> {
    List<Image> findByUploader(User uploader);
    
    Page<Image> findByUploader(User uploader, Pageable pageable);
    
    @Query("SELECT i FROM Image i WHERE i.uploader = :uploader AND i.uploadTime >= :startDate")
    List<Image> findRecentImages(@Param("uploader") User uploader, @Param("startDate") LocalDateTime startDate);
    
    @Query("SELECT COUNT(i) FROM Image i WHERE i.uploader = :uploader")
    long countByUploader(@Param("uploader") User uploader);
    
    void deleteByUploaderAndUploadTimeBefore(User uploader, LocalDateTime date);
}