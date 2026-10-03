package com.demo.sipe.configuracao.adapter.out.persistence;

import com.demo.sipe.configuracao.domain.model.TipoAgente;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
class TipoAgenteConverter implements AttributeConverter<TipoAgente, String> {

    @Override
    public String convertToDatabaseColumn(TipoAgente tipo) {
        return tipo == null ? null : tipo.getCodigo();
    }

    @Override
    public TipoAgente convertToEntityAttribute(String codigo) {
        return codigo == null ? null
                : TipoAgente.deCodigo(codigo).orElseThrow(() -> new IllegalStateException("Tipo no banco: " + codigo));
    }
}
