package com.codemon.sulrail.region.domain;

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
    @Column(name = "region_id", unique =true, nullable = false)
    private Long id;

    @Column(nullable = false)
    private String sdName;

    @Column(nullable = false)
    private String sggName;

    @Column(nullable = false)
    private String umdName;

    @Column(nullable = false)
    private String code;
}
