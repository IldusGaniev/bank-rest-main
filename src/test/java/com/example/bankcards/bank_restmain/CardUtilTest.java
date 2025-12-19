package com.example.bankcards.bank_restmain;


import com.example.bankcards.bank_restmain.util.CardUtils;
import org.junit.jupiter.api.Test;

public class CardUtilTest {
    @Test
    void numberGenerator() {
        CardUtils cardUtils = new CardUtils();

        System.out.println(cardUtils.getCardNumber());
        System.out.println(cardUtils.maskCardNumber(cardUtils.getCardNumber()));

    }
}
