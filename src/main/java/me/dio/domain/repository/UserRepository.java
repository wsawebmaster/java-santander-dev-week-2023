package me.dio.domain.repository;

import jakarta.persistence.LockModeType;
import me.dio.domain.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Reserva o usuário até o fim da transação: outra alteração ou exclusão dele espera a vez
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from tb_user u where u.id = :id")
    Optional<User> findByIdForChange(Long id);

    boolean existsByAccountNumber(String accountNumber);

    boolean existsByCardNumber(String cardNumber);

    boolean existsByAccountNumberAndIdNot(String accountNumber, Long id);

    boolean existsByCardNumberAndIdNot(String cardNumber, Long id);
}
