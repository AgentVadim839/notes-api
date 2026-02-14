package com.notestore.note.repository;

import com.notestore.note.dto.NoteSummaryDTO;
import com.notestore.note.model.Note;
import com.notestore.note.model.enums.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NoteRepository extends MongoRepository<Note, String> {

    // Projection
    Page<NoteSummaryDTO> findByTagsIn(List<Tag> tags, Pageable pageable);
    Page<NoteSummaryDTO> findAllProjectedBy(Pageable pageable);
}
