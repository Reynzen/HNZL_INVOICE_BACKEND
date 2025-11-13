package com.telegram.invoice.mapper;

import com.telegram.invoice.dto.InvoiceItemDTO;
import com.telegram.invoice.model.InvoiceItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface InvoiceItemMapper {

    @Mapping(target = "invoice", ignore = true)
    InvoiceItem toEntity(InvoiceItemDTO invoiceItemDTO);

    InvoiceItemDTO toDTO(InvoiceItem invoiceItem);
}
