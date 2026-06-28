package ru.basted.swaggertester.parser;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.media.Schema;
import net.datafaker.Faker;

public class OpenApiDataGenerator {
    private final Faker faker = new Faker();

    public Map<String, Object> generateFromSchema(OpenAPI openAPI, Schema<?> schema) {
        Map<String, Object> data = new HashMap<>();

        if (schema == null) {
            return data;
        }

        if (schema.get$ref() != null) {
            schema = resolveReference(openAPI, schema.get$ref());
        }

        if (schema == null || schema.getProperties() == null) {
            return data;
        }

        schema.getProperties().forEach((fieldName, fieldSchema) ->
                data.put(fieldName, resolveValue(openAPI, fieldName, (Schema<?>) fieldSchema)));

        return data;
    }

    private Object resolveValue(OpenAPI openAPI, String fieldName, Schema<?> fieldSchema) {
        if (fieldSchema == null) {
            return null;
        }

        if (fieldSchema.get$ref() != null) {
            fieldSchema = resolveReference(openAPI, fieldSchema.get$ref());
        }

        String type = fieldSchema.getType();
        String lowerFieldName = fieldName.toLowerCase();

        if ("object".equals(type) || fieldSchema.getProperties() != null) {
            return generateFromSchema(openAPI, fieldSchema);
        }

        if ("array".equals(type)) {
            Schema<?> itemsSchema = fieldSchema.getItems();
            return itemsSchema != null ? List.of(resolveValue(openAPI, fieldName, itemsSchema)) : List.of();
        }

        if (fieldSchema.getEnum() != null && !fieldSchema.getEnum().isEmpty()) {
            return fieldSchema.getEnum().getFirst();
        }

        if (type == null) {
            type = "string";
        }

        return switch (type) {
            case "string" -> generateSmartString(lowerFieldName, fieldSchema.getFormat());
            case "integer" -> faker.number().randomDigitNotZero();
            case "number" -> faker.number().randomDouble(2, 10, 1000);
            case "boolean" -> faker.bool().bool();
            default -> "unknown";
        };
    }

    private Schema<?> resolveReference(OpenAPI openAPI, String ref) {
        if (openAPI == null || openAPI.getComponents() == null ||
                openAPI.getComponents().getSchemas() == null || ref == null) {
            return null;
        }

        String schemaName = ref.substring(ref.lastIndexOf("/") + 1);
        return openAPI.getComponents().getSchemas().get(schemaName);
    }

    private String generateSmartString(String fieldName, String format) {
        if ("date-time".equals(format)) {
            return "2026-06-27T22:00:00Z";
        }

        if (fieldName == null) {
            return faker.lorem().word();
        }

        String lowerFieldName = fieldName.toLowerCase();

        if (lowerFieldName.contains("mail")) {
            return faker.internet().emailAddress();
        }

        return switch (fieldName) {
            case "username" -> faker.credentials().username();
            case "name", "fullName" -> faker.name().fullName();
            case "password" -> faker.credentials().password();
            case "role" -> "user";
            case "department" -> faker.company().industry();
            case "position" -> faker.name().title();
            default -> faker.lorem().word();
        };
    }
}
