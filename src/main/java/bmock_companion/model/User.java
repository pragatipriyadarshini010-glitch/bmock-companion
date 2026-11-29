package bmock_companion.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String fullName;

    @Column(nullable = false, unique = true, length = 10)
    private String phone;

    
    @Column(nullable = false, length = 100)
    private String pinHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;  

    @Column(length = 100)
    private String village;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
    
    // Getters and Setters

    public User() {}

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    } 
    public void setFullName(String fullName)
    { this.fullName = fullName; }

    public String getPhone() {
        return phone;
    } 
    public void setPhone(String phone)
    { this.phone = phone; }

    public String getPinHash() {
        return pinHash;
    } 
    public void setPinHash(String pinHash)
    { this.pinHash = pinHash; } 

    public Role getRole() {
        return role;
    }
    public void setRole(Role role) { this.role = role; }

    public String getVillage() {
        return village;
    }
    public void setVillage(String village) { this.village = village; }

    public LocalDateTime getCreatedAt()
    { return createdAt; }

}