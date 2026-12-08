package com.faxriddin.cargo.box.service;

import com.faxriddin.cargo.box.entity.Box;
import com.faxriddin.cargo.box.entity.BoxStatus;
import com.faxriddin.cargo.box.entity.BoxStatusHistory;
import com.faxriddin.cargo.box.repository.BoxStatusHistoryRepository;
import com.faxriddin.cargo.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class BoxStatusService {

    private final BoxStatusHistoryRepository boxStatusHistoryRepository;
    private final UserRepository userRepository;

    @Transactional(propagation = Propagation.MANDATORY)
    public void recordCreation(Box box, Long actorId) {
        BoxStatusHistory history = BoxStatusHistory.of(box, null, box.getStatus(), userRepository.getReferenceById(actorId), "Received at warehouse");
        boxStatusHistoryRepository.save(history);
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void change(Box box, BoxStatus status, Long actorId, String comment) {
        BoxStatus from = box.getStatus();
        from.requireMoveTo(status, box.getTrackingNumber());
        box.setStatus(status);
        BoxStatusHistory history = BoxStatusHistory.of(box, from, status, userRepository.getReferenceById(actorId), comment);
        boxStatusHistoryRepository.save(history);
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void recordEvent(Box box, Long actorId, String comment) {
        boxStatusHistoryRepository.save(BoxStatusHistory.of(box, box.getStatus(), box.getStatus(), userRepository.getReferenceById(actorId), comment));
    }
}

