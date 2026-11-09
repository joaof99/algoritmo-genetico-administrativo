package com.genetico.views.rota;

final class FormatoQuantidadeEnderecos {
    private FormatoQuantidadeEnderecos() {
    }

    static String formatar(int quantidade) {
        return quantidade == 1
                ? "1 endereço"
                : String.format("%d endereços", quantidade);
    }
}
