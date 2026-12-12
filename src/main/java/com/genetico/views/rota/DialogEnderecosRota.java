package com.genetico.views.rota;

import com.genetico.model.Endereco;
import com.genetico.model.Rota;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;

final class DialogEnderecosRota extends Dialog {

    DialogEnderecosRota(Rota rota) {
        setHeaderTitle(String.format("Rota %d", rota.getId()));
        setWidth("90vw");
        setHeight("85vh");

        var contadorEnderecos = new Span(FormatoQuantidadeEnderecos.formatar(rota.getEnderecos().size()));
        contadorEnderecos.addClassName("contador-enderecos");
        getHeader().add(contadorEnderecos);

        var gridEnderecos = criarGridEnderecos(rota);

        var conteudo = new VerticalLayout(FiltroLogradouro.criar(gridEnderecos.getListDataView()), gridEnderecos);
        conteudo.setPadding(false);
        conteudo.setSizeFull();
        conteudo.setFlexGrow(1, gridEnderecos);

        add(conteudo);

        var botaoFechar = new Button("Fechar", evento -> close());
        botaoFechar.setId("btn-fechar-enderecos-rota");
        getFooter().add(botaoFechar);
    }

    private Grid<Endereco> criarGridEnderecos(Rota rota) {
        var grid = new Grid<Endereco>();
        grid.setId("grid-enderecos-rota-cadastrada");
        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES);
        grid.setEmptyStateText("Nenhum logradouro encontrado");

        ColunasEndereco.adicionar(grid);
        grid.getColumnByKey("latitude").setVisible(false);
        grid.getColumnByKey("longitude").setVisible(false);

        var enderecosOrdenadosPorLogradouroENumero = rota.getEnderecos()
                .stream()
                .sorted(OrdemEndereco.LOGRADOURO_E_NUMERO)
                .toList();

        grid.setItems(enderecosOrdenadosPorLogradouroENumero);

        return grid;
    }
}
