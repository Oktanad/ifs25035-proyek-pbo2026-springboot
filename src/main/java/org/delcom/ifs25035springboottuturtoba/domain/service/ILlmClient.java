package org.delcom.ifs25035springboottuturtoba.domain.service;

import org.delcom.ifs25035springboottuturtoba.domain.entity.PesanChat;
import org.delcom.ifs25035springboottuturtoba.domain.exception.LlmException;

import java.util.List;

/** Pintu ke model AI. Use case hanya tahu antarmuka ini, bukan layanan atau modelnya. */
public interface ILlmClient {

    /** True bila alamat, kunci, dan nama model sudah diisi. */
    boolean tersedia();

    /** Mengirim percakapan dan mengembalikan teks jawaban model. */
    String chat(List<PesanChat> pesan) throws LlmException;
}