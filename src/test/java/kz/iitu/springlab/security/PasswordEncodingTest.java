package kz.iitu.springlab.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;

/** Lab 10, variant 4: Argon2 for new hashes, and the old BCrypt hashes still verify through their {id}. */
class PasswordEncodingTest {

    private final PasswordEncoder encoder = new SecurityConfiguration().passwordEncoder();

    // the hash of user123 stored by V5__security.sql, labelled by V6__password_encoding_ids.sql
    private static final String STORED_BCRYPT = "{bcrypt}$2a$10$02vfWjrx4w5LZhaPnh8fiuduIC1QGyUUSmMQ8M0ZCXsPuQBXx7SFG";

    @Test
    void newPasswordsAreEncodedWithArgon2id() {
        String encoded = encoder.encode("user123");
        System.out.println("new hash of user123: " + encoded + " (" + encoded.length() + " characters)");
        assertThat(encoded).startsWith("{argon2}$argon2id$");
        assertThat(encoder.matches("user123", encoded)).isTrue();
    }

    @Test
    void oldBcryptHashStillVerifiesThroughItsIdPrefix() {
        assertThat(encoder.matches("user123", STORED_BCRYPT)).isTrue();
        assertThat(encoder.matches("wrong", STORED_BCRYPT)).isFalse();
    }

    @Test
    void anOldHashIsMarkedForUpgradeAndANewOneIsNot() {
        assertThat(encoder.upgradeEncoding(STORED_BCRYPT)).isTrue();
        assertThat(encoder.upgradeEncoding(encoder.encode("user123"))).isFalse();
    }

    @Test
    void theSamePasswordGivesADifferentHashEveryTime() {
        assertThat(encoder.encode("user123")).isNotEqualTo(encoder.encode("user123"));
    }
}
