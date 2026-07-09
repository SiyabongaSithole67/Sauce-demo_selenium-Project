package com.saucedemo.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * JsonUtils — Utility class for reading test data from JSON (.json) files.
 *
 * <p>Built on top of Jackson {@link ObjectMapper}. Provides methods to read
 * JSON data at different levels — raw nodes, typed objects, lists, and maps.
 *
 * <p>All methods are static — this class is never instantiated.
 * Private constructor prevents instantiation.
 *
 * <p><b>Most commonly used method for data driven tests:</b>
 * <pre>
 *   List{@literal <}Map{@literal <}String, String{@literal >}{@literal >} data =
 *       JsonUtils.readAsListOfMaps(FrameworkConstants.LOGIN_DATA);
 * </pre>
 */
public class JsonUtils {

    /**
     * Shared ObjectMapper instance.
     *
     * ObjectMapper is thread safe after configuration
     * so one instance is shared across all method calls
     * rather than creating a new one every time.
     */
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    /**
     * Private constructor — prevents instantiation.
     * All methods are static; this class is a utility holder only.
     */
    private JsonUtils() {}

    // ── Private Helpers ────────────────────────────────────────────────────────

    /**
     * Opens the JSON file at the given path and returns the root as a JsonNode.
     *
     * Called internally by every public method before any reading operation.
     * All file access and parsing errors are caught here in one place.
     *
     * readTree() parses the entire JSON file into a tree of JsonNode objects.
     * The root node represents the top level of the JSON — either an object {}
     * or an array [].
     *
     * @param filePath absolute or relative path to the .json file
     * @return root JsonNode representing the entire JSON file
     * @throws RuntimeException if the file cannot be found or is invalid JSON
     */
    private static JsonNode readJsonFile(String filePath) {
        try {
            return OBJECT_MAPPER.readTree(new File(filePath));
        } catch (IOException e) {
            throw new RuntimeException(
                    "Failed to read JSON file at path: " + filePath, e
            );
        }
    }

    // ── Public Methods ─────────────────────────────────────────────────────────

    /**
     * Returns the entire JSON file as a raw JsonNode.
     *
     * Use when the JSON is deeply nested or irregular and you need
     * to navigate it manually using Jackson's node API.
     *
     * Example:
     *   JsonNode root = JsonUtils.getJsonNode("data.json");
     *   String val    = root.get("users").get(0).get("username").asText();
     *
     * @param filePath path to the .json file
     * @return root JsonNode of the JSON file
     */
    public static JsonNode getJsonNode(String filePath) {
        return readJsonFile(filePath);
    }

    /**
     * Reads a top level key from a flat JSON object and returns its value
     * as a String.
     *
     * Expected JSON structure:
     *   {
     *     "browser": "chrome",
     *     "baseUrl": "https://www.saucedemo.com"
     *   }
     *
     * Usage:
     *   JsonUtils.getValue("config.json", "browser"); // returns "chrome"
     *
     * root.get(key) navigates to that key in the JSON object.
     * asText() converts the JsonNode value to a plain Java String.
     * Returns empty string if the key does not exist rather than null.
     *
     * @param filePath path to the .json file
     * @param key      the top level key to read
     * @return the value as a String, empty string if key does not exist
     */
    public static String getValue(String filePath, String key) {
        JsonNode root  = readJsonFile(filePath);
        JsonNode value = root.get(key);
        return value != null ? value.asText() : "";
    }

    /**
     * Reads a flat JSON object and returns it as a Map of String keys
     * and String values.
     *
     * Expected JSON structure:
     *   {
     *     "username": "standard_user",
     *     "password": "secret_sauce"
     *   }
     *
     * TypeReference tells Jackson what Java type to deserialize into.
     * Without it Jackson cannot know at runtime that you want
     * Map<String, String> because Java erases generic type information
     * at runtime — this is called type erasure.
     *
     * @param filePath path to the .json file
     * @return Map of key value pairs from the JSON object
     * @throws RuntimeException if the file cannot be read or parsed
     */
    public static Map<String, String> readAsMap(String filePath) {
        try {
            return OBJECT_MAPPER.readValue(
                    new File(filePath),
                    new TypeReference<Map<String, String>>() {}
            );
        } catch (IOException e) {
            throw new RuntimeException(
                    "Failed to read JSON as map from: " + filePath, e
            );
        }
    }

