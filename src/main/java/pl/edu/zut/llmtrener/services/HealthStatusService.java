package pl.edu.zut.llmtrener.services;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.edu.zut.llmtrener.dtos.healthstatus.HealthStatusCreateRequest;
import pl.edu.zut.llmtrener.dtos.healthstatus.HealthStatusResponse;
import pl.edu.zut.llmtrener.dtos.healthstatus.HealthStatusUpdateRequest;
import pl.edu.zut.llmtrener.dtos.healthstatus.MyHealthStatusCreateRequest;
import pl.edu.zut.llmtrener.entities.HealthStatus;
import pl.edu.zut.llmtrener.entities.User;
import pl.edu.zut.llmtrener.exceptions.HealthStatusAlreadyExistsException;
import pl.edu.zut.llmtrener.exceptions.HealthStatusNotFoundException;
import pl.edu.zut.llmtrener.exceptions.UserNotFoundException;
import pl.edu.zut.llmtrener.repositories.HealthStatusRepository;
import pl.edu.zut.llmtrener.repositories.UserRepository;

import java.util.List;

@Service
public class HealthStatusService {

    private final HealthStatusRepository repository;
    private final UserRepository userRepository;

    public HealthStatusService(HealthStatusRepository repository, UserRepository userRepository) {
        this.repository = repository;
        this.userRepository = userRepository;
    }

    public List<HealthStatusResponse> getAllHealthStatuses() {
        return repository.findAll().stream()
                .map(HealthStatusResponse::fromEntity)
                .toList();
    }

    public HealthStatusResponse getHealthStatusById(Long id) {
        return repository.findById(id)
                .map(HealthStatusResponse::fromEntity)
                .orElseThrow(() -> new HealthStatusNotFoundException(id));
    }

    public List<HealthStatusResponse> getHealthStatusesByUserId(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new UserNotFoundException(userId);
        }
        return repository.findByUserId(userId).stream()
                .map(HealthStatusResponse::fromEntity)
                .toList();
    }

    public List<HealthStatusResponse> getMyHealthStatuses() {
        return getHealthStatusesByUserId(getLoggedInUserId());
    }

    @Transactional
    public HealthStatusResponse createMyHealthStatus(MyHealthStatusCreateRequest request) {
        HealthStatusCreateRequest createRequest = new HealthStatusCreateRequest(
                getLoggedInUserId(),
                request.date(),
                request.wellbeing(),
                request.sleepQuality(),
                request.physicalExhaustion()
        );
        return createHealthStatus(createRequest);
    }

    @Transactional
    public HealthStatusResponse updateMyHealthStatus(Long id, HealthStatusUpdateRequest request) {
        checkIfHealthStatusBelongsToUser(id);
        return updateHealthStatus(id, request);
    }

    @Transactional
    public void deleteMyHealthStatus(Long id) {
        checkIfHealthStatusBelongsToUser(id);
        deleteHealthStatus(id);
    }

    @Transactional
    public HealthStatusResponse createHealthStatus(HealthStatusCreateRequest request) {
        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new UserNotFoundException(request.userId()));

        if (repository.existsByUserIdAndDate(request.userId(), request.date())) {
            throw new HealthStatusAlreadyExistsException(request.date());
        }

        HealthStatus healthStatus = new HealthStatus();
        healthStatus.setUser(user);
        healthStatus.setDate(request.date());
        healthStatus.setWellbeing(request.wellbeing());
        healthStatus.setSleepQuality(request.sleepQuality());
        healthStatus.setPhysicalExhaustion(request.physicalExhaustion());

        return HealthStatusResponse.fromEntity(repository.save(healthStatus));
    }

    @Transactional
    public HealthStatusResponse updateHealthStatus(Long id, HealthStatusUpdateRequest request) {
        HealthStatus healthStatus = repository.findById(id)
                .orElseThrow(() -> new HealthStatusNotFoundException(id));

        Long userId = healthStatus.getUser().getId();
        if (!healthStatus.getDate().equals(request.date())
                && repository.existsByUserIdAndDate(userId, request.date())) {
            throw new HealthStatusAlreadyExistsException(request.date());
        }

        healthStatus.setDate(request.date());
        healthStatus.setWellbeing(request.wellbeing());
        healthStatus.setSleepQuality(request.sleepQuality());
        healthStatus.setPhysicalExhaustion(request.physicalExhaustion());
        return HealthStatusResponse.fromEntity(repository.save(healthStatus));
    }

    @Transactional
    public void deleteHealthStatus(Long id) {
        if (!repository.existsById(id)) {
            throw new HealthStatusNotFoundException(id);
        }
        repository.deleteById(id);
    }

    private void checkIfHealthStatusBelongsToUser(Long id) {
        if (!repository.existsByIdAndUserId(id, getLoggedInUserId())) {
            throw new HealthStatusNotFoundException(id);
        }
    }

    private Long getLoggedInUserId() {
        SecurityContext context = SecurityContextHolder.getContext();
        Authentication authentication = context.getAuthentication();
        return (Long) authentication.getPrincipal();
    }
}
