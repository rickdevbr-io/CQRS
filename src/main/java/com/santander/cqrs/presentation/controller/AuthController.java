package com.santander.cqrs.presentation.controller;

import com.santander.cqrs.application.dto.command.LoginCommand;
import com.santander.cqrs.application.dto.command.RegisterUserCommand;
import com.santander.cqrs.application.dto.response.AuthResponse;
import com.santander.cqrs.application.dto.response.CommandResponse;
import com.santander.cqrs.application.service.command.UserCommandService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private UserCommandService userCommandService;

    @PostMapping("/register")
    public ResponseEntity<CommandResponse<AuthResponse>> register(@Valid @RequestBody RegisterUserCommand command) {
        try {
            AuthResponse response = userCommandService.registerUser(command);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(CommandResponse.success("Usuário cadastrado com sucesso", response));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(CommandResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(CommandResponse.error("Erro interno do servidor"));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<CommandResponse<AuthResponse>> login(@Valid @RequestBody LoginCommand command) {
        try {
            AuthResponse response = userCommandService.login(command);
            return ResponseEntity.ok(CommandResponse.success("Login realizado com sucesso", response));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(CommandResponse.error("Credenciais inválidas"));
        }
    }
}
