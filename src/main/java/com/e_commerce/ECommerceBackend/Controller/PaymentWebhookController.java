package com.e_commerce.ECommerceBackend.Controller;

import com.e_commerce.ECommerceBackend.Service.PaymentWebhookService;
import com.e_commerce.ECommerceBackend.dto.Requests.PaymentWebhookRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/webhooks/payments")
@RequiredArgsConstructor
public class PaymentWebhookController {

    private final PaymentWebhookService paymentWebhookService;

    /**
     * In production, verify the gateway's signature over the RAW body before
     * parsing anything. Always return 2xx once the event is safely recorded,
     * otherwise the gateway will keep redelivering.
     */
    @PostMapping
    public ResponseEntity<Void> receive(@Valid @RequestBody PaymentWebhookRequest event) {
        paymentWebhookService.handle(event);
        return ResponseEntity.ok().build();
    }
}
