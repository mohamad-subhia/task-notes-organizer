package com.taskmanager.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class DateFormatter {
    
    // Storage format always uses Latin digits; display follows the device language
    private static final Locale STORAGE_LOCALE = Locale.US;

    
    // Format datetime to display format
    public static String formatDateTime(String dateTimeString) {
        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat(Constants.DATE_FORMAT, STORAGE_LOCALE);
            SimpleDateFormat outputFormat = new SimpleDateFormat(Constants.DISPLAY_DATETIME_FORMAT, Locale.getDefault());
            Date date = inputFormat.parse(dateTimeString);
            return date != null ? outputFormat.format(date) : dateTimeString;
        } catch (ParseException e) {
            e.printStackTrace();
            return dateTimeString;
        }
    }

    
    // Relative time such as "5 min ago", localised through string resources
    public static String getRelativeTime(android.content.Context context, String dateTimeString) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(Constants.DATE_FORMAT, STORAGE_LOCALE);
            Date date = sdf.parse(dateTimeString);
            if (date == null) return dateTimeString;
            
            long timeDiff = System.currentTimeMillis() - date.getTime();
            long seconds = timeDiff / 1000;
            long minutes = seconds / 60;
            long hours = minutes / 60;
            long days = hours / 24;
            long weeks = days / 7;
            long months = days / 30;
            long years = days / 365;
            
            if (seconds < 60) {
                return context.getString(com.taskmanager.R.string.time_now);
            } else if (minutes < 60) {
                return context.getString(com.taskmanager.R.string.time_minutes, (int) minutes);
            } else if (hours < 24) {
                return context.getString(com.taskmanager.R.string.time_hours, (int) hours);
            } else if (days < 7) {
                return context.getString(com.taskmanager.R.string.time_days, (int) days);
            } else if (weeks < 4) {
                return context.getString(com.taskmanager.R.string.time_weeks, (int) weeks);
            } else if (months < 12) {
                return context.getString(com.taskmanager.R.string.time_months, (int) months);
            } else {
                return context.getString(com.taskmanager.R.string.time_years, (int) years);
            }
        } catch (ParseException e) {
            e.printStackTrace();
            return dateTimeString;
        }
    }

    // Get date from calendar
    public static String getDateFromCalendar(int year, int month, int day, int hour, int minute) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(year, month, day, hour, minute, 0);
        SimpleDateFormat sdf = new SimpleDateFormat(Constants.DATE_FORMAT, STORAGE_LOCALE);
        return sdf.format(calendar.getTime());
    }
    
    // Parse date components
    public static int[] parseDateComponents(String dateString) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(Constants.DATE_FORMAT, STORAGE_LOCALE);
            Date date = sdf.parse(dateString);
            if (date == null) return new int[]{0, 0, 0, 0, 0};
            
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(date);
            
            return new int[]{
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH),
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE)
            };
        } catch (ParseException e) {
            return new int[]{0, 0, 0, 0, 0};
        }
    }

}