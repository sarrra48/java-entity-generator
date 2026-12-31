package com.javaentitygenerator.infrastructure.adapter.in.rest.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record GenerateEntityRequest(

        @NotBlank(message = "Le nom de l'Entity est obligatoire")
        @Size(max = 100, message = "Le nom de l'Entity est trop long (100 caractères maximum)")
        String entityName,

        @NotBlank(message = "Le type de l'identifiant est obligatoire")
        String idType,

        @NotNull(message = "La liste des attributs est obligatoire (elle peut être vide)")
        @Size(max = 100, message = "100 attributs maximum")
        List<@NotNull(message = "Un attribut ne peut pas être null") @Valid FieldRequest> fields
) {
}
