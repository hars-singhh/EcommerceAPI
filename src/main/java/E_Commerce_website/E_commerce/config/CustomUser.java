package E_Commerce_website.E_commerce.config;

import java.util.Collection;
import java.util.Collections;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import E_Commerce_website.E_commerce.model.UserDtls;

public class CustomUser implements UserDetails {

    private final UserDtls user;

    public CustomUser(UserDtls user) {
        this.user = user;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // ROLE_USER or ROLE_ADMIN
        return Collections.singleton(() -> user.getRole());
    }

    @Override
    public String getPassword() {
        // Must return the encoded password from DB
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        return user.getEmail();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return user.getAccountNonLocked() != null ? user.getAccountNonLocked() : true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return user.getIsEnable() != null ? user.getIsEnable() : true;
    }

    // Optional: expose original UserDtls
    public UserDtls getUser() {
        return user;
    }
}
 