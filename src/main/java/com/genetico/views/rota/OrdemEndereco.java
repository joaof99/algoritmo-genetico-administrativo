package com.genetico.views.rota;

import com.genetico.model.Endereco;

import java.math.BigInteger;
import java.text.Collator;
import java.util.Comparator;
import java.util.Locale;
import java.util.regex.Pattern;

final class OrdemEndereco {
    private static final Pattern DIGITOS_INICIAIS = Pattern.compile("^\\d+");

    static final Comparator<String> ALFABETICA = Collator.getInstance(Locale.of("pt", "BR"))::compare;

    private static final Comparator<String> NUMERO = Comparator
            .comparing(OrdemEndereco::parteNumericaInicial, Comparator.nullsLast(Comparator.naturalOrder()))
            .thenComparing(ALFABETICA);

    static final Comparator<Endereco> LOGRADOURO_E_NUMERO = Comparator
            .comparing(Endereco::getLogradouro, Comparator.nullsLast(ALFABETICA))
            .thenComparing(Endereco::getNumero, Comparator.nullsLast(NUMERO));

    private OrdemEndereco() {
    }

    private static BigInteger parteNumericaInicial(String numero) {
        var digitosIniciais = DIGITOS_INICIAIS.matcher(numero.strip());

        return digitosIniciais.find() ? new BigInteger(digitosIniciais.group()) : null;
    }
}
