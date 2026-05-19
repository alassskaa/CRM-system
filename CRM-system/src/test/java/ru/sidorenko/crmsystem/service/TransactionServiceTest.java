package ru.sidorenko.crmsystem.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.sidorenko.crmsystem.dto.seller.SellerShortDto;
import ru.sidorenko.crmsystem.dto.transaction.TransactionCreateDto;
import ru.sidorenko.crmsystem.dto.transaction.TransactionResponseDto;
import ru.sidorenko.crmsystem.entity.PaymentType;
import ru.sidorenko.crmsystem.entity.Seller;
import ru.sidorenko.crmsystem.entity.Transaction;
import ru.sidorenko.crmsystem.exceptions.SellerNotFoundException;
import ru.sidorenko.crmsystem.exceptions.TransactionNotFoundException;
import ru.sidorenko.crmsystem.mapper.TransactionMapper;
import ru.sidorenko.crmsystem.repository.SellerRepository;
import ru.sidorenko.crmsystem.repository.TransactionRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private SellerRepository sellerRepository;

    @Mock
    private TransactionMapper transactionMapper;

    @InjectMocks
    private TransactionService transactionService;

    private Seller seller;
    private Transaction transaction;
    private TransactionResponseDto responseDto;
    private TransactionCreateDto createDto;

    @BeforeEach
    void setUp() {
        seller = new Seller();
        seller.setId(1L);
        seller.setName("Иван");
        seller.setContactInfo("ivan@example.com");
        seller.setRegistrationDate(LocalDateTime.now());
        seller.setIsActive(true);

        transaction = new Transaction();
        transaction.setId(10L);
        transaction.setSeller(seller);
        transaction.setAmount(new BigDecimal("1500.00"));
        transaction.setPaymentType(PaymentType.CARD);
        transaction.setTransactionDate(LocalDateTime.now());

        responseDto = new TransactionResponseDto(
                10L,
                new SellerShortDto(1L, "Иван"),
                new BigDecimal("1500.00"),
                PaymentType.CARD,
                transaction.getTransactionDate()
        );

        createDto = new TransactionCreateDto(
                1L,
                new BigDecimal("1500.00"),
                PaymentType.CARD
        );
    }

    @Test
    void findAllTest() {
        when(transactionRepository.findAll()).thenReturn(List.of(transaction));
        when(transactionMapper.toDto(transaction)).thenReturn(responseDto);

        List<TransactionResponseDto> result = transactionService.findAll();

        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isEqualTo(responseDto);
    }

    @Test
    void findByIdTest() {
        when(transactionRepository.findById(10L)).thenReturn(Optional.of(transaction));
        when(transactionMapper.toDto(transaction)).thenReturn(responseDto);

        TransactionResponseDto result = transactionService.findById(10L);

        assertThat(result).isEqualTo(responseDto);
    }

    @Test
    void findByIdNotFoundExceptionTest() {
        when(transactionRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> transactionService.findById(999L))
                .isInstanceOf(TransactionNotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    void findBySellerIdTest() {
        when(sellerRepository.existsByIdAndIsActiveTrue(1L)).thenReturn(true);
        when(transactionRepository.findBySellerId(1L)).thenReturn(List.of(transaction));
        when(transactionMapper.toDto(transaction)).thenReturn(responseDto);

        List<TransactionResponseDto> result = transactionService.findBySellerId(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isEqualTo(responseDto);
    }

    @Test
    void findBySellerIdSellerNotFoundExceptionTest() {
        when(sellerRepository.existsByIdAndIsActiveTrue(999L)).thenReturn(false);

        assertThatThrownBy(() -> transactionService.findBySellerId(999L))
                .isInstanceOf(SellerNotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    void createTest() {
        when(sellerRepository.findByIdAndIsActiveTrue(1L)).thenReturn(Optional.of(seller));
        when(transactionRepository.save(any(Transaction.class))).thenReturn(transaction);
        when(transactionMapper.toDto(transaction)).thenReturn(responseDto);

        TransactionResponseDto result = transactionService.create(createDto);

        assertThat(result).isEqualTo(responseDto);

        ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);
        verify(transactionRepository).save(captor.capture());
        Transaction toSave = captor.getValue();
        assertThat(toSave.getSeller()).isEqualTo(seller);
        assertThat(toSave.getAmount()).isEqualTo(new BigDecimal("1500.00"));
        assertThat(toSave.getPaymentType()).isEqualTo(PaymentType.CARD);
    }

    @Test
    void createSellerNotFoundExceptionTest() {
        when(sellerRepository.findByIdAndIsActiveTrue(999L)).thenReturn(Optional.empty());

        TransactionCreateDto badDto = new TransactionCreateDto(
                999L,
                new BigDecimal("100.00"),
                PaymentType.CASH
        );

        assertThatThrownBy(() -> transactionService.create(badDto))
                .isInstanceOf(SellerNotFoundException.class)
                .hasMessageContaining("999");
    }
}