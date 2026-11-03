
package ru.adboard.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.adboard.entity.AdEntity;
import ru.adboard.exception.NotFoundException;
import ru.adboard.repository.AdRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdService {

    private final AdRepository adRepository;

    public List<AdEntity> findAll() {
        return adRepository.findAll();
    }

    public Page<AdEntity> findAll(Pageable pageable) {
        return adRepository.findAll(pageable);
    }

    public AdEntity findById(Long id) {
        return adRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "Объявление с id " + id + " не найдено"
                ));
    }

    public List<AdEntity> findByRental(Long rentalId) {
        return adRepository.findByRentalId(rentalId);
    }

    public Page<AdEntity> findByRental(
            Long rentalId,
            Pageable pageable
    ) {
        return adRepository.findByRentalId(rentalId, pageable);
    }

    @Transactional
    public AdEntity save(AdEntity ad) {
        return adRepository.save(ad);
    }

    @Transactional
    public void delete(Long id) {
        adRepository.delete(findById(id));
    }
}
