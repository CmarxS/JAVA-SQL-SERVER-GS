package br.com.fiap.Goals.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.*;

@Entity
@Table(name = "TB_TRANSACTIONS")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransactionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_transactions")
    @SequenceGenerator(name = "seq_transactions", sequenceName = "seq_transactions", allocationSize = 1)
    @Column(name = "id_transaction")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_user", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_category", nullable = false)
    private Category category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_goal")
    private Goal goal;

    @Column(name = "tipo", length = 12)
    private String type;

    @Column(name = "valor", precision = 10, scale = 2)
    private BigDecimal value;

    @Column(name = "descricao", length = 200)
    private String description;

    @Column(name = "merchant", length = 100)
    private String merchant;

    @Column(name = "data_transacao")
    private LocalDateTime transactionDate;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
