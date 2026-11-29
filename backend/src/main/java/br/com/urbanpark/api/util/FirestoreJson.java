package br.com.urbanpark.api.util;

import com.google.cloud.Timestamp;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.GeoPoint;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class FirestoreJson {
    private FirestoreJson() { }

    public static Map<String, Object> document(DocumentSnapshot document) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", document.getId());
        if (document.getData() != null) {
            document.getData().forEach((key, value) -> result.put(key, normalize(value)));
        }
        return result;
    }

    public static Object normalize(Object value) {
        if (value instanceof Timestamp timestamp) {
            return timestamp.toDate().toInstant().toString();
        }
        if (value instanceof GeoPoint point) {
            Map<String, Object> location = new LinkedHashMap<>();
            location.put("latitude", point.getLatitude());
            location.put("longitude", point.getLongitude());
            return location;
        }
        if (value instanceof Map<?, ?> map) {
            Map<String, Object> normalized = new LinkedHashMap<>();
            map.forEach((key, nestedValue) -> normalized.put(String.valueOf(key), normalize(nestedValue)));
            return normalized;
        }
        if (value instanceof List<?> list) {
            List<Object> normalized = new ArrayList<>();
            for (Object item : list) normalized.add(normalize(item));
            return normalized;
        }
        return value;
    }

    public static String requiredText(Map<String, Object> body, String key) {
        Object value = body.get(key);
        if (value == null || value.toString().trim().isEmpty()) {
            throw new IllegalArgumentException("O campo '" + key + "' é obrigatório.");
        }
        return value.toString().trim();
    }

    public static int requiredInt(Map<String, Object> body, String key) {
        Object value = body.get(key);
        if (!(value instanceof Number number)) {
            throw new IllegalArgumentException("O campo '" + key + "' deve ser numérico.");
        }
        return number.intValue();
    }

    public static double requiredDouble(Map<String, Object> body, String key) {
        Object value = body.get(key);
        if (!(value instanceof Number number)) {
            throw new IllegalArgumentException("O campo '" + key + "' deve ser numérico.");
        }
        return number.doubleValue();
    }
}
