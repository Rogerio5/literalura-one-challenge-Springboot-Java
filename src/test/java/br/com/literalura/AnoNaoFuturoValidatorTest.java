package br.com.literalura;

import br.com.literalura.validation.AnoNaoFuturoValidator;
import org.junit.jupiter.api.Test;

import java.time.Year;

import static org.junit.jupiter.api.Assertions.*;

class AnoNaoFuturoValidatorTest {

    private final AnoNaoFuturoValidator validator =
            new AnoNaoFuturoValidator();

    @Test
    void aceitaAnoAtual() {

        assertTrue(
                validator.isValid(
                        Year.now().getValue(),
                        null
                )
        );
    }

    @Test
    void aceitaAnoAnterior() {

        assertTrue(
                validator.isValid(
                        Year.now().getValue() - 1,
                        null
                )
        );
    }

    @Test
    void rejeitaProximoAno() {

        assertFalse(
                validator.isValid(
                        Year.now().getValue() + 1,
                        null
                )
        );
    }

    @Test
    void rejeitaAnoMuitoDistante() {

        assertFalse(
                validator.isValid(
                        Year.now().getValue() + 100,
                        null
                )
        );
    }

    @Test
    void aceitaValorNuloParaValidacaoSeparada() {

        assertTrue(
                validator.isValid(null, null)
        );
    }

    @Test
    void aceitaAnoHistorico() {

        assertTrue(
                validator.isValid(1881, null)
        );
    }
}