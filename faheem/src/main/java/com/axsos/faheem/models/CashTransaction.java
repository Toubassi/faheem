package com.axsos.faheem.models;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "cash_transactions")
public class CashTransaction {
    @Id
    private UUID id;

    @Column(nullable = false)
    private LocalDate transactionDate;

    @Column(nullable = false, length = 3)
    private String currencyCode;

    @Column(nullable = false, precision = 18, scale = 4)
    private BigDecimal amount;

    @Column(nullable = false, length = 200)
    private String note;

    protected CashTransaction() {}

    public CashTransaction(UUID id, LocalDate transactionDate, String currencyCode, BigDecimal amount, String note) {
        this.id = id;
        this.transactionDate = transactionDate;
        this.currencyCode = currencyCode;
        this.amount = amount;
        this.note = note;
    }
}
