package com.cardscan.cardscanbackend.service;

import com.cardscan.cardscanbackend.dto.GeminiExtractionResult;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Service
public class GeminiExtractionService {

    @Value("${gemini.api.url}")
    private String geminiApiUrl;

    @Value("${GEMINI_API_KEY}")
    private String geminiApiKey;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final RestTemplate restTemplate = new RestTemplate();

    public GeminiExtractionResult extractEntities(String rawText) throws Exception {
        if (geminiApiKey == null || geminiApiKey.isEmpty()) {
            throw new IllegalStateException("GEMINI_API_KEY ortam değişkeni ayarlanmamış!");
        }

        // 1️⃣ PROMPT (Kategoriler ve Şirket kuralı dahil)
        String prompt = """
        Aşağıdaki metin bir kartvizitten OCR (optik karakter tanıma) ile çıkarılmıştır.
        Bu metni incele ve belirtilen JSON şemasına uygun olarak yapılandırılmış JSON formatında çıktı üret.
        
        Kurallar:
        - Metinden sosyal medya hesaplarını (linkedin, github, twitter vb.) bul ve 'socialMedia' listesine ekle.
        - Tüm telefon, e-posta, adres ve web sitelerini ilgili listelere ekle.
        
        - 'organization' (şirket adı) alanı çok önemlidir.
        - Şirket adı, kişi adından (fullName) ayrı bir yerde olabilir.
        - 'Enerji', 'Holding', 'Teknoloji', 'Ltd.', 'A.Ş.' gibi kurumsal ifadeler içeren markayı bul ve 'organization' alanına ata.
        
        - 🔥 ETİKETLEME (TAGS) KURALLARI:
        Kartvizitteki bilgilerden yola çıkarak 1-5 arası etiket (tag) oluştur.
        Her etiket için şu kategorilerden birini seçmek ZORUNLUDUR:
        1. WORK (İş, Sektör, Departman adları olmalı )
        2. SCHOOL (Okul, Üniversite, Mezuniyet)
        3. SERVICES (Verilen Hizmetler, Ürünler)
        4. TITLE (Unvanlar: Doktor, Avukat, Mühendis, CEO)
        5. PERSONAL (Kişisel ilgi alanları, aile vb.)
        6. EVENT (Eğer kartvizit bir fuar veya etkinlikte verildiyse)
        7. OTHER (Diğerleri)
        
        Çıktı sadece ve sadece istenen JSON formatında olmalıdır.
        
        Metin:
        """ + rawText;

        // 2️⃣ JSON ŞEMASI
        Map<String, Object> schema = Map.of(
                "type", "OBJECT",
                "properties", Map.of(
                        "fullName", Map.of("type", "STRING", "description", "Kişinin tam adı ve soyadı."),
                        "title", Map.of("type", "STRING", "description", "Kişinin unvanı."),
                        "organization", Map.of("type", "STRING", "description", "Şirket veya kurum adı."),

                        "phones", Map.of("type", "ARRAY", "items", Map.of("type", "STRING")),
                        "emails", Map.of("type", "ARRAY", "items", Map.of("type", "STRING")),
                        "websites", Map.of("type", "ARRAY", "items", Map.of("type", "STRING")),
                        "addresses", Map.of("type", "ARRAY", "items", Map.of("type", "STRING")),

                        "socialMedia", Map.of(
                                "type", "ARRAY",
                                "items", Map.of(
                                        "type", "OBJECT",
                                        "properties", Map.of(
                                                "platform", Map.of("type", "STRING"),
                                                "url", Map.of("type", "STRING")
                                        )
                                )
                        ),

                        "tags", Map.of(
                                "type", "ARRAY",
                                "items", Map.of(
                                        "type", "OBJECT",
                                        "properties", Map.of(
                                                "name", Map.of("type", "STRING"),
                                                "category", Map.of("type", "STRING", "enum", List.of("WORK", "SCHOOL", "SERVICES", "PERSONAL", "EVENT", "TITLE", "OTHER"))
                                        ),
                                        "required", List.of("name", "category")
                                )
                        )
                ),
                "required", List.of("fullName")
        );

        Map<String, Object> generationConfig = Map.of(
                "responseMimeType", "application/json",
                "responseSchema", schema
        );

        Map<String, Object> requestBody = Map.of(
                "contents", new Object[]{
                        Map.of("parts", new Object[]{
                                Map.of("text", prompt)
                        })
                },
                "generationConfig", generationConfig
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("x-goog-api-key", geminiApiKey);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        ResponseEntity<String> response = restTemplate.exchange(
                geminiApiUrl, HttpMethod.POST, entity, String.class
        );

        JsonNode root = objectMapper.readTree(response.getBody());

        if (!root.has("candidates") || root.path("candidates").isEmpty()) {
            throw new IOException("Gemini API'den geçerli bir yanıt alınamadı.");
        }

        String jsonText = root
                .path("candidates").path(0)
                .path("content").path("parts").path(0)
                .path("text").asText(null);

        if (jsonText == null) {
            throw new IOException("Gemini yanıtının yapısı bozuk.");
        }

        return objectMapper.readValue(jsonText, GeminiExtractionResult.class);
    }
}