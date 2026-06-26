package com.wilwright.authentication.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.wilwright.authentication.model.Session;

@Repository
public interface SessionRepository extends JpaRepository<Session, UUID> {}
