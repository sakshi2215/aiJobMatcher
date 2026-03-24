package com.sakshi.aijobmatcher.entity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    @Id

    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @Column(name = "password", nullable = false)
    private String password;

    @Column(name = "location", nullable = false)
    private String location;

    @Column(name = "experience")
    private int experience;

    @Column(name = "created_date", nullable = false)
    private LocalDateTime createdDate;

    @OneToMany( cascade = CascadeType.ALL, mappedBy = "user")
    private List<Resume> resumes;

    @PrePersist
    public void prePersist() {
        this.createdDate = LocalDateTime.now();
    }
}
