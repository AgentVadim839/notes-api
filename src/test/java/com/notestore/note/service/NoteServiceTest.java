package com.notestore.note.service;

import com.notestore.note.dto.NoteSummaryDTO;
import com.notestore.note.model.Note;
import com.notestore.note.repository.NoteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class NoteServiceTest {

    @Mock
    private NoteRepository noteRepository;

    @InjectMocks
    private NoteService noteService;

    @Test
    void getNoteStats_ShouldReturnSortedWordCount() {
        String noteId = "test-note-id";
        Note note = new Note();
        note.setId(noteId);
        note.setText("NOTE is Just a note. JUST a NoTE!");

        when(noteRepository.findById(noteId)).thenReturn(Optional.of(note));

        Map<String, Integer> stats = noteService.getNoteStats(noteId);

        assertEquals(4, stats.size());
        assertEquals(3, stats.get("note"));
        assertEquals(2, stats.get("just"));
        assertEquals(1, stats.get("is"));
        assertEquals(2, stats.get("a"));

        List<String> keys = stats.keySet().stream().toList();

        assertEquals("note", keys.get(0));
        assertEquals("a", keys.get(1));
        assertEquals("just", keys.get(2));
    }

    @Test
    void getAllNotes_ShouldReturnDtoPage() {
        NoteSummaryDTO dto = new NoteSummaryDTO("1", "Titulo", LocalDateTime.now());
        Page<NoteSummaryDTO> page = new PageImpl<>(List.of(dto));

        when(noteRepository.findAllProjectedBy(any(Pageable.class))).thenReturn(page);

        Page<NoteSummaryDTO> result = noteService.getAllNotes(null, 0, 10);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("Titulo", result.getContent().get(0).title());

        verify(noteRepository, times(1)).findAllProjectedBy(any(Pageable.class));
    }

    @Test
    void getAllNotes_ShouldLimitPageSizeAtMoreThan20() {
        int requestedSize = 500;
        int expectedSize = 20;

        Page<NoteSummaryDTO> emptyPage = new PageImpl<>(List.of());
        when(noteRepository.findAllProjectedBy(any(Pageable.class))).thenReturn(emptyPage);

        noteService.getAllNotes(null, 0, requestedSize);
        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);

        verify(noteRepository).findAllProjectedBy(pageableCaptor.capture());

        Pageable capturedPageable = pageableCaptor.getValue();

        assertEquals(expectedSize, capturedPageable.getPageSize());
    }

    @Test
    void deleteNote_ShouldVerifyDeletion_WhenNoteExists() {
        String noteId = "existing-id";
        when(noteRepository.existsById(noteId)).thenReturn(true);

        noteService.deleteNote(noteId);

        verify(noteRepository, times(1)).deleteById(noteId);
    }

    @Test
    void deleteNote_ShouldThrowException_WhenNoteDoesNotExist() {
        String noteId = "non-existent-id";
        when(noteRepository.existsById(noteId)).thenReturn(false);

        RuntimeException exception = org.junit.jupiter.api.Assertions.assertThrows(
                RuntimeException.class,
                () -> noteService.deleteNote(noteId)
        );

        assertEquals("Cannot delete: Note not found", exception.getMessage());

        verify(noteRepository, never()).deleteById(noteId);
    }
}
