package dz.ba.portail.dto;

import org.springframework.security.core.GrantedAuthority;


import java.security.Principal;
import java.util.Collection;

public class UserPrincipal implements Principal {

    private final String username;

    private final String bankName;

    private final Collection<? extends GrantedAuthority> authorities;

    public UserPrincipal(
            String username,
            String bankName,
            Collection<? extends GrantedAuthority> authorities) {

        this.username = username;
        this.bankName = bankName;
        this.authorities = authorities;
    }

    public String getUsername() {
        return username;
    }

    public String getBankName() {
        return bankName;
    }

    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getName() {
        return username;
    }
}
