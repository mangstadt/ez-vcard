package ezvcard.util;

import static ezvcard.util.PartialDate.builder;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;

import org.junit.jupiter.api.Test;

import nl.jqno.equalsverifier.EqualsVerifier;

/*
 Copyright (c) 2012-2026, Michael Angstadt
 All rights reserved.

 Redistribution and use in source and binary forms, with or without
 modification, are permitted provided that the following conditions are met: 

 1. Redistributions of source code must retain the above copyright notice, this
 list of conditions and the following disclaimer. 
 2. Redistributions in binary form must reproduce the above copyright notice,
 this list of conditions and the following disclaimer in the documentation
 and/or other materials provided with the distribution. 

 THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE FOR
 ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES
 (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
 LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND
 ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.

 The views and conclusions contained in the software and documentation are those
 of the authors and should not be interpreted as representing official policies, 
 either expressed or implied, of the FreeBSD Project.
 */

/**
 * @author Michael Angstadt
 */
class PartialDateTest {
	@Test
	void builder_month() {
		PartialDate.Builder builder = builder();
		final int start = 0, end = 13;

		assertThrows(IllegalArgumentException.class, () -> builder.month(start));

		IntStream.range(start + 1, end).forEach(builder::month);

		assertThrows(IllegalArgumentException.class, () -> builder.month(end));
	}

	@Test
	void builder_date() {
		PartialDate.Builder builder = builder();
		final int start = 0, end = 32;

		assertThrows(IllegalArgumentException.class, () -> builder.date(start));

		IntStream.range(start + 1, end).forEach(builder::date);

		assertThrows(IllegalArgumentException.class, () -> builder.date(end));
	}

	@Test
	void builder_hour() {
		PartialDate.Builder builder = builder();
		final int start = -1, end = 24;

		assertThrows(IllegalArgumentException.class, () -> builder.hour(start));

		IntStream.range(start + 1, end).forEach(builder::hour);

		assertThrows(IllegalArgumentException.class, () -> builder.hour(end));
	}

	@Test
	void builder_minute() {
		PartialDate.Builder builder = builder();
		final int start = -1, end = 60;

		assertThrows(IllegalArgumentException.class, () -> builder.minute(start));

		IntStream.range(start + 1, end).forEach(builder::minute);

		assertThrows(IllegalArgumentException.class, () -> builder.minute(end));
	}

	@Test
	void builder_second() {
		PartialDate.Builder builder = builder();
		final int start = -1, end = 60;

		assertThrows(IllegalArgumentException.class, () -> builder.second(start));

		IntStream.range(start + 1, end).forEach(builder::second);

		assertThrows(IllegalArgumentException.class, () -> builder.second(end));
	}

	@Test
	void builder_offset_null() {
		PartialDate d1 = builder().year(2020).month(5).date(21).offset(ZoneOffset.ofHoursMinutes(1, 30)).offset(null).build();
		PartialDate d2 = builder().year(2020).month(5).date(21).build();
		assertEquals(d1, d2);
	}

	@Test
	void builder_build_date_missing_month() {
		PartialDate.Builder b = builder().year(2015).date(1);
		assertThrows(IllegalArgumentException.class, b::build);
	}

	@Test
	void builder_build_time_missing_minutes() {
		PartialDate.Builder b = builder().hour(16).second(1);
		assertThrows(IllegalArgumentException.class, b::build);
	}

	@Test
	void builder_copy() {
		PartialDate orig = builder().year(2015).month(3).date(5).hour(12).minute(1).second(20).offset(ZoneOffset.ofHours(-5)).build();
		PartialDate copy = builder(orig).build();
		assertEquals(orig, copy);
	}

	@Test
	void builder_reuse() {
		PartialDate.Builder builder = builder().month(4);
		PartialDate first = builder.build();
		PartialDate second = builder.month(5).date(20).build();

		assertEquals("--04", first.toISO8601(false));
		assertEquals("--0520", second.toISO8601(false));
	}

