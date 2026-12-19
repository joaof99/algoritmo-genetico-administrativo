package com.genetico.views.rota;

import com.genetico.model.Endereco;

import java.text.Collator;
import java.util.Comparator;
import java.util.Locale;

final class OrdemEndereco {
    static final Comparator<String> ALFABETICA = Collator.getInstance(Locale.of("pt", "BR"))::compare;

    static final Comparator<Endereco> LOGRADOURO_E_NUMERO = Comparator
            .comparing(Endereco::getLogradouro, Comparator.nullsLast(ALFABETICA))
            .thenComparing(Endereco::getNumero, Comparator.nullsLast(ALFABETICA));

    private OrdemEndereco() {
    }
}
