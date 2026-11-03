
package ru.adboard.service;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import ru.adboard.entity.RentalEntity;
import ru.adboard.repository.RentalRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RentalService {

    private final RentalRepository rentalRepository;
    private final JdbcTemplate jdbcTemplate;

    public List<RentalEntity> findByUser(Long userId) {
        return rentalRepository.findByUserId(userId);
    }

    public List<RentalEntity> findBySlot(Long slotId) {
        return rentalRepository.findBySlotIdAndStatus(slotId, "ACTIVE");
    }

    public List<RentalEntity> findByStatus(String status) {
        return rentalRepository.findByStatus(status);
    }

    @Transactional
    public int releaseExpiredRentals() {
        Integer result = jdbcTemplate.queryForObject(
                "SELECT release_expired_rentals()",
                Integer.class
        );
        return result == null ? 0 : result;
    }

    @Transactional
    public RentalEntity save(RentalEntity rental) {
        return rentalRepository.save(rental);
    }
}
