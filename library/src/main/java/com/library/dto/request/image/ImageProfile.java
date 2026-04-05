package com.library.dto.request.image;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ImageProfile extends ImageBase {
    private int id;
    private String ownerId;
}
