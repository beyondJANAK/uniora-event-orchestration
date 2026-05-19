package com.uniora.shared_library.utils.convertor;

import com.uniora.shared_library.exception.BadRequestException;
import org.springframework.stereotype.Component;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

@Component
public class DateConverter {
	static final String DEFAULT_FORMAT = "ddMMyyyy";
	private static String format;
	private static char separator;

	public DateConverter() {
		this(DEFAULT_FORMAT);
	}

	private DateConverter(String format) {
		this(format, Character.MIN_VALUE);
	}

	private DateConverter(String format, char separator) {
		DateConverter.format = format;
		DateConverter.separator = separator;
		if (!format.equals(DEFAULT_FORMAT))
			throw new BadRequestException("Nepali date to Gregorian Date converter only supports " + DEFAULT_FORMAT);
	}

	public Date bsToAd(String bsDate) {
		String[] parts = bsDate.split("-");
		String year = parts[0];
		String month = parts[1];
		String day = parts[2];
		String formattedDate = String.format("%02d%02d%s", Integer.parseInt(day), Integer.parseInt(month), year);
		return convertBsToAd(formattedDate);
	}

	public Date convertBsToAd(String bsDate) {
		int bsYear;
		int bsMonth;
		int bsDayOfMonth;

		if (separator == Character.MIN_VALUE) {
			if (!matchFormat(bsDate)) {
				throw new BadRequestException("incorrect date format  " + format + " date provided was " + bsDate);
			}
			bsDayOfMonth = Integer.parseInt(bsDate.substring(0, 2));
			bsMonth = Integer.parseInt(bsDate.substring(2, 4));
			bsYear = Integer.parseInt(bsDate.substring(4));
		} else {
			String[] bsDates = bsDate.split(String.valueOf(separator));
			bsYear = Integer.parseInt(bsDates[0]);
			bsMonth = Integer.parseInt(bsDates[1]);
			bsDayOfMonth = Integer.parseInt(bsDates[2]);
		}
		if (validateBsDate(bsYear, bsMonth, bsDayOfMonth)) {
			return convertBsToAd(bsMonth, bsDayOfMonth, bsYear);
		} else {
			throw new IllegalStateException("Invalid BS date");
		}
	}

	public String convertAdToBs(String adDate) {
		LocalDate inputAdDate = LocalDate.parse(adDate)
				.atTime(12, 0)
				.atZone(ZoneId.of("Asia/Kathmandu"))
				.toLocalDate();
		LocalDate refDate = null;
		int bsYear = -1;
		Byte[] monthDays = null;

		for (int i = 0; i < Lookup.adEquivalentDatesForNewNepaliYear.size(); i++) {
			LocalDate currentRef = LocalDate.parse(
					Lookup.adEquivalentDatesForNewNepaliYear.get(i),
					DateTimeFormatter.ofPattern("dd-MMM-yyyy"));

			if (!inputAdDate.isBefore(currentRef)) {
				refDate = currentRef;
				bsYear = Lookup.lookupNepaliYearStart + i;
				monthDays = Lookup.numberOfDaysInNepaliMonth.get(bsYear);
			} else {
				break;
			}
		}
		if (refDate == null) {
			throw new BadRequestException("Date is before earliest supported date");
		}
		long daysElapsed = ChronoUnit.DAYS.between(refDate, inputAdDate);
		int bsMonth = 0;
		int bsDay = 0;

		while (daysElapsed >= 0 && bsMonth < 12) {
			int daysInMonth = monthDays[bsMonth];
			if (bsDay < daysInMonth) {
				bsDay++;
				daysElapsed--;
			} else {
				bsMonth++;
				bsDay = 0;
				if (bsMonth >= 12 && daysElapsed >= 0) {
					bsYear++;
					bsMonth = 0;
					monthDays = Lookup.numberOfDaysInNepaliMonth.get(bsYear);
				}
			}
		}
		return String.format("%04d-%02d-%02d", bsYear, bsMonth + 1, bsDay);
	}

