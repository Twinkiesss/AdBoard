package ru.adboard.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "slots")
@Getter
@Setter
@NoArgsConstructor
public class SlotEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "slots_seq")
    @SequenceGenerator(name = "slots_seq", sequenceName = "slots_id_seq", allocationSize = 1)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "board_id", nullable = false)
    private BoardEntity board;

    @Column(name = "row_num", nullable = false)
    private Integer rowNum;

    @Column(name = "col_num", nullable = false)
    private Integer colNum;

    @Column(name = "base_price", nullable = false)
    private BigDecimal basePrice;

    @Column(name = "position_weight", nullable = false)
    private BigDecimal positionWeight;

    @Column(nullable = false)
    private String status;
}