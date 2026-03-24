package com.manjeplus.model;

import com.manjeplus.model.enums.PaymentStatus;
import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entite Payment - Un paiement MonCash pour une commande.
 */
@Entity
@Table(name = "payments")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false, unique = true)
    private Order order;

    @Column(nullable = false)
    private Double amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status;

    private String transactionId;

    @Column(nullable = false, unique = true)
    private String moncashOrderId;

    private String payerPhone;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
    private LocalDateTime completedAt;

    public Payment() {}

    // === GETTERS / SETTERS ===
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }

    public PaymentStatus getStatus() { return status; }
    public void setStatus(PaymentStatus status) { this.status = status; }

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

    public String getMoncashOrderId() { return moncashOrderId; }
    public void setMoncashOrderId(String moncashOrderId) { this.moncashOrderId = moncashOrderId; }

    public String getPayerPhone() { return payerPhone; }
    public void setPayerPhone(String payerPhone) { this.payerPhone = payerPhone; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // === BUILDER ===
    public static PaymentBuilder builder() { return new PaymentBuilder(); }

    public static class PaymentBuilder {
        private final Payment p = new Payment();
        public PaymentBuilder order(Order v) { p.order = v; return this; }
        public PaymentBuilder amount(Double v) { p.amount = v; return this; }
        public PaymentBuilder status(PaymentStatus v) { p.status = v; return this; }
        public PaymentBuilder transactionId(String v) { p.transactionId = v; return this; }
        public PaymentBuilder moncashOrderId(String v) { p.moncashOrderId = v; return this; }
        public PaymentBuilder payerPhone(String v) { p.payerPhone = v; return this; }
        public Payment build() { return p; }
    }
}