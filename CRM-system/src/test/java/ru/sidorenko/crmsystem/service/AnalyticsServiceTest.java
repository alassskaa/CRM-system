package ru.sidorenko.crmsystem.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.sidorenko.crmsystem.dto.seller.SellerResponseDto;
import ru.sidorenko.crmsystem.entity.Seller;
import ru.sidorenko.crmsystem.mapper.SellerMapper;
import ru.sidorenko.crmsystem.repository.TransactionRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AnalyticsServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private SellerMapper sellerMapper;

    @InjectMocks
    private AnalyticsService analyticsService;

    private Seller seller;
    private SellerResponseDto responseDto;
    private LocalDateTime from;
    private LocalDateTime to;

    @BeforeEach
    void setUp() {
        seller = new Seller();
        seller.setId(1L);
        seller.setName("Иван");
        seller.setContactInfo("ivan@example.com");
        seller.setRegistrationDate(LocalDateTime.now());
        seller.setIsActive(true);

        responseDto = new SellerResponseDto(
                1L, "Иван", "ivan@example.com", seller.getRegistrationDate()
        );

        from = LocalDateTime.of(2026, 1, 1, 0, 0);
        to = LocalDateTime.of(2026, 12, 31, 23, 59);
    }

    @Test
    void findMostProductiveSellerTest() {
        when(transactionRepository.findMostProductiveSeller(from, to))
                .thenReturn(Optional.of(seller));
        when(sellerMapper.toDto(seller)).thenReturn(responseDto);

        SellerResponseDto result = analyticsService.findMostProductiveSeller(from, to);

        assertThat(result).isEqualTo(responseDto);
    }

    @Test
    void findMostProductiveSellerNoDataTest() {
        when(transactionRepository.findMostProductiveSeller(from, to))
                .thenReturn(Optional.empty());

        SellerResponseDto result = analyticsService.findMostProductiveSeller(from, to);

        assertThat(result).isNull();
        verify(sellerMapper, never()).toDto(any());
    }

    @Test
    void findMostProductiveSellerDataValidationExceptionTest() {
        LocalDateTime badFrom = LocalDateTime.of(2026, 12, 31, 0, 0);
        LocalDateTime badTo = LocalDateTime.of(2026, 1, 1, 0, 0);

        assertThatThrownBy(() -> analyticsService.findMostProductiveSeller(badFrom, badTo))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("раньше");

        verify(transactionRepository, never()).findMostProductiveSeller(any(), any());
    }

    @Test
    void findSellersBelowThresholdTest() {
        BigDecimal threshold = new BigDecimal("1000.00");

        when(transactionRepository.findSellersWithSumLessThan(from, to, threshold))
                .thenReturn(List.of(seller));
        when(sellerMapper.toDto(seller)).thenReturn(responseDto);

        List<SellerResponseDto> result = analyticsService.findSellersBelowThreshold(from, to, threshold);

        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isEqualTo(responseDto);
    }

    @Test
    void findSellersBelowThresholdNoSellersTest() {
        BigDecimal threshold = new BigDecimal("0.01");

        when(transactionRepository.findSellersWithSumLessThan(from, to, threshold))
                .thenReturn(List.of());

        List<SellerResponseDto> result = analyticsService.findSellersBelowThreshold(from, to, threshold);

        assertThat(result).isEmpty();
    }

    @Test
    void findSellersBelowThresholdDataExceptionTest() {
        LocalDateTime badFrom = LocalDateTime.of(2026, 12, 31, 0, 0);
        LocalDateTime badTo = LocalDateTime.of(2026, 1, 1, 0, 0);
        BigDecimal threshold = new BigDecimal("1000.00");

        assertThatThrownBy(() -> analyticsService.findSellersBelowThreshold(badFrom, badTo, threshold))
                .isInstanceOf(IllegalArgumentException.class);

        verify(transactionRepository, never()).findSellersWithSumLessThan(any(), any(), any());
    }
}