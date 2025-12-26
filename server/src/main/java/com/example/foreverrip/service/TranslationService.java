package com.example.foreverrip.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import jakarta.annotation.PostConstruct;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

@Service
public class TranslationService {
    
    private static final Logger log = LoggerFactory.getLogger(TranslationService.class);
    private final Map<String, String> dictionary = new HashMap<>();
    
    @PostConstruct
    public void loadDictionary() {
        try {
            ClassPathResource resource = new ClassPathResource("dictionary.txt");
            BufferedReader reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8)
            );
            
            String line;
            int count = 0;
            
            while ((line = reader.readLine()) != null) {
                if (line.contains("=")) {
                    String[] parts = line.split("=", 2);
                    String russian = parts[0].trim().toLowerCase();
                    String english = parts[1].trim();
                    dictionary.put(russian, english);
                    count++;
                }
            }
            
            reader.close();
            log.info("✅ Словарь загружен в память: {} слов", count);
            
        } catch (Exception e) {
            log.error("❌ Ошибка загрузки словаря", e);
        }
    }
    
    public Mono<String> translate(String russianWord) {
        return Mono.fromCallable(() -> {
            String key = russianWord.trim().toLowerCase();
            String translation = dictionary.get(key);
            
            if (translation == null) {
                return "Перевод не найден";
            }
            
            return translation;
        });
    }
}