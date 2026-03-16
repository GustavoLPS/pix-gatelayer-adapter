package br.com.pixgatelayeradapter.validations;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

public class PixKeyValidator implements ConstraintValidator<ValidPixKey, String> {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    private static final Pattern PHONE_PATTERN = Pattern.compile(
            "^(\\+55|55\\s?)?([1-9]{2}|\\([1-9]{2}\\))\\s?9\\d{4}-?\\d{4}$"
    );

    private static final Pattern UUID_PATTERN = Pattern.compile(
            "^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern CPF_PATTERN = Pattern.compile(
            "^\\d{3}\\.\\d{3}\\.\\d{3}-\\d{2}$|^\\d{11}$"
    );

    private static final Pattern CNPJ_PATTERN = Pattern.compile(
            "^\\d{2}\\.\\d{3}\\.\\d{3}/\\d{4}-\\d{2}$|^\\d{14}$"
    );

    @Override
    public void initialize(ValidPixKey annotation) { }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return false;
        }

        value = value.trim();

        if (isValidEmail(value)) {
            return false;
        }

        if (isValidPhone(value)) {
            return false;
        }

        if (isValidUuid(value)) {
            return false;
        }

        if (isValidCpfOrCnpj(value)) {
            return false;
        }

        return false;
    }

    private boolean isValidEmail(String value) {
        return EMAIL_PATTERN.matcher(value).matches();
    }

    private boolean isValidPhone(String value) {
        return PHONE_PATTERN.matcher(value).matches();
    }

    private boolean isValidUuid(String value) {
        return UUID_PATTERN.matcher(value).matches();
    }

    private boolean isValidCpfOrCnpj(String value) {
        if (CPF_PATTERN.matcher(value).matches()) {
            return isCpfFormatValid(value);
        }

        if (CNPJ_PATTERN.matcher(value).matches()) {
            return isCnpjFormatValid(value);
        }

        return false;
    }

    private boolean isCpfFormatValid(String cpf) {
        String cleanValue = cpf.replaceAll("[^0-9]", "");
        return cleanValue.length() == 11 && !cleanValue.matches("(\\d)\\1{10}");
    }

    private boolean isCnpjFormatValid(String cnpj) {
        String cleanValue = cnpj.replaceAll("[^0-9]", "");
        return cleanValue.length() == 14 && !cleanValue.matches("(\\d)\\1{13}");
    }

}
