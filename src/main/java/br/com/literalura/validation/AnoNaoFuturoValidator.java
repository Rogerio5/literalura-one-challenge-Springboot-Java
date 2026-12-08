package br.com.literalura.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.Year;

public class AnoNaoFuturoValidator
        implements ConstraintValidator<AnoNaoFuturo, Integer> {

    @Override
    public boolean isValid(
            Integer ano,
            ConstraintValidatorContext context) {

        if (ano == null) {
            return true;
        }

        return ano <= Year.now().getValue();
    }
}