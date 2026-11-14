package com.genetico.views.rota;

import com.genetico.model.Endereco;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.customfield.CustomField;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.shared.Tooltip;

import java.util.ArrayList;
import java.util.List;

final class CampoEnderecosRota extends CustomField<List<Endereco>> {
    private final List<Endereco> enderecosRota = new ArrayList<>();
    private final Grid<Endereco> gridEnderecosRota;
    private final Span contadorEnderecosRota;

    CampoEnderecosRota(List<Endereco> enderecosDisponiveis) {
        super(List.of());

        setLabel("Endereços da rota");
        setWidthFull();

        contadorEnderecosRota = new Span();
        contadorEnderecosRota.setId("contador-enderecos-rota");
        contadorEnderecosRota.addClassName("contador-enderecos");

        var botaoSelecionarEnderecos = new Button("Selecionar endereços",
                VaadinIcon.PLUS.create(),
                evento -> new DialogSelecaoEnderecos(enderecosDisponiveis, enderecosRota, this::substituirEnderecosRota).open()
        );

        botaoSelecionarEnderecos.setId("btn-selecionar-enderecos");

        var cabecalho = new HorizontalLayout(contadorEnderecosRota, botaoSelecionarEnderecos);
        cabecalho.setWidthFull();
        cabecalho.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        cabecalho.setAlignItems(FlexComponent.Alignment.CENTER);

        gridEnderecosRota = criarGridEnderecosRota();

        var conteudo = new VerticalLayout(cabecalho, gridEnderecosRota);
        conteudo.setPadding(false);

        add(conteudo);
        atualizarExibicao();
    }

    private Grid<Endereco> criarGridEnderecosRota() {
        var grid = new Grid<Endereco>();
        grid.setId("grid-enderecos-rota");
        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES);
        grid.setEmptyStateText("Nenhum endereço na rota. Use \"Selecionar endereços\" para escolher.");
        grid.setAllRowsVisible(true);

        ColunasEndereco.adicionar(grid);

        grid.addComponentColumn(this::criarBotaoRemover)
                .setKey("remover")
                .setAutoWidth(true)
                .setFlexGrow(0);

        return grid;
    }

    private Component criarBotaoRemover(Endereco endereco) {
        var botaoRemover = new Button(VaadinIcon.TRASH.create(), evento -> {
            enderecosRota.remove(endereco);
            atualizarExibicao();
            updateValue();
        });

        botaoRemover.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE, ButtonVariant.LUMO_ERROR);
        botaoRemover.setAriaLabel(String.format("Remover %s da rota", FormatoEndereco.formatar(endereco)));
        Tooltip.forComponent(botaoRemover).setText("Remover da rota");

        return botaoRemover;
    }

    private void substituirEnderecosRota(List<Endereco> enderecos) {
        setPresentationValue(enderecos);
        updateValue();
    }

    private void atualizarExibicao() {
        gridEnderecosRota.setItems(enderecosRota);

        contadorEnderecosRota.setText(FormatoQuantidadeEnderecos.formatar(enderecosRota.size()));
    }

    @Override
    protected List<Endereco> generateModelValue() {
        return new ArrayList<>(enderecosRota);
    }

    @Override
    protected void setPresentationValue(List<Endereco> enderecos) {
        enderecosRota.clear();
        enderecosRota.addAll(enderecos);
        atualizarExibicao();
    }
}
