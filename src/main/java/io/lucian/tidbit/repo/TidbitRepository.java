package io.lucian.tidbit.repo;

import io.lucian.tidbit.entity.Tidbit;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TidbitRepository extends JpaRepository<Tidbit, Long> {
}
