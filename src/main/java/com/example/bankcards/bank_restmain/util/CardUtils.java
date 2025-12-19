package com.example.bankcards.bank_restmain.util;

import org.springframework.stereotype.Component;

import java.util.Calendar;
import java.util.Date;
import java.util.Random;

@Component
public class CardUtils {

    public String getCardNumber() {
        StringBuilder randomNumber = new StringBuilder();
        String random4;
        for (int i = 0; i <4; i++) {
            random4 = generateRandomNumber();
            randomNumber.append(random4 + " ");
        }
        return randomNumber.toString().trim();
    }

    private String generateRandomNumber(){
        Random randomNum = new Random();
        StringBuilder randomNumber = new StringBuilder();
        int randomInRange;
        for (int i = 0; i <4; i++) {
            randomInRange = randomNum.nextInt(10);
            randomNumber.append(randomInRange);
        }

        return randomNumber.toString();
    }

    public String maskCardNumber(String cardNumber) {
        return "**** **** **** " + cardNumber.substring(15, 19);
    }

    public Date getExpiredDate(){
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.YEAR, 2);
        return calendar.getTime();
    }
}
