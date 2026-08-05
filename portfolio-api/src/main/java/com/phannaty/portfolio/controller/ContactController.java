package com.phannaty.portfolio.controller;

import com.phannaty.portfolio.dto.ContactRequest;
import com.phannaty.portfolio.dto.ContactResponse;
import com.phannaty.portfolio.security.ClientIpResolver;
import com.phannaty.portfolio.security.ContactRateLimiter;
import com.phannaty.portfolio.service.ContactService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ContactController {

    private final ContactService contactService;
    private final ContactRateLimiter contactRateLimiter;

    /**
     * POST /api/v1/contact
     *
     * Laravel equivalent:
     *   Route::post('/contact', [ContactController::class, 'send']);
     *   public function send(ContactRequest $request) { ... }
     *
     * @RequestBody ContactRequest request → Laravel's $request->validated()
     *   Deserializes the JSON body into a ContactRequest object.
     *
     * @Valid → triggers validation annotations on ContactRequest.
     *   If validation fails, MethodArgumentNotValidException is thrown
     *   and caught by GlobalExceptionHandler → returns 422 JSON.
     */
    @PostMapping("/contact")
    public ResponseEntity<ContactResponse> sendContact(@Valid @RequestBody ContactRequest request,
                                                        HttpServletRequest httpRequest) {
        contactRateLimiter.checkAllowed(ClientIpResolver.resolve(httpRequest));
        ContactResponse response = contactService.send(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
