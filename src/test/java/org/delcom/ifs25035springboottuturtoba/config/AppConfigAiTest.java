package org.delcom.ifs25035springboottuturtoba.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AppConfigAiTest {

    @Test
    void statusAiSiapAtauBelumDiatur() {
        assertEquals("siap", AppConfig.statusAi(true));
        assertEquals("BELUM DIATUR di .env", AppConfig.statusAi(false));
    }

    @Test
    void asalKunciMembedakanVariabelSistemDanFileEnv() {
        assertEquals("file .env", AppConfig.asalKunci(null));
        assertEquals("VARIABEL WINDOWS (menimpa .env!)", AppConfig.asalKunci("llm_abc"));
    }

    @Test
    void panjangKunciMengabaikanSpasiDanNull() {
        assertEquals(0, AppConfig.panjangKunci(null));
        assertEquals(0, AppConfig.panjangKunci("   "));
        assertEquals(7, AppConfig.panjangKunci("  llm_123  "));
    }

    @Test
    void ujungKunciHanyaEmpatHurufTerakhir() {
        assertEquals("4321", AppConfig.ujungKunci("llm_abcdef4321"));
        assertEquals("4321", AppConfig.ujungKunci("  llm_abcdef4321  "));
        assertEquals("abcd", AppConfig.ujungKunci("abcd"));
        assertEquals("(terlalu pendek)", AppConfig.ujungKunci("abc"));
        assertEquals("(terlalu pendek)", AppConfig.ujungKunci(null));
    }
}