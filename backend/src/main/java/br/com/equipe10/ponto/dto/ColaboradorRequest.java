package br.com.equipe10.ponto.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ColaboradorRequest(
        @NotBlank(message = "O nome é obrigatório") String nome,
        @NotBlank(message = "A matrícula é obrigatória") String matricula,
        @NotBlank(message = "O CPF é obrigatório")
        @Pattern(regexp = "\\d{11}", message = "O CPF deve ter 11 dígitos numéricos") String cpf,
        @NotBlank(message = "O e-mail é obrigatório") @Email(message = "E-mail inválido") String email,
        String cargo,
        String departamento,
        Long jornadaId
) {}
