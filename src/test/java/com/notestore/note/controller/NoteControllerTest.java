package com.notestore.note.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.notestore.note.model.Note;
import com.notestore.note.model.enums.Tag;
import com.notestore.note.repository.NoteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class NoteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private NoteRepository noteRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        noteRepository.deleteAll();
    }

    @Test
    void shouldCreateNote() throws Exception {
        Note note = new Note();
        note.setTitle("Test Titulo");
        note.setText("Test Content");
        note.setTags(List.of(Tag.BUSINESS));

        mockMvc.perform(post("/api/notes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(note)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.title").value("Test Titulo"));
    }

    @Test
    void shouldReturnSummaryListWithoutText() throws Exception {
        Note note = new Note();
        note.setTitle("Secret Note");
        note.setText("This text shouldn't be in the list!");
        noteRepository.save(note);

        mockMvc.perform(get("/api/notes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].title").value("Secret Note"))
                .andExpect(jsonPath("$.content[0].text").doesNotExist());
    }

    @Test
    void shouldFilterByTags() throws Exception {
        Note n1 = new Note();
        n1.setTitle("Work"); n1.setTags(List.of(Tag.BUSINESS));

        Note n2 = new Note();
        n2.setTitle("Home"); n2.setTags(List.of(Tag.PERSONAL));
        noteRepository.saveAll(List.of(n1,n2));

        mockMvc.perform(get("/api/notes?tags=BUSINESS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].title").value("Work"));
    }

    @Test
    void shouldReturnCorrectStats() throws Exception {
        Note note = new Note();
        note.setTitle("Stats test");
        note.setText("Apple orange apple");
        Note saved = noteRepository.save(note);

        mockMvc.perform(get("/api/notes/" + saved.getId() + "/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.apple").value(2))
                .andExpect(jsonPath("$.orange").value(1));
    }

    @Test
    void shouldReturn400WhenTitleIsEmpty() throws Exception{
        Note note = new Note();
        note.setText("Funny text");

        mockMvc.perform(post("/api/notes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(note)))
                .andExpect(status().isBadRequest()); // Validation check
    }

    @Test
    void shouldReturn400WhenTextIsEmpty() throws Exception{
        Note note = new Note();
        note.setTitle("Funny titulo");

        mockMvc.perform(post("/api/notes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(note)))
                .andExpect(status().isBadRequest()); // Validation check
    }


}