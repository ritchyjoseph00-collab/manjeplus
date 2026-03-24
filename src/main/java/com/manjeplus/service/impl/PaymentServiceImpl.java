package com.manjeplus.service.impl;

import com.manjeplus.exception.BadRequestException;
import com.manjeplus.exception.ResourceNotFoundException;
import com.manjeplus.model.Order;
import com.manjeplus.model.Payment;
import com.manjeplus.model.enums.OrderStatus;
import com.manjeplus.model.enums.PaymentStatus;
import com.manjeplus.repository.OrderRepository;
import com.manjeplus.repository.PaymentRepository;
import com.manjeplus.service.PaymentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.*;

/**
 * Integration MonCash via appels REST directs.
 * Utilise la vraie API MonCash (sandbox ou production selon la config).
 */
@Service
public class PaymentServiceImpl implements PaymentService {

    private static final Logger logger = LoggerFactory.getLogger(PaymentServiceImpl.class);

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final RestTemplate restTemplate;

    @Value("${moncash.client.id}")
    private String clientId;

    @Value("${moncash.client.secret}")
    private String clientSecret;

    @Value("${moncash.mode}")
    private String mode;

    @Autowired
    public PaymentServiceImpl(OrderRepository orderRepository,
                              PaymentRepository paymentRepository,
                              RestTemplate restTemplate) {
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
        this.restTemplate = restTemplate;
    }

    private String getBaseUrl() {
        if ("sandbox".equalsIgnoreCase(mode)) {
            return "https://sandbox.moncashbutton.digicelgroup.com";
        }
        return "https://moncashbutton.digicelgroup.com";
    }

    /**
     * Initie un paiement pour une commande via la vraie API MonCash.
     * Fonctionne en mode sandbox ET production (seule l'URL de base change).
     */
    @Override
    @Transactional
    public Map<String, String> initiatePayment(Long orderId, String clientEmail) {
        // Charger la commande
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Commande", orderId));
        if (!order.getClient().getEmail().equals(clientEmail)) {
            throw new BadRequestException("Cette commande ne vous appartient pas");
        }
        if (order.getStatus() != OrderStatus.CREATED) {
            throw new BadRequestException("Cette commande a deja ete traitee");
        }

        // Verifier qu'il n'y a pas deja un paiement complete
        Optional<Payment> existingPayment = paymentRepository.findByOrderId(orderId);
        if (existingPayment.isPresent() && existingPayment.get().getStatus() == PaymentStatus.COMPLETED) {
            throw new BadRequestException("Cette commande est deja payee");
        }

        // Generer un orderId unique pour MonCash
        String moncashOrderId = "MJP-" + System.currentTimeMillis();

        // Creer le paiement en base avec statut PENDING
        Payment payment = Payment.builder()
                .order(order)
                .amount(order.getTotalAmount())
                .status(PaymentStatus.PENDING)
                .moncashOrderId(moncashOrderId)
                .build();
        paymentRepository.save(payment);

        // ========== APPEL API MONCASH (Sandbox ou Production) ==========
        try {
            // Etape 1 : Obtenir le token OAuth2
            String accessToken = getAccessToken();
            logger.info("Token MonCash obtenu avec succes (mode: {})", mode);

            // Etape 2 : Creer le paiement sur MonCash
            String paymentUrl = getBaseUrl() + "/Api/v1/CreatePayment";

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(accessToken);
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, Object> paymentBody = new HashMap<>();
            paymentBody.put("amount", order.getTotalAmount());
            paymentBody.put("orderId", moncashOrderId);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(paymentBody, headers);

            logger.info("Appel MonCash CreatePayment - orderId: {}, montant: {} HTG",
                    moncashOrderId, order.getTotalAmount());

            ResponseEntity<Map> response = restTemplate.exchange(
                    paymentUrl, HttpMethod.POST, request, Map.class);

            if (response.getBody() != null) {
                logger.info("Reponse MonCash: {}", response.getBody());

                // Extraire le payment_token de la reponse
                Object tokenData = response.getBody().get("payment_token");
                String token = null;

                if (tokenData instanceof Map) {
                    token = (String) ((Map<String, Object>) tokenData).get("token");
                } else if (tokenData instanceof String) {
                    token = (String) tokenData;
                }

                // Essayer aussi dans "response_data" si pas trouve
                if (token == null && response.getBody().containsKey("response_data")) {
                    Map<String, Object> responseData =
                            (Map<String, Object>) response.getBody().get("response_data");
                    if (responseData != null) {
                        token = (String) responseData.get("token");
                    }
                }

                if (token != null) {
                    String redirectUrl = getBaseUrl()
                            + "/Moncash-middleware/Payment/Redirect?token=" + token;

                    logger.info("Redirection MonCash: {}", redirectUrl);

                    Map<String, String> result = new HashMap<>();
                    result.put("redirectUrl", redirectUrl);
                    result.put("moncashOrderId", moncashOrderId);
                    result.put("amount", String.valueOf(order.getTotalAmount()));
                    return result;
                }

                logger.error("Token MonCash non trouve dans la reponse: {}", response.getBody());
            }

        } catch (Exception e) {
            logger.error("Erreur MonCash CreatePayment: {}", e.getMessage(), e);

            // En mode sandbox, fallback vers la simulation locale si MonCash est inaccessible
            if ("sandbox".equalsIgnoreCase(mode)) {
                logger.warn("MonCash Sandbox inaccessible - Fallback vers simulation locale");
                Map<String, String> result = new HashMap<>();
                result.put("redirectUrl", "/payment-simulate.html?orderId=" + orderId
                        + "&amount=" + order.getTotalAmount()
                        + "&moncashOrderId=" + moncashOrderId);
                result.put("moncashOrderId", moncashOrderId);
                result.put("amount", String.valueOf(order.getTotalAmount()));
                return result;
            }
        }

        throw new BadRequestException("Erreur lors de la creation du paiement MonCash");
    }

