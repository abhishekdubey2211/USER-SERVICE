package com.nimap.user.config;

import com.nimap.user.encryption.util.EncryptAndMD5;
import com.nimap.user.model.EndUser;
import com.nimap.user.repository.EndUserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DefaultUserInitializer implements ApplicationRunner {

    private static final Logger logger = LoggerFactory.getLogger(DefaultUserInitializer.class);

    private final EndUserRepository endUserRepository;
    private final EncryptAndMD5 encryptAndMD5;
    private final  PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        String defaultUsername = "admin";
        String defaultEmail = "admin@nimap.com";

        // Check if the user already exists
        boolean exists = endUserRepository.findByEmailOrUsername(defaultEmail, defaultUsername).isPresent();
        if (!exists) {
            EndUser user = new EndUser();
            user.setUsername(defaultUsername);
            user.setEmail(defaultEmail);
            user.setContact("+918850014998");
            user.setFirstName("Default");
            user.setLastName("Admin");

            // Encrypt password (adjust method based on your encryption logic)
            String rawPassword = "Strong@123";
            String encryptedPassword =passwordEncoder.encode(encryptAndMD5.encryptAndMD5(rawPassword));
            user.setPassword(encryptedPassword);
            user.setUserType("ADMIN");

            user.setUniqueSessionKey(null);
            user.setActive((byte) 1);

            endUserRepository.save(user);

            logger.info("✅ Default admin user created: {}", defaultEmail);
        } else {
            logger.info("ℹ️ Default user already exists. Skipping initialization.");
        }
    }
}
