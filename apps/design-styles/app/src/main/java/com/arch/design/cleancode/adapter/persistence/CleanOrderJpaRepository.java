package com.arch.design.cleancode.adapter.persistence;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface CleanOrderJpaRepository extends JpaRepository<CleanOrderEntity, UUID> {
}
