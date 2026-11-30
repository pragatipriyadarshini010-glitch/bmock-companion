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
    private final PasswordEncoder encoder;
       
    @Value("${app.admin.phone}")
    private String adminPhone;

    @Value("${app.admin.pin}")
    private String adminPin;


    public DataSeeder(UserRepository userRepo, CourseRepository courseRepo, LessonRepository lessonRepo, QuestionRepository questionRepo, PasswordEncoder encoder) {
        this.userRepo = userRepo;
        this.courseRepo = courseRepo;
        this.lessonRepo = lessonRepo;
        this.questionRepo = questionRepo;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args)  {
        seedAdmin();
        seedCourses();
    }

    private void seedAdmin() {
        if (userRepo.existsByPhone(adminPhone)) return;
        String pin = adminPin;

        if (pin == null || pin.isBlank()) {
            pin = String.format("%04d", new SecureRandom().nextInt(10000));
            log.warn("ADMIN_PIN not set. Generated admin PIN: {}", pin);

        }

        User admin = new User();
        admin.setFullName("Administrator");
        admin.setPhone(adminPhone);
        admin.setPinHash(encoder.encode(pin));
        admin.setRole(Role.ADMIN);
        admin.setVillage("Head Office");
        userRepo.save(admin);
        log.info("Admin user created with phone: {}", adminPhone);
    }

    private void seedCourses() {
        if (courseRepo.count() > 0) return;

        Course math = course("Basic Mathematics", "ଗଣିତ",
        "Numbers,addition and everyday maths.");
        lesson(math, 1, "Adding numbers together.", "like 12 + 8 = 20.");
        lesson(math, 2, "Multiplying Numbers","Multiplying means repeated addition. 5 x 3 = 15.");
        question(math, "What is 5 + 3?", "6", "7", "8", "9", "C");
        question(math, "What is 5 x 3?", "15", "10", "20", "25", "A");
        question(math, "What is 70 + 30?", "90", "100", "110", "120", "B");

        Course science = course("Basic Science", "ବିଜ୍ଞାନ", "Plants, water and the planets.");
        lesson(science, 1, "How plants make food", "Plants make food using sunlight, water and carbon dioxide.");
        lesson(science, 2, "Water and the planets", "Water is essential for life. "+ "Earth is the only planet in our solar system that has liquid water on its surface.");
        question(science, "What do plants need to make food?", "Sunlight", "Water", "Carbon Dioxide", "All of the above", "D");
        question(science, "Which planet is known as the Blue Planet?", "Mars", "Earth", "Jupiter", "Venus", "B");
        question(science, "What is the process by which plants make their own food?", "Photosynthesis", "Respiration", "Transpiration", "Digestion", "A");
    }

    private Course course(String titleEn, String titleOr, String descEn) {
        Course course = new Course();
        course.setTitleEn(titleEn);
        course.setTitleOr(titleOr);
        course.setDescriptionEn(descEn);
        return courseRepo.save(course);
    }

    private void lesson(Course course, int position, String titleEn, String bodyEn) {
        Lesson lesson = new Lesson();
        lesson.setCourse(course);
        lesson.setPosition(position);
        lesson.setTitleEn(titleEn);
        lesson.setBodyEn(bodyEn);
        lessonRepo.save(lesson);
    }

    private void question(Course course, String text, String a, String b, String c, String d, String correct){
        Question question = new Question();
        question.setCourse(course);
        question.setTextEn(text);
        question.setOptionA(a);
        question.setOptionB(b);
        question.setOptionC(c);
        question.setOptionD(d);
        question.setCorrectOption(correct);
        questionRepo.save(question);
    }

}
