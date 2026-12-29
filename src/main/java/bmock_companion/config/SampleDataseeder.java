package bmock_companion.config;

import bmock_companion.model.Course;
import bmock_companion.model.Lesson;
import bmock_companion.model.Question;
import bmock_companion.repository.CourseRepository;
import bmock_companion.repository.LessonRepository;
import bmock_companion.repository.QuestionRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class SampleDataseeder implements CommandLineRunner {

    private final CourseRepository courseRepo;
    private final LessonRepository lessonRepo;
    private final QuestionRepository questionRepo;
    
    public SampleDataseeder(CourseRepository courseRepo, LessonRepository lessonRepo, QuestionRepository questionRepo) {
        this.courseRepo = courseRepo;
        this.lessonRepo = lessonRepo;
        this.questionRepo = questionRepo;
    }

    @Override
    public void run(String... args) {
        if (courseRepo.count() > 0) {
            return;
        }
        Course course = new Course();
        course.setTitleEn("Percentage");
        course.setTitleOr("ପ୍ରତିଶତ");
        course.setDescriptionEn("Learn what a percentage is and how to find one.");
        course.setDescriptionOr("ଶତାଂଶ କ’ଣ ଏବଂ କେଉଁ ଭାବରେ ଖୋଜିବା");
        course.setBmockUrl("");
        course.setPublished(true);
        courseRepo.save(course);

        addLesson(course, 1, "Introduction to Percentage", "ପ୍ରତିଶତର ପରିଚୟ", "A percentage means \"out of 100\".\n50% means 50 out of 100,which is half.", "ଶତାଂଶର ଅର୍ଥ ହେଉଛି \"100 ରୁ\"।\n50% ଅର୍ଥ 100 ରୁ 50, ଯାହା ଅର୍ଧ।");
        addLesson(course, 2, "Finding Percentage", "ଶତାଂଶ ଖୋଜିବା", "To find the percentage of a number, divide it by the total and multiply by 100.", "ଏକ ସଂଖ୍ୟାର ଶତାଂଶ ଖୋଜିବା ପାଇଁ, ଏହାକୁ ସମଗ୍ର ସଂଖ୍ୟାରେ ବିଭାଜନ କରନ୍ତୁ ଏବଂ 100 ଦ୍ୱାରା ଗୁଣନ କରନ୍ତୁ।");
       
        addQuestion(course, 1, "What is 50% of 200?", "200 ର 50% କ’ଣ?", "80", "100", "70", "90", "100");
        addQuestion(course, 2, "What is 25% of 400?", "400 ର 25% କ’ଣ?", "100", "10", "25", "50", "100");
        addQuestion(course, 3, "What is 10% of 150?", "150 ର 10% କ’ଣ?", "15", "30", "10", "20", "15");

    }

    private void addLesson(Course course, int number, String titleEn, String titleOr, String contentEn, String contentOr) {
        Lesson lesson = new Lesson();
        lesson.setCourse(course);
        lesson.setPosition(number);
        lesson.setTitleEn(titleEn);
        lesson.setTitleOr(titleOr);
        lesson.setBodyEn(contentEn);
        lesson.setBodyOr(contentOr);
        lessonRepo.save(lesson);
    }

    private void addQuestion(Course course, int number, String textEn, String textOr, String a, String b, String c, String d, String correct) {
        
        Question q  = new Question();
        q.setCourse(course);
        q.setTextEn(textEn);
        q.setTextOr(textOr);
        q.setOptionA(a);
        q.setOptionB(b);
        q.setOptionC(c);
        q.setOptionD(d);
        q.setCorrectOption(correct);
        questionRepo.save(q);
    
    }



    
    }
