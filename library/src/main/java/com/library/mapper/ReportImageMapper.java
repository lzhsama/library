package com.library.mapper;

import com.library.entity.ReportImage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ReportImageMapper {
    /**
     * 插入举报图片
     */
    int insert(ReportImage reportImage);

    /**
     * 根据ID查询举报图片
     */
    ReportImage selectById(@Param("imageId") Integer imageId);

    /**
     * 根据举报ID查询所有图片
     */
    List<ReportImage> selectByReportId(@Param("reportId") Integer reportId);

    /**
     * 根据URL查询图片
     */
    ReportImage selectByUrl(@Param("url") String url);

    /**
     * 根据ID删除图片
     */
    int deleteById(@Param("imageId") Integer imageId);

    /**
     * 根据URL删除图片
     */
    int deleteByUrl(@Param("url") String url);
}


