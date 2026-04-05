package com.library.service;

import com.library.dto.request.image.ImageProfile;
import com.library.dto.request.image.ImageUpload;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface ImageService {
    /**
     * 根据文件名删除图片
     * @param filename 文件名
     * @return 删除结果信息
     */
    String deleteImageByFileName(String filename);

    /**
     * 根据ID获取图片
     * @param id 图片ID
     * @return 图片对象
     */
    ImageProfile getImage(int id);
    /**
     * 上传图片文件
     * @param file 图片文件
     * @return 图片URL
     * @throws IOException IO异常
     */
    ImageUpload uploadImage(MultipartFile file,String uuid) throws IOException;
}
