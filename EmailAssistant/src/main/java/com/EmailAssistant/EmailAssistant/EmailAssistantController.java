package com.EmailAssistant.EmailAssistant;

import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/email")
@AllArgsConstructor
@CrossOrigin(origins = "*")
public class EmailAssistantController {
    private EmailResponceService emailResponceService;

    @PostMapping("/generate")
    public ResponseEntity<String> generateResponce(@RequestBody Email email){
        String responce = emailResponceService.generateEmail(email);
        return ResponseEntity.ok(responce);
    }
}
