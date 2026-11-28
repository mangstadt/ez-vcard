package ezvcard.property;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;

import org.junit.jupiter.api.Test;

import ezvcard.parameter.UrlType;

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
class UrlTest {
	@Test
	void type_parameter() {
		Url property = new Url("https://www.google.com");
		assertNull(property.getType());
		assertTrue(property.getTypes().isEmpty());

		property.setType(UrlType.WORK);
		assertEquals(UrlType.WORK, property.getType());
		assertEquals(Arrays.asList(UrlType.WORK), property.getTypes());

		UrlType blog = UrlType.get("x-blog");
		property.getTypes().add(blog);
		assertEquals(UrlType.WORK, property.getType());
		assertEquals(Arrays.asList(UrlType.WORK, blog), property.getTypes());

		property.setType(UrlType.HOME);
		assertEquals(UrlType.HOME, property.getType());
		assertEquals(Arrays.asList(UrlType.HOME), property.getTypes());

		property.setType(null);
		assertNull(property.getType());
		assertTrue(property.getTypes().isEmpty());
	}
}
