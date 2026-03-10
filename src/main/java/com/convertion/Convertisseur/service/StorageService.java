/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.convertion.Convertisseur.service;

/**
 *
 * @author AQUARIAN
 */

import com.convertion.Convertisseur.model.Conversion;
import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Gère le stockage temporaire des fichiers convertis en mémoire via un Token.
 */
@Service
public class StorageService {
    
    // Stockage thread-safe
    private final Map<String, Conversion> store = new ConcurrentHashMap<>();

    public void save(String token, Conversion result) {
        store.put(token, result);
    }

    public Conversion get(String token) {
        return store.get(token);
    }
}
