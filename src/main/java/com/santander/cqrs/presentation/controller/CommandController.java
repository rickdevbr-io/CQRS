package com.santander.cqrs.presentation.controller;

import com.santander.cqrs.application.dto.command.DepositCommand;
import com.santander.cqrs.application.dto.command.PaymentCommand;
import com.santander.cqrs.application.dto.response.CommandResponse;
import com.santander.cqrs.application.service.command.TransactionCommandService;
import com.santander.cqrs.domain.model.Transaction;
import com.santander.cqrs.infrastructure.security.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/commands")
@CrossOrigin(origins = "*")
public class CommandController {

    @Autowired
    private TransactionCommandService transactionCommandService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/deposit")
    public ResponseEntity<CommandResponse<Transaction>> deposit(
            @Valid @RequestBody DepositCommand command,
            HttpServletRequest request) {
        try {
            Long userId = getUserIdFromToken(request);
            Transaction transaction = transactionCommandService.deposit(userId, command);
            return ResponseEntity.ok(CommandResponse.success("Depósito realizado com sucesso", transaction));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(CommandResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body(CommandResponse.error("Erro interno do servidor"));
        }
    }

    @PostMapping("/payment")
    public ResponseEntity<CommandResponse<Transaction>> payment(
            @Valid @RequestBody PaymentCommand command,
            HttpServletRequest request) {
        try {
            Long userId = getUserIdFromToken(request);
            Transaction transaction = transactionCommandService.payment(userId, command);
            return ResponseEntity.ok(CommandResponse.success("Pagamento realizado com sucesso", transaction));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(CommandResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body(CommandResponse.error("Erro interno do servidor"));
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
