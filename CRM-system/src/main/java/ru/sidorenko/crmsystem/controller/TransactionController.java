package ru.sidorenko.crmsystem.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.sidorenko.crmsystem.dto.transaction.TransactionCreateDto;
import ru.sidorenko.crmsystem.dto.transaction.TransactionResponseDto;
import ru.sidorenko.crmsystem.service.TransactionService;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {
    private final TransactionService transactionService;

    @GetMapping
    public List<TransactionResponseDto> getAll() {
        return transactionService.findAll();
    }

    @GetMapping("/{id}")
    public TransactionResponseDto getById(@PathVariable Long id) {
        return transactionService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponseDto create(@Valid @RequestBody TransactionCreateDto dto) {
        return transactionService.create(dto);
    }
}