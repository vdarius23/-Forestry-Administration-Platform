package com.forestapp.assignment2.service;

import com.forestapp.assignment2.domain.RequestStatus;
import com.forestapp.assignment2.domain.UserRole;
import com.forestapp.assignment2.model.AlertRecord;
import com.forestapp.assignment2.model.CuttingRequest;
import com.forestapp.assignment2.model.DemoUser;
import com.forestapp.assignment2.model.ExploitationLot;
import com.forestapp.assignment2.model.Forest;
import com.forestapp.assignment2.model.MarkingVisit;
import com.forestapp.assignment2.model.Stand;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import javax.annotation.PostConstruct;
import org.springframework.stereotype.Component;
import org.springframework.security.crypto.password.PasswordEncoder;

@Component
public class Assignment2Store {

  private final List<DemoUser> users = new ArrayList<DemoUser>();
  private final List<Forest> forests = new ArrayList<Forest>();
  private final List<CuttingRequest> requests = new ArrayList<CuttingRequest>();
  private final List<MarkingVisit> markingVisits = new ArrayList<MarkingVisit>();
  private final List<ExploitationLot> exploitationLots = new ArrayList<ExploitationLot>();
  private final List<AlertRecord> alerts = new ArrayList<AlertRecord>();

  private final PasswordEncoder passwordEncoder;
  private final AtomicLong requestIdSequence = new AtomicLong(1000);
  private final AtomicLong visitIdSequence = new AtomicLong(5000);
  private final AtomicLong lotIdSequence = new AtomicLong(7000);
  private final AtomicLong alertIdSequence = new AtomicLong(8000);
  private final AtomicLong userIdSequence = new AtomicLong(0);

  public Assignment2Store(PasswordEncoder passwordEncoder) {
    this.passwordEncoder = passwordEncoder;
  }

  @PostConstruct
  public synchronized void seed() {
    if (!users.isEmpty()) {
      return;
    }
    loadSeedData();
  }

  public synchronized void resetData() {
    users.clear();
    forests.clear();
    requests.clear();
    markingVisits.clear();
    exploitationLots.clear();
    alerts.clear();
    requestIdSequence.set(1000);
    visitIdSequence.set(5000);
    lotIdSequence.set(7000);
    alertIdSequence.set(8000);
    userIdSequence.set(0);
    loadSeedData();
  }

