package com.ufcg.psoft.commerce.config;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.ufcg.psoft.commerce.model.Plano;

import java.io.IOException;

public class PlanoDeserializer extends JsonDeserializer<Plano> {

    @Override
    public Plano deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) throws IOException {
        String value = jsonParser.getValueAsString();
        
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Novo plano é obrigatório");
        }
        
        try {
            return Plano.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Novo plano inválido. Valores aceitos: BASICO, PREMIUM");
        }
    }
}
