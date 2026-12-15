package org.delcom.ifs25035springboottuturtoba.adapter.ai;

import com.sun.net.httpserver.HttpServer;
import org.delcom.ifs25035springboottuturtoba.domain.entity.PesanChat;
import org.delcom.ifs25035springboottuturtoba.domain.exception.LlmException;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OpenAiCompatibleClientTest {

    private static final List<PesanChat> OBROLAN = List.of(
            PesanChat.sistem("Kamu pemandu adat."), PesanChat.pengguna("Apa arti \"Tulang\"?"),
            PesanChat.asisten("Saudara laki-laki ibu."), PesanChat.pengguna("Lalu Nantulang?"));

    /** Server HTTP lokal yang membalas satu jawaban tetap dan mencatat permintaan yang masuk. */
    private static final class Palsu implements AutoCloseable {
        final HttpServer server;
        final AtomicReference<String> jalur = new AtomicReference<>();
        final AtomicReference<String> otorisasi = new AtomicReference<>();
        final AtomicReference<String> isiPermintaan = new AtomicReference<>();
        /** Dibuka saat server ditutup, supaya balasan yang sengaja ditahan ikut berhenti. */
        private final CountDownLatch dibuka = new CountDownLatch(1);

        Palsu(int status, String balasan, boolean tahanBalasan) throws IOException {
            server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
            server.createContext("/", tukar -> {
                jalur.set(tukar.getRequestURI().getPath());
                otorisasi.set(tukar.getRequestHeaders().getFirst("Authorization"));
                isiPermintaan.set(new String(tukar.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
                if (tahanBalasan) {
                    try {
                        dibuka.await(10, TimeUnit.SECONDS);
                    } catch (InterruptedException _) {
                        Thread.currentThread().interrupt();
                    }
                }
                byte[] data = balasan.getBytes(StandardCharsets.UTF_8);
                tukar.getResponseHeaders().add("Content-Type", "application/json");
                try {
                    tukar.sendResponseHeaders(status, data.length);
                    try (OutputStream out = tukar.getResponseBody()) {
                        out.write(data);
                    }
                } catch (IOException _) {
                    // klien sudah memutus koneksi (kasus batas waktu)
                }
            });
            server.start();
        }

        String alamat() {
            return "http://127.0.0.1:" + server.getAddress().getPort();
        }

        @Override
        public void close() {
            dibuka.countDown();
            server.stop(0);
        }
    }

    private static String jawab(int status, String balasan) throws Exception {
        try (Palsu p = new Palsu(status, balasan, false)) {
            return new OpenAiCompatibleClient(p.alamat() + "/v1", "kunci", "model-x").chat(OBROLAN);
        }
    }

    private static String pesanError(int status, String balasan) throws Exception {
        try {
            jawab(status, balasan);
        } catch (LlmException e) {
            return e.getMessage();
        }
        throw new AssertionError("seharusnya gagal");
    }

    @Test
    void tersediaHanyaBilaTigaIsianTerisi() {
        assertTrue(new OpenAiCompatibleClient("http://x", "k", "m").tersedia());
        assertFalse(new OpenAiCompatibleClient("", "k", "m").tersedia());
        assertFalse(new OpenAiCompatibleClient("http://x", "  ", "m").tersedia());
        assertFalse(new OpenAiCompatibleClient("http://x", "k", null).tersedia());
        assertFalse(new OpenAiCompatibleClient(null, null, null).tersedia());
    }

    @Test
    void belumDiaturMelemparPesanPetunjuk() {
        LlmException e = assertThrows(LlmException.class,
                () -> new OpenAiCompatibleClient("", "", "").chat(OBROLAN));
        assertTrue(e.getMessage().contains("OPENAI_KEY"));
    }

    @Test
    void mengirimPermintaanYangBenarDanMemangkasJawaban() throws Exception {
        try (Palsu p = new Palsu(200, "{\"choices\":[{\"message\":{\"content\":\"  Tulang itu paman.  \"}}]}", false)) {
            OpenAiCompatibleClient klien = new OpenAiCompatibleClient(p.alamat() + "/v1///", " kunci-rahasia ", " model-x ");
            assertEquals("Tulang itu paman.", klien.chat(OBROLAN));

            assertEquals("/v1/chat/completions", p.jalur.get());
            assertEquals("Bearer kunci-rahasia", p.otorisasi.get());
            String body = p.isiPermintaan.get();
            assertTrue(body.contains("\"model\":\"model-x\""));
            assertTrue(body.contains("\"stream\":false"));
            assertTrue(body.contains("\"role\":\"system\""));
            assertTrue(body.contains("Apa arti \\\"Tulang\\\"?"));
            assertTrue(body.contains("\"role\":\"assistant\""));
        }
    }

    @Test
    void alamatYangSudahLengkapTidakDitambahLagi() throws Exception {
        try (Palsu p = new Palsu(200, "{\"choices\":[{\"message\":{\"content\":\"ok\"}}]}", false)) {
            new OpenAiCompatibleClient(p.alamat() + "/api/chat/completions", "k", "m").chat(OBROLAN);
            assertEquals("/api/chat/completions", p.jalur.get());
        }
    }

    @Test
    void statusErrorDiterjemahkanKePesanYangJelas() throws Exception {
        String detail = "{\"error\":{\"message\":\"alasan-khusus\"}}";
        assertTrue(pesanError(401, detail).contains("Kunci API ditolak"));
        assertTrue(pesanError(403, detail).contains("OPENAI_KEY"));
        assertTrue(pesanError(404, detail).contains("model tidak ditemukan"));
        assertTrue(pesanError(429, detail).contains("Terlalu banyak permintaan"));
        String lain = pesanError(500, detail);
        assertTrue(lain.contains("HTTP 500") && lain.contains("alasan-khusus"));
    }

    @Test
    void errorTanpaJsonAtauTanpaPesanDianggapTanpaKeterangan() throws Exception {
        assertTrue(pesanError(502, "<html>gateway</html>").contains("tanpa keterangan"));
        assertTrue(pesanError(500, "{\"error\":{\"message\":\"  \"}}").contains("tanpa keterangan"));
        assertTrue(pesanError(500, "").contains("tanpa keterangan"));
    }

    @Test
    void jawabanKosongAtauFormatSalahDitolak() throws Exception {
        String[] balasan = {
                "{\"choices\":[{\"message\":{\"content\":\"   \"}}]}",
                "{\"choices\":[]}",
                "{\"choices\":[{\"message\":{\"content\":null}}]}",
                "bukan json sama sekali"
        };
        for (String b : balasan) {
            assertTrue(pesanError(200, b).contains("tidak memberi jawaban"));
        }
    }

    @Test
    void alamatTidakValidDilaporkan() {
        LlmException e = assertThrows(LlmException.class,
                () -> new OpenAiCompatibleClient("http://alamat salah", "k", "m").chat(OBROLAN));
        assertTrue(e.getMessage().contains("OPENAI_ENDPOINT tidak valid"));
    }

    @Test
    void layananTidakBisaDihubungi() throws Exception {
        String alamat;
        try (Palsu p = new Palsu(200, "{}", false)) {
            alamat = p.alamat();
        }
        String tujuan = alamat;
        LlmException e = assertThrows(LlmException.class,
                () -> new OpenAiCompatibleClient(tujuan, "k", "m").chat(OBROLAN));
        assertTrue(e.getMessage().contains("Tidak bisa menghubungi"));
    }

    @Test
    void melewatiBatasWaktuDilaporkanSebagaiGagalMenghubungi() throws Exception {
        try (Palsu p = new Palsu(200, "{}", true)) {
            OpenAiCompatibleClient klien = new OpenAiCompatibleClient(p.alamat(), "k", "m", Duration.ofMillis(200));
            LlmException e = assertThrows(LlmException.class, () -> klien.chat(OBROLAN));
            assertTrue(e.getMessage().contains("Tidak bisa menghubungi"));
        }
    }
}