package com.tehacko.demo.service;

import java.util.Optional;
import java.util.UUID;

import javax.sql.DataSource;

import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import org.springframework.stereotype.Service;

import com.tehacko.demo.jooq.tables.Payments;

@Service
public class PaymentQueryService {
    private final DataSource ds;

    public PaymentQueryService(DataSource ds) {
        this.ds = ds;
    }

    public int countAll() {
        var ctx = DSL.using(ds, SQLDialect.POSTGRES);
        return ctx.fetchCount(Payments.PAYMENTS);
    }

    public Optional<String> statusById(UUID id){
        var ctx = DSL.using(ds, SQLDialect.POSTGRES);
        return ctx.select(Payments.PAYMENTS.STATUS)
        .from(Payments.PAYMENTS)
        .where(Payments.PAYMENTS.ID.eq(id))
        .fetchOptional(Payments.PAYMENTS.STATUS);
    }
}

