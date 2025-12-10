package smart_travel_platform.payment_service.controllers;


import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import smart_travel_platform.payment_service.dtos.requests.CreatePaymentRequestDto;
import smart_travel_platform.payment_service.dtos.response.BasicResponseDto;
import smart_travel_platform.payment_service.exceptions.ApplicationException;
import smart_travel_platform.payment_service.services.PaymentService;



@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @PostMapping
    public ResponseEntity<BasicResponseDto> processPayment(
            @Valid @RequestBody CreatePaymentRequestDto request
    ) throws ApplicationException {
        BasicResponseDto response = paymentService.processPayment(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
