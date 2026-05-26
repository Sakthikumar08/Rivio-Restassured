package com.rivio.api.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.InputStream;

public class JsonDataReader {

    private static final ObjectMapper mapper = new ObjectMapper();

    public static JsonNode readJson(String filePath) {
        try {
            InputStream is = JsonDataReader.class.getClassLoader().getResourceAsStream(filePath);
            if (is == null) {
                throw new RuntimeException("Test data file not found on classpath: " + filePath);
            }
            return mapper.readTree(is);
        } catch (Exception e) {
            throw new RuntimeException("Failed to read JSON file: " + filePath, e);
        }
    }

    public static String getAsString(String filePath, String key) {
        JsonNode node = readJson(filePath).get(key);
        if (node == null) {
            throw new RuntimeException("Key '" + key + "' not found in: " + filePath);
        }
        return node.toString();
    }
}
