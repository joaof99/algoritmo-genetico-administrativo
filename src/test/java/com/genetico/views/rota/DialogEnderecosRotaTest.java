package com.genetico.views.rota;

import com.genetico.model.Endereco;
import com.genetico.model.Rota;
import com.github.mvysny.kaributesting.v10.MockVaadin;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.textfield.TextField;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.github.mvysny.kaributesting.v10.GridKt._findAll;
import static com.github.mvysny.kaributesting.v10.LocatorJ._get;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class DialogEnderecosRotaTest {
    private final Endereco enderecoRuaC = new Endereco("Rua C", "10", "", "Centro", "", -9.5, -8.3);
    private final Endereco enderecoAvenidaAtlantica = new Endereco("Av. Atlântica", "300", "", "Centro", "", -10.5, -24.3);
    private final Endereco enderecoRuaA = new Endereco("Rua A", "20", "", "Centro", "", -11.5, -25.3);

    @BeforeEach
    void setUp() {
        MockVaadin.setup();
        new DialogEnderecosRota(new Rota(List.of(enderecoRuaC, enderecoAvenidaAtlantica, enderecoRuaA))).open();
    }

    @AfterEach
    void tearDown() {
        MockVaadin.tearDown();
    }

    @Test
    @DisplayName("Endereços da rota devem ser exibidos em ordem alfabética")
    void enderecosDaRotaDevemSerExibidosEmOrdemAlfabetica() {
        assertEquals(List.of(enderecoAvenidaAtlantica, enderecoRuaA, enderecoRuaC), _findAll(buscarGridEnderecos()));
    }

    @Test
    @DisplayName("Latitude e longitude não devem ser exibidas")
    void latitudeELongitudeNaoDevemSerExibidas() {
        var grid = buscarGridEnderecos();

        assertFalse(grid.getColumnByKey("latitude").isVisible() || grid.getColumnByKey("longitude").isVisible());
    }

    @Test
    @DisplayName("Filtro deve exibir somente os endereços cujo logradouro contém o termo informado")
    void filtroDeveExibirSomenteEnderecosCujoLogradouroContemTermoInformado() {
        _get(TextField.class, spec -> spec.withId("txt-filtro-logradouro")).setValue("rua");

        assertEquals(List.of(enderecoRuaA, enderecoRuaC), _findAll(buscarGridEnderecos()));
    }

    @SuppressWarnings("unchecked")
    private Grid<Endereco> buscarGridEnderecos() {
        return _get(Grid.class, spec -> spec.withId("grid-enderecos-rota-cadastrada"));
    }
}
