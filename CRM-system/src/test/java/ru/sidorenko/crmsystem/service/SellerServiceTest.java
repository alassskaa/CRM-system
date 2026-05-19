package ru.sidorenko.crmsystem.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.sidorenko.crmsystem.dto.seller.SellerCreateDto;
import ru.sidorenko.crmsystem.dto.seller.SellerResponseDto;
import ru.sidorenko.crmsystem.dto.seller.SellerUpdateDto;
import ru.sidorenko.crmsystem.entity.Seller;
import ru.sidorenko.crmsystem.exceptions.SellerNotFoundException;
import ru.sidorenko.crmsystem.mapper.SellerMapper;
import ru.sidorenko.crmsystem.repository.SellerRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
class SellerServiceTest {

    @Mock
    private SellerRepository sellerRepository;

    @Mock
    private SellerMapper sellerMapper;

    @InjectMocks
    private SellerService sellerService;

    private Seller seller;
    private SellerResponseDto responseDto;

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
    }

    @Test
    void findAllTest() {
        when(sellerRepository.findAllByIsActiveTrue()).thenReturn(List.of(seller));
        when(sellerMapper.toDto(seller)).thenReturn(responseDto);

        List<SellerResponseDto> result = sellerService.findAll();

        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isEqualTo(responseDto);
        verify(sellerRepository).findAllByIsActiveTrue();
    }

    @Test
    void findByIdTest() {
        when(sellerRepository.findByIdAndIsActiveTrue(1L)).thenReturn(Optional.of(seller));
        when(sellerMapper.toDto(seller)).thenReturn(responseDto);

        SellerResponseDto result = sellerService.findById(1L);

        assertThat(result).isEqualTo(responseDto);
    }

    @Test
    void findByIdNotFoundExceptionTest() {
        when(sellerRepository.findByIdAndIsActiveTrue(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> sellerService.findById(999L))
                .isInstanceOf(SellerNotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    void createTest() {
        SellerCreateDto createDto = new SellerCreateDto("Иван", "ivan@example.com");
        Seller toSave = new Seller();
        toSave.setName("Иван");
        toSave.setContactInfo("ivan@example.com");

        when(sellerMapper.toEntity(createDto)).thenReturn(toSave);
        when(sellerRepository.save(toSave)).thenReturn(seller);
        when(sellerMapper.toDto(seller)).thenReturn(responseDto);

        SellerResponseDto result = sellerService.create(createDto);

        assertThat(result).isEqualTo(responseDto);
        verify(sellerRepository).save(toSave);
    }

    @Test
    void updateTest() {
        SellerUpdateDto updateDto = new SellerUpdateDto("Пётр", null);

        when(sellerRepository.findByIdAndIsActiveTrue(1L)).thenReturn(Optional.of(seller));
        when(sellerMapper.toDto(seller)).thenReturn(responseDto);

        sellerService.update(1L, updateDto);

        verify(sellerMapper).updateEntityFromDto(updateDto, seller);
    }

    @Test
    void updateSellerNotFoundTest() {
        SellerUpdateDto updateDto = new SellerUpdateDto("Пётр", null);
        when(sellerRepository.findByIdAndIsActiveTrue(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> sellerService.update(999L, updateDto))
                .isInstanceOf(SellerNotFoundException.class);
    }

    @Test
    void deleteTest() {
        when(sellerRepository.findByIdAndIsActiveTrue(1L)).thenReturn(Optional.of(seller));

        sellerService.delete(1L);

        assertThat(seller.getIsActive()).isFalse();
    }

    @Test
    void deleteSellerNotFoundExceptionTest() {
        when(sellerRepository.findByIdAndIsActiveTrue(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> sellerService.delete(999L))
                .isInstanceOf(SellerNotFoundException.class);
    }
}