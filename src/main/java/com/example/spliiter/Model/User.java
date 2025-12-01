package com.example.spliiter.Model;

import com.example.spliiter.Security.Services.UserDetailsImpl;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jspecify.annotations.Nullable;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name="users", uniqueConstraints = // Prevents duplicate in the particular col
        {@UniqueConstraint(columnNames = "username"),
                @UniqueConstraint(columnNames = "email")})
public class User{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long userId;
    @NotBlank
    @Size(max = 50)
    @Email
    @Column(name = "email")
    private String email;
    @NotBlank
    @Size(max = 120)
    @Column(name = "password")
    private String password;
    @NotBlank
    @Size(min = 3, max = 50)
    @Column(name = "username")
    private String username;

    public User(@NotBlank @Size(min = 3, max = 30) String username, @Nullable String encode, @Email @NotBlank @Size(min = 3, max = 30) String email) {
        this.username = username;
        this.email = email;
        this.password = encode;
    }
}
