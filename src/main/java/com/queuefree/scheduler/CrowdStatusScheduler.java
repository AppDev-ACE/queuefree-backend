package com.queuefree.scheduler;

import com.queuefree.repository.PlaceRepository;
import com.queuefree.service.PlaceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class CrowdStatusScheduler {

    private final PlaceRepository placeRepository;
    private final PlaceService placeService;

    @Scheduled(fixedRateString = "${queue.crowd-refresh-interval-ms:300000}")
    public void refreshAllPlaces() {
        log.debug("Refreshing crowd status for all places");
        placeRepository.findAll().forEach(place -> {
            try {
                placeService.refreshCrowdStatus(place.getId());
            } catch (Exception e) {
                log.error("Failed to refresh crowd status for place {}: {}", place.getId(), e.getMessage());
            }
        });
    }
}
