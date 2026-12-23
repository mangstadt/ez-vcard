package ezvcard.io.scribe;

import static ezvcard.VCardDataType.DATE;
import static ezvcard.VCardDataType.DATE_TIME;
import static ezvcard.VCardDataType.TEXT;
import static ezvcard.VCardVersion.V2_1;
import static ezvcard.VCardVersion.V3_0;
import static ezvcard.VCardVersion.V4_0;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.Temporal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import ezvcard.io.scribe.Sensei.Check;
import ezvcard.property.DateOrTimeProperty;
import ezvcard.util.DefaultTimezoneRule;
import ezvcard.util.PartialDate;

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
class DateOrTimePropertyScribeTest {
	@RegisterExtension
	public static final DefaultTimezoneRule tzRule = new DefaultTimezoneRule(1, 0);

	private final DateOrTimeScribeImpl scribe = new DateOrTimeScribeImpl();
	private final Sensei<DateOrTimePropertyImpl> sensei = new Sensei<>(scribe);

	private final LocalDate date = LocalDate.of(1980, 6, 5);
	private final String dateStr = "19800605";
	private final String dateExtendedStr = "1980-06-05";

	private final OffsetDateTime dateTime = OffsetDateTime.of(1980, 6, 5, 13, 10, 20, 0, ZoneOffset.ofHours(1));
	private final String dateTimeStr = dateStr + "T131020+0100";
	private final String dateTimeExtendedStr = dateExtendedStr + "T13:10:20+01:00";

	private final PartialDate partialDate = PartialDate.builder().month(6).date(5).build();
	private final PartialDate partialTime = PartialDate.builder().hour(12).build();
	private final PartialDate partialDateTime = PartialDate.builder().month(6).date(5).hour(13).minute(10).second(20).build();

	private final String text = "Sometime in, ;1980;";
	private final String textEscaped = "Sometime in\\, \\;1980\\;";

	private final DateOrTimePropertyImpl withDate = new DateOrTimePropertyImpl();
	{
		withDate.setDate(date);
	}
	private final DateOrTimePropertyImpl withDateTime = new DateOrTimePropertyImpl();
	{
		withDateTime.setDate(dateTime);
	}
	private final DateOrTimePropertyImpl withPartialDate = new DateOrTimePropertyImpl();
	{
		withPartialDate.setPartialDate(partialDate);
	}
	private final DateOrTimePropertyImpl withPartialTime = new DateOrTimePropertyImpl();
	{
		withPartialTime.setPartialDate(partialTime);
	}
	private final DateOrTimePropertyImpl withPartialDateTime = new DateOrTimePropertyImpl();
	{
		withPartialDateTime.setPartialDate(partialDateTime);
	}
	private final DateOrTimePropertyImpl withText = new DateOrTimePropertyImpl();
	{
		withText.setText(text);
	}
	private final DateOrTimePropertyImpl empty = new DateOrTimePropertyImpl();

	@Test
	void dataType() {
		sensei.assertDataType(withDate).versions(V2_1, V3_0).run(null);
		sensei.assertDataType(withDate).versions(V4_0).run(DATE);
		sensei.assertDataType(withDateTime).versions(V2_1, V3_0).run(null);
		sensei.assertDataType(withDateTime).versions(V4_0).run(DATE_TIME);
		sensei.assertDataType(withPartialDate).versions(V2_1, V3_0).run(null);
		sensei.assertDataType(withPartialDate).versions(V4_0).run(DATE);
		sensei.assertDataType(withPartialTime).versions(V2_1, V3_0).run(null);
		sensei.assertDataType(withPartialTime).versions(V4_0).run(DATE_TIME);
		sensei.assertDataType(withPartialDateTime).versions(V2_1, V3_0).run(null);
		sensei.assertDataType(withPartialDateTime).versions(V4_0).run(DATE_TIME);
		sensei.assertDataType(withText).versions(V2_1, V3_0).run(null);
		sensei.assertDataType(withText).versions(V4_0).run(TEXT);
	}

