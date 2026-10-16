package ezvcard.io.scribe;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

import ezvcard.VCardDataType;
import ezvcard.io.scribe.Sensei.Check;
import ezvcard.property.SocialProfile;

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
 * @author MiMoHo
 */
class SocialProfileScribeTest {
	private final SocialProfileScribe scribe = new SocialProfileScribe();
	private final Sensei<SocialProfile> sensei = new Sensei<>(scribe);

	private final String text = "peter,94";
	private final String textEscaped = "peter\\,94";
	private final String uri = "https://example.com/@foo";

	private final SocialProfile withText = new SocialProfile();
	{
		withText.setText(text);
	}
	private final SocialProfile withUri = new SocialProfile(uri);
	private final SocialProfile empty = new SocialProfile();

	@Test
	void dataType() {
		sensei.assertDataType(withText).run(VCardDataType.TEXT);
		sensei.assertDataType(withUri).run(VCardDataType.URI);
		sensei.assertDataType(empty).run(VCardDataType.URI);
	}

	@Test
	void writeText() {
		sensei.assertWriteText(withText).run(textEscaped);
		sensei.assertWriteText(withUri).run(uri);
		sensei.assertWriteText(empty).run("");
	}

	@Test
	void writeXml() {
		sensei.assertWriteXml(withText).run("<text>" + text + "</text>");
		sensei.assertWriteXml(withUri).run("<uri>" + uri + "</uri>");
		sensei.assertWriteXml(empty).run("<uri/>");
	}

	@Test
	void writeJson() {
		sensei.assertWriteJson(withText).run(text);
		sensei.assertWriteJson(withUri).run(uri);
		sensei.assertWriteJson(empty).run("");
	}

	@Test
	void parseText() {
		sensei.assertParseText(textEscaped).dataType(VCardDataType.TEXT).run(hasText(text));
		sensei.assertParseText(uri).dataType(VCardDataType.URI).run(hasUri(uri));
		sensei.assertParseText(uri).run(hasUri(uri));
		sensei.assertParseText("").run(hasUri(""));
	}

	@Test
	void parseText_parameters() {
		//@formatter:off
		sensei.assertParseText(uri).param("SERVICE-TYPE", "Mastodon").param("USERNAME", "The Foo").run(actual -> {
			assertEquals(uri, actual.getUri());
			assertEquals("Mastodon", actual.getServiceType());
			assertEquals("The Foo", actual.getUsername());
		});
		sensei.assertParseText("peter94").dataType(VCardDataType.TEXT).param("SERVICE-TYPE", "SomeSite").run(actual -> {
			assertEquals("peter94", actual.getText());
			assertEquals("SomeSite", actual.getServiceType());
		});
		//@formatter:on
	}

	@Test
	void parseXml() {
		sensei.assertParseXml("<text>" + text + "</text>").run(hasText(text));
		sensei.assertParseXml("<uri>" + uri + "</uri>").run(hasUri(uri));
		sensei.assertParseXml("<text>" + text + "</text><uri>" + uri + "</uri>").run(hasUri(uri));
		sensei.assertParseXml("").cannotParse(0);
	}

	@Test
	void parseHtml() {
		sensei.assertParseHtml("<a href=\"" + uri + "\">@foo</a>").run(hasUri(uri));
		sensei.assertParseHtml("<div>" + uri + "</div>").run(hasUri(uri));
	}

	@Test
	void parseJson() {
		sensei.assertParseJson(text).dataType(VCardDataType.TEXT).run(hasText(text));
		sensei.assertParseJson(uri).dataType(VCardDataType.URI).run(hasUri(uri));

		//use uri data type if set to something other than text or uri
		sensei.assertParseJson(uri).dataType(VCardDataType.LANGUAGE_TAG).run(hasUri(uri));
	}

	private Check<SocialProfile> hasText(final String text) {
		return actual -> {
			assertEquals(text, actual.getText());
			assertNull(actual.getUri());
		};
	}

	private Check<SocialProfile> hasUri(final String uri) {
		return actual -> {
			assertNull(actual.getText());
			assertEquals(uri, actual.getUri());
		};
	}
}
