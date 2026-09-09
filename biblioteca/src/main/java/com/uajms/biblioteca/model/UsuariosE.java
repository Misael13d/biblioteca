package com.uajms.biblioteca.model;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
//import jakarta.validation.constraints.NotBlank;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;


@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "usuarios")
public class UsuariosE implements UserDetails {

    @Id
    @NotBlank
    @Column(name = "login", unique = true, nullable = false, length = 15)
    private String login;

    @NotBlank
    @Column(name = "passwd", nullable = false, length = 200)
    private String password;

    @Column(name = "estado", nullable = false)
    private Integer estado;

    @OneToOne
    @JoinColumn(name = "codper", nullable = false)
    private PersonasE persona;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_USER"));
    }

    @Override
    public String getUsername() {
        return this.login;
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
        return this.estado != null && this.estado == 1;
    }
}
