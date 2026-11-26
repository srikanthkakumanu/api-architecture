package com.arch.design.ddd_fdd.ordering.infra;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface BothOrderJpaRepository extends JpaRepository<BothOrderEntity, UUID> {
}
