package com.queuefree.service;

import com.queuefree.dto.response.SlotResponse;
import com.queuefree.repository.SlotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SlotService {

    private final SlotRepository slotRepository;

    @Transactional(readOnly = true)
    public List<SlotResponse> getSlotsForService(UUID placeServiceId, LocalDate date) {
        LocalDate queryDate = date != null ? date : LocalDate.now();
        return slotRepository
                .findByPlaceServiceIdAndSlotDateOrderByStartTime(placeServiceId, queryDate)
                .stream()
                .map(SlotResponse::from)
                .toList();
    }
}
