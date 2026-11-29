package bmock_companion.model;

import jakarta.persistence.*;

@Entity 
@Table (name = "lessons")


public class Lesson {

    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "course_id")
    private Course course;

    @Column(nullable = false, length = 200)
    private String titleEn;

    @Column(length = 200)
    private String titleOr;

    @Column(length = 2000)
    private String bodyEn;

    @Column(length = 2000)
    private String bodyOr;

    @Column(nullable = false)
    private int position = 1;

    public Lesson() {}

    public Long getId() {
        return id;
    }

    public Course getCourse() {
        return course;
    }
    public void setCourse(Course course) {
        this.course = course;
    }

    public String getTitleEn() {
        return titleEn;
    }
    public void setTitleEn(String titleEn) {
        this.titleEn = titleEn;
    }

    public String getTitleOr() {
        return titleOr;
    }
    public void setTitleOr(String titleOr) {
        this.titleOr = titleOr;
    }

    public String getBodyEn() {
        return bodyEn;
    }
    public void setBodyEn(String bodyEn) {
        this.bodyEn = bodyEn;
    }

    public String getBodyOr() {
        return bodyOr;
    }
    public void setBodyOr(String bodyOr) {
        this.bodyOr = bodyOr;
    }

    public int getPosition() {
        return position;
    }
    public void setPosition(int position) {
        this.position = position;
    }

}
