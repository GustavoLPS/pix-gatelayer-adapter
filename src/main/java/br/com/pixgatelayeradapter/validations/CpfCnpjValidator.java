package br.com.pixgatelayeradapter.validations;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class CpfCnpjValidator implements ConstraintValidator<ValidCpfCnpj, String> {
    @Override
    public void initialize(ValidCpfCnpj annotation) { }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return false;
        }

        String cleanValue = value.replaceAll("[^0-9]", "");

        if (cleanValue.length() == 11) {
            return isValidCpf(cleanValue);
        } else if (cleanValue.length() == 14) {
            return isValidCnpj(cleanValue);
        }
        return false;
    }

    private boolean isValidCnpj(String cpf) {
        return !cpf.matches("(\\d)\\1{10}");
    }

    private boolean isValidCpf(String cnpj) {
        return !cnpj.matches("(\\d)\\1{13}");
    }
}
