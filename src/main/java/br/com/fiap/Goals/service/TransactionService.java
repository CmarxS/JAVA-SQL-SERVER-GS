package br.com.fiap.Goals.service;

import br.com.fiap.Goals.dto.transaction.TransactionRequestDTO;
import br.com.fiap.Goals.dto.transaction.TransactionResponseDTO;
import br.com.fiap.Goals.model.Category;
import br.com.fiap.Goals.model.Goal;
import br.com.fiap.Goals.model.TransactionEntity;
import br.com.fiap.Goals.model.User;
import br.com.fiap.Goals.repository.CategoryRepository;
import br.com.fiap.Goals.repository.GoalRepository;
import br.com.fiap.Goals.repository.TransactionRepository;
import br.com.fiap.Goals.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final GoalRepository goalRepository;

    @Transactional
    public TransactionResponseDTO create(TransactionRequestDTO dto) {
        User user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado"));

        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Categoria não encontrada"));

        Goal goal = null;
        if (dto.getGoalId() != null) {
            goal = goalRepository.findById(dto.getGoalId())
                    .orElseThrow(() -> new IllegalArgumentException("Meta não encontrada"));
        }

        TransactionEntity transaction = TransactionEntity.builder()
                .user(user)
                .category(category)
                .goal(goal)
                .type(dto.getType())
                .value(dto.getValue())
                .description(dto.getDescription())
                .merchant(dto.getMerchant())
                .transactionDate(dto.getTransactionDate() != null ? dto.getTransactionDate().atStartOfDay() : LocalDateTime.now())
                .build();

        transaction = transactionRepository.save(transaction);
        return toResponseDTO(transaction);
    }

    @Transactional(readOnly = true)
    public TransactionResponseDTO findById(Long id) {
        TransactionEntity transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Transação não encontrada"));
        return toResponseDTO(transaction);
    }

    @Transactional(readOnly = true)
    public Page<TransactionResponseDTO> findAll(Pageable pageable) {
        return transactionRepository.findAll(pageable)
                .map(this::toResponseDTO);
    }

    @Transactional(readOnly = true)
    public Page<TransactionResponseDTO> findByUserId(Long userId, Pageable pageable) {
        return transactionRepository.findByUserId(userId, pageable)
                .map(this::toResponseDTO);
    }

    @Transactional
    public TransactionResponseDTO update(Long id, TransactionRequestDTO dto) {
        TransactionEntity transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Transação não encontrada"));

        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Categoria não encontrada"));

        Goal goal = null;
        if (dto.getGoalId() != null) {
            goal = goalRepository.findById(dto.getGoalId())
                    .orElseThrow(() -> new IllegalArgumentException("Meta não encontrada"));
        }

        transaction.setCategory(category);
        transaction.setGoal(goal);
        transaction.setType(dto.getType());
        transaction.setValue(dto.getValue());
        transaction.setDescription(dto.getDescription());
        transaction.setMerchant(dto.getMerchant());
        
        if (dto.getTransactionDate() != null) {
            transaction.setTransactionDate(dto.getTransactionDate().atStartOfDay());
        }

        transaction = transactionRepository.save(transaction);
        return toResponseDTO(transaction);
    }

    @Transactional
    public void delete(Long id) {
        if (!transactionRepository.existsById(id)) {
            throw new IllegalArgumentException("Transação não encontrada");
        }
        transactionRepository.deleteById(id);
    }

    private TransactionResponseDTO toResponseDTO(TransactionEntity transaction) {
        return TransactionResponseDTO.builder()
                .id(transaction.getId())
                .userId(transaction.getUser() != null ? transaction.getUser().getId() : null)
                .userName(transaction.getUser() != null ? transaction.getUser().getName() : null)
                .categoryId(transaction.getCategory() != null ? transaction.getCategory().getId() : null)
                .categoryName(transaction.getCategory() != null ? transaction.getCategory().getName() : null)
                .goalId(transaction.getGoal() != null ? transaction.getGoal().getId() : null)
                .goalTitle(transaction.getGoal() != null ? transaction.getGoal().getTitle() : null)
                .type(transaction.getType())
                .value(transaction.getValue())
                .description(transaction.getDescription())
                .merchant(transaction.getMerchant())
                .transactionDate(transaction.getTransactionDate())
                .createdAt(transaction.getCreatedAt())
                .build();
    }
}
