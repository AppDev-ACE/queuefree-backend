package com.queuefree.service;

import com.queuefree.dto.response.SlotResponse;
import com.queuefree.exception.BookingNotFoundException;
import com.queuefree.model.PlaceService;
import com.queuefree.repository.PlaceServiceRepository;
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
    private final PlaceServiceRepository placeServiceRepository;

    @Transactional(readOnly = true)
    public List<SlotResponse> getSlotsForService(UUID placeId, UUID placeServiceId, LocalDate date) {
        PlaceService service = placeServiceRepository.findById(placeServiceId)
                .orElseThrow(() -> new BookingNotFoundException("Service not found: " + placeServiceId));

        if (!service.getPlace().getId().equals(placeId)) {
            throw new BookingNotFoundException("Service " + placeServiceId + " does not belong to place " + placeId);
        }

        LocalDate queryDate = date != null ? date : LocalDate.now();
        return slotRepository
                .findByPlaceServiceIdAndSlotDateOrderByStartTime(placeServiceId, queryDate)
                .stream()
                .map(SlotResponse::from)
                .toList();
    }
}