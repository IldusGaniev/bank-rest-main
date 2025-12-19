package com.example.bankcards.bank_restmain.service;

import com.example.bankcards.bank_restmain.dto.CardSaveDTO;
import com.example.bankcards.bank_restmain.dto.CardSearchDTO;
import com.example.bankcards.bank_restmain.dto.ChangeBalanceRequest;
import com.example.bankcards.bank_restmain.entity.Card;
import com.example.bankcards.bank_restmain.entity.CardStatus;
import com.example.bankcards.bank_restmain.entity.User;
import com.example.bankcards.bank_restmain.exception.AppError;
import com.example.bankcards.bank_restmain.exception.BadRequestException;
import com.example.bankcards.bank_restmain.exception.NotFoundException;
import com.example.bankcards.bank_restmain.repository.CardRepository;
import com.example.bankcards.bank_restmain.repository.UserRepository;
import com.example.bankcards.bank_restmain.util.CardUtils;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CardService {
    private final CardRepository cardRepository;
    private final UserRepository userRepository;
    private final CardUtils cardUtils;
    private final MessageSource mes;

    public Card addCard(CardSaveDTO cardSaveDTO) {
        User user = userRepository.findUserByIdEquals(cardSaveDTO.getUser_id()).orElse(null);
        if (user == null)
            throw new NotFoundException(
                String.format(
                    mes.getMessage("bank.error.user.not_found",null, LocaleContextHolder.getLocale()), cardSaveDTO.getUser_id()
                )
            );
        Card card = new Card();
        card.setCard_number(cardUtils.getCardNumber());
        card.setBalance(Math.round(cardSaveDTO.getBalance()*100.0f)/100.0f);
        card.setUser(user);
        card.setStatus(cardSaveDTO.getStatus());
        card.setExpired_date(cardUtils.getExpiredDate());
        return cardRepository.save(card);
    }

    public List<Card> getAllCards() {
        List<Card> list = cardRepository.getAllCards().orElse(null);
        return list;
    }

    public Card getCardById(Long id) {
        Card card = cardRepository.findById(id).orElse(null);
        if (card == null)
            throw new NotFoundException(
                    String.format(
                            mes.getMessage("bank.error.card.not_found",null, LocaleContextHolder.getLocale()), id
                    )
            );
        return card;
    }

    public void deleteCardById(Long id) {
        cardRepository.deleteById(id);
    }

    public Card saveCard(Card card) {
        return cardRepository.save(card);
    }

    public void blockCard(Long card_id) {
        Card card = getCardById(card_id);
        card.setStatus(CardStatus.BLOCKED.ordinal());
        cardRepository.save(card);
    }
    public void unblockCard(Long card_id) {
        Card card = getCardById(card_id);
        card.setStatus(CardStatus.ACTIVE.ordinal());
        cardRepository.save(card);
    }

    public Page<Card> getCardsByUserId(Long user_id, Pageable pageable) {
        return cardRepository.findAllByUserId(user_id, pageable);
    }

    @Transactional
    public ResponseEntity<?> transfer(ChangeBalanceRequest transferRequest, User user) {
        Card cardFrom = getCardById(transferRequest.getCard_id_from());
        Card cardTo = getCardById(transferRequest.getCard_id_to());

        if (!user.getId().equals(cardFrom.getUser().getId()))
            throw new NotFoundException(String.format(mes.getMessage("bank.error.card.not_found_in_user",null, LocaleContextHolder.getLocale()), transferRequest.getCard_id_from(), user.getUsername()));
        if (!user.getId().equals(cardTo.getUser().getId()))
            throw new NotFoundException(String.format(mes.getMessage("bank.error.card.not_found_in_user",null, LocaleContextHolder.getLocale()), transferRequest.getCard_id_to(), user.getUsername()));
        if (cardFrom.getStatus() != CardStatus.ACTIVE.ordinal())
            throw new BadRequestException(String.format(mes.getMessage("bank.error.card.status.blocked_or_expired",null, LocaleContextHolder.getLocale()), cardFrom.getId()));
        if (cardTo.getStatus() != CardStatus.ACTIVE.ordinal())
            throw new BadRequestException(String.format(mes.getMessage("bank.error.card.status.blocked_or_expired",null, LocaleContextHolder.getLocale()), cardTo.getId()));

        if(Float.compare(cardFrom.getBalance(), transferRequest.getTransfer_amount()) < 0){
            throw new BadRequestException(String.format(mes.getMessage("bank.error.card.balance.not_enough",null, LocaleContextHolder.getLocale()), cardFrom.getId()));
        } else {
            cardFrom.setBalance(cardFrom.getBalance() - transferRequest.getTransfer_amount());
            cardTo.setBalance(cardTo.getBalance() + transferRequest.getTransfer_amount());
            cardRepository.save(cardFrom);
            cardRepository.save(cardTo);
            return ResponseEntity.ok().build();
        }
    }

    public Page<Card> findByParams(CardSearchDTO cardSearchDTO, User user, Pageable pageable)
    {
        return cardRepository.findByParams(
                cardSearchDTO.getCardNumber(),
                cardSearchDTO.getStatus(),
                cardSearchDTO.getBalanceFrom(),
                cardSearchDTO.getBalanceTo(),
                cardSearchDTO.getExpired_after_date(),
                user.getId(),
                pageable);
    }
}
