package com.codemon.sulrail.train.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@ToString
public class Region {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(unique =true, nullable = false)
    private Long Id;

    @Column(nullable = false)
    private String sdName;

    @Column(nullable = false)
    private String sggName;

    @Column(nullable = false)
    private String umdName;

    @Column(nullable = false)
    private String code;
}
