package cn.cdutetc.common.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 订单号生成工具：日期(yyyyMMddHHmmss) + 4位自增，保证唯一
 */
public final class OrderNoUtil {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final AtomicInteger SEQ = new AtomicInteger(0);

    public static String generate() {
        String time = LocalDateTime.now().format(FMT);
        int n = SEQ.incrementAndGet() % 10000;
        return time + String.format("%04d", n);
    }
    
    public static String generateOrderNo() {
        return generate();
    }
}
