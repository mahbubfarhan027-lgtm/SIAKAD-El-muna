package com.elmuna.desktop.service;

import com.elmuna.desktop.model.*;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import com.fasterxml.jackson.core.JsonProcessingException;

public class ApiClientService {

    private static final String BASE_URL = "http://localhost:8083/api";
    private final HttpClient client;
    private final ObjectMapper mapper;

    public ApiClientService() {
        this.client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
        this.mapper = new ObjectMapper();
    }

    // Helper untuk mengecek status HTTP dan menangkap pesan error JSON dari backend
    private String sendRequest(HttpRequest request) throws Exception {
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() >= 400) {
            String body = response.body();
            if (body != null && !body.isBlank()) {
                try {
                    JsonNode node = mapper.readTree(body);
                    if (node.hasNonNull("error")) {
                        throw new Exception(node.get("error").asText());
                    }
                    if (node.hasNonNull("message")) {
                        throw new Exception(node.get("message").asText());
                    }
                } catch (JsonProcessingException ignored) {
                    // Abaikan jika body bukan JSON (misal error HTML / teks polos)
                }
            }
            throw new Exception("Gagal memproses permintaan (HTTP " + response.statusCode() + ")");
        }
        return response.body();
    }

    // ================= DASHBOARD =================
    public DashboardDTO getDashboard() throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/pembayaran/dashboard"))
                .GET().build();
        return mapper.readValue(sendRequest(req), DashboardDTO.class);
    }

    // ================= SISWA (TU) =================
    public List<SiswaDTO> getSiswa(String jenjang, String keyword) throws Exception {
        StringBuilder url = new StringBuilder(BASE_URL + "/siswa?");
        if (jenjang != null && !jenjang.isBlank()) {
            url.append("jenjang=").append(URLEncoder.encode(jenjang, StandardCharsets.UTF_8)).append("&");
        }
        if (keyword != null && !keyword.isBlank()) {
            url.append("keyword=").append(URLEncoder.encode(keyword, StandardCharsets.UTF_8));
        }
        HttpRequest req = HttpRequest.newBuilder().uri(URI.create(url.toString())).GET().build();
        return mapper.readValue(sendRequest(req), new TypeReference<List<SiswaDTO>>() {});
    }

    public SiswaDTO tambahSiswa(SiswaDTO siswa) throws Exception {
        String json = mapper.writeValueAsString(siswa);
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/siswa"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json)).build();
        return mapper.readValue(sendRequest(req), SiswaDTO.class);
    }

    public SiswaDTO updateSiswa(String nis, SiswaDTO siswa) throws Exception {
        String json = mapper.writeValueAsString(siswa);
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/siswa/" + nis))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(json)).build();
        return mapper.readValue(sendRequest(req), SiswaDTO.class);
    }

    public void nonaktifkanSiswa(String nis) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/siswa/" + nis))
                .DELETE().build();
        sendRequest(req);
    }

    // ================= TARIF & TAGIHAN =================
    public List<JenisTagihanDTO> getAllTarif() throws Exception {
        HttpRequest req = HttpRequest.newBuilder().uri(URI.create(BASE_URL + "/tarif")).GET().build();
        return mapper.readValue(sendRequest(req), new TypeReference<List<JenisTagihanDTO>>() {});
    }

    public JenisTagihanDTO tambahTarif(JenisTagihanDTO tarif) throws Exception {
        String json = mapper.writeValueAsString(tarif);
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/tarif"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json)).build();
        return mapper.readValue(sendRequest(req), JenisTagihanDTO.class);
    }

    public String generateTagihanMassal(Long jenisTagihanId) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/tagihan/generate/" + jenisTagihanId))
                .POST(HttpRequest.BodyPublishers.noBody()).build();
        JsonNode node = mapper.readTree(sendRequest(req));
        return node.path("pesan").asText("Tagihan massal berhasil diterbitkan.");
    }

    public List<TagihanSiswaDTO> getTagihanBelumLunas(String nis) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/tagihan/siswa/" + nis + "/belum-lunas"))
                .GET().build();
        return mapper.readValue(sendRequest(req), new TypeReference<List<TagihanSiswaDTO>>() {});
    }

    // ================= PEMBAYARAN (KASIR) =================
    public TransaksiDTO prosesPembayaran(Long tagihanId, Long nominal, String metode, String kasir) throws Exception {
        Map<String, Object> payload = Map.of(
                "tagihanId", tagihanId,
                "nominalBayar", nominal,
                "metodeBayar", metode != null ? metode : "TUNAI",
                "namaKasir", kasir != null ? kasir : ""
        );
        String json = mapper.writeValueAsString(payload);
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/pembayaran"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json)).build();
        return mapper.readValue(sendRequest(req), TransaksiDTO.class);
    }

    public List<TransaksiDTO> getTransaksiTerbaru() throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/pembayaran/terbaru"))
                .GET().build();
        return mapper.readValue(sendRequest(req), new TypeReference<List<TransaksiDTO>>() {});
    }
}