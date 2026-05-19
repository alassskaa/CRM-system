package ru.sidorenko.crmsystem.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.sidorenko.crmsystem.dto.transaction.TransactionCreateDto;
import ru.sidorenko.crmsystem.dto.transaction.TransactionResponseDto;
import ru.sidorenko.crmsystem.entity.Seller;
import ru.sidorenko.crmsystem.entity.Transaction;
import ru.sidorenko.crmsystem.exceptions.SellerNotFoundException;
import ru.sidorenko.crmsystem.exceptions.TransactionNotFoundException;
import ru.sidorenko.crmsystem.mapper.TransactionMapper;
import ru.sidorenko.crmsystem.repository.SellerRepository;
import ru.sidorenko.crmsystem.repository.TransactionRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionService {
    private final TransactionRepository transactionRepository;
    private final TransactionMapper transactionMapper;
    private final SellerRepository sellerRepository;

    @Transactional(readOnly = true)
    public List<TransactionResponseDto> findAll() {
        return transactionRepository.findAll()
                .stream()
                .map(transactionMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public TransactionResponseDto findById(Long id) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new TransactionNotFoundException(id));

        return transactionMapper.toDto(transaction);
    }

    @Transactional
    public TransactionResponseDto create(TransactionCreateDto dto) {
        Seller seller = sellerRepository.findByIdAndIsActiveTrue(dto.sellerId())
                .orElseThrow(() -> new SellerNotFoundException(dto.sellerId()));

        Transaction transaction = new Transaction();
        transaction.setSeller(seller);
        transaction.setAmount(dto.amount());
        transaction.setPaymentType(dto.paymentType());

        Transaction saved = transactionRepository.save(transaction);
        return transactionMapper.toDto(saved);
    }

    @Transactional(readOnly = true)
    public List<TransactionResponseDto> findBySellerId (Long id) {
        if (!sellerRepository.existsByIdAndIsActiveTrue(id)) {
            throw new SellerNotFoundException(id);
        }

        return transactionRepository.findBySellerId(id)
                .stream()
                .map(transactionMapper :: toDto)
                .toList();
    }
}