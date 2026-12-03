package com.marco.scanme.repository;

import com.marco.scanme.entity.Module;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ModuleRepository extends JpaRepository<Module, Long> {
    boolean existsByName(String name);
}
