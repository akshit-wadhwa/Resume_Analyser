package com.resumeanalyser.backend.util;

import java.util.Collections;
import java.util.List;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.resumeanalyser.backend.model.LearningResource;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class LearningResourceListJsonConverter implements AttributeConverter<List<LearningResource>, String> {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Override
    public String convertToDatabaseColumn(List<LearningResource> attribute) {
        try {
            if (attribute == null) {
                return "[]";
            }
            return MAPPER.writeValueAsString(attribute);
        } catch (Exception ex) {
            return "[]";
        }
    }

    @Override
    public List<LearningResource> convertToEntityAttribute(String dbData) {
        try {
            if (dbData == null || dbData.isBlank()) {
                return Collections.emptyList();
            }
            return MAPPER.readValue(dbData, new TypeReference<List<LearningResource>>() {
            });
        } catch (Exception ex) {
            return Collections.emptyList();
        }
    }
}
