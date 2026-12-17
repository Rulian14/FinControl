package com.fincontrol.domain.valueobject;

import java.text.Normalizer;
import java.util.regex.Pattern;

import com.fincontrol.domain.exception.NomeException;

public record Nome(String nome) {
        private static final Pattern NOME_PATTERN =
            Pattern.compile("[\\p{L}\\p{N}][\\p{L}\\p{M}\\p{N} ()/$%&-]*");
        private static final int TAMANHO_MAXIMO = 200;
          private static final Pattern ESPACOS_DUPLICADOS_PATTERN =
            Pattern.compile(" {2,}");

        public Nome{
            if(nome == null)  throw NomeException.valorNulo();

            nome = Normalizer.normalize(nome.strip(), Normalizer.Form.NFC);
            nome = ESPACOS_DUPLICADOS_PATTERN
                .matcher(nome)
                .replaceAll(" ");


            if (nome.isBlank()) {
                throw NomeException.nomeVazio();
            }

            int tamanho = nome.codePointCount(0, nome.length());
            if (tamanho > TAMANHO_MAXIMO) {
                throw NomeException.nomeMuitoComprido(tamanho, TAMANHO_MAXIMO);
            }

            if (!NOME_PATTERN.matcher(nome).matches()) {
                throw NomeException.formatoInvalido();
            }

        }
        public static Nome de(String nome) {
            return new Nome(nome);
        }

}
