package br.edu.vendas.controller;

import br.edu.vendas.model.Marca;
import br.edu.vendas.service.MarcaService;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named
@SessionScoped
public class MarcaBean extends GenericCrud<Marca, MarcaService> {

    private static final long serialVersionUID = 1L;

    @Inject
    private MarcaService service;

    @Override
    public Marca novaEntidade() {
        return new Marca();
    }

    @Override
    public MarcaService getService() {
        return service;
    }
}
