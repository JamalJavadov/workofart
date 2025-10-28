package org.example.attproject.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(
        name = "users"
)
public class AttUser implements UserDetails {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @NotBlank
    @Size(min = 4, max = 30)
//    @Pattern(regexp = "^[a-zA-Z0-9._-]+$", message = "Username yalnız hərf, rəqəm, nöqtə, alt xətt və tire ola bilər")
    @Column(name = "usernameatt", nullable = false, length = 50)
    private String userNameAtt;


    @NotBlank
    @Size(min = 3, max = 60)
//    @Pattern(regexp = "^[\\p{L} .'-]+$", message = "Full name yalnız hərflər və boşluqlar daxil etməlidir")
    @Column(name = "full_name", nullable = false, length = 60)
    private String fullName;


    @NotBlank
    @Email
    @Size(max = 120)
    @Column(name = "email", nullable = false, length = 120)
    private String email;


//    @Pattern(regexp = "^\\+?[0-9]{8,15}$", message = "Telefon formatı düzgün deyil")
    @Column(name = "phone_number", length = 20)
    private String phoneNumber;


    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "department", nullable = false, length = 40)
    private Department department;


    @NotBlank
    @Size(min = 2, max = 50)
    @Column(name = "position", nullable = false, length = 50)
    private String position;


    @NotBlank
//    @Pattern(regexp = "^[A-Za-z0-9_-]+$", message = "Employee ID yalnız hərf, rəqəm, alt xətt və tire ola bilər")
    @Size(max = 40)
    @Column(name = "employee_id", nullable = false, length = 40)
    private String employeeId;


    @NotNull
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn (name = "role_id")
    )
    @Column(name = "role", nullable = false, length = 20)
    private Set<Role> roles;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manager_id",
            foreignKey = @ForeignKey(name = "fk_users_manager"))
    private AttUser manager;


    @NotNull
    @PastOrPresent(message = "Join date gələcək tarix ola bilməz")
    @Column(name = "join_date", nullable = false)
    private LocalDate joinDate;


    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private Status status;


    @Size(max = 100)
    @Column(name = "office_location", length = 100)
    private String officeLocation;


    @Column(name = "last_login")
    private OffsetDateTime lastLogin;


    @Size(max = 255)
//    @Pattern(regexp = "^(https?://).*$", message = "Profil şəkli URL http/https ilə başlamalıdır")
    @Column(name = "profile_picture_url", length = 255)
    private String profilePictureUrl;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;


    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return roles.stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_"+role.getRole()))
                .collect(Collectors.toUnmodifiableSet());
    }

    @Override
    public String getPassword() {
        return "";
    }

    @Override
    public String getUsername() {
        return email;
    }
}
