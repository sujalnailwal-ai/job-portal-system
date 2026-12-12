package com.example.repository;

import com.example.model.ApplicationNote;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApplicationNoteRepository extends JpaRepository<ApplicationNote,Long> {

    List<ApplicationNote> findByApplicationIdOrderByCreatedAtAsc(Long applicationId);

}
