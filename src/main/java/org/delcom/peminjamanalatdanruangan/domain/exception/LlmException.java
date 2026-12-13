package org.delcom.peminjamanalatdanruangan.domain.exception;

/** Gagal menghubungi atau memakai layanan AI. Pesannya aman ditampilkan ke pengguna. */
public class LlmException extends DomainException {

    public LlmException(String message) {
        super(message);
    }

    public LlmException(String message, Throwable cause) {
        super(message, cause);
    }
}