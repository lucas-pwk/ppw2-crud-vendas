package br.edu.vendas.converter;

import br.edu.vendas.model.Marca;
import br.edu.vendas.service.MarcaService;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.ConverterException;
import jakarta.faces.convert.FacesConverter;
import jakarta.inject.Inject;

/**
 * Converte Marca &lt;-&gt; id para o p:selectOneMenu do cadastro de produtos.
 * managed = true permite injetar o service com CDI.
 */
@FacesConverter(value = "marcaConverter", managed = true)
public class MarcaConverter implements Converter<Marca> {

    @Inject
    private MarcaService service;

    @Override
    public Marca getAsObject(FacesContext context, UIComponent component, String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            Marca marca = service.buscarPorId(Long.valueOf(value));
            if (marca == null) {
                throw new ConverterException(new FacesMessage(FacesMessage.SEVERITY_ERROR,
                        "Marca não encontrada", "A marca selecionada não existe mais."));
            }
            return marca;
        } catch (NumberFormatException ex) {
            throw new ConverterException(new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Marca inválida", "Selecione uma marca da lista."), ex);
        }
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Marca value) {
        if (value == null || value.getId() == null) {
            return "";
        }
        return value.getId().toString();
    }
}
