package com.genetico.views.rota;

import com.genetico.model.Endereco;
import com.github.mvysny.kaributesting.v10.MockVaadin;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Span;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.github.mvysny.kaributesting.v10.GridKt._getCellComponent;
import static com.github.mvysny.kaributesting.v10.GridKt._getFormattedRow;
import static com.github.mvysny.kaributesting.v10.LocatorJ._click;
import static com.github.mvysny.kaributesting.v10.LocatorJ._get;
import static org.junit.jupiter.api.Assertions.assertEquals;

class CampoEnderecosRotaTest {
    private final Endereco enderecoPaulinaMorais = new Endereco("Av. Paulina de Morais", "455", "", "Jardim Atlântico", "88095-000", -27.5, -48.5);
    private final Endereco enderecoSaoPedro = new Endereco("Rua São Pedro", "32", "", "Centro", "88020-000", -27.6, -48.6);
    private final Endereco enderecoAtlantica = new Endereco("Av. Atlântica", "2100", "", "Centro", "88330-010", -26.9, -48.6);
    private final List<Endereco> enderecosDisponiveis = List.of(enderecoPaulinaMorais, enderecoSaoPedro, enderecoAtlantica);

    @BeforeEach
    void setUp() {
        MockVaadin.setup();
    }

    @AfterEach
    void tearDown() {
        MockVaadin.tearDown();
    }

    @Test
    @DisplayName("Contador deve exibir a quantidade de endereços da rota")
    void contadorDeveExibirQuantidadeDeEnderecosDaRota() {
        var campoEnderecosRota = new CampoEnderecosRota(enderecosDisponiveis);
        UI.getCurrent().add(campoEnderecosRota);

        campoEnderecosRota.setValue(List.of(enderecoPaulinaMorais, enderecoSaoPedro));

        assertEquals("2 endereços", _get(Span.class, spec -> spec.withId("contador-enderecos-rota")).getText());
    }

    @Test
    @DisplayName("Contador deve usar o singular quando houver um único endereço na rota")
    void contadorDeveUsarSingularQuandoHouverUmUnicoEnderecoNaRota() {
        var campoEnderecosRota = new CampoEnderecosRota(enderecosDisponiveis);
        UI.getCurrent().add(campoEnderecosRota);

        campoEnderecosRota.setValue(List.of(enderecoSaoPedro));

        assertEquals("1 endereço", _get(Span.class, spec -> spec.withId("contador-enderecos-rota")).getText());
    }

    @Test
    @DisplayName("Grid deve exibir o logradouro com número, o bairro, o CEP, a cidade, a UF e as coordenadas de cada endereço da rota")
    void gridDeveExibirDadosDeCadaEnderecoDaRota() {
        var campoEnderecosRota = new CampoEnderecosRota(enderecosDisponiveis);
        UI.getCurrent().add(campoEnderecosRota);

        enderecoPaulinaMorais.setCidade("Florianópolis");
        enderecoPaulinaMorais.setUf("SC");
        campoEnderecosRota.setValue(List.of(enderecoPaulinaMorais));

        var linha = _getFormattedRow(_get(Grid.class, spec -> spec.withId("grid-enderecos-rota")), 0);

        assertEquals(List.of("Av. Paulina de Morais, 455", "Jardim Atlântico", "88095-000", "Florianópolis", "SC", "-27.5", "-48.5"), linha.subList(0, 7));
    }

    @Test
    @DisplayName("Remover um endereço deve retirá-lo da rota")
    void removerUmEnderecoDeveRetiraLoDaRota() {
        var campoEnderecosRota = new CampoEnderecosRota(enderecosDisponiveis);
        UI.getCurrent().add(campoEnderecosRota);

        campoEnderecosRota.setValue(List.of(enderecoPaulinaMorais, enderecoSaoPedro));

        _click((Button) _getCellComponent(_get(Grid.class, spec -> spec.withId("grid-enderecos-rota")), 0, "remover"));

        assertEquals(List.of(enderecoSaoPedro), campoEnderecosRota.getValue());
    }

    @Test
    @DisplayName("Confirmar a seleção de endereços deve substituir os endereços da rota")
    @SuppressWarnings("unchecked")
    void confirmarSelecaoDeEnderecosDeveSubstituirEnderecosDaRota() {
        var campoEnderecosRota = new CampoEnderecosRota(enderecosDisponiveis);
        UI.getCurrent().add(campoEnderecosRota);

        campoEnderecosRota.setValue(List.of(enderecoPaulinaMorais));

        _click(_get(Button.class, spec -> spec.withId("btn-selecionar-enderecos")));

        Grid<Endereco> gridSelecaoEnderecos = _get(Grid.class, spec -> spec.withId("grid-selecao-enderecos"));
        gridSelecaoEnderecos.asMultiSelect().deselect(enderecoPaulinaMorais);
        gridSelecaoEnderecos.asMultiSelect().select(enderecoSaoPedro, enderecoAtlantica);

        _click(_get(Button.class, spec -> spec.withId("btn-confirmar-selecao-enderecos")));

        assertEquals(List.of(enderecoSaoPedro, enderecoAtlantica), campoEnderecosRota.getValue());
    }
}
