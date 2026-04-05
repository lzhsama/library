package com.library.service;

import com.library.dto.request.ReportImage.ReportImageCreate;
import com.library.dto.request.ReportImage.ReportImageDetail;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface ReportImageService {
    /**
     * 上传举报图片（处理文件上传）
     */
    ReportImageDetail uploadImage(MultipartFile file, String reporterId, Integer reportId) throws IOException;

    /**
     * 创建举报图片
     */
    ReportImageDetail createImage(ReportImageCreate imageCreate, String reporterId, Integer reportId);

    /**
     * 根据举报ID获取所有图片
     */
    List<ReportImageDetail> getImagesByReportId(Integer reportId);

    /**
     * 根据ID删除图片
     */
    void deleteImageById(Integer imageId);

    /**
     * 根据URL删除图片
     */
    void deleteImageByUrl(String url);
}











