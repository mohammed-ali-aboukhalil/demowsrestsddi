package ma.estem.demowsrestsddi.security;

import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;

public class AuthenticatedUserDetails
        extends org.springframework.security.core.userdetails.User {

    private final Long userId;
    private final String role;

    public AuthenticatedUserDetails(
            Long userId,
            String username,
            String password,
            String role,
            Collection<? extends GrantedAuthority> authorities
    ) {
        super(username, password, authorities);
        this.userId = userId;
        this.role = role;
    }

    public Long getUserId() {
        return userId;
    }

    public String getRole() {
        return role;
    }
}
