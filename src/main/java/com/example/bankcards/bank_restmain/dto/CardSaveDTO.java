package com.example.bankcards.bank_restmain.dto;

import com.example.bankcards.bank_restmain.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CardSaveDTO {
    private String card_number;
    private Integer status;
    private Float balance;
    private Long user_id;
}
