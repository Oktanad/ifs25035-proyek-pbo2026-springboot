package org.delcom.ifs25035springboottuturtoba.adapter.ai;

import org.delcom.ifs25035springboottuturtoba.domain.entity.PesanChat;
import org.delcom.ifs25035springboottuturtoba.domain.exception.LlmException;
import org.delcom.ifs25035springboottuturtoba.domain.service.ILlmClient;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;

/**
 * Klien untuk layanan berformat OpenAI (POST {endpoint}/chat/completions). Model diganti
 * cukup lewat OPENAI_MODEL di .env, tanpa mengubah kode.
 */
public class OpenAiCompatibleClient implements ILlmClient {

    private static final double SUHU = 0.2;
    private static final System.Logger LOG = System.getLogger(OpenAiCompatibleClient.class.getName());

    private final HttpClient http = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    private final String endpoint;
    private final String key;
    private final String model;
    private final Duration batasWaktu;

    public OpenAiCompatibleClient(String endpoint, String key, String model) {
        this(endpoint, key, model, Duration.ofSeconds(90));
    }

    OpenAiCompatibleClient(String endpoint, String key, String model, Duration batasWaktu) {
        this.endpoint = endpoint == null ? "" : tanpaGarisMiring(endpoint.trim());
        this.key = key == null ? "" : key.trim();
        this.model = model == null ? "" : model.trim();
        this.batasWaktu = batasWaktu;
    }

    @Override
    public boolean tersedia() {
        return !endpoint.isEmpty() && !key.isEmpty() && !model.isEmpty();
    }

    @Override
    public String chat(List<PesanChat> pesan) throws LlmException {
        if (!tersedia()) {
            throw new LlmException("AI belum diatur. Isi OPENAI_ENDPOINT, OPENAI_KEY, dan OPENAI_MODEL "
                    + "di file .env, lalu jalankan ulang aplikasi.");
        }
        HttpRequest request;
        int ukuran;
        try {
            String body = bangunBody(pesan);
            ukuran = body.length();
            request = HttpRequest.newBuilder(URI.create(alamat()))
                    .timeout(batasWaktu)
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .header("User-Agent", "TuturToba-AI/1.0")
                    .header("Authorization", "Bearer " + key)
                    .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                    .build();
        } catch (IllegalArgumentException e) {
            throw new LlmException("OPENAI_ENDPOINT tidak valid: " + endpoint, e);
        }

        HttpResponse<String> respons;
        long mulai = System.nanoTime();
        LOG.log(System.Logger.Level.INFO, "Manungkun AI: mengirim {0} huruf ke {1} (model {2})",
                ukuran, alamat(), model);
        try {
            respons = http.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (IOException e) {
            LOG.log(System.Logger.Level.WARNING, "Manungkun AI: gagal setelah {0} ms ({1})",
                    lamaMs(mulai), e.getClass().getSimpleName());
            throw new LlmException("Tidak bisa menghubungi layanan AI. Periksa koneksi internet dan "
                    + "OPENAI_ENDPOINT. (" + e.getClass().getSimpleName() + ")", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new LlmException("Permintaan ke AI dibatalkan", e);
        }
        LOG.log(System.Logger.Level.INFO, "Manungkun AI: balasan HTTP {0} setelah {1} ms",
                respons.statusCode(), lamaMs(mulai));
        return ambilJawaban(respons.statusCode(), respons.body());
    }

    private static String tanpaGarisMiring(String teks) {
        int akhir = teks.length();
        while (akhir > 0 && teks.charAt(akhir - 1) == '/') {
            akhir--;
        }
        return teks.substring(0, akhir);
    }

    private static long lamaMs(long mulaiNano) {
        return (System.nanoTime() - mulaiNano) / 1_000_000;
    }

    private String alamat() {
        return endpoint.endsWith("/chat/completions") ? endpoint : endpoint + "/chat/completions";
    }

    private String bangunBody(List<PesanChat> pesan) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\"model\":").append(MiniJson.kutip(model));
        sb.append(",\"temperature\":").append(SUHU);
        sb.append(",\"stream\":false,\"messages\":[");
        for (int k = 0; k < pesan.size(); k++) {
            if (k > 0) {
                sb.append(',');
            }
            PesanChat p = pesan.get(k);
            sb.append("{\"role\":").append(MiniJson.kutip(p.peran()))
                    .append(",\"content\":").append(MiniJson.kutip(p.isi())).append('}');
        }
        return sb.append("]}").toString();
    }

    private String ambilJawaban(int status, String body) throws LlmException {
        Object json = null;
        try {
            json = MiniJson.baca(body == null ? "" : body);
        } catch (IllegalArgumentException e) {
            // bukan JSON; ditangani di bawah
        }

        if (status < 200 || status >= 300) {
            Object pesanError = MiniJson.ambil(json, "error", "message");
            String detail = pesanError instanceof String t && !t.isBlank() ? t : "tanpa keterangan";
            throw new LlmException(switch (status) {
                case 401, 403 -> "Kunci API ditolak (HTTP " + status + "). Periksa OPENAI_KEY. Detail: " + detail;
                case 404 -> "Alamat atau model tidak ditemukan (HTTP 404). Periksa OPENAI_ENDPOINT dan "
                        + "OPENAI_MODEL. Detail: " + detail;
                case 429 -> "Terlalu banyak permintaan atau kredit habis (HTTP 429). Detail: " + detail;
                default -> "Layanan AI menolak permintaan (HTTP " + status + "). Detail: " + detail;
            });
        }

        Object isi = MiniJson.ambil(json, "choices", 0, "message", "content");
        if (isi instanceof String teks && !teks.isBlank()) {
            return teks.trim();
        }
        throw new LlmException("Layanan AI tidak memberi jawaban. Coba kirim ulang pertanyaannya.");
    }
}