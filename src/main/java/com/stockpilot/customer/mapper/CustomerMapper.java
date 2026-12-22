package com.stockpilot.customer.mapper;

import com.stockpilot.customer.dto.CustomerResponse;
import com.stockpilot.customer.dto.CustomerSaleResponse;
import com.stockpilot.customer.entity.Customer;
import com.stockpilot.sales.entity.Sale;

public final class CustomerMapper {

    private CustomerMapper() {
    }

    public static CustomerResponse toResponse(
            Customer customer) {

        return new CustomerResponse(
                customer.getId(),
                customer.getName(),
                customer.getPhone(),
                customer.getEmail(),
                customer.getAddress(),
                customer.getStatus(),
                customer.getCreatedAt(),
                customer.getUpdatedAt()
        );
    }

    public static CustomerSaleResponse toSaleResponse(
            Sale sale) {

        return new CustomerSaleResponse(
                sale.getId(),
                sale.getBranchId(),
                sale.getInvoiceNumber(),
                sale.getSubtotal(),
                sale.getDiscount(),
                sale.getTax(),
                sale.getTotal(),
                sale.getStatus(),
                sale.getCreatedAt()
        );
    }
}