  private void loadSeedData() {
    users.add(
        DemoUser.builder()
            .id(1L)
            .name("Mihai Contractor")
            .email("contractor@forestapp.ro")
            .passwordHash(passwordEncoder.encode("Password123!"))
            .securityPhrase("pine-ridge-echo")
            .role(UserRole.CONTRACTOR)
            .build());
    users.add(
        DemoUser.builder()
            .id(2L)
            .name("Irina Ocol")
            .email("ocol@forestapp.ro")
            .passwordHash(passwordEncoder.encode("Password123!"))
            .securityPhrase("district-cedar-watch")
            .role(UserRole.OCOL)
            .build());
    users.add(
        DemoUser.builder()
            .id(3L)
            .name("Andrei Authority")
            .email("authority@forestapp.ro")
            .passwordHash(passwordEncoder.encode("Password123!"))
            .securityPhrase("oversight-fir-signal")
            .role(UserRole.AUTHORITY)
            .build());

    forests.add(
        Forest.builder()
            .id(1L)
            .code("RO-BV-001")
            .name("Padurea Ciucas")
            .county("Brasov")
            .locality("Sacele")
            .area(185.4)
            .protectionStatus("Managed production forest")
            .ownerId(1L)
            .responsibleOcolId(2L)
            .stands(
                listOf(
                    Stand.builder()
                        .id(11L)
                        .species("Molid")
                        .age(65)
                        .area(42.5)
                        .allowedVolume(320)
                        .interventionType("Conservation thinning")
                        .build(),
                    Stand.builder()
                        .id(12L)
                        .species("Brad")
                        .age(55)
                        .area(28.1)
                        .allowedVolume(190)
                        .interventionType("Sanitation cut")
                        .build()))
            .build());

    forests.add(
        Forest.builder()
            .id(2L)
            .code("RO-CJ-008")
            .name("Padurea Apuseni Est")
            .county("Cluj")
            .locality("Huedin")
            .area(132.75)
            .protectionStatus("Mixed protection area")
            .ownerId(1L)
            .responsibleOcolId(2L)
            .stands(
                listOf(
                    Stand.builder()
                        .id(21L)
                        .species("Fag")
                        .age(80)
                        .area(36)
                        .allowedVolume(240)
                        .interventionType("Progressive regeneration")
                        .build(),
                    Stand.builder()
                        .id(22L)
                        .species("Gorun")
                        .age(72)
                        .area(24.8)
                        .allowedVolume(160)
                        .interventionType("Selective cut")
                        .build()))
            .build());

    forests.add(
        Forest.builder()
            .id(3L)
            .code("RO-TM-010")
            .name("Padurea Banat Sud")
            .county("Timis")
            .locality("Faget")
            .area(98.2)
            .protectionStatus("Biodiversity corridor")
            .ownerId(1L)
            .responsibleOcolId(2L)
            .stands(
                listOf(
                    Stand.builder()
                        .id(31L)
                        .species("Stejar")
                        .age(91)
                        .area(18.2)
                        .allowedVolume(120)
                        .interventionType("Habitat restoration")
                        .build()))
            .build());

    requests.add(createSeedRequest(1001L, 1L, 11L, 1L, 150, "Selective thinning after pest stress observations in the upper parcel.", RequestStatus.SUBMITTED, -8, -8, "", false));
    requests.add(createSeedRequest(1002L, 2L, 21L, 1L, 110, "Controlled extraction for trail corridor safety and visitor access.", RequestStatus.APPROVED, -14, -9, "Volume adjusted after field review.", false));
    requests.add(createSeedRequest(1003L, 1L, 12L, 1L, 95, "Storm damage recovery intervention after winter crown breakage.", RequestStatus.MARKING_SCHEDULED, -10, -3, "Marking required before final authorization.", false));
    requests.add(createSeedRequest(1004L, 2L, 22L, 1L, 88, "Progressive cleanup for erosion control beside the service road.", RequestStatus.UNDER_REVIEW, -6, -2, "Awaiting final district comments.", false));
    requests.add(createSeedRequest(1005L, 3L, 31L, 1L, 40, "Habitat corridor opening near the restored wet meadow edge.", RequestStatus.REJECTED, -20, -18, "Rejected because the protected buffer is too narrow.", false));
    requests.add(createSeedRequest(1006L, 2L, 21L, 1L, 60, "Remove windfall pockets and rebalance access around the lower ridge.", RequestStatus.SUBMITTED, -4, -4, "", false));
    requests.add(createSeedRequest(1007L, 1L, 11L, 1L, 70, "Finalize sanitation cut already approved in the district plan.", RequestStatus.CUTTING_AUTHORIZED, -30, -25, "Authorization mirrored into exploitation workspace.", false));

    markingVisits.add(
        MarkingVisit.builder()
            .id(5001L)
            .requestId(1003L)
            .officialId(2L)
            .scheduledAt(offsetDays(4))
            .status("SCHEDULED")
            .build());

    exploitationLots.add(
        ExploitationLot.builder()
            .id(7001L)
            .requestId(1002L)
            .forestId(2L)
            .contractorId(1L)
            .approvedVolume(110)
            .startDate(offsetDays(5).substring(0, 10))
            .deadline(offsetDays(70).substring(0, 10))
            .status("PLANNED")
            .sourceType("REQUEST_APPROVAL")
            .build());
    exploitationLots.add(
        ExploitationLot.builder()
            .id(7002L)
            .requestId(1007L)
            .forestId(1L)
            .contractorId(1L)
            .approvedVolume(70)
            .startDate(offsetDays(-20).substring(0, 10))
            .deadline(offsetDays(35).substring(0, 10))
            .status("ACTIVE")
            .sourceType("CUTTING_AUTHORIZATION")
            .build());

    alerts.add(createAlert(8001L, 1L, "Brasov", 4.2, 0.81, "NEW", -2));
    alerts.add(createAlert(8002L, 2L, "Cluj", 2.8, 0.67, "UNDER_ANALYSIS", -6));
    alerts.add(createAlert(8003L, 3L, "Timis", 1.9, 0.73, "NEW", -1));

    requestIdSequence.set(
        requests.stream().map(CuttingRequest::getId).max(Comparator.<Long>naturalOrder()).get());
    visitIdSequence.set(
        markingVisits.stream().map(MarkingVisit::getId).max(Comparator.<Long>naturalOrder()).get());
    lotIdSequence.set(
        exploitationLots.stream().map(ExploitationLot::getId).max(Comparator.<Long>naturalOrder()).get());
    alertIdSequence.set(alerts.stream().map(AlertRecord::getId).max(Comparator.<Long>naturalOrder()).get());
    userIdSequence.set(users.stream().map(DemoUser::getId).max(Comparator.<Long>naturalOrder()).get());
  }

  @SafeVarargs
  private final <T> List<T> listOf(T... items) {
    List<T> values = new ArrayList<T>();
    for (T item : items) {
      values.add(item);
    }
    return values;
  }