    /**
     * Reads a JSON array of objects and returns it as a List of Maps.
     *
     * THIS IS THE MOST USED METHOD — used by LoginTest and all
     * data driven tests in the framework.
     *
     * Expected JSON structure:
     *   [
     *     { "username": "standard_user", "password": "secret_sauce", "expectedResult": "success" },
     *     { "username": "locked_out_user", "password": "secret_sauce", "expectedResult": "locked" }
     *   ]
     *
     * Returns:
     *   List index 0 → { "username": "standard_user",  "password": "secret_sauce", "expectedResult": "success" }
     *   List index 1 → { "username": "locked_out_user","password": "secret_sauce", "expectedResult": "locked"  }
     *
     * Each Map in the list represents one JSON object.
     * Each key in the map is a JSON field name.
     * Each value in the map is that field's value.
     *
     * TypeReference here handles the complex generic type
     * List<Map<String, String>> which Java cannot infer at runtime
     * due to type erasure.
     *
     * @param filePath path to the .json file
     * @return list of maps where each map represents one JSON object
     * @throws RuntimeException if the file cannot be read or parsed
     */
    public static List<Map<String, String>> readAsListOfMaps(String filePath) {
        try {
            return OBJECT_MAPPER.readValue(
                    new File(filePath),
                    new TypeReference<List<Map<String, String>>>() {}
            );
        } catch (IOException e) {
            throw new RuntimeException(
                    "Failed to read JSON as list of maps from: " + filePath, e
            );
        }
    }

    /**
     * Reads a JSON array and maps each element to an instance of the given class.
     *
     * Used when you have a POJO matching the JSON structure and want
     * type safe field access instead of string map lookups.
     *
     * Expected JSON structure:
     *   [
     *     { "username": "standard_user", "password": "secret_sauce" },
     *     { "username": "locked_out_user", "password": "secret_sauce" }
     *   ]
     *
     * Usage:
     *   List<LoginUser> users = JsonUtils.readAsList("loginData.json", LoginUser.class);
     *   users.get(0).getUsername(); // type safe — no string key lookup
     *
     * constructCollectionType() builds a Jackson type descriptor for
     * List<T> at runtime, bypassing Java's type erasure limitation.
     *
     * @param filePath path to the .json file
     * @param type     the class to map each JSON object to
     * @param <T>      the type of object in the list
     * @return list of objects of type T mapped from the JSON array
     * @throws RuntimeException if the file cannot be read or mapped to the type
     */
    public static <T> List<T> readAsList(String filePath, Class<T> type) {
        try {
            return OBJECT_MAPPER.readValue(
                    new File(filePath),
                    OBJECT_MAPPER.getTypeFactory()
                            .constructCollectionType(List.class, type)
            );
        } catch (IOException e) {
            throw new RuntimeException(
                    "Failed to read JSON as list of "
                            + type.getSimpleName() + " from: " + filePath, e
            );
        }
    }

    /**
     * Reads a single JSON object and maps it to one instance of the given class.
     *
     * Used when the entire JSON file represents one object and you want
     * to map it directly to a POJO for type safe access.
     *
     * Expected JSON structure:
     *   {
     *     "firstName": "John",
     *     "lastName":  "Doe",
     *     "zipCode":   "12345"
     *   }
     *
     * Usage:
     *   CheckoutUser user = JsonUtils.readJsonObject("user.json", CheckoutUser.class);
     *   user.getFirstName(); // "John"
     *
     * readValue() with a Class type tells Jackson to map the entire
     * JSON object to a single instance of that class by matching
     * JSON field names to Java field names.
     *
     * @param filePath path to the .json file
     * @param type     the class to map the JSON object to
     * @param <T>      the type to map to
     * @return an instance of type T mapped from the JSON object
     * @throws RuntimeException if the file cannot be read or mapped to the type
     */
    public static <T> T readJsonObject(String filePath, Class<T> type) {
        try {
            return OBJECT_MAPPER.readValue(new File(filePath), type);
        } catch (IOException e) {
            throw new RuntimeException(
                    "Failed to read JSON object as "
                            + type.getSimpleName() + " from: " + filePath, e
            );
        }
    }
}