	@Test
	void writeText() {
		sensei.assertWriteText(withDate).versions(V2_1, V4_0).run(dateStr);
		sensei.assertWriteText(withDate).versions(V3_0).run(dateExtendedStr);
		sensei.assertWriteText(withDateTime).versions(V2_1, V4_0).run(dateTimeStr);
		sensei.assertWriteText(withDateTime).versions(V3_0).run(dateTimeExtendedStr);
		sensei.assertWriteText(withPartialDate).versions(V2_1, V4_0).run(partialDate.toISO8601(false));
		sensei.assertWriteText(withPartialDate).versions(V3_0).run(partialDate.toISO8601(true));
		sensei.assertWriteText(withPartialTime).versions(V2_1, V4_0).run(partialTime.toISO8601(false));
		sensei.assertWriteText(withPartialTime).versions(V3_0).run(partialTime.toISO8601(true));
		sensei.assertWriteText(withPartialDateTime).versions(V2_1, V4_0).run(partialDateTime.toISO8601(false));
		sensei.assertWriteText(withPartialDateTime).versions(V3_0).run(partialDateTime.toISO8601(true));
		sensei.assertWriteText(withText).versions(V2_1, V3_0).run("");
		sensei.assertWriteText(withText).versions(V4_0).run(textEscaped);
		sensei.assertWriteText(empty).run("");
	}

	@Test
	void writeXml() {
		sensei.assertWriteXml(withDate).run("<date>" + dateStr + "</date>");
		sensei.assertWriteXml(withDateTime).run("<date-time>" + dateTimeStr + "</date-time>");
		sensei.assertWriteXml(withPartialDate).run("<date>" + partialDate.toISO8601(false) + "</date>");
		sensei.assertWriteXml(withPartialTime).run("<time>" + partialTime.toISO8601(false) + "</time>");
		sensei.assertWriteXml(withPartialDateTime).run("<date-time>" + partialDateTime.toISO8601(false) + "</date-time>");
		sensei.assertWriteXml(withText).run("<text>" + text + "</text>");
		sensei.assertWriteXml(empty).run("<date-and-or-time/>");
	}

	@Test
	void writeJson() {
		sensei.assertWriteJson(withDate).run(dateExtendedStr);
		sensei.assertWriteJson(withDateTime).run(dateTimeExtendedStr);
		sensei.assertWriteJson(withPartialDate).run(partialDate.toISO8601(true));
		sensei.assertWriteJson(withPartialTime).run(partialTime.toISO8601(true));
		sensei.assertWriteJson(withPartialDateTime).run(partialDateTime.toISO8601(true));
		sensei.assertWriteJson(withText).run(text);
		sensei.assertWriteJson(empty).run("");
	}

	@Test
	void parseText() {
		sensei.assertParseText(dateExtendedStr).run(withDate);
		sensei.assertParseText(dateTimeExtendedStr).run(withDateTime);
		sensei.assertParseText(partialDate.toISO8601(false)).run(withPartialDate);
		sensei.assertParseText(partialTime.toISO8601(false)).run(withPartialTime);
		sensei.assertParseText(partialDateTime.toISO8601(false)).run(withPartialDateTime);

		DateOrTimePropertyImpl withPartialUtc = new DateOrTimePropertyImpl();
		withPartialUtc.setPartialDate(PartialDate.builder().month(6).date(5).hour(13).minute(10).second(20).offset(ZoneOffset.UTC).build());
		sensei.assertParseText("--0605T131020Z").run(withPartialUtc);

		sensei.assertParseText(text).versions(V2_1, V3_0).cannotParse(5);
		sensei.assertParseText(text).versions(V4_0).warnings(6).run(hasText(text));
		sensei.assertParseText(text).versions(V2_1, V3_0).dataType(TEXT).cannotParse(5);
		sensei.assertParseText(text).versions(V4_0).dataType(TEXT).run(withText);
	}

