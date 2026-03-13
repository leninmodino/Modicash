package com.leninmodino.modicash.utils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ClientReferenceGenerator {
    public static String generate() {
        return "REF-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
    }
}