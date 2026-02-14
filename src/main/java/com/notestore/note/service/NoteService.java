package com.notestore.note.service;

import com.notestore.note.dto.NoteSummaryDTO;
import com.notestore.note.model.Note;
import com.notestore.note.model.enums.Tag;
import com.notestore.note.repository.NoteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NoteService {
    private final NoteRepository noteRepository;

    public Page<NoteSummaryDTO> getAllNotes(List<Tag> tags, int page, int size) {
        if (size > 20) size = 20;
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdDate").descending());

        if (tags != null && !tags.isEmpty()) {
            return noteRepository.findByTagsIn(tags, pageable);
        }

        return noteRepository.findAllProjectedBy(pageable);
    }

    public Map<String, Integer> getNoteStats(String id) {
        Note note = noteRepository.findById(id).orElseThrow(() ->
                new RuntimeException("Note not found with id: " + id));
        String text = note.getText().toLowerCase();

        String cleanedText = text.replaceAll("[^a-zA-Zа-яА-Я\\s]", "");

        String[] words = cleanedText.split("\\s+");

        Map<String, Integer> wordsCount = new HashMap<>();

        for (String word : words) {
            if (!word.isEmpty()) {
                wordsCount.put(word, wordsCount.getOrDefault(word, 0) + 1);
            }
        }

        List<Map.Entry<String, Integer>> list = new ArrayList<>(wordsCount.entrySet());

        list.sort((o1, o2) -> {
            int res = o2.getValue().compareTo(o1.getValue());
            return res != 0 ? res : o1.getKey().compareTo(o2.getKey());
        });

        Map<String, Integer> result = new LinkedHashMap<>();
        for(Map.Entry<String,Integer> entry : list) {
            result.put(entry.getKey(), entry.getValue());
        }

        return result;
    }

    public Note getNoteById(String id) {
        return noteRepository.findById(id).orElseThrow(() -> new RuntimeException("Note not found with id: " + id));
    }

    public Note saveNote(Note note) {
        return noteRepository.save(note);
    }

    public Note updateNote(String id, Note noteFromRequest) {
        Note existingNote = getNoteById(id);

        existingNote.setTitle(noteFromRequest.getTitle());
        existingNote.setText(noteFromRequest.getText());
        existingNote.setTags(noteFromRequest.getTags());

        return noteRepository.save(existingNote);
    }

    public void deleteNote(Note note) {
        if (!noteRepository.existsById(note.getId())) {
            throw new RuntimeException("Cannot delete: Note not found");
        }
        noteRepository.delete(note);
    }

    public void deleteNote(String id) {
        if (!noteRepository.existsById(id)) {
            throw new RuntimeException("Cannot delete: Note not found");
        }
        noteRepository.deleteById(id);
    }
}
