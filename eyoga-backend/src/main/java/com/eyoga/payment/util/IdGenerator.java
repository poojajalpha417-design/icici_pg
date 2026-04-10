package com.eyoga.payment.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

public final class IdGenerator {

    private static final String PREFIX = "EYG";
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyMMddHHmmss");
    private static final AtomicInteger SEQ = new AtomicInteger(0);

    private IdGenerator() {}

    /**
     * Generates a unique merchant transaction ID like EYG240615143022001
     */
    public static String generateMerchantTranId() {
        int seq = SEQ.incrementAndGet() % 1000;
        return PREFIX + LocalDateTime.now().format(FMT) + String.format("%03d", seq);
    }

    /**
     * Generates a bill number like BILL240615143022001
     */
    public static String generateBillNumber() {
        int seq = SEQ.incrementAndGet() % 1000;
        return "BILL" + LocalDateTime.now().format(FMT) + String.format("%03d", seq);
    }
}
