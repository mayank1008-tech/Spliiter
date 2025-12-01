package com.example.spliiter.Security.Services;

import com.example.spliiter.Model.User;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.Objects;

@Data
@NoArgsConstructor

public class UserDetailsImpl implements UserDetails {

    //Declare this uuid in every class that is serializable
    private static final long serialVersionUID = 1L;  // To check the compatibility of this class elsewhere

    private Long userId;

    private String username;

    @JsonIgnore
    private String password;

    private String email;


    public UserDetailsImpl(Long id, String username, String password, String email) {
        this.userId = id;
        this.username = username;
        this.password = password;
        this.email = email;
    }

    //retrieve roles from user and then calls constructor
    public static UserDetailsImpl build(User user) {   //To convert User obj in this class


        return new UserDetailsImpl(  //Initiates userdetailimp obj
                user.getUserId(),
                user.getUsername(),
                user.getPassword(),
                user.getEmail()
        );
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of();
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserDetailsImpl user = (UserDetailsImpl) o;
        return Objects.equals(userId, user.userId);
    }
}

