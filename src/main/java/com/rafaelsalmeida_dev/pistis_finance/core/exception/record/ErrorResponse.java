package com.rafaelsalmeida_dev.pistis_finance.core.exception.record;

import java.time.LocalDateTime;

public record ErrorResponse(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        String path
) {}
