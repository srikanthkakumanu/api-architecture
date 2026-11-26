package com.arch.design.fdd.shared;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data repository used directly by the feature handlers. */
public interface FddOrderRepository extends JpaRepository<FddOrder, UUID> {
}
