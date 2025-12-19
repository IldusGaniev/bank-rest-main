package com.example.bankcards.bank_restmain.controller;

import com.example.bankcards.bank_restmain.dto.CardSaveDTO;
import com.example.bankcards.bank_restmain.entity.Card;
import com.example.bankcards.bank_restmain.entity.CardStatus;
import com.example.bankcards.bank_restmain.entity.User;
import com.example.bankcards.bank_restmain.service.CardService;
import com.example.bankcards.bank_restmain.service.UserService;
import com.example.bankcards.bank_restmain.util.CardUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin")
@Tag(
        name = "Администратор",
        description = "Все методы для работы администратора"
)
@PreAuthorize("hasRole('ADMIN')")
@SecurityRequirement(name = "bearerAuth")
public class AdminController {
    private final UserService userService;
    private final CardService cardService;
    private final CardUtils cardUtils;
    private final MessageSource mes;

    @GetMapping("/users")
    @Operation(summary = "Получить список всех пользователей")
    public List<User> getUsers() {
        return userService.getAllUsers();
    }
    @GetMapping("/user/{id}")
    public User getUser(@PathVariable("id") Long id) {
        return userService.getUserById(id);
    }

    @PostMapping("/card")
    @Operation(summary = "Создание карты для пользователя")
    public ResponseEntity<?> addCard(@RequestBody CardSaveDTO cardSaveDTO) {
        cardService.addCard(cardSaveDTO);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/cards")
    @Operation(summary = "Получить все карты")
    public ResponseEntity<List<Card>> getCards() {
        List<Card> list = cardService.getAllCards();
        list.forEach(card -> card.setCard_number(cardUtils.maskCardNumber(card.getCard_number())));
        return ResponseEntity.ok(list);
    }

    @GetMapping("/card/{id}")
    @Operation(summary = "Получить данные по карте с id")
    public ResponseEntity<Card> getCard( @Parameter(description = "id - карты для получения данных") @PathVariable("id") Long id) {
        Card card = cardService.getCardById(id);
        card.setCard_number(cardUtils.maskCardNumber(card.getCard_number()));
        return ResponseEntity.ok(card);
    }

    @DeleteMapping("/card/{id}")
    @Operation(summary = "Удалить карту с id")
    public ResponseEntity<?> deleteCard( @Parameter(description = "id - карты для удаления") @PathVariable("id") Long id) {
        cardService.deleteCardById(id);
        return ResponseEntity.ok().build();
    }
    @PatchMapping("/block/card/{id}")
    @Operation(summary = "Заблокировать карту с id")
    public ResponseEntity<?> blockCard( @Parameter(description = "id - карты для блокировки") @PathVariable("id") Long id) {
        cardService.blockCard(id);
        return ResponseEntity.ok().build();
    }
    @PatchMapping("/unblock/card/{id}")
    @Operation(summary = "Разблокировать карту с id")
    public ResponseEntity<?> unblockCard( @Parameter(description = "id - карты для разблокировки") @PathVariable("id") Long id) {
        cardService.unblockCard(id);
        return ResponseEntity.ok().build();
    }
    @GetMapping("/status/card/{id}")
    @Operation(summary = "Получить данные карты с id")
    public ResponseEntity<String> getCardStatus(@Parameter(description = "id - карты для получения статуса") @PathVariable("id") Long id) {
        Card card = cardService.getCardById(id);
        return new ResponseEntity<>(CardStatus.values()[card.getStatus()].name(), HttpStatus.OK);
    }
}
