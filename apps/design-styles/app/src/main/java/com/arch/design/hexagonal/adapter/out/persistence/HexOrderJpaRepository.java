package com.arch.design.hexagonal.adapter.out.persistence;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface HexOrderJpaRepository extends JpaRepository<HexOrderEntity, UUID> {
}
