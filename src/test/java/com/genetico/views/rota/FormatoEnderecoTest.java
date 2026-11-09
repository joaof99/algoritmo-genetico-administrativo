package com.genetico.views.rota;

import com.genetico.model.Endereco;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FormatoEnderecoTest {

    @Test
    @DisplayName("Deve exibir o logradouro seguido do número")
    void deveExibirLogradouroSeguidoDoNumero() {
        var endereco = new Endereco("Rua São Pedro", "32", "", "Centro", "88020-000", -27.6, -48.6);

        assertEquals("Rua São Pedro, 32", FormatoEndereco.formatar(endereco));
    }

    @Test
    @DisplayName("Deve exibir somente o logradouro quando o número não estiver preenchido")
    void deveExibirSomenteLogradouroQuandoNumeroNaoEstiverPreenchido() {
        var endereco = new Endereco("Rua São Pedro", " ", "", "Centro", "88020-000", -27.6, -48.6);

        assertEquals("Rua São Pedro", FormatoEndereco.formatar(endereco));
    }
}
