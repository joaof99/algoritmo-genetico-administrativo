package com.genetico.views.rota;

import com.genetico.model.Endereco;

final class FormatoEndereco {
    private FormatoEndereco() {
    }

    static String formatar(Endereco endereco) {
        var numero = endereco.getNumero();

        return numero == null || numero.isBlank()
                ? endereco.getLogradouro()
                : String.format("%s, %s", endereco.getLogradouro(), numero);
    }
}
