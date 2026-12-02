package com.aymanfouda.askyourdocuments.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.aymanfouda.askyourdocuments.entity.Document;

public interface DocumentRepository extends JpaRepository<Document, UUID> {

}
