package com.genetico.views.rota;

import com.genetico.model.Rota;
import com.genetico.service.EnderecoService;
import com.genetico.service.RotaService;
import com.genetico.views.MainLayout;
import com.genetico.views.Notificacao;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.springframework.data.domain.PageRequest;

import java.util.List;

@Route(value = "cadastro-rotas", layout = MainLayout.class)
@PageTitle("Rotas")
public class RotaView extends VerticalLayout {
    private final Button botaoCadastroRota;
    private final CampoEnderecosRota campoEnderecosRota;
    private final RotaService rotaService;
    private final BeanValidationBinder<Rota> rotaBinder;
    private final TextField filtroLogradouro;
    private final Grid<Rota> gridRotas;

    public RotaView(EnderecoService enderecoService, RotaService rotaService) {
        this.rotaService = rotaService;
        rotaBinder = new BeanValidationBinder<>(Rota.class);
        campoEnderecosRota = inicializarCampoEnderecosRota(enderecoService);
        botaoCadastroRota = inicializarBotaoCadastroRota();
        filtroLogradouro = criarFiltroLogradouro();
        gridRotas = criarGridRotas();

        add(criarSecaoCadastroRota(), criarSecaoListagemRotas());
    }

    private Component criarSecaoCadastroRota() {
        var secao = new VerticalLayout(new H3("Cadastro de rota"), campoEnderecosRota, botaoCadastroRota);
        secao.addClassName("cartao");
        secao.setHorizontalComponentAlignment(Alignment.CENTER, botaoCadastroRota);

        return secao;
    }

    private Component criarSecaoListagemRotas() {
        var titulo = new H3("Rotas cadastradas");

        var cabecalho = new HorizontalLayout(titulo, filtroLogradouro);
        cabecalho.setWidthFull();
        cabecalho.setAlignItems(FlexComponent.Alignment.CENTER);
        cabecalho.expand(titulo);

        var secao = new VerticalLayout(cabecalho, gridRotas);
        secao.addClassName("cartao");

        return secao;
    }

    private CampoEnderecosRota inicializarCampoEnderecosRota(EnderecoService enderecoService) {
        var campoEnderecosRota = new CampoEnderecosRota(List.copyOf(enderecoService.buscarTodos()));
        rotaBinder.forField(campoEnderecosRota).bind("enderecos");

        return campoEnderecosRota;
    }

    private Button inicializarBotaoCadastroRota() {
        var botaoCadastroRota = new Button("Cadastrar rota");
        botaoCadastroRota.setId("btn-cadastro-rota");
        botaoCadastroRota.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        botaoCadastroRota.addClickListener(evento -> {
            if (salvarRota()) {
                campoEnderecosRota.clear();
                gridRotas.getDataProvider().refreshAll();
            }
        });

        return botaoCadastroRota;
    }

    private boolean salvarRota() {
        var rota = new Rota();
        if (rotaBinder.writeBeanIfValid(rota)) {
            rotaService.salvar(rota);
            Notificacao.sucesso("Rota salva com sucesso");
            return true;
        } else {
            Notificacao.erro("Erro ao salvar rota. Verifique erros apresentados na tela");
            return false;
        }
    }

    private TextField criarFiltroLogradouro() {
        var filtro = new TextField();
        filtro.setId("txt-filtro-logradouro-rotas");
        filtro.setPlaceholder("Filtrar por logradouro");
        filtro.setAriaLabel("Filtrar rotas por logradouro");
        filtro.setPrefixComponent(VaadinIcon.SEARCH.create());
        filtro.setClearButtonVisible(true);
        filtro.setValueChangeMode(ValueChangeMode.LAZY);
        filtro.addValueChangeListener(evento -> gridRotas.getDataProvider().refreshAll());

        return filtro;
    }

    private Grid<Rota> criarGridRotas() {
        var grid = new Grid<Rota>();
        grid.setId("grid-rotas");
        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES);
        grid.setEmptyStateText("Nenhuma rota encontrada");

        grid.addColumn(rota -> String.format("Rota %d", rota.getId()))
                .setKey("rota")
                .setHeader("Rota")
                .setAutoWidth(true)
                .setFlexGrow(0);

        grid.addComponentColumn(this::criarContadorEnderecos)
                .setKey("paradas")
                .setHeader("Paradas");

        grid.addComponentColumn(this::criarBotaoEnderecos)
                .setKey("enderecos")
                .setAutoWidth(true)
                .setFlexGrow(0)
                .setFrozenToEnd(true);

        grid.setItems(consulta -> rotaService
                .buscarPaginaComEnderecos(filtroLogradouro.getValue().trim(), PageRequest.of(consulta.getPage(), consulta.getPageSize()))
                .stream());

        grid.addItemDoubleClickListener(evento -> new DialogEnderecosRota(evento.getItem()).open());

        return grid;
    }

    private Span criarContadorEnderecos(Rota rota) {
        var contador = new Span(FormatoQuantidadeEnderecos.formatar(rota.getEnderecos().size()));
        contador.addClassName("contador-enderecos");

        return contador;
    }

    private Button criarBotaoEnderecos(Rota rota) {
        var botaoEnderecos = new Button(VaadinIcon.EYE.create(), clique -> new DialogEnderecosRota(rota).open());
        botaoEnderecos.addThemeVariants(ButtonVariant.LUMO_ICON, ButtonVariant.LUMO_TERTIARY_INLINE);
        botaoEnderecos.setTooltipText("Ver endereços");
        botaoEnderecos.setAriaLabel(String.format("Ver endereços da rota %d", rota.getId()));

        return botaoEnderecos;
    }
}
