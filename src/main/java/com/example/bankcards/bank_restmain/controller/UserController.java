package com.example.bankcards.bank_restmain.controller;

import com.example.bankcards.bank_restmain.dto.CardSearchDTO;
import com.example.bankcards.bank_restmain.dto.ChangeBalanceRequest;
import com.example.bankcards.bank_restmain.entity.Card;
import com.example.bankcards.bank_restmain.entity.User;
import com.example.bankcards.bank_restmain.exception.NotFoundException;
import com.example.bankcards.bank_restmain.service.CardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;


@RestController
@RequiredArgsConstructor
@RequestMapping("/user")
@Tag(
        name = "Пользователь",
        description = "Все методы для работы с картой для пользователя"
)
@PreAuthorize("hasRole('USER')")
@SecurityRequirement(name = "bearerAuth")
public class UserController {
    private final CardService cardService;
    private final MessageSource mes;

    @GetMapping("/cards")
    @Operation(summary = "Получить список всех карт пользователя постранично")
    public Page<Card> getCards(@Parameter(description = "page - номер страницы") @RequestParam(defaultValue = "0") int page,
                               @Parameter(description = "size - количество карт на странице") @RequestParam(defaultValue = "10") int size,
                               @Parameter(hidden = true) @AuthenticationPrincipal User user) {
        Pageable pageable = PageRequest.of(page, size);
        return cardService.getCardsByUserId(user.getId(), pageable);
    }

    @GetMapping("/balance/card/{id}")
    @Operation(summary = "Получить данные конкретной карт пользователя")
    public ResponseEntity<?> getCards( @Parameter(hidden = true) @AuthenticationPrincipal User user,
                                      @Parameter(description = "id - карты для получения баланса")
                                        @PathVariable("id") Long id) {

        Card card = cardService.getCardById(id);
        if (!user.getId().equals(card.getUser().getId())) {
            throw new NotFoundException(String.format(mes.getMessage("bank.error.card.not_found_in_user",null, LocaleContextHolder.getLocale()), id, user.getUsername()));
        }
        return ResponseEntity.ok(card.getBalance());
    }

    @PostMapping("/transfer")
    @Operation(summary = "Перевод средств с одной карты на другую карту")
    public ResponseEntity<?> transfer(@Parameter(hidden = true) @AuthenticationPrincipal User user,
                                      @RequestBody ChangeBalanceRequest transferRequest) {

        return cardService.transfer(transferRequest, user);
    }

    @PostMapping("/block/card/{id}")
    @Operation(summary = "Блокировка карты")
    public ResponseEntity<?> blockCard(@Parameter(hidden = true) @AuthenticationPrincipal User user,
                                       @Parameter(description = "id - карты для блокировки")
                                       @PathVariable("id") Long id) {
        Card card = cardService.getCardById(id);
        if (!user.getId().equals(card.getUser().getId())) {
            throw new NotFoundException(String.format(mes.getMessage("bank.error.card.not_found_in_user",null, LocaleContextHolder.getLocale()), id, user.getUsername()));
        }
        cardService.blockCard(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/search/card")
    @Operation(summary = "Поиск карт")
    public Page<Card> blockCard(@Parameter(description = "page - номер страницы") @RequestParam(defaultValue = "0") int page,
                                       @Parameter(description = "size - количество карт на странице") @RequestParam(defaultValue = "10") int size,
                                       @Parameter(hidden = true) @AuthenticationPrincipal User user,
                                       @RequestBody CardSearchDTO cardSearchDTO) {

        Pageable pageable = PageRequest.of(page, size);
        return cardService.findByParams(cardSearchDTO, user, pageable);
    }

}
