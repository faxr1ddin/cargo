package com.faxriddin.cargo.box.repository;

import com.faxriddin.cargo.box.entity.BoxStatusHistory;
import org.springframework.data.repository.Repository;

public interface BoxStatusHistoryRepository extends Repository<BoxStatusHistory, Long> {
    BoxStatusHistory save(BoxStatusHistory entry);
}