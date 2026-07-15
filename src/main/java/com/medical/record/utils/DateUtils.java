package com.medical.record.utils;


import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import java.time.temporal.ChronoUnit;
import java.util.regex.Pattern;

public class DateUtils {


    private  static  final Pattern NUMBER_PATTERN= Pattern.compile("^[0-9]+$");

    private  static  final DateTimeFormatter DATE_FORMAT=DateTimeFormatter.ofPattern("yyyyMMdd");

    private static final DateTimeFormatter ISO_DATE_FORMAT=DateTimeFormatter.ISO_LOCAL_DATE;



    public static  boolean isValidDateFormat(String dateStr){
        return dateStr!=null&&
                NUMBER_PATTERN.matcher(dateStr).matches()&&
                dateStr.length()==8;
    }

    public static  String convertToIsoDate(String dateStr){
        if(!isValidDateFormat(dateStr)){
            throw  new IllegalArgumentException("日期格式不正确");
        }
        try {
            LocalDate date=LocalDate.parse(dateStr,DATE_FORMAT);
            return date.format(ISO_DATE_FORMAT);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static  long diffDays(String startDateStr,String endDateStr){
        String start=convertToIsoDate(startDateStr);
        String end=convertToIsoDate(endDateStr);

        LocalDate startDate=LocalDate.parse(start);
        LocalDate endDate=LocalDate.parse(end);

        return ChronoUnit.DAYS.between(startDate,endDate);
    }







}
