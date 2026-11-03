
package ru.adboard.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.adboard.entity.OverlapChainEntity;
import ru.adboard.exception.NotFoundException;
import ru.adboard.repository.OverlapChainRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OverlapChainService {

    private final OverlapChainRepository overlapChainRepository;

    public List<OverlapChainEntity> findBySlot(Long slotId) {
        return overlapChainRepository.findBySlotIdOrderByDepthAsc(slotId);
    }

    public List<OverlapChainEntity> findAll() {
        return overlapChainRepository.findAll();
    }

    public OverlapChainEntity findById(Long id) {
        return overlapChainRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "Цепочка перекрытий с id " + id + " не найдена"
                ));
    }

    @Transactional
    public OverlapChainEntity save(OverlapChainEntity chain) {
        return overlapChainRepository.save(chain);
    }
}
