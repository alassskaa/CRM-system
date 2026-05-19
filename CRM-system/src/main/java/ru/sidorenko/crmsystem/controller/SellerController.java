package ru.sidorenko.crmsystem.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.sidorenko.crmsystem.dto.seller.SellerCreateDto;
import ru.sidorenko.crmsystem.dto.seller.SellerResponseDto;
import ru.sidorenko.crmsystem.dto.seller.SellerUpdateDto;
import ru.sidorenko.crmsystem.dto.transaction.TransactionResponseDto;
import ru.sidorenko.crmsystem.service.SellerService;
import ru.sidorenko.crmsystem.service.TransactionService;

import java.util.List;

@RestController
@RequestMapping("/api/sellers")
@RequiredArgsConstructor
public class SellerController {

    private final SellerService sellerService;
    private final TransactionService transactionService;

    @GetMapping
    public List<SellerResponseDto> getAll() {
        return sellerService.findAll();
    }

    @GetMapping("/{id}")
    public SellerResponseDto getById(@PathVariable Long id) {
        return sellerService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SellerResponseDto create(@Valid @RequestBody SellerCreateDto dto) {
        return sellerService.create(dto);
    }

    @PutMapping("/{id}")
    public SellerResponseDto update(@PathVariable Long id,
                                    @Valid @RequestBody SellerUpdateDto dto) {
        return sellerService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        sellerService.delete(id);
    }

    @GetMapping("/{id}/transactions")
    public List<TransactionResponseDto> getSellerTransactions(@PathVariable Long id) {
        return transactionService.findBySellerId(id);
    }
}