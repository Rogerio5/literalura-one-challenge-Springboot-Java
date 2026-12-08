package br.com.literalura.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = AnoNaoFuturoValidator.class)
@Target({
        ElementType.FIELD,
        ElementType.PARAMETER,
        ElementType.METHOD,
        ElementType.ANNOTATION_TYPE
})
@Retention(RetentionPolicy.RUNTIME)
public @interface AnoNaoFuturo {

    String message() default
            "O ano informado nao pode ser maior que o ano atual";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}