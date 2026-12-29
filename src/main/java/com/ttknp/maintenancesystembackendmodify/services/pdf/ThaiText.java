package com.ttknp.maintenancesystembackendmodify.services.pdf;

import com.lowagie.text.SplitCharacter;
import com.lowagie.text.pdf.PdfChunk;

import java.text.BreakIterator;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.chrono.ThaiBuddhistDate;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Locale;

/** Thai wording and line breaking used on printed documents */
public final class ThaiText {

    private static final Locale THAI = Locale.forLanguageTag("th-TH");
    private static final String[] DIGITS = {"", "หนึ่ง", "สอง", "สาม", "สี่", "ห้า", "หก", "เจ็ด", "แปด", "เก้า"};
    private static final String[] PLACES = {"", "สิบ", "ร้อย", "พัน", "หมื่น", "แสน"};

    private ThaiText() {
    }

    /** 27 กรกฎาคม 2568, or - when there is no date */
    public static String date(Date date) {
        if (date == null) {
            return "-";
        }
        LocalDate localDate = new java.sql.Date(date.getTime()).toLocalDate(); // works for java.util.Date and java.sql.Date
        return DateTimeFormatter.ofPattern("d MMMM", THAI).format(localDate) + " " + ThaiBuddhistDate.from(localDate).get(java.time.temporal.ChronoField.YEAR);
    }

    /** 27 ก.ค. 2568, or - when there is no date */
    public static String shortDate(Date date) {
        if (date == null) {
            return "-";
        }
        LocalDate localDate = new java.sql.Date(date.getTime()).toLocalDate();
        return DateTimeFormatter.ofPattern("d MMM", THAI).format(localDate) + " " + ThaiBuddhistDate.from(localDate).get(java.time.temporal.ChronoField.YEAR);
    }

    /** กรกฎาคม 2568 */
    public static String month(YearMonth month) {
        return DateTimeFormatter.ofPattern("MMMM", THAI).format(month) + " " + ThaiBuddhistDate.from(month.atDay(1)).get(java.time.temporal.ChronoField.YEAR);
    }

    /** 12900 -> หนึ่งหมื่นสองพันเก้าร้อยบาทถ้วน */
    public static String baht(long amount) {
        return (amount == 0 ? "ศูนย์" : words(amount)) + "บาทถ้วน";
    }

    private static String words(long number) {
        if (number >= 1_000_000) {
            long rest = number % 1_000_000;
            return words(number / 1_000_000) + "ล้าน" + (rest == 1 ? "เอ็ด" : words(rest));
        }
        String digits = Long.toString(number);
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < digits.length(); i++) {
            int digit = digits.charAt(i) - '0';
            int place = digits.length() - 1 - i;
            if (digit == 0) {
                continue;
            }
            if (place == 1 && digit == 1) {
                text.append("สิบ");
            } else if (place == 1 && digit == 2) {
                text.append("ยี่สิบ");
            } else if (place == 0 && digit == 1 && digits.length() > 1) {
                text.append("เอ็ด");
            } else {
                text.append(DIGITS[digit]).append(PLACES[place]);
            }
        }
        return text.toString();
    }

    /** Thai has no spaces between words, so a line may only wrap where a Thai dictionary says a word ends */
    static final class WordBreaks implements SplitCharacter {
        @Override
        public boolean isSplitCharacter(int start, int current, int end, char[] text, PdfChunk[] chunks) {
            String line = new String(text, 0, end);
            if (current + 1 >= line.length()) {
                return false;
            }
            BreakIterator breaks = BreakIterator.getLineInstance(THAI);
            breaks.setText(line);
            return breaks.isBoundary(current + 1);
        }
    }
}
