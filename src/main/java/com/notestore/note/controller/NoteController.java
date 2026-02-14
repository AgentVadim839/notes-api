package com.notestore.note.controller;

import com.notestore.note.dto.NoteSummaryDTO;
import com.notestore.note.model.Note;
import com.notestore.note.model.enums.Tag;
import com.notestore.note.service.NoteService;
import jakarta.validation.Valid;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/notes")
public class NoteController {
    private final NoteService noteService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Note createNote(@Valid @RequestBody Note note) {
        return noteService.saveNote(note);
    }

    @GetMapping
    public Page<NoteSummaryDTO> getAllNotes(
            @RequestParam(required = false)List<Tag> tags,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        if (size > 20) {
            size = 20;
        }
        return noteService.getAllNotes(tags, page, size);
    }

    @GetMapping("/{id}")
    public Note getNoteById(@PathVariable String id) {
        return noteService.getNoteById(id);
    }

    @GetMapping("/{id}/stats")
    public Map<String, Integer> getNotesStats(@PathVariable String id) {
        return noteService.getNoteStats(id);
    }

    @PutMapping("/{id}")
    public Note updateNote(@PathVariable String id, @RequestBody @Valid Note note) {
        return noteService.updateNote(id, note);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteNote(@PathVariable String id) {
        noteService.deleteNote(id);
    }
}
