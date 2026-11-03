package ru.adboard.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "\"overlaps\"")
@Getter
@Setter
@NoArgsConstructor
public class OverlapEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "overlaps_seq")
    @SequenceGenerator(name = "overlaps_seq", sequenceName = "overlaps_id_seq", allocationSize = 1)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "slot_id", nullable = false)
    private SlotEntity slot;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "old_rental_id", nullable = false)
    private RentalEntity oldRental;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "new_rental_id", nullable = false)
    private RentalEntity newRental;

    @Column(nullable = false)
    private BigDecimal coefficient;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}