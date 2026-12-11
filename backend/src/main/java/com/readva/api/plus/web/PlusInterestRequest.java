package com.readva.api.plus.web;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PlusInterestRequest(
        @NotBlank @Size(max = 100) String fullName,
        @NotBlank @Email @Size(max = 254) String contactEmail,
        @NotBlank @Pattern(regexp = "\\d{11}") String cpf,
        boolean wantsToReceiveContract) {

    @AssertTrue(message = "Confirme que deseja receber as condições e o contrato do plano anual.")
    public boolean isWantsToReceiveContract() {
        return wantsToReceiveContract;
    }

    public boolean hasValidCpf() {
        if (cpf == null || !cpf.matches("\\d{11}") || cpf.chars().distinct().count() == 1) return false;
        int firstDigit = cpfDigit(cpf, 9);
        int secondDigit = cpfDigit(cpf, 10);
        return cpf.charAt(9) - '0' == firstDigit && cpf.charAt(10) - '0' == secondDigit;
    }

    @AssertTrue(message = "Informe um CPF válido.")
    public boolean isCpfValid() {
        return hasValidCpf();
    }

    private static int cpfDigit(String cpf, int length) {
        int sum = 0;
        for (int index = 0; index < length; index++) {
            sum += (cpf.charAt(index) - '0') * (length + 1 - index);
        }
        int remainder = sum % 11;
        return remainder < 2 ? 0 : 11 - remainder;
    }

}
