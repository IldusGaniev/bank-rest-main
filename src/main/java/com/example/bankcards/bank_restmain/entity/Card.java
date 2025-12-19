package com.example.bankcards.bank_restmain.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.Data;

import java.util.Collection;
import java.util.Date;

@Entity
@Data
@Table(name = "cards")
@Schema(description = "Модель банковской карты")
public class Card {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    @Schema(description = "Уникальный идентификатор карты", example = "12")
    private Long id;

    @Column(name = "card_number")
    @Schema(description = "Номер карты", example = "1234 5678 9012 3456")
    private String card_number;

    @Column(name = "status")
    @Schema(description = "Статус карты", example = "1")
    private Integer status;

    @Column(name = "balance")
    @Schema(description = "Баланс карты", example = "1000.16")
    private Float balance;

    @Column(name = "expired_date")
    @Schema(description = "Срок действия банковской карты", example = "2027.12.05")
    private Date expired_date;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", referencedColumnName = "id", nullable=false)
    @Schema(description = "Владелиц карты")
    private User user;

    public String getCardCardHolder() {
        return user.getSurname().toUpperCase() + " " + user.getUsername().toUpperCase();
    }
}
