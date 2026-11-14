package com.genetico.views.rota;

import com.genetico.model.Endereco;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.function.ValueProvider;

import java.util.Comparator;

final class ColunasEndereco {
    private static final Comparator<Double> ORDEM_NUMERICA = Comparator.naturalOrder();

    private ColunasEndereco() {
    }

    static void adicionar(Grid<Endereco> grid) {
        grid.addColumn(FormatoEndereco::formatar)
                .setKey("endereco")
                .setHeader("Endereço")
                .setComparator(OrdemEndereco.LOGRADOURO_E_NUMERO)
                .setAutoWidth(true);

        adicionarColuna(grid, "bairro", "Bairro", Endereco::getBairro, OrdemEndereco.ALFABETICA);
        adicionarColuna(grid, "cep", "CEP", Endereco::getCep, OrdemEndereco.ALFABETICA);
        adicionarColuna(grid, "cidade", "Cidade", Endereco::getCidade, OrdemEndereco.ALFABETICA);
        adicionarColuna(grid, "uf", "UF", Endereco::getUf, OrdemEndereco.ALFABETICA);
        adicionarColuna(grid, "latitude", "Latitude", Endereco::getLatitude, ORDEM_NUMERICA);
        adicionarColuna(grid, "longitude", "Longitude", Endereco::getLongitude, ORDEM_NUMERICA);
    }

    private static <V> void adicionarColuna(Grid<Endereco> grid, String chave, String cabecalho,
                                           ValueProvider<Endereco, V> valor, Comparator<V> ordem) {
        grid.addColumn(valor)
                .setKey(chave)
                .setHeader(cabecalho)
                .setComparator(Comparator.comparing(valor, Comparator.nullsLast(ordem)))
                .setAutoWidth(true);
    }
}
