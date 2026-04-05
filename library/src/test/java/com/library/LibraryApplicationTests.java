package com.library;

import com.library.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class LibraryApplicationTests {

    @Test
    void contextLoads() {
        User user = new User();
        user.setId(1);
        user.getId();
    }

}
