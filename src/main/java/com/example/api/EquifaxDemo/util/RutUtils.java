package com.example.api.EquifaxDemo.util;

public final class RutUtils {
    private RutUtils() {}

    public static String normalizeRut(String rut) {
        if (rut == null) return null;
        return rut.replace(".", "").trim().toUpperCase();
    }
}