	@Test
	void toISO8601() {
		//date
		assertToISO8601(builder().year(1980), "1980", "1980");
		assertToISO8601(builder().year(50), "0050", "0050");
		assertToISO8601(builder().year(800).month(4), "0800-04", "0800-04");
		assertToISO8601(builder().year(800).month(4).date(20), "08000420", "0800-04-20");
		assertToISO8601(builder().month(4), "--04", "--04");
		assertToISO8601(builder().date(20), "---20", "---20");
		assertToISO8601(builder().year(1980).month(4), "1980-04", "1980-04");
		assertToISO8601(builder().month(4).date(20), "--0420", "--04-20");
		assertToISO8601(builder().year(1980).month(4).date(20), "19800420", "1980-04-20");
		assertToISO8601(builder(), "", "");

		//time
		assertToISO8601(builder().hour(5), "T05", "T05");
		assertToISO8601(builder().minute(20), "T-20", "T-20");
		assertToISO8601(builder().second(32), "T--32", "T--32");
		assertToISO8601(builder().hour(5).minute(20), "T0520", "T05:20");
		assertToISO8601(builder().minute(20).second(32), "T-2032", "T-20:32");
		assertToISO8601(builder().hour(5).minute(20).second(32), "T052032", "T05:20:32");
		assertToISO8601(builder(), "", "");
		assertToISO8601(builder().minute(20).second(32).offset(ZoneOffset.ofHoursMinutes(-5, -30)), "T-2032-0530", "T-20:32-05:30");
		assertToISO8601(builder().minute(20).second(32).offset(ZoneOffset.ofHoursMinutes(-5, 0)), "T-2032-0500", "T-20:32-05:00");
		assertToISO8601(builder().minute(20).second(32).offset(ZoneOffset.ofHoursMinutes(5, 30)), "T-2032+0530", "T-20:32+05:30");
		assertToISO8601(builder().minute(20).second(32).offset(ZoneOffset.ofHoursMinutes(0, -30)), "T-2032-0030", "T-20:32-00:30");
		assertToISO8601(builder().minute(20).second(32).offset(ZoneOffset.ofHoursMinutes(0, 30)), "T-2032+0030", "T-20:32+00:30");

		//date and time
		assertToISO8601(builder().month(4).date(20).hour(5).offset(ZoneOffset.ofHoursMinutes(-5, 0)), "--0420T05-0500", "--04-20T05-05:00");
	}

	@Test
	void toISO8601_different_locales() {
		Locale defaultLocale = Locale.getDefault();
		PartialDate partialDate = PartialDate.builder().hour(5).minute(20).second(32).build();
		try {
			for (Locale locale : Locale.getAvailableLocales()) {
				Locale.setDefault(locale);
				String expected = "T052032";
				String actual = partialDate.toISO8601(false);
				assertEquals(expected, actual, () -> "Test failed for locale: " + locale);
			}
		} finally {
			Locale.setDefault(defaultLocale);
		}
	}

	@Test
	void parse_empty() {
		assertThrows(IllegalArgumentException.class, () -> PartialDate.parse(""));
	}

	@Test
	void parse_T() {
		assertThrows(IllegalArgumentException.class, () -> PartialDate.parse("T"));
	}

	@Test
	void parse_invalid() {
		assertThrows(IllegalArgumentException.class, () -> PartialDate.parse("invalid"));
	}

	@Test
	void parse_invalid_month() {
		assertThrows(IllegalArgumentException.class, () -> PartialDate.parse("19871331"));
	}

	@Test
	void parse_invalid_date() {
		assertThrows(IllegalArgumentException.class, () -> PartialDate.parse("19871233"));
	}

	@Test
	void parse_invalid_hour() {
		assertThrows(IllegalArgumentException.class, () -> PartialDate.parse("T24:00:00"));
	}

	@Test
	void parse_invalid_minute() {
		assertThrows(IllegalArgumentException.class, () -> PartialDate.parse("T00:61:00"));
	}

	@Test
	void parse_invalid_second() {
		assertThrows(IllegalArgumentException.class, () -> PartialDate.parse("T00:00:61"));
	}

	@Test
	void parse_invalid_offset_hour() {
		assertThrows(IllegalArgumentException.class, () -> PartialDate.parse("T23:00:00-88:00"));
	}

	@Test
	void parse_invalid_offset_minute() {
		assertThrows(IllegalArgumentException.class, () -> PartialDate.parse("T23:00:00-00:60"));
	}

	@Test
	void parse_invalid_utc_designator() {
		assertThrows(IllegalArgumentException.class, () -> PartialDate.parse("T102200z"));
		assertThrows(IllegalArgumentException.class, () -> PartialDate.parse("T102200Z00"));
		assertThrows(IllegalArgumentException.class, () -> PartialDate.parse("T102200Z:00"));
		assertThrows(IllegalArgumentException.class, () -> PartialDate.parse("1980Z"));
	}

