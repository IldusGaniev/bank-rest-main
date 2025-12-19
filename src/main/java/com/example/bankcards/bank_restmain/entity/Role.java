package com.example.bankcards.bank_restmain.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "roles")
@Schema(description = "Роли пользователя пользователя")
public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    @JsonIgnore
    @Schema(description = "Уникальный идентификатор пользователя", example = "1")
    private Integer id;

    @Column(name = "name")
    @Schema(description = "Название роли", example = "USER/ADMIN")
    private String name;
}
