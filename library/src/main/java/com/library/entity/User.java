package com.library.entity;

import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class User implements UserDetails {
    private Integer id;
    private String uuid;
    private String nickName;
    private String email;
    private String avatar;
    private String password;
    private LocalDateTime createTime;
    private LocalDateTime modifyTime;
    private String role = "anonymous";
    private Float score = 100.0f;
    private Integer lateTimes = 0;
    private Integer absenceTimes = 0;
    private Integer attendTimes = 0;
    private Integer reservationTimes = 0;
    private List<GrantedAuthority> authorities;


    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }
    @Override
    public String getUsername() {
        return nickName;
    }

    @Override
    public boolean isAccountNonExpired() {
        return false;
    }

    @Override
    public boolean isAccountNonLocked() {
        return false;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return false;
    }

    @Override
    public boolean isEnabled() {
        return false;
    }
}
