package com.capgemini.appointment.ai.repository;

import java.util.UUID;

import com.capgemini.appointment.ai.entity.KnowledgeDocument;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KnowledgeDocumentRepository extends JpaRepository<KnowledgeDocument, UUID> {
}
