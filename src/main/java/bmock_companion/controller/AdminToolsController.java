package bmock_companion.controller;

import bmock_companion.model.Course;
import bmock_companion.model.Lesson;
import bmock_companion.model.Role;
import bmock_companion.model.User;
import bmock_companion.repository.CourseRepository;
import bmock_companion.repository.LessonRepository;
import bmock_companion.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminToolsController {
    private final UserRepository userRepo;
    private final CourseRepository courseRepo;
    private final LessonRepository lessonRepo;
    private final PasswordEncoder passwordEncoder;

    public AdminToolsController(UserRepository userRepo,
                        CourseRepository courseRepo,
                        LessonRepository lessonRepo,
                        PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.courseRepo = courseRepo;
        this.lessonRepo = lessonRepo;
        this.passwordEncoder = passwordEncoder;
    }
    @GetMapping("/students")
    public String students(@RequestParam(required = false) String error, Model model) {
        List<User> students = userRepo.findAll().stream()
                .filter(u -> u.getRole() == Role.STUDENT)
                .toList();
            model.addAttribute("students", students);
            model.addAttribute("error", error);
            return "admin-students";

    }

    @PostMapping("/students")
    public String addStudent(@RequestParam String fullName,
                             @RequestParam String phone,
                             @RequestParam String pin,
                             @RequestParam(defaultValue = "") String village
    ) {
        String p = phone.trim();
        if (!p.matches("\\d{10}")) {
            return "redirect:/admin/students?error=phone";
        }
        if (!pin.matches("\\d{4,6}")) {
            return "redirect:admin/students?error=exists";
        }
        User u = new User();
        u.setFullName(fullName.trim());
        u.setPhone(p);
        u.setPinHash(passwordEncoder.encode(pin));
        u.setRole(Role.STUDENT);
        u.setVillage(village.trim());
        userRepo.save(u);
        return "redirect:/admin/students";
    }

    @PostMapping("/students/{id}/pin")
    public String resetPin(@PathVariable Long id, @RequestParam String pin) {
        if (!pin.matches("\\d{4,6}")) {
            return "redirect:/admin/students?error=pin";
        }
        User u = userRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (u.getRole() != Role.STUDENT) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        u.setPinHash(passwordEncoder.encode(pin));
        userRepo.save(u);
        return "redirect:/admin/students";
    }

    @PostMapping("/lessons/{id}/delete")
    public String deleteLesson(@PathVariable Long id) {
        Lesson l = lessonRepo.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        Long courseId = l.getCourse().getId();
        lessonRepo.delete(l);
        return "redirect:/admin/courses/" + courseId;
    }

    @PostMapping("/courses/{id}?toggle")
    public String toggle(@PathVariable Long id) {
        Course c = courseRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
            c.setPublished(!c.isPublished());
            courseRepo.save(c);
            return "redirect:/admin/courses/" +id;
    }


}

    

