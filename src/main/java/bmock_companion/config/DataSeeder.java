package bmock_companion.config;

import bmock_companion.model.*;
import bmock_companion.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.security.SecureRandom;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository userRepo;
    private final CourseRepository courseRepo;
    private final LessonRepository lessonRepo;
    private final QuestionRepository questionRepo;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.phone:9999999999}")
    private String adminPhone;

    @Value("${app.admin.pin:1234}")
    private String adminPin;

    public DataSeeder(UserRepository userRepo, CourseRepository courseRepo, LessonRepository lessonRepo, QuestionRepository questionRepo, PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.courseRepo = courseRepo;
        this.lessonRepo = lessonRepo;
        this.questionRepo = questionRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (!userRepo.existsByPhone(adminPhone)) {
            User admin = new User();
            admin.setFullName("Admin");
            admin.setPhone(adminPhone);
            admin.setPinHash(passwordEncoder.encode(adminPin));
            admin.setRole(Role.ADMIN);
            userRepo.save(admin);
            log.info("Admin user created: {}", adminPhone);
        } else {
            log.info("Admin user already exists: {}", adminPhone);
        }
    }
} 