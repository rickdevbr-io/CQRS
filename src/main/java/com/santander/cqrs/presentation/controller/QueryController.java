package com.santander.cqrs.presentation.controller;

import com.santander.cqrs.application.dto.query.BalanceQueryResult;
import com.santander.cqrs.application.service.query.BalanceQueryService;
import com.santander.cqrs.infrastructure.security.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/queries")
@CrossOrigin(origins = "*")
public class QueryController {

    @Autowired
    private BalanceQueryService balanceQueryService;

    @Autowired
    private JwtUtil jwtUtil;

    @GetMapping("/balance")
    public ResponseEntity<BalanceQueryResult> getBalance(HttpServletRequest request) {
        try {
            Long userId = getUserIdFromToken(request);
            BalanceQueryResult balance = balanceQueryService.getBalance(userId);
            return ResponseEntity.ok(balance);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    private Long getUserIdFromToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new IllegalArgumentException("Token JWT não encontrado");
        }
        
        String token = authHeader.substring(7);
        return jwtUtil.extractUserId(token);
    }
}
