package ru.sidorenko.crmsystem.service;

import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.sidorenko.crmsystem.dto.seller.SellerCreateDto;
import ru.sidorenko.crmsystem.dto.seller.SellerResponseDto;
import ru.sidorenko.crmsystem.dto.seller.SellerUpdateDto;
import ru.sidorenko.crmsystem.entity.Seller;
import ru.sidorenko.crmsystem.exceptions.SellerNotFoundException;
import ru.sidorenko.crmsystem.mapper.SellerMapper;
import ru.sidorenko.crmsystem.repository.SellerRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SellerService {
    private final SellerRepository sellerRepository;
    private final SellerMapper sellerMapper;

    @Transactional(readOnly = true)
    public List<SellerResponseDto> findAll() {
        return sellerRepository.findAllByIsActiveTrue()
                .stream()
                .map(sellerMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public SellerResponseDto findById(Long id) {
        Seller seller = sellerRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> new SellerNotFoundException(id));

        return sellerMapper.toDto(seller);
    }


    @Transactional
    public SellerResponseDto create(SellerCreateDto dto) {
        Seller seller = sellerMapper.toEntity(dto);
        Seller saved = sellerRepository.save(seller);
        return sellerMapper.toDto(saved);
    }

    @Transactional
    public SellerResponseDto update(Long id, SellerUpdateDto dto) {
        Seller seller = sellerRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> new SellerNotFoundException(id));
        sellerMapper.updateEntityFromDto(dto, seller);
        return sellerMapper.toDto(seller);
    }

    @Transactional
    public void delete(Long id) {
        Seller seller = sellerRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> new SellerNotFoundException(id));

        seller.setIsActive(false);
    }

}