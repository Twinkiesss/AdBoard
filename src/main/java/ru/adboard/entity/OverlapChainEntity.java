package ru.adboard.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "overlap_chains")
@Getter
@Setter
@NoArgsConstructor
public class OverlapChainEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "overlap_chains_seq")
    @SequenceGenerator(name = "overlap_chains_seq", sequenceName = "overlap_chains_id_seq", allocationSize = 1)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "slot_id", nullable = false)
    private SlotEntity slot;

    @Column(nullable = false)
    private Integer depth;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "root_overlap_id")
    private OverlapEntity rootOverlap;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}