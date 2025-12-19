package com.example.bankcards.bank_restmain.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ChangeBalanceRequest {
    Long card_id_from;
    Long card_id_to;
    Float transfer_amount;
}
