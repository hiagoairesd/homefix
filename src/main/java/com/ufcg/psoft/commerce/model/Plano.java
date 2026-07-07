package com.ufcg.psoft.commerce.model;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.ufcg.psoft.commerce.config.PlanoDeserializer;

@JsonDeserialize(using = PlanoDeserializer.class)
public enum Plano {
    BASICO,
    PREMIUM
}