    /**
     * Obtient un token OAuth2 aupres de MonCash.
     * Utilise les credentials client_id / client_secret en Basic Auth.
     */
    private String getAccessToken() {
        String tokenUrl = getBaseUrl() + "/Api/oauth/token";

        HttpHeaders headers = new HttpHeaders();
        String credentials = Base64.getEncoder()
                .encodeToString((clientId + ":" + clientSecret).getBytes());
        headers.set("Authorization", "Basic " + credentials);
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        String body = "scope=read,write&grant_type=client_credentials";
        HttpEntity<String> request = new HttpEntity<>(body, headers);

        logger.info("Demande token MonCash a: {}", tokenUrl);

        try {
            ResponseEntity<Map> response = restTemplate.exchange(
                    tokenUrl, HttpMethod.POST, request, Map.class);

            if (response.getBody() != null && response.getBody().containsKey("access_token")) {
                return (String) response.getBody().get("access_token");
            }

            logger.error("Reponse token MonCash invalide: {}", response.getBody());
        } catch (Exception e) {
            logger.error("Erreur connexion MonCash token: {}", e.getMessage());
        }

        throw new BadRequestException("Impossible de se connecter a MonCash. Verifiez vos credentials.");
    }

    /**
     * Simule un paiement reussi (fallback sandbox uniquement).
     * Appele par la page payment-simulate.html si MonCash Sandbox est inaccessible.
     */
    @Transactional
    public void simulatePaymentSuccess(Long orderId) {
        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new BadRequestException("Paiement non trouve"));

        payment.setTransactionId("SIM-" + System.currentTimeMillis());
        payment.setPayerPhone("+509 XXXX XXXX");
        payment.setStatus(PaymentStatus.COMPLETED);
        paymentRepository.save(payment);

        Order order = payment.getOrder();
        order.setStatus(OrderStatus.PAID);
        orderRepository.save(order);

        logger.info("SANDBOX FALLBACK - Paiement simule pour commande {}", order.getOrderNumber());
    }

    /**
     * Traite le callback MonCash apres un paiement reel.
     * MonCash appelle cette URL avec le transactionId une fois le paiement confirme.
     */
    @Override
    @Transactional
    public void handlePaymentCallback(String transactionId) {
        logger.info("Callback MonCash recu - transactionId: {}", transactionId);

        try {
            // Verifier le paiement aupres de MonCash
            String accessToken = getAccessToken();
            String verifyUrl = getBaseUrl() + "/Api/v1/RetrieveTransactionPayment";

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(accessToken);
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, String> body = new HashMap<>();
            body.put("transactionId", transactionId);

            HttpEntity<Map<String, String>> request = new HttpEntity<>(body, headers);

            ResponseEntity<Map> response = restTemplate.exchange(
                    verifyUrl, HttpMethod.POST, request, Map.class);

            if (response.getBody() != null) {
                logger.info("Verification MonCash reponse: {}", response.getBody());

                Map<String, Object> paymentData =
                        (Map<String, Object>) response.getBody().get("payment");

                if (paymentData != null) {
                    String moncashOrderId = (String) paymentData.get("reference");
                    String payer = (String) paymentData.get("payer");

                    Payment payment = paymentRepository.findByMoncashOrderId(moncashOrderId)
                            .orElseThrow(() -> new BadRequestException(
                                    "Paiement non trouve pour orderId: " + moncashOrderId));

                    // Eviter de traiter deux fois
                    if (payment.getStatus() == PaymentStatus.COMPLETED) {
                        logger.info("Paiement deja confirme pour {}", moncashOrderId);
                        return;
                    }

                    payment.setTransactionId(transactionId);
                    payment.setPayerPhone(payer);
                    payment.setStatus(PaymentStatus.COMPLETED);
                    paymentRepository.save(payment);

                    Order order = payment.getOrder();
                    order.setStatus(OrderStatus.PAID);
                    orderRepository.save(order);

                    logger.info("Paiement MonCash confirme - Commande {} payee par {}",
                            order.getOrderNumber(), payer);
                }
            }
        } catch (Exception e) {
            logger.error("Erreur verification paiement MonCash: {}", e.getMessage(), e);
        }
    }

    @Override
    public Map<String, Object> getPaymentStatus(Long orderId) {
        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new BadRequestException("Aucun paiement pour cette commande"));

        Map<String, Object> status = new HashMap<>();
        status.put("orderId", orderId);
        status.put("amount", payment.getAmount());
        status.put("status", payment.getStatus().name());
        status.put("transactionId", payment.getTransactionId());
        status.put("moncashOrderId", payment.getMoncashOrderId());
        status.put("createdAt", payment.getCreatedAt());
        return status;
    }
}