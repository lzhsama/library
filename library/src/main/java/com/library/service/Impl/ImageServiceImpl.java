package com.library.service.Impl;

import com.library.dto.request.image.ImageBase;
import com.library.dto.request.image.ImageProfile;
import com.library.dto.request.image.ImageUpload;
import com.library.entity.Image;
import com.library.exception.BusinessException;
import com.library.exception.NotFoundException;
import com.library.mapper.ImageMapper;
import com.library.service.ImageService;
import com.library.utils.AliOSSUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
public class ImageServiceImpl implements ImageService {

    @Autowired
    private ImageMapper imageMapper;

    @Autowired
    private AliOSSUtils aliOSSUtils;

    @Override
    public String deleteImageByFileName(String filename) {
        Image image = imageMapper.findByUrl(filename);
        if (image != null) {
            // 先删除OSS上的文件
            aliOSSUtils.delete(filename);
            // 再删除数据库记录
            imageMapper.deleteByUrl(filename);
            return "删除成功";
        }
        throw new NotFoundException("文件不存在");
    }


    @Override
    public ImageProfile getImage(int id) {
        Image image = imageMapper.findById(id);
        if (image != null) {
            ImageProfile result = new ImageProfile();
            BeanUtils.copyProperties(image, result);
            return result;
        }
        return null;
    }
    @Transactional(rollbackFor = Exception.class)
    @Override
    public ImageUpload uploadImage(MultipartFile file, String uuid) throws IOException {
        String url = null;
        try {
            // Step 1: 上传到 OSS
            url = aliOSSUtils.upload(file);
            // Step 2: 写入数据库
            ImageUpload imageUpload = ImageUpload.builder().url(url).build();
            ImageProfile imageProfile = new ImageProfile();
            BeanUtils.copyProperties(imageUpload, imageProfile);
            imageProfile.setOwnerId(uuid);
            imageMapper.insert(imageProfile);
            return imageUpload;
        } catch (Exception e) {
            // 如果数据库插入失败，删除 OSS 上的文件，进行补偿
            if (url != null) {
                aliOSSUtils.delete(url);
            }
            throw e; // 抛出异常，让上层处理事务/响应
        }
    }

}
