package ru.adboard.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "boards")
@Getter
@Setter
@NoArgsConstructor
public class BoardEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "boards_seq")
    @SequenceGenerator(name = "boards_seq", sequenceName = "boards_id_seq", allocationSize = 1)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "rows", nullable = false)
    private Integer rows;

    @Column(name = "cols", nullable = false)
    private Integer cols;

    @Column(name = "complexity_index", nullable = false)
    private BigDecimal complexityIndex;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}