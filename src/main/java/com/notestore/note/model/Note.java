package com.notestore.note.model;

import com.notestore.note.model.enums.Tag;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Document(collection = "notes")
public class Note {

    @Id
    private String id;

    @NotBlank(message = "Title is required.")
    private String title;

    @NotBlank(message = "Text is required.")
    private String text;

    @CreatedDate
    private LocalDateTime createdDate;

    private List<Tag> tags;
}
