package com.axsos.faheem.services;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Currency;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import jakarta.persistence.EntityManager;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.axsos.faheem.models.CashTransaction;

@Repository
public class CashLedgerService {
    private final EntityManager entities;
    private final Clock clock;

    public CashLedgerService(EntityManager entities, Clock clock) {
        this.entities = entities;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<Object[]> totals() {
        return entities.createQuery("""
                select t.currencyCode,
                       sum(case when t.amount > 0 then t.amount else 0 end),
                       sum(case when t.amount < 0 then -t.amount else 0 end), sum(t.amount)
                from CashTransaction t group by t.currencyCode order by t.currencyCode
                """, Object[].class).getResultList();
    }

    @Transactional
    public void record(UUID id, LocalDate date, String currencyCode, String amountText, EntryType type, String note)
            throws IllegalArgumentException {
        if (date.isBefore(LocalDate.of(1900, 1, 1)) || date.isAfter(LocalDate.now(clock))) {
            throw new IllegalArgumentException("Enter a cash transaction date no later than today.");
        }
        Currency currency;
        try {
            currency = Currency.getInstance(currencyCode.strip().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException invalid) {
            throw new IllegalArgumentException("Enter a valid three-letter currency code.");
        }
        int decimals = currency.getDefaultFractionDigits();
        String amountError = "Enter a positive amount with a valid number of decimals for that currency.";
        if (!amountText.matches("[0-9]{1,14}(\\.[0-9]{1,4})?")) throw new IllegalArgumentException(amountError);
        BigDecimal amount = new BigDecimal(amountText);
        if (decimals < 0 || decimals > 4 || amount.signum() <= 0 || amount.scale() > decimals) {
            throw new IllegalArgumentException(amountError);
        }
        if (note.length() > 200) throw new IllegalArgumentException("Keep the note to 200 characters or fewer.");

        BigDecimal signedAmount = type == EntryType.REFUND ? amount.negate() : amount;
        entities.persist(new CashTransaction(id, date, currency.getCurrencyCode(), signedAmount, note.strip()));
        entities.flush();
    }

    @Transactional(readOnly = true)
    public boolean contains(UUID id) {
        return entities.find(CashTransaction.class, id) != null;
    }

    public enum EntryType { PAYMENT, REFUND }
}
