package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Entity
@Data
@RequiredArgsConstructor
@Builder
@AllArgsConstructor
@Table(name = "urls", indexes = {
        @Index(name = "idx_hash", columnList = "hash", unique = true)
})
public class Url {
    @Id
    private Integer id;

    @Column(nullable = false)
    private String url;

    @Column(nullable = false)
    private String hash;

}
