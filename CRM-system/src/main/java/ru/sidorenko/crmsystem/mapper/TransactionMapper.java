package ru.sidorenko.crmsystem.mapper;

import org.mapstruct.Mapper;
import ru.sidorenko.crmsystem.dto.transaction.TransactionResponseDto;
import ru.sidorenko.crmsystem.entity.Transaction;

@Mapper(componentModel = "spring")
public interface TransactionMapper {

    TransactionResponseDto toDto(Transaction transaction);
}