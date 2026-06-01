package com.forestapp.finalapp.service;

import com.forestapp.assignment2.dto.SimulationControlRequest;
import com.forestapp.assignment2.dto.SimulationEventResponse;
import com.forestapp.assignment2.dto.SimulationStatusResponse;
import com.forestapp.dto.CuttingRequestCreateRequest;
import com.forestapp.dto.CuttingRequestResponse;
import com.forestapp.entity.Forest;
import com.forestapp.entity.Stand;
import com.forestapp.entity.User;
import com.forestapp.enums.UserRole;
import com.forestapp.repository.ForestRepository;
import com.forestapp.repository.StandRepository;
import com.forestapp.repository.UserRepository;
import com.forestapp.service.CuttingRequestService;
import com.github.javafaker.Faker;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import javax.annotation.PreDestroy;
import org.springframework.context.annotation.Profile;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@Profile("final")
public class FinalRequestSimulationService {

    private final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
    private final UserRepository userRepository;
    private final ForestRepository forestRepository;
    private final StandRepository standRepository;
    private final CuttingRequestService cuttingRequestService;
    private final SimpMessagingTemplate messagingTemplate;
    private final Faker faker = new Faker(new Locale("ro"));
    private final Random random = new Random();

    private volatile ScheduledFuture<?> runningTask;
    private volatile int batchSize = 3;
    private volatile long intervalMs = 2500L;

    public FinalRequestSimulationService(UserRepository userRepository,
                                         ForestRepository forestRepository,
                                         StandRepository standRepository,
                                         CuttingRequestService cuttingRequestService,
                                         SimpMessagingTemplate messagingTemplate) {
        this.userRepository = userRepository;
        this.forestRepository = forestRepository;
        this.standRepository = standRepository;
        this.cuttingRequestService = cuttingRequestService;
        this.messagingTemplate = messagingTemplate;
    }

    public synchronized SimulationStatusResponse start(SimulationControlRequest request) {
        stop();
        batchSize = request.getBatchSize();
        intervalMs = request.getIntervalMs();
        runningTask = executor.scheduleAtFixedRate(this::generateBatchSafely, 0, intervalMs, TimeUnit.MILLISECONDS);
        return status();
    }

    public synchronized SimulationStatusResponse stop() {
        if (runningTask != null) {
            runningTask.cancel(true);
            runningTask = null;
        }
        return status();
    }

    public SimulationStatusResponse status() {
        return SimulationStatusResponse.builder()
                .running(runningTask != null && !runningTask.isCancelled())
                .batchSize(batchSize)
                .intervalMs(intervalMs)
                .build();
    }

    private void generateBatchSafely() {
        try {
            generateBatch();
        } catch (RuntimeException exception) {
            exception.printStackTrace();
        }
    }

    private void generateBatch() {
        User contractor = userRepository.findByEmail("contractor@forestapp.ro")
                .orElseGet(this::findAnyContractor);
        if (contractor == null) {
            return;
        }

        List<Forest> forests = forestRepository.findByOwnerId(contractor.getId());
        if (forests.isEmpty()) {
            return;
        }

        List<Long> ids = new ArrayList<Long>();
        List<CuttingRequestResponse> generatedItems = new ArrayList<CuttingRequestResponse>();

        for (int index = 0; index < batchSize; index += 1) {
            Forest forest = forests.get(random.nextInt(forests.size()));
            List<Stand> stands = standRepository.findByForestId(forest.getId());
            if (stands.isEmpty()) {
                continue;
            }

            Stand stand = stands.get(random.nextInt(stands.size()));
            CuttingRequestCreateRequest request = new CuttingRequestCreateRequest();
            request.setForestId(forest.getId());
            request.setStandId(stand.getId());
            request.setRequestedVolume(generateVolume(stand));
            request.setReason(faker.lorem().sentence(10) + " Generated batch reason for live sync verification.");

            CuttingRequestResponse created = cuttingRequestService.createRequest(request, contractor.getId());
            ids.add(created.getId());
            generatedItems.add(created);
        }

        if (generatedItems.isEmpty()) {
            return;
        }

        SimulationEventResponse event = SimulationEventResponse.builder()
                .type("REQUESTS_BATCH_CREATED")
                .message("A fresh batch of fake but valid requests has been generated.")
                .generatedCount(generatedItems.size())
                .generatedRequestIds(ids)
                .generatedAt(OffsetDateTime.now().withNano(0).toString())
                .build();
        messagingTemplate.convertAndSend("/topic/requests", event);
    }

    private User findAnyContractor() {
        return userRepository.findAll().stream()
                .filter((user) -> user.getRole() == UserRole.CONTRACTOR)
                .findFirst()
                .orElse(null);
    }

    private BigDecimal generateVolume(Stand stand) {
        double upperBound = Math.max(1d, stand.getAllowedVolume().doubleValue() - 1d);
        double value = Math.min(upperBound, 20d + random.nextInt(90));
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP);
    }

    @PreDestroy
    public void shutdown() {
        stop();
        executor.shutdownNow();
    }
}
