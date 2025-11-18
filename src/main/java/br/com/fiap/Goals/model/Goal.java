package br.com.fiap.Goals.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "TB_GOALS")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Goal {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_goals")
    @SequenceGenerator(name = "seq_goals", sequenceName = "seq_goals", allocationSize = 1)
    @Column(name = "id_goal")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_user", nullable = false)
    private User user;

    @Column(name = "titulo", length = 100)
    private String title;

    @Column(name = "tipo", length = 12)
    private String type;

    @Column(name = "valor_alvo", precision = 10, scale = 2)
    private BigDecimal targetValue;

    @Column(name = "dias_alvo")
    private Integer targetDays;

    @Column(name = "dias_concluidos")
    private Integer completedDays;

    @Column(name = "qtd_alvo_diaria", precision = 10, scale = 2)
    private BigDecimal dailyTargetQty;

    @Column(name = "unidade", length = 10)
    private String unit;

    @Column(name = "data_inicio")
    private LocalDate startDate;

    @Column(name = "data_fim")
    private LocalDate endDate;

    @Column(name = "status", length = 12)
    private String status;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
