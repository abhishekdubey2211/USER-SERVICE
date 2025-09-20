package com.nimap.user.security;

import java.util.Collection;
import java.util.Collections;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.nimap.user.model.EndUser;

public class CustomUserDetails implements UserDetails {

	private static final long serialVersionUID = 4607790872766109583L;
	private final String id;
    private final String email;
    private final String password;
    private final String fullName;
    private final EndUser endUser;
    private final Collection<? extends GrantedAuthority> authorities;

    public CustomUserDetails(EndUser user) {
        this.id = user.getId();
        this.email = user.getEmail();
        this.password = user.getPassword();
        this.fullName = user.getFirstName() + " " +
                        (user.getMiddleName() != null ? user.getMiddleName() + " " : "") +
                        user.getLastName();
        this.endUser = user;

        // Use a default role if not present
        String role = (user.getRole() != null && !user.getRole().isEmpty()) ? user.getRole() : "ROLE_USER";
        this.authorities = Collections.singletonList(new SimpleGrantedAuthority(role));
    }

    public String getUserId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public EndUser getEndUser() {
        return endUser;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities; // Never return null
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return endUser.getIsBlocked() != 1;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return endUser.getActive() == 1 && endUser.getIsDelete() != 1;
    }
}
