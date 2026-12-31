package bmock_companion.controller;

import bmock_companion.model.Course;
import bmock_companion.model.Lesson;
import bmock_companion.model.Question;
import bmock_companion.repository.CourseRepository;
import bmock_companion.repository.LessonRepository;
import bmock_companion.repository.QuestionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final CourseRepository courseRepo;
    private final LessonRepository lessonRepo;
    private final QuestionRepository questionRepo;

    public AdminController(CourseRepository courseRepo,
                           LessonRepository lessonRepo,
                           QuestionRepository questionRepo
 ) {
    this.courseRepo = courseRepo;
    this.lessonRepo = lessonRepo;
    this.questionRepo = questionRepo;
 }

 @GetMapping
 public String home(Model model) {
    List<Map<String, Object>> rows = new ArrayList<>();
    for (Course c : courseRepo.findAll()) {
        Map<String, Object> row = new HashMap<>();
        row.put("course", c);
        row.put("lesson", lessonsOf(c.getId()).size());
        row.put("question", questionRepo.findByCourseId(c.getId()).size());
        rows.add(row);
    }
    model.addAttribute("rows", rows);
    return "admin";
 }

 @PostMapping("/courses")
 public String addCourse(@RequestParam String titleEn,
                         @RequestParam(defaultValue = "") String titleOr,
                         @RequestParam(defaultValue = "") String descriptionEn,
                         @RequestParam(defaultValue = "") String descriptionOr,
                         @RequestParam(required = false) String published) {

    Course c = new Course();
    c.setTitleEn(titleEn.trim());
    c.setTitleOr(titleOr.trim());
    c.setDescriptionEn(descriptionEn.trim());
    c.setDescriptionOr(descriptionOr.trim());
    c.setBmockUrl("");
    c.setPublished(published != null);
    Course saved = courseRepo.save(c);
    return "redirect:/admin/courses/" + saved.getId();
    }

@GetMapping("/course/{id}")
public String manage(@PathVariable Long id, Model model) {
    Course course = findCourse(id);
    List<Lesson> lessons = lessonsOf(id);
    model.addAttribute("course", course);
    model.addAttribute("lessons", lessons);
    model.addAttribute("questions", questionRepo.findByCourseId(id));
    model.addAttribute("nextPosition", lessons.size() + 1);
    return "admin-course";
}

@PostMapping("/courses/{id}/lessons")
public String addLesson(@PathVariable Long id,
                        @RequestParam String titleEn,
                        @RequestParam(defaultValue = "") String titleOr,
                        @RequestParam String bodyEn,
                        @RequestParam(defaultValue = "") String bodyOr,
                        @RequestParam int position) {
            Lesson l = new Lesson();
            l.setCourse(findCourse(id));
            l.setPosition(position);
            l.setTitleEn(titleEn.trim());
            l.setTitleOr(titleOr.trim());
            l.setBodyEn(bodyEn.trim());
            l.setBodyOr(bodyOr.trim());
            lessonRepo.save(l);
            return "redirect:/admin/courses/" + id;
        }

@PostMapping("/courses/{id}/questions")
public String addQuestion(@PathVariable Long id,
                          @RequestParam String textEn,
                          @RequestParam(defaultValue = "") String textOr,
                          @RequestParam String optionA,
                          @RequestParam String optionB,
                          @RequestParam String optionC,
                          @RequestParam String optionD,
                          @RequestParam String correctOption

)       {
    String correct = correctOption.trim().toUpperCase();
    if (!correct.matches("[A-D]")) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Correct option must be A, B, C or D");
    }
    Question q = new Question();
    q.setCourse(findCourse(id));
    q.setTextEn(textEn.trim());
    q.setTextOr(textOr.trim());
    q.setOptionA(optionA.trim());
    q.setOptionB(optionB.trim());
    q.setOptionC(optionC.trim());
    q.setOptionD(optionD.trim());
    q.setCorrectOption(correct);
    questionRepo.save(q);
    return "redirect:/admin/courses/" +id;
    
}

private Course findCourse(Long id) {
    return courseRepo.findById(id)
    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found"));
}
 
private List<Lesson> lessonsOf(Long courseId) {
    return lessonRepo.findAll().stream()
                .filter(l -> l.getCourse() != null && courseId.equals(l.getCourse().getId()))
                .sorted(Comparator.comparingInt(l -> l.getPosition()))
                .toList();
}


}