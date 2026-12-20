package com.genetico.views.rota;

import com.genetico.model.Endereco;
import com.github.mvysny.kaributesting.v10.MockVaadin;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridSortOrder;
import com.vaadin.flow.data.provider.SortDirection;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.github.mvysny.kaributesting.v10.GridKt._findAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ColunasEnderecoTest {

    @BeforeEach
    void setUp() {
        MockVaadin.setup();
    }

    @AfterEach
    void tearDown() {
        MockVaadin.tearDown();
    }

    @Test
    @DisplayName("Todas as colunas de endereço devem permitir ordenação")
    void todasAsColunasDeEnderecoDevemPermitirOrdenacao() {
        var grid = new Grid<Endereco>();

        ColunasEndereco.adicionar(grid);

        assertTrue(grid.getColumns().stream().allMatch(Grid.Column::isSortable));
    }

    @Test
    @DisplayName("Ordenação de texto deve tratar letras acentuadas como no português")
    void ordenacaoDeTextoDeveTratarLetrasAcentuadasComoNoPortugues() {
        var enderecoZonaNorte = new Endereco("Rua A", "1", "", "Zona Norte", "88000-000", -27.5, -48.5);
        var enderecoAguaVerde = new Endereco("Rua B", "2", "", "Água Verde", "88000-000", -27.5, -48.5);
        var enderecoBelaVista = new Endereco("Rua C", "3", "", "Bela Vista", "88000-000", -27.5, -48.5);


        var grid = criarGridOrdenada(List.of(enderecoZonaNorte, enderecoAguaVerde, enderecoBelaVista), "bairro");
        assertEquals(List.of(enderecoAguaVerde, enderecoBelaVista, enderecoZonaNorte), _findAll(grid));
    }

    @Test
    @DisplayName("Endereços sem o campo ordenado informado devem ficar no fim")
    void enderecosSemCampoOrdenadoInformadoDevemFicarNoFim() {
        var enderecoSemCidade = new Endereco("Rua A", "1", "", "Centro", "88000-000", -27.5, -48.5);
        var enderecoItapeva = new Endereco("Rua B", "2", "", "Centro", "18400-000", -23.9, -48.8);
        enderecoItapeva.setCidade("Itapeva");

        var grid = criarGridOrdenada(List.of(enderecoSemCidade, enderecoItapeva), "cidade");

        assertEquals(List.of(enderecoItapeva, enderecoSemCidade), _findAll(grid));
    }

    @Test
    @DisplayName("Latitude deve ser ordenada pelo valor numérico")
    void latitudeDeveSerOrdenadaPeloValorNumerico() {
        var enderecoLatitudeMenosNove = new Endereco("Rua A", "1", "", "Centro", "88000-000", -9.5, -48.5);
        var enderecoLatitudeMenosVinteETres = new Endereco("Rua B", "2", "", "Centro", "88000-000", -23.5, -48.5);
        var enderecoLatitudeMenosDez = new Endereco("Rua C", "3", "", "Centro", "88000-000", -10.0, -48.5);

        var grid = criarGridOrdenada(List.of(enderecoLatitudeMenosNove, enderecoLatitudeMenosVinteETres, enderecoLatitudeMenosDez), "latitude");

        assertEquals(List.of(enderecoLatitudeMenosVinteETres, enderecoLatitudeMenosDez, enderecoLatitudeMenosNove), _findAll(grid));
    }

    @Test
    @DisplayName("Endereço deve ser ordenado pelo logradouro e, em caso de empate, pelo número")
    void enderecoDeveSerOrdenadoPeloLogradouroEEmCasoDeEmpatePeloNumero() {
        var enderecoSaoPedroNumeroDois = new Endereco("Rua São Pedro", "2", "", "Centro", "88000-000", -27.5, -48.5);
        var enderecoAtlantica = new Endereco("Av. Atlântica", "50", "", "Centro", "88000-000", -27.5, -48.5);
        var enderecoSaoPedroNumeroUm = new Endereco("Rua São Pedro", "1", "", "Centro", "88000-000", -27.5, -48.5);

        var grid = criarGridOrdenada(List.of(enderecoSaoPedroNumeroDois, enderecoAtlantica, enderecoSaoPedroNumeroUm), "endereco");

        assertEquals(List.of(enderecoAtlantica, enderecoSaoPedroNumeroUm, enderecoSaoPedroNumeroDois), _findAll(grid));
    }

    @Test
    @DisplayName("Número do endereço deve ser ordenado pelo valor numérico")
    void numeroDoEnderecoDeveSerOrdenadoPeloValorNumerico() {
        var enderecoNumeroDez = new Endereco("Rua São Pedro", "10", "", "Centro", "88000-000", -27.5, -48.5);
        var enderecoNumeroDois = new Endereco("Rua São Pedro", "2", "", "Centro", "88000-000", -27.5, -48.5);

        var grid = criarGridOrdenada(List.of(enderecoNumeroDez, enderecoNumeroDois), "endereco");

        assertEquals(List.of(enderecoNumeroDois, enderecoNumeroDez), _findAll(grid));
    }

    @Test
    @DisplayName("Número do endereço com sufixo deve ser ordenado pela parte numérica inicial")
    void numeroDoEnderecoComSufixoDeveSerOrdenadoPelaParteNumericaInicial() {
        var enderecoNumeroMil = new Endereco("Rua São Pedro", "1000", "", "Centro", "88000-000", -27.5, -48.5);
        var enderecoNumeroComSufixo = new Endereco("Rua São Pedro", "627/701", "", "Centro", "88000-000", -27.5, -48.5);

        var grid = criarGridOrdenada(List.of(enderecoNumeroMil, enderecoNumeroComSufixo), "endereco");

        assertEquals(List.of(enderecoNumeroComSufixo, enderecoNumeroMil), _findAll(grid));
    }

    @Test
    @DisplayName("Endereço sem número deve ficar depois dos endereços numerados do mesmo logradouro")
    void enderecoSemNumeroDeveFicarDepoisDosEnderecosNumeradosDoMesmoLogradouro() {
        var enderecoSemNumero = new Endereco("Rua São Pedro", "S/N", "", "Centro", "88000-000", -27.5, -48.5);
        var enderecoNumeroDez = new Endereco("Rua São Pedro", "10", "", "Centro", "88000-000", -27.5, -48.5);

        var grid = criarGridOrdenada(List.of(enderecoSemNumero, enderecoNumeroDez), "endereco");

        assertEquals(List.of(enderecoNumeroDez, enderecoSemNumero), _findAll(grid));
    }

    private Grid<Endereco> criarGridOrdenada(List<Endereco> enderecos, String chaveColuna) {
        var grid = new Grid<Endereco>();
        ColunasEndereco.adicionar(grid);
        grid.setItems(enderecos);

        grid.sort(List.of(new GridSortOrder<>(grid.getColumnByKey(chaveColuna), SortDirection.ASCENDING)));

        return grid;
    }
}
