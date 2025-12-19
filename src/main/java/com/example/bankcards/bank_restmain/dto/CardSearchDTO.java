package com.example.bankcards.bank_restmain.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.data.domain.Pageable;

import java.util.Date;

@Data
@AllArgsConstructor
public class CardSearchDTO {
    String cardNumber;
    String status;
    Float balanceFrom;
    Float balanceTo;
    Date expired_after_date;
}
