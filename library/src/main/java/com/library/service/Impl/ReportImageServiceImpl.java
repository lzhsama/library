package com.library.service.Impl;

import com.library.dto.request.ReportImage.ReportImageCreate;
import com.library.dto.request.ReportImage.ReportImageDetail;
import com.library.entity.ReportImage;
import com.library.mapper.ReportImageMapper;
import com.library.service.ImageService;
import com.library.service.ReportImageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ReportImageServiceImpl implements ReportImageService {

    @Autowired
    private ReportImageMapper reportImageMapper;

    @Autowired
    private ImageService imageService;

    @Override
    @Transactional
    public ReportImageDetail uploadImage(MultipartFile file, String reporterId, Integer reportId) throws IOException {
        // 调用 ImageService 上传图片
        String url = imageService.uploadImage(file, reporterId).getUrl();

        // 创建举报图片记录
        ReportImage reportImage = new ReportImage();
        reportImage.setReporterId(reporterId);
        reportImage.setReportId(reportId);
        reportImage.setUrl(url);
        reportImage.setName(file.getOriginalFilename());
        reportImage.setCreateTime(LocalDateTime.now());

        reportImageMapper.insert(reportImage);

        ReportImageDetail result = new ReportImageDetail();
        BeanUtils.copyProperties(reportImage, result);
        return result;
    }

    @Override
    @Transactional
    public ReportImageDetail createImage(ReportImageCreate imageCreate, String reporterId, Integer reportId) {
        ReportImage reportImage = new ReportImage();
        reportImage.setReporterId(reporterId);
        reportImage.setReportId(reportId);
        reportImage.setUrl(imageCreate.getUrl());
        reportImage.setName(null); // 可以根据需要设置
        reportImage.setCreateTime(LocalDateTime.now());
        
        reportImageMapper.insert(reportImage);
        
        ReportImageDetail result = new ReportImageDetail();
        BeanUtils.copyProperties(reportImage, result);
        return result;
    }

    @Override
    public List<ReportImageDetail> getImagesByReportId(Integer reportId) {
        List<ReportImage> images = reportImageMapper.selectByReportId(reportId);
        return images.stream().map(image -> {
            ReportImageDetail detail = new ReportImageDetail();
            BeanUtils.copyProperties(image, detail);
            return detail;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteImageById(Integer imageId) {
        reportImageMapper.deleteById(imageId);
    }

    @Override
    @Transactional
    public void deleteImageByUrl(String url) {
        reportImageMapper.deleteByUrl(url);
    }
}











