package com.forestapp.assignment2.service;

import com.forestapp.assignment2.dto.CuttingRequestResponse;
import com.forestapp.assignment2.dto.SimulationControlRequest;
import com.forestapp.assignment2.dto.SimulationEventResponse;
import com.forestapp.assignment2.dto.SimulationStatusResponse;
import com.forestapp.assignment2.model.DemoUser;
import com.forestapp.assignment2.model.Forest;
import com.forestapp.assignment2.model.Stand;
import com.github.javafaker.Faker;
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
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class RequestSimulationService {

  private final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
  private final CuttingRequestApiService requestApiService;
  private final Assignment2Store store;
  private final SimpMessagingTemplate messagingTemplate;
  private final Faker faker = new Faker(new Locale("ro"));
  private final Random random = new Random();

  private volatile ScheduledFuture<?> runningTask;
  private volatile int batchSize = 3;
  private volatile long intervalMs = 2500L;

  public RequestSimulationService(
      CuttingRequestApiService requestApiService,
      Assignment2Store store,
      SimpMessagingTemplate messagingTemplate) {
    this.requestApiService = requestApiService;
    this.store = store;
    this.messagingTemplate = messagingTemplate;
  }

  public synchronized SimulationStatusResponse start(SimulationControlRequest request) {
    stop();
    batchSize = request.getBatchSize();
    intervalMs = request.getIntervalMs();
    runningTask =
        executor.scheduleAtFixedRate(this::generateBatchSafely, 0, intervalMs, TimeUnit.MILLISECONDS);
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
    DemoUser contractor = store.findUserById(1L).orElse(null);
    if (contractor == null) {
      return;
    }

    List<Forest> forests = store.forests();
    List<Long> ids = new ArrayList<Long>();
    List<CuttingRequestResponse> generatedItems = new ArrayList<CuttingRequestResponse>();

    for (int index = 0; index < batchSize; index++) {
      Forest forest = forests.get(random.nextInt(forests.size()));
      Stand stand = forest.getStands().get(random.nextInt(forest.getStands().size()));
      double volume =
          Math.max(1, Math.min(stand.getAllowedVolume() - 1, 20 + random.nextInt(90)));
      String reason =
          faker.lorem().sentence(10) + " Generated batch reason for live sync verification.";
      CuttingRequestResponse created =
          requestApiService.createGeneratedRequest(
              forest.getId(), stand.getId(), contractor.getId(), volume, reason);
      ids.add(created.getId());
      generatedItems.add(created);
    }

    SimulationEventResponse event =
        SimulationEventResponse.builder()
            .type("REQUESTS_BATCH_CREATED")
            .message("A fresh batch of fake but valid requests has been generated.")
            .generatedCount(generatedItems.size())
            .generatedRequestIds(ids)
            .generatedAt(OffsetDateTime.now().withNano(0).toString())
            .build();
    messagingTemplate.convertAndSend("/topic/requests", event);
  }

  @PreDestroy
  public void shutdown() {
    stop();
    executor.shutdownNow();
  }
}
