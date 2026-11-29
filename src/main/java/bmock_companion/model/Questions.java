package bmock_companion.model;

import jakarta.persistence.*;

@Entity 
@Table (name = "questions")
public class Questions {

    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "course_id")
    private Course course;


    @Column(nullable = false, length = 1000)
    private String textEn;

    @Column(length = 1000)
    private String textOr;

    @Column(nullable = false, length = 300)
    private String optionA;

    @Column(nullable = false, length = 300)
    private String optionB;

    @Column(nullable = false, length = 300)
    private String optionC;

    @Column(nullable = false, length = 300)
    private String optionD;

    @Column (nullable = false, length = 1)
    private String correctOption;

    public Questions() {}

    public Long getId() {
        return id;
    }

    public Course getCourse() {
        return course;
    }
    public void setCourse(Course course) {
        this.course = course;
    }

    public String getTextEn() {
        return textEn;
    }
    public void setTextEn(String textEn) {
        this.textEn = textEn;
    }

    public String getTextOr() {
        return textOr;
    }
    public void setTextOr(String textOr) {
        this.textOr = textOr;
    }

    public String getOptionA() {
        return optionA;
    }
    public void setOptionA(String optionA) {
        this.optionA = optionA;
    }

    public String getOptionB() {
        return optionB;
    }
    public void setOptionB(String optionB) {
        this.optionB = optionB;
    }

    public String getOptionC() {
        return optionC;
    }
    public void setOptionC(String optionC) {
        this.optionC = optionC;
    }

    public String getOptionD() {
        return optionD;
    }
    public void setOptionD(String optionD) {
        this.optionD = optionD;
    }

    public String getCorrectOption() {
        return correctOption;
    }
    public void setCorrectOption(String correctOption) {
        this.correctOption = correctOption;
    }

}

    

