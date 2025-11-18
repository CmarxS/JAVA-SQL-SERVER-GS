package br.com.fiap.Goals.service;

import br.com.fiap.Goals.dto.goal.GoalRequestDTO;
import br.com.fiap.Goals.dto.goal.GoalResponseDTO;
import br.com.fiap.Goals.model.Goal;
import br.com.fiap.Goals.model.User;
import br.com.fiap.Goals.repository.GoalRepository;
import br.com.fiap.Goals.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GoalService {

    private final GoalRepository goalRepository;
    private final UserRepository userRepository;

    @Transactional
    public GoalResponseDTO create(GoalRequestDTO dto) {
        User user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado"));

        Goal goal = Goal.builder()
                .user(user)
                .title(dto.getTitle())
                .type(dto.getType())
                .targetValue(dto.getTargetValue())
                .targetDays(dto.getTargetDays())
                .completedDays(0)
                .dailyTargetQty(dto.getDailyTargetQty())
                .unit(dto.getUnit())
                .startDate(dto.getStartDate())
                .endDate(dto.getEndDate())
                .status(dto.getStatus() != null ? dto.getStatus() : "ativo")
                .build();

        goal = goalRepository.save(goal);
        return toResponseDTO(goal);
    }

    @Transactional(readOnly = true)
    public GoalResponseDTO findById(Long id) {
        Goal goal = goalRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Meta não encontrada"));
        return toResponseDTO(goal);
    }

    @Transactional(readOnly = true)
    public Page<GoalResponseDTO> findAll(Pageable pageable) {
        return goalRepository.findAll(pageable)
                .map(this::toResponseDTO);
    }

    @Transactional(readOnly = true)
    public Page<GoalResponseDTO> findByUserId(Long userId, Pageable pageable) {
        return goalRepository.findByUserId(userId, pageable)
                .map(this::toResponseDTO);
    }

    @Transactional
    public GoalResponseDTO update(Long id, GoalRequestDTO dto) {
        Goal goal = goalRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Meta não encontrada"));

        goal.setTitle(dto.getTitle());
        goal.setType(dto.getType());
        goal.setTargetValue(dto.getTargetValue());
        goal.setTargetDays(dto.getTargetDays());
        goal.setDailyTargetQty(dto.getDailyTargetQty());
        goal.setUnit(dto.getUnit());
        goal.setStartDate(dto.getStartDate());
        goal.setEndDate(dto.getEndDate());
        goal.setStatus(dto.getStatus());

        goal = goalRepository.save(goal);
        return toResponseDTO(goal);
    }

    @Transactional
    public void delete(Long id) {
        if (!goalRepository.existsById(id)) {
            throw new IllegalArgumentException("Meta não encontrada");
        }
        goalRepository.deleteById(id);
    }

    private GoalResponseDTO toResponseDTO(Goal goal) {
        return GoalResponseDTO.builder()
                .id(goal.getId())
                .userId(goal.getUser() != null ? goal.getUser().getId() : null)
                .userName(goal.getUser() != null ? goal.getUser().getName() : null)
                .title(goal.getTitle())
                .type(goal.getType())
                .targetValue(goal.getTargetValue())
                .targetDays(goal.getTargetDays())
                .completedDays(goal.getCompletedDays())
                .dailyTargetQty(goal.getDailyTargetQty())
                .unit(goal.getUnit())
                .startDate(goal.getStartDate())
                .endDate(goal.getEndDate())
                .status(goal.getStatus())
                .createdAt(goal.getCreatedAt())
                .completedAt(goal.getCompletedAt())
                .build();
    }
}
