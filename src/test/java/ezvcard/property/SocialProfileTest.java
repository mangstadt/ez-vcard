package ezvcard.property;

import static ezvcard.property.PropertySensei.assertCopy;
import static ezvcard.property.PropertySensei.assertEqualsMethod;
import static ezvcard.property.PropertySensei.assertNothingIsEqual;
import static ezvcard.property.PropertySensei.assertValidate;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import ezvcard.VCardVersion;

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
class SocialProfileTest {
	private final String text = "peter94";
	private final String uri = "https://example.com/@foo";

	@Test
	void constructors() {
		SocialProfile property = new SocialProfile();
		assertNull(property.getUri());
		assertNull(property.getText());

		property = new SocialProfile(uri);
		assertEquals(uri, property.getUri());
		assertNull(property.getText());
	}

	@Test
	void set_value() {
		SocialProfile property = new SocialProfile(uri);

		property.setText(text);
		assertNull(property.getUri());
		assertEquals(text, property.getText());

		property.setUri(uri);
		assertEquals(uri, property.getUri());
		assertNull(property.getText());
	}

	@Test
	void serviceType() {
		SocialProfile property = new SocialProfile(uri);
		assertNull(property.getServiceType());

		property.setServiceType("Mastodon");
		assertEquals("Mastodon", property.getServiceType());
		assertEquals("Mastodon", property.getParameters().getServiceType());

		property.setServiceType(null);
		assertNull(property.getServiceType());
		assertNull(property.getParameters().getServiceType());
	}

	@Test
	void username() {
		SocialProfile property = new SocialProfile(uri);
		assertNull(property.getUsername());

		property.setUsername("The Foo");
		assertEquals("The Foo", property.getUsername());
		assertEquals("The Foo", property.getParameters().getUsername());

		property.setUsername(null);
		assertNull(property.getUsername());
		assertNull(property.getParameters().getUsername());
	}

	@Test
	void validate() {
		SocialProfile empty = new SocialProfile();
		assertValidate(empty).versions(VCardVersion.V2_1).run(2, 8);
		assertValidate(empty).versions(VCardVersion.V3_0).run(2, 8);
		assertValidate(empty).versions(VCardVersion.V4_0).run(8);

		SocialProfile withUri = new SocialProfile(uri);
		assertValidate(withUri).versions(VCardVersion.V2_1).run(2);
		assertValidate(withUri).versions(VCardVersion.V3_0).run(2);
		assertValidate(withUri).versions(VCardVersion.V4_0).run();

		withUri.setServiceType("Mastodon");
		withUri.setUsername("The Foo");
		assertValidate(withUri).versions(VCardVersion.V4_0).run();

		//text values require a SERVICE-TYPE parameter
		SocialProfile withText = new SocialProfile();
		withText.setText(text);
		assertValidate(withText).versions(VCardVersion.V2_1).run(2, 36);
		assertValidate(withText).versions(VCardVersion.V3_0).run(2, 36);
		assertValidate(withText).versions(VCardVersion.V4_0).run(36);

		withText.setServiceType("SomeSite");
		assertValidate(withText).versions(VCardVersion.V4_0).run();

		//the USERNAME parameter is only allowed with URI values
		withText.setUsername("The Foo");
		assertValidate(withText).versions(VCardVersion.V4_0).run(37);
	}

	@Test
	void toStringValues() {
		SocialProfile property = new SocialProfile(uri);
		assertFalse(property.toStringValues().isEmpty());
	}

	@Test
	void copy() {
		SocialProfile original = new SocialProfile();
		assertCopy(original);

		original = new SocialProfile(uri);
		assertCopy(original);

		original = new SocialProfile();
		original.setText(text);
		assertCopy(original);
	}

	@Test
	void equals() {
		List<VCardProperty> properties = new ArrayList<>();

		SocialProfile property = new SocialProfile();
		properties.add(property);

		property = new SocialProfile("uri");
		properties.add(property);

		property = new SocialProfile("uri2");
		properties.add(property);

		property = new SocialProfile();
		property.setText("text");
		properties.add(property);

		property = new SocialProfile();
		property.setText("text2");
		properties.add(property);

		assertNothingIsEqual(properties);

		//@formatter:off
		assertEqualsMethod(SocialProfile.class)
		.constructor(new Class<?>[]{String.class}, (String)null).test()
		.constructor("uri")
			.test()
			.method("setText", "text").test();
		//@formatter:on
	}
}
