package com.genetico.views.rota;

import com.genetico.model.Endereco;
import com.genetico.model.Rota;
import com.genetico.service.EnderecoService;
import com.genetico.service.RotaService;
import com.github.mvysny.kaributesting.v10.MockVaadin;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.textfield.TextField;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static com.github.mvysny.kaributesting.v10.GridKt._doubleClickItem;
import static com.github.mvysny.kaributesting.v10.GridKt._getCellComponent;
import static com.github.mvysny.kaributesting.v10.GridKt._getFormatted;
import static com.github.mvysny.kaributesting.v10.GridKt._size;
import static com.github.mvysny.kaributesting.v10.LocatorJ._click;
import static com.github.mvysny.kaributesting.v10.LocatorJ._get;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RotaViewTest {
    @Mock
    private EnderecoService enderecoService;

    @Mock
    private RotaService rotaService;

    @BeforeEach
    void setUp() {
        MockVaadin.setup();
    }

    @AfterEach
    void tearDown() {
        MockVaadin.tearDown();
    }

    @Test
    @DisplayName("Somente endereços confirmados na seleção devem ser cadastrados na rota")
    void somenteEnderecosConfirmadosNaSelecaoDevemSerCadastradosNaRota() {
        var endereco1 = new Endereco("Endereço A", "", "", "", "", -9.5, -8.3);
        var endereco2 = new Endereco("Endereço B", "", "", "", "", -10.5, -24.3);
        var endereco3 = new Endereco("Endereço C", "", "", "", "", -11.5, -25.3);
        var endereco4 = new Endereco("Endereço D", "", "", "", "", -25.5, -90.3);

        when(enderecoService.buscarTodos())
                .thenReturn(List.of(endereco1, endereco2, endereco3, endereco4));

        UI.getCurrent().add(new RotaView(enderecoService, rotaService));

        selecionarEnderecos(endereco1, endereco2, endereco3);

        _click(_get(Button.class, spec -> spec.withId("btn-cadastro-rota")));

        var rotaCaptor = ArgumentCaptor.forClass(Rota.class);
        verify(rotaService, times(1)).salvar(rotaCaptor.capture());

        assertEquals(List.of(endereco1, endereco2, endereco3), rotaCaptor.getValue().getEnderecos());
    }

    @Test
    @DisplayName("Endereços da rota devem ser removidos da tela após um cadastro de rota")
    void enderecosDaRotaDevemSerRemovidosDaTelaAposUmCadastroDeRota() {
        var endereco1 = new Endereco("Endereço A", "", "", "", "", -9.5, -8.3);
        var endereco2 = new Endereco("Endereço B", "", "", "", "", -10.5, -24.3);
        var endereco3 = new Endereco("Endereço C", "", "", "", "", -11.5, -25.3);

        when(enderecoService.buscarTodos())
                .thenReturn(List.of(endereco1, endereco2, endereco3));

        UI.getCurrent().add(new RotaView(enderecoService, rotaService));

        selecionarEnderecos(endereco1, endereco2, endereco3);

        _click(_get(Button.class, spec -> spec.withId("btn-cadastro-rota")));

        assertEquals(0, _size(_get(Grid.class, spec -> spec.withId("grid-enderecos-rota"))));
    }

    @Test
    @DisplayName("Rota com menos de três endereços não deve ser cadastrada")
    void rotaComMenosDeTresEnderecosNaoDeveSerCadastrada() {
        var endereco1 = new Endereco("Endereço A", "", "", "", "", -9.5, -8.3);
        var endereco2 = new Endereco("Endereço B", "", "", "", "", -10.5, -24.3);

        when(enderecoService.buscarTodos())
                .thenReturn(List.of(endereco1, endereco2));

        UI.getCurrent().add(new RotaView(enderecoService, rotaService));

        selecionarEnderecos(endereco1, endereco2);

        _click(_get(Button.class, spec -> spec.withId("btn-cadastro-rota")));

        verify(rotaService, never()).salvar(any());
    }

    @Test
    @DisplayName("Deve listar as rotas cadastradas com sua identificação")
    void deveListarRotasCadastradasComSuaIdentificacao() {
        var rota = criarRota(8, "Rua A", "Rua B", "Rua C");

        when(rotaService.buscarPaginaComEnderecos(any(), any()))
                .thenReturn(List.of(rota));

        UI.getCurrent().add(new RotaView(enderecoService, rotaService));

        assertEquals("Rota 8", _getFormatted(buscarGridRotas(), 0, "rota"));
    }

    @Test
    @DisplayName("Botão de endereços deve abrir o dialog com os endereços da rota")
    void botaoDeEnderecosDeveAbrirDialogComEnderecosDaRota() {
        var rota = criarRota(8, "Rua A", "Rua B", "Rua C");

        when(rotaService.buscarPaginaComEnderecos(any(), any()))
                .thenReturn(List.of(rota));

        UI.getCurrent().add(new RotaView(enderecoService, rotaService));

        _click((Button) _getCellComponent(buscarGridRotas(), 0, "enderecos"));

        assertEquals(3, _size(_get(Grid.class, spec -> spec.withId("grid-enderecos-rota-cadastrada"))));
    }

    @Test
    @DisplayName("Duplo clique na rota deve abrir o dialog com os endereços da rota")
    void duploCliqueNaRotaDeveAbrirDialogComEnderecosDaRota() {
        var rota = criarRota(8, "Rua A", "Rua B", "Rua C");

        when(rotaService.buscarPaginaComEnderecos(any(), any()))
                .thenReturn(List.of(rota));

        UI.getCurrent().add(new RotaView(enderecoService, rotaService));

        _doubleClickItem(buscarGridRotas(), 0);

        assertEquals(3, _size(_get(Grid.class, spec -> spec.withId("grid-enderecos-rota-cadastrada"))));
    }

    @Test
    @DisplayName("Deve exibir a quantidade de endereços da rota")
    void deveExibirQuantidadeDeEnderecosDaRota() {
        var rota = criarRota(8, "Rua A", "Rua B", "Rua C");

        when(rotaService.buscarPaginaComEnderecos(any(), any()))
                .thenReturn(List.of(rota));

        UI.getCurrent().add(new RotaView(enderecoService, rotaService));

        var contador = (Span) _getCellComponent(buscarGridRotas(), 0, "paradas");

        assertEquals("3 endereços", contador.getText());
    }

    @Test
    @DisplayName("Filtro de logradouro deve buscar as rotas que passam pelo logradouro informado")
    void filtroDeLogradouroDeveBuscarRotasQuePassamPeloLogradouroInformado() {
        UI.getCurrent().add(new RotaView(enderecoService, rotaService));

        _get(TextField.class, spec -> spec.withId("txt-filtro-logradouro-rotas")).setValue(" Paulina ");
        _size(buscarGridRotas());

        verify(rotaService, atLeastOnce()).buscarPaginaComEnderecos(eq("Paulina"), any());
    }

    private Rota criarRota(int id, String... logradouros) {
        var enderecos = Arrays.stream(logradouros)
                .map(logradouro -> new Endereco(logradouro, "", "", "", "", -9.5, -8.3))
                .toList();

        return new Rota(enderecos) {
            @Override
            public Integer getId() {
                return id;
            }
        };
    }

    @SuppressWarnings("unchecked")
    private Grid<Rota> buscarGridRotas() {
        return _get(Grid.class, spec -> spec.withId("grid-rotas"));
    }

    @SuppressWarnings("unchecked")
    private void selecionarEnderecos(Endereco... enderecos) {
        _click(_get(Button.class, spec -> spec.withId("btn-selecionar-enderecos")));

        Grid<Endereco> gridSelecaoEnderecos = _get(Grid.class, spec -> spec.withId("grid-selecao-enderecos"));
        gridSelecaoEnderecos.asMultiSelect().select(enderecos);

        _click(_get(Button.class, spec -> spec.withId("btn-confirmar-selecao-enderecos")));
    }
}
