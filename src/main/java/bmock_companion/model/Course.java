package bmock_companion.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "courses")
public class Course {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String titleEn;

    @Column(length = 200)
    private String titleOr;

    @Column(length = 2000)
    private String descriptionEn;

    @Column(length = 2000)
    private String descriptionOr;

    @Column(length = 500)
    private String bmockUrl;

    @Column(nullable = false)
    private boolean published = true;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Course() {}

    public Long getId() {
        return id;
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

    public String getDescriptionEn() {
        return descriptionEn;
    }
    public void setDescriptionEn(String descriptionEn) {
        this.descriptionEn = descriptionEn;
    }

    public String getDescriptionOr() {
        return descriptionOr;
    }
    public void setDescriptionOr(String descriptionOr) {
        this.descriptionOr = descriptionOr;
    }

    public String getBmockUrl() {
        return bmockUrl;
    }
    public void setBmockUrl(String bmockUrl) {
        this.bmockUrl = bmockUrl;
    }

    public boolean isPublished() {
        return published;
    }
    public void setPublished(boolean published) {
        this.published = published;
    }

    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    
}