  private CuttingRequest createSeedRequest(
      Long id,
      Long forestId,
      Long standId,
      Long requesterId,
      double volume,
      String reason,
      RequestStatus status,
      int submittedOffset,
      int updatedOffset,
      String notes,
      boolean generated) {
    return CuttingRequest.builder()
        .id(id)
        .forestId(forestId)
        .standId(standId)
        .requesterId(requesterId)
        .requestedVolume(volume)
        .reason(reason)
        .status(status)
        .submittedAt(offsetDays(submittedOffset))
        .updatedAt(offsetDays(updatedOffset))
        .reviewerNotes(notes)
        .generated(generated)
        .build();
  }

  private AlertRecord createAlert(
      Long id,
      Long forestId,
      String county,
      double changeArea,
      double confidence,
      String status,
      int daysOffset) {
    return AlertRecord.builder()
        .id(id)
        .forestId(forestId)
        .county(county)
        .changeArea(changeArea)
        .confidence(confidence)
        .status(status)
        .createdAt(offsetDays(daysOffset))
        .build();
  }

  private String offsetDays(int daysOffset) {
    return OffsetDateTime.now().plusDays(daysOffset).withNano(0).toString();
  }

  public synchronized Optional<DemoUser> findUserByEmail(String email) {
    return users.stream()
        .filter(user -> user.getEmail().equalsIgnoreCase(email))
        .findFirst();
  }

  public synchronized Optional<DemoUser> findUserById(Long id) {
    return users.stream().filter(user -> user.getId().equals(id)).findFirst();
  }

  public synchronized List<DemoUser> users() {
    return new ArrayList<DemoUser>(users);
  }

  public synchronized DemoUser saveUser(DemoUser user) {
    Optional<DemoUser> existing =
        users.stream().filter(item -> item.getId().equals(user.getId())).findFirst();
    if (existing.isPresent()) {
      int index = users.indexOf(existing.get());
      users.set(index, user);
    } else {
      users.add(user);
    }
    return user;
  }

  public synchronized List<Forest> forests() {
    return new ArrayList<Forest>(forests);
  }

  public synchronized Optional<Forest> findForestById(Long id) {
    return forests.stream().filter(forest -> forest.getId().equals(id)).findFirst();
  }

  public synchronized List<CuttingRequest> requests() {
    return new ArrayList<CuttingRequest>(requests);
  }

  public synchronized Optional<CuttingRequest> findRequestById(Long id) {
    return requests.stream().filter(request -> request.getId().equals(id)).findFirst();
  }

  public synchronized CuttingRequest saveRequest(CuttingRequest request) {
    Optional<CuttingRequest> existing =
        requests.stream().filter(item -> item.getId().equals(request.getId())).findFirst();
    if (existing.isPresent()) {
      int index = requests.indexOf(existing.get());
      requests.set(index, request);
    } else {
      requests.add(request);
    }
    return request;
  }

  public synchronized void deleteRequest(Long id) {
    requests.removeIf(request -> request.getId().equals(id));
    markingVisits.removeIf(visit -> visit.getRequestId().equals(id));
    exploitationLots.removeIf(lot -> lot.getRequestId().equals(id));
  }

  public synchronized List<MarkingVisit> markingVisits() {
    return new ArrayList<MarkingVisit>(markingVisits);
  }

  public synchronized MarkingVisit saveMarkingVisit(MarkingVisit visit) {
    Optional<MarkingVisit> existing =
        markingVisits.stream().filter(item -> item.getId().equals(visit.getId())).findFirst();
    if (existing.isPresent()) {
      int index = markingVisits.indexOf(existing.get());
      markingVisits.set(index, visit);
    } else {
      markingVisits.add(visit);
    }
    return visit;
  }

  public synchronized List<ExploitationLot> exploitationLots() {
    return new ArrayList<ExploitationLot>(exploitationLots);
  }

  public synchronized ExploitationLot saveExploitationLot(ExploitationLot lot) {
    Optional<ExploitationLot> existing =
        exploitationLots.stream().filter(item -> item.getId().equals(lot.getId())).findFirst();
    if (existing.isPresent()) {
      int index = exploitationLots.indexOf(existing.get());
      exploitationLots.set(index, lot);
    } else {
      exploitationLots.add(lot);
    }
    return lot;
  }

  public synchronized List<AlertRecord> alerts() {
    return new ArrayList<AlertRecord>(alerts);
  }

  public long nextRequestId() {
    return requestIdSequence.incrementAndGet();
  }

  public long nextVisitId() {
    return visitIdSequence.incrementAndGet();
  }

  public long nextLotId() {
    return lotIdSequence.incrementAndGet();
  }

  public long nextAlertId() {
    return alertIdSequence.incrementAndGet();
  }

  public long nextUserId() {
    return userIdSequence.incrementAndGet();
  }
}