	@Test
	void parseXml() {
		String[] tags = { "date", "date-time", "date-and-or-time" };
		for (String tag : tags) {
			String format = "<" + tag + ">%s</" + tag + ">";
			sensei.assertParseXml(String.format(format, dateStr)).run(withDate);
			sensei.assertParseXml(String.format(format, dateTimeStr)).run(withDateTime);
			sensei.assertParseXml(String.format(format, partialDate.toISO8601(false))).run(withPartialDate);
			sensei.assertParseXml(String.format(format, partialTime.toISO8601(false))).run(withPartialTime);
			sensei.assertParseXml(String.format(format, partialDateTime.toISO8601(false))).run(withPartialDateTime);
			sensei.assertParseXml(String.format(format, "invalid")).warnings(6).run(hasText("invalid"));
		}

		PartialDate hourMinute = PartialDate.builder().hour(10).minute(20).build();
		sensei.assertParseXml("<time>" + partialTime.toISO8601(false) + "</time>").run(withPartialTime);
		sensei.assertParseXml("<time>12</time>").run(withPartialTime);
		sensei.assertParseXml("<time>T1020</time>").run(hasPartialDate(hourMinute));
		sensei.assertParseXml("<time>1020</time>").run(hasPartialDate(hourMinute));
		sensei.assertParseXml("<time>invalid</time>").warnings(6).run(hasText("invalid"));

		sensei.assertParseXml("<text>" + text + "</text>").run(withText);
		sensei.assertParseXml("<date>" + dateStr + "</date><date>invalid</date>").run(withDate); //only considers the first
		sensei.assertParseXml("").cannotParse(0);

	}

	@Test
	void parseJson() {
		sensei.assertParseJson(dateExtendedStr).run(withDate);
		sensei.assertParseJson(dateTimeExtendedStr).run(withDateTime);
		sensei.assertParseJson(partialDate.toISO8601(true)).run(withPartialDate);
		sensei.assertParseJson(partialTime.toISO8601(true)).run(withPartialTime);
		sensei.assertParseJson(partialDateTime.toISO8601(true)).run(withPartialDateTime);
		sensei.assertParseJson(text).warnings(6).run(withText);
		sensei.assertParseJson(text).dataType(TEXT).run(withText);
	}

	@Test
	void parseHtml() {
		sensei.assertParseHtml("<time datetime=\"" + dateExtendedStr + "\">June 5, 1980</time>").run(withDate);
		sensei.assertParseHtml("<time>" + dateExtendedStr + "</time>").run(withDate);
		sensei.assertParseHtml("<div>" + dateExtendedStr + "</div>").run(withDate);
		sensei.assertParseHtml("<time>June 5, 1980</time>").cannotParse(5);
	}

	private static class DateOrTimeScribeImpl extends DateOrTimePropertyScribe<DateOrTimePropertyImpl> {
		public DateOrTimeScribeImpl() {
			super(DateOrTimePropertyImpl.class, "DATETIME");
		}

		@Override
		protected DateOrTimePropertyImpl newInstance(String text) {
			DateOrTimePropertyImpl property = new DateOrTimePropertyImpl();
			property.setText(text);
			return property;
		}

		@Override
		protected DateOrTimePropertyImpl newInstance(Temporal date) {
			DateOrTimePropertyImpl property = new DateOrTimePropertyImpl();
			property.setDate(date);
			return property;
		}

		@Override
		protected DateOrTimePropertyImpl newInstance(PartialDate partialDate) {
			DateOrTimePropertyImpl property = new DateOrTimePropertyImpl();
			property.setPartialDate(partialDate);
			return property;
		}
	}

	private static class DateOrTimePropertyImpl extends DateOrTimeProperty {
		public DateOrTimePropertyImpl() {
			super((Temporal) null);
		}
	}

	private Check<DateOrTimePropertyImpl> hasPartialDate(PartialDate partialDate) {
		return property -> {
			assertNull(property.getDate());
			assertEquals(partialDate, property.getPartialDate());
			assertNull(property.getText());
		};
	}

	private Check<DateOrTimePropertyImpl> hasText(final String text) {
		return property -> {
			assertNull(property.getDate());
			assertNull(property.getPartialDate());
			assertEquals(text, property.getText());
		};
	}
}
