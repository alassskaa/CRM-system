package ru.sidorenko.crmsystem.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import ru.sidorenko.crmsystem.dto.seller.SellerCreateDto;
import ru.sidorenko.crmsystem.dto.seller.SellerResponseDto;
import ru.sidorenko.crmsystem.dto.seller.SellerUpdateDto;
import ru.sidorenko.crmsystem.entity.Seller;

@Mapper(componentModel = "spring")
public interface SellerMapper {

    SellerResponseDto toDto(Seller seller);
    Seller toEntity(SellerCreateDto dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromDto(SellerUpdateDto dto, @MappingTarget Seller seller);
}