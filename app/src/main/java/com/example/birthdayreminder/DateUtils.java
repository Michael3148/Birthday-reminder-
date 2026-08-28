package com.example.birthdayreminder;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class DateUtils {

    public static String getFormattedDate(String dateStr) {
        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat("d/M/yyyy", Locale.US);
            SimpleDateFormat outputFormat = new SimpleDateFormat("MMM/d/yyyy", Locale.US);
            Date date = inputFormat.parse(dateStr);
            return outputFormat.format(date);
        } catch (ParseException e) {
            return dateStr;
        }
    }

    public static long getDaysUntilBirthday(String dateStr) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("d/M/yyyy", Locale.US);
            Date birthDate = sdf.parse(dateStr);
            
            Calendar today = Calendar.getInstance();
            today.set(Calendar.HOUR_OF_DAY, 0);
            today.set(Calendar.MINUTE, 0);
            today.set(Calendar.SECOND, 0);
            today.set(Calendar.MILLISECOND, 0);

            Calendar birthCalendar = Calendar.getInstance();
            birthCalendar.setTime(birthDate);

            Calendar nextBirthday = Calendar.getInstance();
            nextBirthday.set(Calendar.YEAR, today.get(Calendar.YEAR));
            nextBirthday.set(Calendar.MONTH, birthCalendar.get(Calendar.MONTH));
            nextBirthday.set(Calendar.DAY_OF_MONTH, birthCalendar.get(Calendar.DAY_OF_MONTH));
            nextBirthday.set(Calendar.HOUR_OF_DAY, 0);
            nextBirthday.set(Calendar.MINUTE, 0);
            nextBirthday.set(Calendar.SECOND, 0);
            nextBirthday.set(Calendar.MILLISECOND, 0);

            if (nextBirthday.before(today)) {
                nextBirthday.add(Calendar.YEAR, 1);
            }

            long diff = nextBirthday.getTimeInMillis() - today.getTimeInMillis();
            return diff / (1000 * 60 * 60 * 24);
        } catch (ParseException e) {
            return 0;
        }
    }

    public static long getNextBirthdayMillis(String dateStr) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("d/M/yyyy", Locale.US);
            Date birthDate = sdf.parse(dateStr);
            
            Calendar now = Calendar.getInstance();
            Calendar birthCalendar = Calendar.getInstance();
            birthCalendar.setTime(birthDate);

            Calendar nextBirthday = Calendar.getInstance();
            nextBirthday.set(Calendar.YEAR, now.get(Calendar.YEAR));
            nextBirthday.set(Calendar.MONTH, birthCalendar.get(Calendar.MONTH));
            nextBirthday.set(Calendar.DAY_OF_MONTH, birthCalendar.get(Calendar.DAY_OF_MONTH));
            nextBirthday.set(Calendar.HOUR_OF_DAY, 0);
            nextBirthday.set(Calendar.MINUTE, 0);
            nextBirthday.set(Calendar.SECOND, 0);
            nextBirthday.set(Calendar.MILLISECOND, 0);

            if (nextBirthday.before(now)) {
                // If the birthday passed today, or was earlier this year, move to next year
                // But wait, if today IS the birthday, nextBirthday (at 00:00) will be before NOW
                // unless it is exactly 00:00:00.000.
                // If it's today, we might want to check if the day is the same.
                
                Calendar todayMidnight = (Calendar) now.clone();
                todayMidnight.set(Calendar.HOUR_OF_DAY, 0);
                todayMidnight.set(Calendar.MINUTE, 0);
                todayMidnight.set(Calendar.SECOND, 0);
                todayMidnight.set(Calendar.MILLISECOND, 0);
                
                if (!nextBirthday.equals(todayMidnight)) {
                    nextBirthday.add(Calendar.YEAR, 1);
                }
            }
            return nextBirthday.getTimeInMillis();
        } catch (ParseException e) {
            return 0;
        }
    }
}