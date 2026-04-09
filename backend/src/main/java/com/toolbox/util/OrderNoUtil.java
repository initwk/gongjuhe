package com.toolbox.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

public class OrderNoUtil {
    private static final Random random = new Random();

    public static String generate(Long userId) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String userIdStr = String.format("%06d", userId % 1000000);
        String rand = String.format("%04d", random.nextInt(10000));
        return timestamp + userIdStr + rand;
    }
}