	@Test
	void parse() {
		assertParse("1980", builder().year(1980));
		assertParse("--04", builder().month(4));
		assertParse("---20", builder().date(20));
		assertParse("1980-04", builder().year(1980).month(4));

		assertParse("--0420", builder().month(4).date(20));
		assertParse("--04-20", builder().month(4).date(20));
		assertParse("19800420", builder().year(1980).month(4).date(20));
		assertParse("1980-04-20", builder().year(1980).month(4).date(20));
		assertParse("1980-04-20T", builder().year(1980).month(4).date(20));

		assertParse("T05", builder().hour(5));
		assertParse("T-20", builder().minute(20));
		assertParse("T--32", builder().second(32));
		assertParse("T0520", builder().hour(5).minute(20));
		assertParse("T05:20", builder().hour(5).minute(20));
		assertParse("T-2032", builder().minute(20).second(32));
		assertParse("T-20:32", builder().minute(20).second(32));
		assertParse("T052032", builder().hour(5).minute(20).second(32));
		assertParse("T05:20:32", builder().hour(5).minute(20).second(32));
		assertParse("T05Z", builder().hour(5).offset(ZoneOffset.UTC));
		assertParse("T0520Z", builder().hour(5).minute(20).offset(ZoneOffset.UTC));
		assertParse("T05:20Z", builder().hour(5).minute(20).offset(ZoneOffset.UTC));
		assertParse("T052032Z", builder().hour(5).minute(20).second(32).offset(ZoneOffset.UTC));
		assertParse("T05:20:32Z", builder().hour(5).minute(20).second(32).offset(ZoneOffset.UTC));
		assertParse("T-2032Z", builder().minute(20).second(32).offset(ZoneOffset.UTC));
		assertParse("T-20Z", builder().minute(20).offset(ZoneOffset.UTC));
		assertParse("T--32Z", builder().second(32).offset(ZoneOffset.UTC));
		assertParse("T-2032-0530", builder().minute(20).second(32).offset(ZoneOffset.ofHoursMinutes(-5, -30)));
		assertParse("T-20:32-05:30", builder().minute(20).second(32).offset(ZoneOffset.ofHoursMinutes(-5, -30)));
		assertParse("T-2032-0500", builder().minute(20).second(32).offset(ZoneOffset.ofHoursMinutes(-5, 0)));
		assertParse("T-20:32-05:00", builder().minute(20).second(32).offset(ZoneOffset.ofHoursMinutes(-5, 0)));
		assertParse("T-2032-05", builder().minute(20).second(32).offset(ZoneOffset.ofHoursMinutes(-5, 0)));
		assertParse("T-20:32-05", builder().minute(20).second(32).offset(ZoneOffset.ofHoursMinutes(-5, 0)));
		assertParse("T-20:32+05:30", builder().minute(20).second(32).offset(ZoneOffset.ofHoursMinutes(5, 30)));
		assertParse("T-20:32+00:30", builder().minute(20).second(32).offset(ZoneOffset.ofHoursMinutes(0, 30)));
		assertParse("T-20:32-00:30", builder().minute(20).second(32).offset(ZoneOffset.ofHoursMinutes(0, -30)));
		assertParse("--0420T05-0500", builder().month(4).date(20).hour(5).offset(ZoneOffset.ofHoursMinutes(-5, 0)));
		assertParse("--04-20T05-05:00", builder().month(4).date(20).hour(5).offset(ZoneOffset.ofHoursMinutes(-5, 0)));
		assertParse("--0420T05Z", builder().month(4).date(20).hour(5).offset(ZoneOffset.UTC));
		assertParse("--0415T120000Z", builder().month(4).date(15).hour(12).minute(0).second(0).offset(ZoneOffset.UTC));
		assertParse("1996-10-22T14:00Z", builder().year(1996).month(10).date(22).hour(14).minute(0).offset(ZoneOffset.UTC));
	}

	@Test
	void getUtcOffset() {
		//@formatter:off
		List<ZoneOffset> offsets = Arrays.asList(
			ZoneOffset.ofHoursMinutes(-5, 0),
			ZoneOffset.ofHoursMinutes(-5, -30),
			ZoneOffset.ofHoursMinutes(0, 30),
			ZoneOffset.ofHoursMinutes(0, -30),
			ZoneOffset.ofHoursMinutes(5, 0),
			ZoneOffset.ofHoursMinutes(5, 30)
		);
		//@formatter:on

		for (ZoneOffset offset : offsets) {
			PartialDate date = builder().offset(offset).build();
			assertEquals(offset, date.getUtcOffset());
		}
	}

	@Test
	void hasDateComponent() {
		assertTrue(builder().year(1980).build().hasDateComponent());
		assertFalse(builder().hour(5).build().hasDateComponent());
	}

	@Test
	void hasTimeComponent() {
		assertFalse(builder().year(1980).build().hasTimeComponent());
		assertTrue(builder().hour(5).build().hasTimeComponent());
	}

	@Test
	void equals_contract() {
		EqualsVerifier.forClass(PartialDate.class).usingGetClass().verify();
	}

	private static void assertToISO8601(PartialDate.Builder dateBuilder, String expectedBasic, String expectedExtended) {
		PartialDate date = dateBuilder.build();
		assertEquals(expectedBasic, date.toISO8601(false));
		assertEquals(expectedExtended, date.toISO8601(true));
	}

	private static void assertParse(String input, PartialDate.Builder expectedBuilder) {
		PartialDate expected = expectedBuilder.build();
		PartialDate actual = PartialDate.parse(input);
		assertEquals(expected, actual);
	}
}
