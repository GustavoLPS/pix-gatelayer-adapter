package br.com.pixgatelayeradapter.validations;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = CpfCnpjValidator.class)
@Target({ElementType.METHOD, ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidCpfCnpj {
    String message() default "Cpf ou Cnpj Inválido";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
