package com.genetico.views.rota;

import com.genetico.model.Endereco;
import com.github.mvysny.kaributesting.v10.MockVaadin;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.textfield.TextField;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

import static com.github.mvysny.kaributesting.v10.GridKt._clickItem;
import static com.github.mvysny.kaributesting.v10.LocatorJ._click;
import static com.github.mvysny.kaributesting.v10.LocatorJ._get;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DialogSelecaoEnderecosTest {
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
    @DisplayName("Filtro deve exibir apenas os endereços cujo logradouro contém o texto informado, sem diferenciar maiúsculas de minúsculas")
    void filtroDeveExibirApenasEnderecosCujoLogradouroContemTextoInformado() {
        var enderecosRota = List.<Endereco>of();
        Consumer<List<Endereco>> aoConfirmar = enderecos -> {};
        var dialogSelecaoEnderecos = new DialogSelecaoEnderecos(enderecosDisponiveis, enderecosRota, aoConfirmar);
        dialogSelecaoEnderecos.open();

        _get(TextField.class, spec -> spec.withId("txt-filtro-logradouro")).setValue("av.");

        assertEquals(List.of(enderecoPaulinaMorais, enderecoAtlantica), buscarGridSelecaoEnderecos().getListDataView().getItems().toList());
    }

    @Test
    @DisplayName("Endereços que já estão na rota devem vir selecionados ao abrir o diálogo")
    void enderecosQueJaEstaoNaRotaDevemVirSelecionadosAoAbrirDialogo() {
        var enderecosRota = List.of(enderecoSaoPedro);
        Consumer<List<Endereco>> aoConfirmar = enderecos -> {};
        var dialogSelecaoEnderecos = new DialogSelecaoEnderecos(enderecosDisponiveis, enderecosRota, aoConfirmar);
        dialogSelecaoEnderecos.open();

        assertEquals(Set.of(enderecoSaoPedro), buscarGridSelecaoEnderecos().getSelectedItems());
    }

    @Test
    @DisplayName("Contador deve exibir a quantidade de endereços selecionados")
    void contadorDeveExibirQuantidadeDeEnderecosSelecionados() {
        var enderecosRota = List.<Endereco>of();
        Consumer<List<Endereco>> aoConfirmar = enderecos -> {};
        var dialogSelecaoEnderecos = new DialogSelecaoEnderecos(enderecosDisponiveis, enderecosRota, aoConfirmar);
        dialogSelecaoEnderecos.open();

        buscarGridSelecaoEnderecos().asMultiSelect().select(enderecoPaulinaMorais, enderecoAtlantica);

        assertEquals("2 selecionados", _get(Span.class, spec -> spec.withId("contador-enderecos-selecionados")).getText());
    }

    @Test
    @DisplayName("Contador deve usar o singular quando houver um único endereço selecionado")
    void contadorDeveUsarSingularQuandoHouverUmUnicoEnderecoSelecionado() {
        var enderecosRota = List.of(enderecoSaoPedro);
        Consumer<List<Endereco>> aoConfirmar = enderecos -> {};
        var dialogSelecaoEnderecos = new DialogSelecaoEnderecos(enderecosDisponiveis, enderecosRota, aoConfirmar);
        dialogSelecaoEnderecos.open();

        assertEquals("1 selecionado", _get(Span.class, spec -> spec.withId("contador-enderecos-selecionados")).getText());
    }

    @Test
    @DisplayName("Endereços selecionados devem continuar selecionados quando o filtro os ocultar")
    void enderecosSelecionadosDevemContinuarSelecionadosQuandoFiltroOsOcultar() {
        var enderecosRota = List.<Endereco>of();
        Consumer<List<Endereco>> aoConfirmar = enderecos -> {};
        var dialogSelecaoEnderecos = new DialogSelecaoEnderecos(enderecosDisponiveis, enderecosRota, aoConfirmar);
        dialogSelecaoEnderecos.open();

        buscarGridSelecaoEnderecos().asMultiSelect().select(enderecoSaoPedro);
        _get(TextField.class, spec -> spec.withId("txt-filtro-logradouro")).setValue("Atlântica");

        assertTrue(buscarGridSelecaoEnderecos().getSelectedItems().contains(enderecoSaoPedro));
    }

    @Test
    @DisplayName("Desmarcar todos deve manter selecionados os endereços ocultos pelo filtro")
    void desmarcarTodosDeveManterSelecionadosEnderecosOcultosPeloFiltro() {
        var enderecosRota = List.of(enderecoSaoPedro, enderecoAtlantica);
        Consumer<List<Endereco>> aoConfirmar = enderecos -> {};
        var dialogSelecaoEnderecos = new DialogSelecaoEnderecos(enderecosDisponiveis, enderecosRota, aoConfirmar);
        dialogSelecaoEnderecos.open();

        _get(TextField.class, spec -> spec.withId("txt-filtro-logradouro")).setValue("Atlântica");
        buscarGridSelecaoEnderecos().deselectAll();

        assertEquals(Set.of(enderecoSaoPedro), buscarGridSelecaoEnderecos().getSelectedItems());
    }

    @Test
    @DisplayName("Clicar na linha de um endereço não selecionado deve selecioná-lo")
    void clicarNaLinhaDeUmEnderecoNaoSelecionadoDeveSelecionaLo() {
        var enderecosRota = List.<Endereco>of();
        Consumer<List<Endereco>> aoConfirmar = enderecos -> {};
        var dialogSelecaoEnderecos = new DialogSelecaoEnderecos(enderecosDisponiveis, enderecosRota, aoConfirmar);
        dialogSelecaoEnderecos.open();

        _clickItem(buscarGridSelecaoEnderecos(), 1, "endereco");

        assertEquals(Set.of(enderecoSaoPedro), buscarGridSelecaoEnderecos().getSelectedItems());
    }

    @Test
    @DisplayName("Clicar na linha de um endereço selecionado deve desmarcá-lo")
    void clicarNaLinhaDeUmEnderecoSelecionadoDeveDesmarcaLo() {
        var enderecosRota = List.of(enderecoSaoPedro);
        Consumer<List<Endereco>> aoConfirmar = enderecos -> {};
        var dialogSelecaoEnderecos = new DialogSelecaoEnderecos(enderecosDisponiveis, enderecosRota, aoConfirmar);
        dialogSelecaoEnderecos.open();

        _clickItem(buscarGridSelecaoEnderecos(), 1, "endereco");

        assertTrue(buscarGridSelecaoEnderecos().getSelectedItems().isEmpty());
    }

    @Test
    @DisplayName("Confirmar deve devolver somente os endereços selecionados")
    void confirmarDeveDevolverSomenteEnderecosSelecionados() {
        var enderecosConfirmados = new ArrayList<Endereco>();
        var enderecosRota = List.<Endereco>of();
        Consumer<List<Endereco>> aoConfirmar = enderecosConfirmados::addAll;
        var dialogSelecaoEnderecos = new DialogSelecaoEnderecos(enderecosDisponiveis, enderecosRota, aoConfirmar);
        dialogSelecaoEnderecos.open();

        buscarGridSelecaoEnderecos().asMultiSelect().select(enderecoAtlantica, enderecoPaulinaMorais);
        _click(_get(Button.class, spec -> spec.withId("btn-confirmar-selecao-enderecos")));

        assertEquals(List.of(enderecoPaulinaMorais, enderecoAtlantica), enderecosConfirmados);
    }

    @Test
    @DisplayName("Cancelar não deve devolver os endereços selecionados")
    void cancelarNaoDeveDevolverEnderecosSelecionados() {
        var enderecosConfirmados = new ArrayList<Endereco>();
        var enderecosRota = List.<Endereco>of();
        Consumer<List<Endereco>> aoConfirmar = enderecosConfirmados::addAll;
        var dialogSelecaoEnderecos = new DialogSelecaoEnderecos(enderecosDisponiveis, enderecosRota, aoConfirmar);
        dialogSelecaoEnderecos.open();

        buscarGridSelecaoEnderecos().asMultiSelect().select(enderecoAtlantica);
        _click(_get(Button.class, spec -> spec.withId("btn-cancelar-selecao-enderecos")));

        assertTrue(enderecosConfirmados.isEmpty());
    }

    @SuppressWarnings("unchecked")
    private Grid<Endereco> buscarGridSelecaoEnderecos() {
        return _get(Grid.class, spec -> spec.withId("grid-selecao-enderecos"));
    }
}
