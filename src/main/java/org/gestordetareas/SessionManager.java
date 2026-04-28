package org.gestordetareas;
import core.api.ApiClient;
import core.security.TokenManager;

import java.io.*;
import java.nio.file.*;

public class SessionManager {

    private static final Path TOKEN_FILE = Paths.get(
            System.getProperty("user.home"), ".gestortareas", "session.dat"
    );

    public static void guardar(String token) {
        try {
            Files.createDirectories(TOKEN_FILE.getParent());
            Files.writeString(TOKEN_FILE, token);
            TokenManager.saveToken(token);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static String cargar() {
        try {
            if (Files.exists(TOKEN_FILE)) {
                String token = Files.readString(TOKEN_FILE).trim();
                if (!token.isEmpty()) {
                    TokenManager.saveToken(token);
                    return token;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static void borrar() {
        try {
            Files.deleteIfExists(TOKEN_FILE);
            TokenManager.clear();
            ApiClient.reset();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static boolean haySesion() {
        return cargar() != null;
    }
}