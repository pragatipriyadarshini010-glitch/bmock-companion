package bmock_companion.controller;

import bmock_companion.model.AttemptAnswer;
import bmock_companion.model.Course;
import bmock_companion.model.Progress;
import bmock_companion.model.Question;
import bmock_companion.model.User;
import bmock_companion.repository.AttemptAnswerRepository;
import bmock_companion.repository.CourseRepository;
import bmock_companion.repository.LessonRepository;
import bmock_companion.repository.ProgressRepository;
import bmock_companion.repository.QuestionRepository;
import bmock_companion.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.ArrayList;
import java.util.HashMap;



@Controller 
@RequestMapping("/courses")
public class CourseController {
    private static final int PASS_PERCENT = 60;
    private final CourseRepository courseRepo;
    private final LessonRepository lessonRepo;
    private final QuestionRepository questionRepo;
    private final UserRepository userRepo;
    private final ProgressRepository progressRepo;
    private final AttemptAnswerRepository attemptRepo;

    public CourseController(CourseRepository courseRepo,
                             LessonRepository lessonRepo,
                             QuestionRepository questionRepo, 
                             UserRepository userRepo,
                             ProgressRepository progressRepo,
                             AttemptAnswerRepository attemptRepo) {
        this.courseRepo = courseRepo;
        this.lessonRepo = lessonRepo;
        this.questionRepo = questionRepo;
        this.userRepo = userRepo;
        this.progressRepo = progressRepo;
        this.attemptRepo = attemptRepo;
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "en") String lang, Model model) {
        model.addAttribute("courses", courseRepo.findByPublishedTrue());
        model.addAttribute("lang", cleanLang(lang));
        return "courses";
    }

    @GetMapping("/{id}")
    public String show(@PathVariable long id, @RequestParam(defaultValue ="en") String lang, Model model) {
        model.addAttribute("course", findCourse(id));
        model.addAttribute("lessons", lessonRepo.findAll().stream()
                .filter(lesson -> lesson.getCourse() !=null && lesson.getCourse().getId().equals(id))
                .sorted(java.util.Comparator.comparingInt(lesson -> lesson.getPosition()))
                .toList());
        model.addAttribute("lang", cleanLang(lang));
        return "course";
    }

    @GetMapping("/{id}/quiz")
    public String quiz(@PathVariable long id, @RequestParam(defaultValue ="en") String lang, Model model) {
        model.addAttribute("course", findCourse(id));
        model.addAttribute("questions", questionRepo.findByCourseId(id));
        model.addAttribute("lang", cleanLang(lang));
        return "quiz";
    }

    @PostMapping("/{id}/quiz")
    public String submit(@PathVariable Long id, @RequestParam Map<String, String> form, Authentication auth, Model model) {
        Course course = findCourse(id);
        String lang = cleanLang(form.getOrDefault("lang", "en"));

        List<Question> questions = questionRepo.findByCourseId(id);
        int total = questions.size();
        int score = 0;
        for (Question q : questions) {
            String chosen = form.get("q_" + q.getId());
            String correct = q.getCorrectOption();
            if (chosen != null && correct != null && chosen.trim().equalsIgnoreCase(correct.trim())) {
                score++;
            }
        }
        boolean passed = total > 0 && score * 100 >= PASS_PERCENT * total;

        User user = userRepo.findByPhone(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));

        Progress progress = new Progress();
        progress.setUser(user);
        progress.setCourse(course);
        progress.setScore(score);
        progress.setTotalQuestions(total);
        progress.setPassed(passed);
        String certificate = null;
        if (passed) {
            certificate = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            progress.setCertificateCode(certificate);
        }
        progressRepo.save(progress);
            List<AttemptAnswer> answers = new ArrayList<>();
            List<Map<String, String>> missed = new ArrayList<>();
            for (Question q : questions){
                String chosen = form.get("q_" + q.getId());
                String correct = q.getCorrectOption();
                boolean right = chosen != null && correct != null
                        && chosen.trim().equalsIgnoreCase(correct.trim());
                
                AttemptAnswer a = new AttemptAnswer();
                a.setProgress(progress);
                a.setQuestion(q);
                a.setChosen(letter(chosen));
                a.setCorrect(right);
                answers.add(a);
                
                if (!right){
                    Map<String, String> row = new HashMap<>();
                    boolean odia = "or".equals(lang) && q.getTextOr() != null && !q.getTextOr().isEmpty();
                    row.put("question", odia ? q.getTextOr() : q.getTextEn());
                    row.put("yours", optionText(q, chosen));
                    row.put("correct", optionText(q, correct));
                    missed.add(row);
                }
            }
            attemptRepo.saveAll(answers);
            model.addAttribute("missed", missed);


        model.addAttribute("course", course);
        model.addAttribute("score", score);
        model.addAttribute("total", total);
        model.addAttribute("passed", passed);
        model.addAttribute("certificate", certificate);
        model.addAttribute("lang", lang);
        return "result";
    }
    
    private Course findCourse(Long id) {
        return courseRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found"));
    }

    private String cleanLang(String lang){
        return "or".equals(lang) ? "or" : "en";

    }

    private String letter(String s) {
        if (s == null || s.isBlank()) {
            return null;

        }
        return s.trim().substring(0, 1).toUpperCase();

    }

    private String optionText(Question q, String choice) {
        String l = letter(choice);
        if (l == null){
            return "-";
        }
        switch (l) {
            case "A": return q.getOptionA();
            case "B": return q.getOptionB();
            case "C": return q.getOptionC();
            case "D": return q.getOptionD();
            default: return "-";
        }
    }

}