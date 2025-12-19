package com.example.bankcards.bank_restmain.repository;

import com.example.bankcards.bank_restmain.entity.Card;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface CardRepository extends CrudRepository<Card, Long> {
    Optional<Card> findByUserId(Long userId);
    @Query("SELECT e FROM Card e")
    Optional<List<Card>> getAllCards();

    Page<Card> findAllByUserId(Long userId, Pageable pageable);

    @Query("SELECT e FROM Card e where " +
            "(:card_number is null or :card_number='' or lower(e.card_number) like lower(concat('%', :card_number,'%'))) and" +
            "(:status is null or e.status=:status) and " +
            "(" +
            "(:balanceFrom is null or e.balance>=:balanceFrom) and " +
            "(:balanceTo is null or e.balance<=:balanceTo)" +
            ") and " +
            "(cast(:expired_after_date as timestamp) is null or e.expired_date>=:expired_after_date) and " +
            "(e.user.id=:user_id)"
    )
    Page<Card> findByParams(
            @Param("card_number") String cardNumber,
            @Param("status") String status,
            @Param("balanceFrom") Float balanceFrom,
            @Param("balanceTo") Float balanceTo,
            @Param("expired_after_date") Date expired_after_date,
            @Param("user_id") Long userId,
            Pageable pageable);
}
