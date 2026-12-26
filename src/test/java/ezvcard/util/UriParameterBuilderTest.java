package ezvcard.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.function.Consumer;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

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
class UriParameterBuilderTest {
	@Test
	void empty() {
		each(builder -> {
			assertEquals("", builder.toString());
		});
	}

	@Test
	void multiple() {
		each(builder -> {
			builder.appendParameter("one", "1").appendParameter("two", "2");
			assertEquals(";one=1;two=2", builder.toString());
		});
	}

	@Test
	void encode() {
		each(builder -> {
			builder.appendParameter("foo=", "bar=");
			assertEquals(";foo%3d=bar%3d", builder.toString());
		});
	}

	@Test
	void encode_force_double_digit_hex() {
		each(builder -> {
			builder.appendParameter("foo\t", "bar\t");
			assertEquals(";foo%09=bar%09", builder.toString());
		});
	}

	@Test
	void encode_forward_slash() {
		UriParameterBuilder geo = UriParameterBuilder.geo();
		geo.appendParameter("foo", "bar/");
		assertEquals(";foo=bar%2f", geo.toString());

		UriParameterBuilder tel = UriParameterBuilder.tel();
		tel.appendParameter("foo", "bar/");
		assertEquals(";foo=bar/", tel.toString());
	}

	@Test
	void encode_non_ascii() {
		each(builder -> {
			builder.appendParameter("fooů", "barů");
			assertEquals(";foo%c5%af=bar%c5%af", builder.toString());
		});
	}

	private void each(Consumer<UriParameterBuilder> action) {
		Stream.of(UriParameterBuilder.geo(), UriParameterBuilder.tel()).forEach(action);
	}
}
