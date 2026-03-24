package com.manjeplus.repository;

import com.manjeplus.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

/**
 * Repository pour l'entite Payment (paiements MonCash).
 */
@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    /** Trouver un paiement par l'ID de la commande */
    Optional<Payment> findByOrderId(Long orderId);

    /** Trouver un paiement par l'ID de transaction MonCash */
    Optional<Payment> findByTransactionId(String transactionId);

    /** Trouver un paiement par l'orderId MonCash (celui envoye a l'API) */
    Optional<Payment> findByMoncashOrderId(String moncashOrderId);
}
