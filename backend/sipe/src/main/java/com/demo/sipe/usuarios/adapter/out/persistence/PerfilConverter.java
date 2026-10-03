package com.demo.sipe.usuarios.adapter.out.persistence;

import com.demo.sipe.usuarios.domain.model.Perfil;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
class PerfilConverter implements AttributeConverter<Perfil, String> {

    @Override
    public String convertToDatabaseColumn(Perfil perfil) {
        return perfil == null ? null : perfil.getCodigo();
    }

    @Override
    public Perfil convertToEntityAttribute(String codigo) {
        return codigo == null ? null : Perfil.deCodigo(codigo);
    }
}
