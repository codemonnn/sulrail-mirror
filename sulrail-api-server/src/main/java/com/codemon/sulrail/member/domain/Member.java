package com.codemon.sulrail.member.domain;


import com.codemon.sulrail.mate.domain.MateReview;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;

@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@ToString
public class Member {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "member_id")
    private Long id;

    @Column(unique = true, nullable = false, updatable = false)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(unique = true)
    private String phone;

    @Column(nullable = false)
    private String name;

    @Column(unique = true)
    private String nickname;

    @Column(nullable = false)
    private LocalDate birthDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Gender gender;

    @Column(nullable = false)
    private String profile;

    @Column
    private String introduction;

    @Column
    private String mbti;

    @Column(nullable = false)
    private Double sulrailSpeed;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Column(nullable = false)
    private Boolean isDeleted;

    @OneToMany(mappedBy = "reviewee", fetch = FetchType.LAZY)
    private List<MateReview> receivedReviews;

    @Builder
    public Member(String username, String password, String phone, String name, String nickname,
                  LocalDate birthDate, Gender gender, String profile, String introduction, String mbti) {
        this.username = username;
        this.password = password;
        this.phone = phone;
        this.name = name;
        this.nickname = nickname;
        this.birthDate = birthDate;
        this.gender = gender;
        this.profile = profile;
        this.introduction = introduction;
        this.mbti = mbti;
        this.sulrailSpeed = 150.0;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
        this.isDeleted = false;
        this.receivedReviews = new ArrayList<>();
    }

    public Integer getAge() {
        return Period.between(this.birthDate, LocalDate.now()).getYears();
    }

    public void updateSulrailSpeed(double value) {
        this.sulrailSpeed = value;
        this.updatedAt = LocalDateTime.now();
    }

    public void editNickname(String nickname){
        this.nickname = nickname;
        this.updatedAt = LocalDateTime.now();
    }

    public void editIntroduction(String introduction){
        this.introduction = introduction;
        this.updatedAt = LocalDateTime.now();
    }

    public void editMbti(String mbti){
        this.mbti = mbti;
        this.updatedAt = LocalDateTime.now();
    }

    public void editProfileImage(String profileImage){
        this.profile = profileImage;
        this.updatedAt = LocalDateTime.now();
    }

    public void withdrawMember() {
        if (this.isDeleted)
        {
            return;
        }
        this.isDeleted = true;
        this.updatedAt = LocalDateTime.now();
    }
}
