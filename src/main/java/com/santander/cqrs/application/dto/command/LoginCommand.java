package com.santander.cqrs.application.dto.command;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginCommand(
    @NotBlank(message = "Login é obrigatório")
    @Email(message = "Login deve ser um email válido")
    String login,
    
    @NotBlank(message = "Senha é obrigatória")
    String password
) {}
