package com.manjeplus.controller;

import com.manjeplus.dto.response.ApiResponse;
import com.manjeplus.service.impl.PaymentServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Controller de paiement MonCash.
 * Gere l'initiation, le callback MonCash, et la simulation (fallback sandbox).
 */
@RestController
@RequestMapping("/api/payment")
public class PaymentController {

    private static final Logger logger = LoggerFactory.getLogger(PaymentController.class);

    private final PaymentServiceImpl paymentService;

    @Autowired
    public PaymentController(PaymentServiceImpl paymentService) {
        this.paymentService = paymentService;
    }

    /** Initier un paiement MonCash (appelle la vraie API MonCash) */
    @PostMapping("/initiate/{orderId}")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<ApiResponse<Map<String, String>>> initiatePayment(
            @PathVariable Long orderId, Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success("Paiement initie",
                paymentService.initiatePayment(orderId, auth.getName())));
    }

    /**
     * Callback MonCash (Return URL).
     * MonCash redirige le client ici apres le paiement.
     * On verifie le paiement puis on redirige vers la page de succes.
     */
    @GetMapping("/callback")
    public ResponseEntity<String> paymentCallback(
            @RequestParam(required = false) String transactionId) {

        logger.info("MonCash callback recu - transactionId: {}", transactionId);

        if (transactionId != null && !transactionId.isEmpty()) {
            try {
                paymentService.handlePaymentCallback(transactionId);
            } catch (Exception e) {
                logger.error("Erreur traitement callback: {}", e.getMessage());
            }
        }

        // Rediriger le client vers une page de confirmation
        String html = "<!DOCTYPE html><html><head>"
                + "<meta charset='UTF-8'>"
                + "<title>Paiement - ManJeplus</title>"
                + "<link rel='stylesheet' href='/css/style.css'>"
                + "<style>"
                + "body{background:linear-gradient(135deg,#1a1a2e,#16213e);min-height:100vh;"
                + "display:flex;align-items:center;justify-content:center;}"
                + ".success-box{background:white;border-radius:16px;padding:3rem;"
                + "text-align:center;max-width:450px;box-shadow:0 8px 32px rgba(0,0,0,0.2);}"
                + ".success-icon{font-size:5rem;margin-bottom:1rem;}"
                + ".btn-home{display:inline-block;margin-top:1.5rem;padding:14px 32px;"
                + "background:#e8130a;color:white;border-radius:8px;text-decoration:none;"
                + "font-weight:700;font-size:1.1rem;}"
                + ".btn-home:hover{background:#c91008;}"
                + "</style></head><body>"
                + "<div class='success-box'>"
                + "<div class='success-icon'>✅</div>"
                + "<h2 style='color:#28a745;margin-bottom:0.5rem;'>Paiement reussi !</h2>"
                + "<p style='color:#666;margin:1rem 0;'>"
                + "Votre paiement MonCash a ete confirme avec succes.</p>"
                + "<p style='color:#666;'>"
                + "Le restaurant va commencer a preparer votre commande.</p>"
                + (transactionId != null
                    ? "<p style='font-size:0.8rem;color:#999;margin-top:1rem;'>"
                      + "Transaction: " + transactionId + "</p>"
                    : "")
                + "<a href='/' class='btn-home'>Retour a l'accueil</a>"
                + "</div></body></html>";

        return ResponseEntity.ok()
                .header("Content-Type", "text/html;charset=UTF-8")
                .body(html);
    }

    /**
     * Alert URL (Thank You) - MonCash appelle cette URL en arriere-plan
     * pour confirmer le paiement (notification serveur a serveur).
     */
    @GetMapping("/thankyou")
    public ResponseEntity<ApiResponse<String>> thankYou(
            @RequestParam(required = false) String transactionId) {

        logger.info("MonCash alert/thankyou recu - transactionId: {}", transactionId);

        if (transactionId != null && !transactionId.isEmpty()) {
            try {
                paymentService.handlePaymentCallback(transactionId);
            } catch (Exception e) {
                logger.error("Erreur traitement thankyou: {}", e.getMessage());
            }
        }

        return ResponseEntity.ok(ApiResponse.success(
                "Merci pour votre paiement !", transactionId));
    }

    /**
     * FALLBACK SANDBOX - Simule un paiement reussi.
     * Utilise seulement si MonCash Sandbox est inaccessible.
     */
    @PostMapping("/simulate/{orderId}")
    public ResponseEntity<ApiResponse<String>> simulatePayment(@PathVariable Long orderId) {
        paymentService.simulatePaymentSuccess(orderId);
        return ResponseEntity.ok(ApiResponse.success("Paiement simule avec succes", "OK"));
    }

    /** Verifier le statut d'un paiement */
    @GetMapping("/status/{orderId}")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getPaymentStatus(
            @PathVariable Long orderId) {
        return ResponseEntity.ok(ApiResponse.success("Statut du paiement",
                paymentService.getPaymentStatus(orderId)));
    }
}
