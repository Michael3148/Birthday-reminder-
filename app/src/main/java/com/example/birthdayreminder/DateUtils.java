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
}