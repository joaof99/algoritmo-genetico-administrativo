package com.genetico.views.rota;

import com.genetico.model.Endereco;
import com.vaadin.flow.component.grid.dataview.GridListDataView;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;

final class FiltroLogradouro {
    private FiltroLogradouro() {
    }

    static TextField criar(GridListDataView<Endereco> enderecosExibidos) {
        var filtro = new TextField();
        filtro.setId("txt-filtro-logradouro");
        filtro.setPlaceholder("Filtrar por logradouro");
        filtro.setAriaLabel("Filtrar por logradouro");
        filtro.setPrefixComponent(VaadinIcon.SEARCH.create());
        filtro.setClearButtonVisible(true);
        filtro.setValueChangeMode(ValueChangeMode.EAGER);
        filtro.setWidthFull();

        filtro.addValueChangeListener(evento -> {
            var logradouroBuscado = evento.getValue().trim().toLowerCase();

            enderecosExibidos.setFilter(endereco -> endereco.getLogradouro().toLowerCase().contains(logradouroBuscado));
        });

        return filtro;
    }
}
