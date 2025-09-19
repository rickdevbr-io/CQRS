package com.santander.cqrs.application.service.command;

import com.santander.cqrs.application.dto.command.LoginCommand;
import com.santander.cqrs.application.dto.command.RegisterUserCommand;
import com.santander.cqrs.application.dto.response.AuthResponse;
import com.santander.cqrs.domain.model.Account;
import com.santander.cqrs.domain.model.User;
import com.santander.cqrs.infrastructure.repository.AccountRepository;
import com.santander.cqrs.infrastructure.repository.UserRepository;
import com.santander.cqrs.infrastructure.security.JwtUtil;
import com.santander.cqrs.application.service.validation.CpfValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserCommandService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private CpfValidator cpfValidator;

    @Transactional
    public AuthResponse registerUser(RegisterUserCommand command) {
        if (!cpfValidator.isValid(command.cpf())) {
            throw new IllegalArgumentException("CPF inválido");
        }

        if (userRepository.existsByLogin(command.login())) {
            throw new IllegalArgumentException("Email já está em uso");
        }

        if (userRepository.existsByCpf(command.cpf())) {
            throw new IllegalArgumentException("CPF já está cadastrado");
        }

        User user = new User(
                command.fullName(),
                command.cpf(),
                command.login(),
                passwordEncoder.encode(command.password())
        );

        user = userRepository.save(user);

        Account account = new Account(user.getId());
        accountRepository.save(account);

        String token = jwtUtil.generateToken(user.getLogin(), user.getId());

        return new AuthResponse(token, user.getId(), user.getFullName(), user.getLogin());
    }

    public AuthResponse login(LoginCommand command) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(command.login(), command.password())
            );

            User user = userRepository.findByLogin(command.login())
                    .orElseThrow(() -> new BadCredentialsException("Credenciais inválidas"));

            String token = jwtUtil.generateToken(user.getLogin(), user.getId());

            return new AuthResponse(token, user.getId(), user.getFullName(), user.getLogin());

        } catch (BadCredentialsException e) {
            throw new BadCredentialsException("Credenciais inválidas");
        }
    }
}
