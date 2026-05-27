package com.ptpm.calendar;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CalendarFactoryApplication {

    public static void main(String[] args) {
        SpringApplication.run(CalendarFactoryApplication.class, args);
        System.out.println("Khởi chạy backend thành công");
    }
}
