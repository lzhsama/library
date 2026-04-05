package com.library.controller;

import com.library.dto.reponse.Result;
import com.library.dto.request.image.ImageProfile;
import com.library.dto.request.image.ImageUpload;
import com.library.entity.User;
import com.library.service.ImageService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/images")
@Tag(name = "images", description = "图片相关接口")
public class ImageController {

    @Autowired
    private ImageService imageService;

    @DeleteMapping("/")
    public Result<String> deleteImageByPath(@RequestParam String path) {
        return Result.success(imageService.deleteImageByFileName(path));
    }

    @GetMapping("/{id}")
    public ImageProfile getImage(@PathVariable int id) {
        return imageService.getImage(id);
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<ImageUpload> uploadImage(
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal User user
            ) throws IOException {
        return Result.success(imageService.uploadImage(file,user.getUuid()));
    }
}
