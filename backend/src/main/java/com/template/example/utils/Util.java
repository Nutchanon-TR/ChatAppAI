package com.template.example.utils;

import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@UtilityClass
public class Util {
    public static final String REQUEST_UID_KEY = "REQUEST_UID";

    public static String generateRequestUID() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");
        LocalDateTime now = LocalDateTime.now();
        String formattedDate = now.format(formatter);
        return "R" + formattedDate;
    }
}
