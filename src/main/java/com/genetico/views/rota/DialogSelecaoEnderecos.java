package com.genetico.views.rota;

import com.genetico.model.Endereco;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

final class DialogSelecaoEnderecos extends Dialog {
    private final List<Endereco> enderecosDisponiveis;
    private final Grid<Endereco> gridEnderecos;
    private final Span contadorEnderecosSelecionados;

    DialogSelecaoEnderecos(List<Endereco> enderecosDisponiveis, List<Endereco> enderecosRota, Consumer<List<Endereco>> aoConfirmar) {
        this.enderecosDisponiveis = enderecosDisponiveis;

        setHeaderTitle("Selecionar endereços da rota");
        setWidth("90vw");
        setHeight("85vh");

        contadorEnderecosSelecionados = new Span();
        contadorEnderecosSelecionados.setId("contador-enderecos-selecionados");
        contadorEnderecosSelecionados.addClassName("contador-enderecos");

        gridEnderecos = criarGridEnderecos();
        gridEnderecos.asMultiSelect().addSelectionListener(evento -> manterSelecionadosEnderecosOcultosPeloFiltro(evento.getRemovedSelection()));
        gridEnderecos.asMultiSelect().addValueChangeListener(evento -> atualizarContador());
        gridEnderecos.asMultiSelect().setValue(new HashSet<>(enderecosRota));
        atualizarContador();

        var conteudo = new VerticalLayout(FiltroLogradouro.criar(gridEnderecos.getListDataView()), gridEnderecos);
        conteudo.setPadding(false);
        conteudo.setSizeFull();
        conteudo.setFlexGrow(1, gridEnderecos);

        add(conteudo);

        var botaoConfirmar = new Button("Confirmar", evento -> {
            aoConfirmar.accept(buscarEnderecosSelecionados());
            close();
        });

        botaoConfirmar.setId("btn-confirmar-selecao-enderecos");
        botaoConfirmar.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        var botaoCancelar = new Button("Cancelar", evento -> close());
        botaoCancelar.setId("btn-cancelar-selecao-enderecos");

        getFooter().add(contadorEnderecosSelecionados, botaoCancelar, botaoConfirmar);
    }

    private Grid<Endereco> criarGridEnderecos() {
        var grid = new Grid<Endereco>();
        grid.setId("grid-selecao-enderecos");
        grid.setSelectionMode(Grid.SelectionMode.MULTI);
        grid.addItemClickListener(evento -> {
            var cliqueForaDoCheckbox = evento.getColumn() != null;

            if (cliqueForaDoCheckbox) {
                alternarSelecao(grid, evento.getItem());
            }
        });

        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES);
        grid.setEmptyStateText("Nenhum logradouro encontrado");

        ColunasEndereco.adicionar(grid);

        grid.setItems(enderecosDisponiveis);

        return grid;
    }

    private void alternarSelecao(Grid<Endereco> grid, Endereco endereco) {
        if (grid.asMultiSelect().isSelected(endereco)) {
            grid.deselect(endereco);
        } else {
            grid.select(endereco);
        }
    }

    private void manterSelecionadosEnderecosOcultosPeloFiltro(Set<Endereco> enderecosDesmarcados) {
        var enderecosOcultos = new HashSet<>(enderecosDesmarcados);
        gridEnderecos.getListDataView().getItems().forEach(enderecosOcultos::remove);

        gridEnderecos.asMultiSelect().select(enderecosOcultos);
    }

    private void atualizarContador() {
        var quantidadeSelecionados = gridEnderecos.getSelectedItems().size();

        contadorEnderecosSelecionados.setText(quantidadeSelecionados == 1
                ? "1 selecionado"
                : String.format("%d selecionados", quantidadeSelecionados));
    }

    private List<Endereco> buscarEnderecosSelecionados() {
        var enderecosSelecionados = gridEnderecos.getSelectedItems();

        return enderecosDisponiveis.stream()
                .filter(enderecosSelecionados::contains)
                .toList();
    }
}
