package com.notestore.note.dto;

import java.time.LocalDateTime;

public record NoteSummaryDTO(
        String id,
        String title,
        LocalDateTime createdDate
) { }
