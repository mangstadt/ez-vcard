package ezvcard.io.scribe;

import org.junit.jupiter.api.Test;

import ezvcard.io.json.JCardValue;
import ezvcard.property.TextListProperty;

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
class ListPropertyScribeTest {
	private final ListPropertyScribeImpl scribe = new ListPropertyScribeImpl();
	private final Sensei<TextListProperty> sensei = new Sensei<>(scribe);

	private final TextListProperty empty = new TextListProperty();
	private final TextListProperty emptyValues = new TextListProperty();
	{
		emptyValues.getValues().add("");
		emptyValues.getValues().add("");
	}
	private final TextListProperty one = new TextListProperty();
	{
		one.getValues().add("one");
	}

	private final TextListProperty two = new TextListProperty();
	{
		two.getValues().add("one");
		two.getValues().add("two");
	}

	@Test
	void writeText() {
		sensei.assertWriteText(empty).run("");
		sensei.assertWriteText(emptyValues).run(",");
		sensei.assertWriteText(one).run("one");
		sensei.assertWriteText(two).run("one,two");
	}

	@Test
	void writeText_escape() {
		TextListProperty property = new TextListProperty();
		property.getValues().add("a\\,b");

		sensei.assertWriteText(property).run("a\\\\\\,b");
	}

	@Test
	void writeXml() {
		//@formatter:off
		sensei.assertWriteXml(empty).run(
		"<text/>");

		sensei.assertWriteXml(emptyValues).run(
		"<text></text>" +
		"<text></text>");
		
		sensei.assertWriteXml(one).run(
		"<text>one</text>");

		sensei.assertWriteXml(two).run(
		"<text>one</text>" +
		"<text>two</text>");
		//@formatter:on
	}

	@Test
	void writeJson() {
		sensei.assertWriteJson(empty).run(JCardValue.single(""));
		sensei.assertWriteJson(emptyValues).run(JCardValue.multi("", ""));
		sensei.assertWriteJson(one).run(JCardValue.multi(one.getValues()));
		sensei.assertWriteJson(two).run(JCardValue.multi(two.getValues()));
	}

	@Test
	void parseText() {
		sensei.assertParseText("").run(empty);
		sensei.assertParseText(",").run(emptyValues);
		sensei.assertParseText("one").run(one);
		sensei.assertParseText("one,two").run(two);
	}

	@Test
	void parseText_escape() {
		TextListProperty property = new TextListProperty();
		property.getValues().add("a\\,b");

		sensei.assertParseText("a\\\\\\,b").run(property);
	}

	@Test
	void parseXml() {
		//@formatter:off
		sensei.assertParseXml("").run(empty);
		sensei.assertParseXml(
		"<text/>").run(empty);

		sensei.assertParseXml(
		"<text>one</text>").run(one);

		sensei.assertParseXml(
		"<text>one</text>" +
		"<text>two</text>").run(two);

		sensei.assertParseXml(
		"<text/>" +
		"<text></text>").run(emptyValues);
		//@formatter:on
	}

	@Test
	void parseJson() {
		JCardValue value = JCardValue.single("");
		sensei.assertParseJson(value).run(empty);

		value = JCardValue.multi("", "");
		sensei.assertParseJson(value).run(emptyValues);

		value = JCardValue.single("one");
		sensei.assertParseJson(value).run(one);

		value = JCardValue.multi("one", "two");
		sensei.assertParseJson(value).run(two);
	}

	private static class ListPropertyScribeImpl extends ListPropertyScribe<TextListProperty> {
		private ListPropertyScribeImpl() {
			super(TextListProperty.class, "LIST");
		}

		@Override
		protected TextListProperty _newInstance() {
			return new TextListProperty();
		}
	}
}
