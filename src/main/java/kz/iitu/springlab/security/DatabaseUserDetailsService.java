package kz.iitu.springlab.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsPasswordService;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Lab 10, task 2: answers "who is this?" from the app_user and user_role tables.
 * Variant 4: also a UserDetailsPasswordService. After a successful login whose stored hash is not in the
 * current format ({bcrypt}...), Spring Security re-encodes the password with Argon2 and calls
 * updatePassword - so old hashes keep working and are upgraded one login at a time.
 */
@Service
public class DatabaseUserDetailsService implements UserDetailsService, UserDetailsPasswordService {

    private static final Logger log = LoggerFactory.getLogger(DatabaseUserDetailsService.class);

    private final AppUserRepository users;

    public DatabaseUserDetailsService(AppUserRepository users) {
        this.users = users;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) {
        AppUser u = users.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException(username));
        return toUserDetails(u);
    }

    @Override
    @Transactional
    public UserDetails updatePassword(UserDetails user, String newEncodedPassword) {
        AppUser u = users.findByUsername(user.getUsername())
                .orElseThrow(() -> new UsernameNotFoundException(user.getUsername()));
        log.info("password of '{}' re-encoded: {} -> {}", u.getUsername(), idOf(u.getPasswordHash()), idOf(newEncodedPassword));
        u.changePasswordHash(newEncodedPassword);
        return toUserDetails(u);
    }

    private static UserDetails toUserDetails(AppUser u) {
        return User.withUsername(u.getUsername())
                .password(u.getPasswordHash())
                .authorities(u.getRoles().stream()
                        .map(r -> "ROLE_" + r)
                        .toArray(String[]::new))
                .disabled(!u.isEnabled())
                .build();
    }

    static String idOf(String encoded) {
        return encoded.startsWith("{") ? encoded.substring(0, encoded.indexOf('}') + 1) : "(no id)";
    }
}
