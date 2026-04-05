package com.library.mapper;

import com.library.dto.request.image.ImageProfile;
import com.library.entity.Image;
import org.apache.ibatis.annotations.*;

@Mapper
public interface ImageMapper {

    Image findById(@Param("id") Integer id);
    Image findByUrl(@Param("url") String url);
    int deleteById(@Param("id") Integer id);
    int deleteByUrl(@Param("url") String url);
    int insert(ImageProfile imageProfile);
    Boolean UploadImage(ImageProfile imageProfile);
}