	private static Date convertBsToAd(int nepaliMonth, int nepaliDayOfMonth, int nepaliYear) {
		int numberOfDaysPassed = nepaliDayOfMonth - 1;
		for (int i = 0; i <= nepaliMonth - 2; i++) {
			numberOfDaysPassed += Lookup.numberOfDaysInNepaliMonth.get(nepaliYear)[i];
		}
		String dateFormat = "dd-MMM-yyyy";
		SimpleDateFormat sdf = new SimpleDateFormat(
				dateFormat);
		sdf.setLenient(false);
		Calendar c1 = Calendar.getInstance();
		try {
			c1.setTime(sdf.parse(Lookup.adEquivalentDatesForNewNepaliYear.get(getLookupIndex(nepaliYear))));
		} catch (ParseException e) {
			e.printStackTrace();
		}
		c1.add(Calendar.DATE, numberOfDaysPassed);
		return c1.getTime();
	}

	private static boolean validateBsDate(int bsYear, int bsMonth, int bsDayOfMonth) {
		if (bsYear < Lookup.lookupNepaliYearStart) {
			throw new BadRequestException("Bikam Sambat is earlier than supported date");
		} else if (bsYear > (Lookup.lookupNepaliYearStart + Lookup.numberOfDaysInNepaliMonth.size() - 1)) {
			throw new BadRequestException("Bikram Sambat is later than supported date");
		} else {
			if (bsMonth >= 1 && bsMonth <= 12) {
				int dayOfMonth = Lookup.numberOfDaysInNepaliMonth.get(bsYear)[bsMonth - 1];
				if (bsDayOfMonth <= dayOfMonth) return true;
				else {
					String message = String.format("invalid day of month  %d for year  %d  and month  %d ", bsDayOfMonth, bsYear, bsMonth);
					throw new BadRequestException(message);
				}
			}
		}
		return false;
	}

	private static int getLookupIndex(int bsYear) {
		return bsYear - Lookup.lookupNepaliYearStart;
	}

	private static boolean matchFormat(String bsDate) {
		if (format.equals(DEFAULT_FORMAT)) {
			Pattern p = Pattern.compile("\\d{2}\\d{2}\\d{4}");
			return p.matcher(bsDate).matches();
		} else return Pattern.matches("\\d{2}-\\d{2}-\\d{4}", bsDate);
	}

	public Byte[] getDaysInMonthForYear(Integer year) {
		return Lookup.numberOfDaysInNepaliMonth.get(year);
	}

	public Map<String, Date> getAllEquivalentEnglishDatesInAMonth(Integer year, Integer month) {
		Byte[] totalDaysInAMonth = Lookup.numberOfDaysInNepaliMonth.get(year);
		Integer daysInTheMonth = Integer.valueOf(totalDaysInAMonth[month - 1]);
		Map<String, Date> returnMap = new HashMap<>();
		for (int i = 1; i <= daysInTheMonth; i++) {
			String mm = month.toString();
			String dd = Integer.toString(i);
			if (month < 10) mm = 0 + month.toString();
			if (i < 10) dd = 0 + Integer.toString(i);
			String nepaliDate = dd + mm + year;
			returnMap.put(nepaliDate, convertBsToAd(nepaliDate));
		}
		return returnMap;
	}

	public Date getEnglishEquivalentForBaisakh1(Integer year) {
		String nepDate = "0101" + year.toString();
		return convertBsToAd(nepDate);
	}

	public Map<Date, String> getAllEquivalentNepaliDatesInAMonth(Integer year, Integer month) throws ParseException {
		YearMonth yearMonth = YearMonth.of(year, month);
		int daysInMonth = yearMonth.lengthOfMonth();
		Map<Date, String> returnMap = new HashMap<>();
		for (int i = 1; i <= daysInMonth; i++) {
			String mm = month.toString();
			String dd = Integer.toString(i);
			if (month < 10) mm = 0 + month.toString();
			if (i < 10) dd = 0 + Integer.toString(i);
			String englishDate = dd + "-" + mm + "-" + year.toString();
			SimpleDateFormat simpleDateFormat = new SimpleDateFormat("dd-MM-yyyy");
			returnMap.put(simpleDateFormat.parse(englishDate), convertAdToBs(englishDate));
		}
		return returnMap;
	}

	public boolean isLeapYear(int year) {
		return year % 4 == 0 && (year % 100 != 0 || year % 400 == 0);
	}

	//this method formats date in ddMMyyyy format  use this while using this conversion
	public String formatDate(LocalDate date) {
		if (date == null) {
			return null;
		}
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("ddMMyyyy");
		return date.format(formatter);
	}
}