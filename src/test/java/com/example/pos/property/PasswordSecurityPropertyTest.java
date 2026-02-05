package com.example.pos.property;

import net.jqwik.api.*;
import net.jqwik.api.constraints.AlphaChars;
import net.jqwik.api.constraints.StringLength;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * Property 8: Password Security
 * Validates: Requirements 9.5
 * 
 * User passwords are never stored in plaintext; they are hashed using bcrypt.
 */
public class PasswordSecurityPropertyTest {

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Property
    @Label("Password hash should never equal plaintext")
    void passwordHashNotEqualPlaintext(
        @ForAll @AlphaChars @StringLength(min = 8, max = 20) String password
    ) {
        String hash = encoder.encode(password);
        
        // Property: hash != plaintext
        assert !hash.equals(password) : "Password hash should not equal plaintext";
    }

    @Property
    @Label("Password hash should be verifiable")
    void passwordHashVerifiable(
        @ForAll @AlphaChars @StringLength(min = 8, max = 20) String password
    ) {
        String hash = encoder.encode(password);
        
        // Property: bcrypt.verify(plaintext, hash) == true
        assert encoder.matches(password, hash) : "Password should match its hash";
    }

    @Property
    @Label("Different passwords should have different hashes")
    void differentPasswordsDifferentHashes(
        @ForAll @AlphaChars @StringLength(min = 8, max = 20) String password1,
        @ForAll @AlphaChars @StringLength(min = 8, max = 20) String password2
    ) {
        Assume.that(!password1.equals(password2));
        
        String hash1 = encoder.encode(password1);
        String hash2 = encoder.encode(password2);
        
        // Property: different passwords -> different hashes
        assert !hash1.equals(hash2) : "Different passwords should have different hashes";
    }

    @Property
    @Label("Same password should produce different hashes due to salt")
    void samePasswordDifferentHashesDueToSalt(
        @ForAll @AlphaChars @StringLength(min = 8, max = 20) String password
    ) {
        String hash1 = encoder.encode(password);
        String hash2 = encoder.encode(password);
        
        // Property: same password hashed twice produces different hashes (due to salt)
        assert !hash1.equals(hash2) : "Same password should produce different hashes due to salt";
        
        // But both should verify
        assert encoder.matches(password, hash1) && encoder.matches(password, hash2) : 
            "Both hashes should verify the password";
    }
}
