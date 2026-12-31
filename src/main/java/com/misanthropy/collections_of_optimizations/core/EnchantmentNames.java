package com.misanthropy.collections_of_optimizations.core;

public final class EnchantmentNames {

    private EnchantmentNames() {}

    public static boolean matches(String stored, String namespace, String path) {
        int separator = stored.indexOf(':');
        if (stored.length() - separator - 1 != path.length()) {
            return false;
        }
        if (separator <= 0) {
            return namespace.equals("minecraft") && stored.endsWith(path);
        }
        return separator == namespace.length() && stored.startsWith(namespace) && stored.endsWith(path);
    }
}
