package com.javaentitygenerator.infrastructure.adapter.in.rest.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record FieldRequest(

        @NotBlank(message = "Le nom de l'attribut est obligatoire")
        @Size(max = 100, message = "Le nom de l'attribut est trop long (100 caractères maximum)")
        String name,

        @NotBlank(message = "Le type de l'attribut est obligatoire")
        String type
) {
}
