package br.com.pixgatelayeradapter.validations;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = PixKeyValidator.class)
@Target({ElementType.METHOD, ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidPixKey {
    String message() default "Chave pix inválida";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
