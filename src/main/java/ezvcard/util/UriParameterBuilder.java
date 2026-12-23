package ezvcard.util;

import java.nio.charset.StandardCharsets;
import java.util.BitSet;
import java.util.function.Function;
import java.util.stream.IntStream;
import java.util.stream.Stream;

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
 * Builds strings of parameter name/value pairs for GEO and TEL URIs.
 * @author Michael Angstadt
 */
public class UriParameterBuilder {
	/**
	 * The characters which are allowed to exist unencoded inside of a GEO
	 * parameter name or value.
	 */
	private static final BitSet allowedCharactersGeo = new BitSet(128);
	static {
		//@formatter:off
		Stream.of(
			IntStream.rangeClosed('0', '9'),
			IntStream.rangeClosed('A', 'Z'),
			IntStream.rangeClosed('a', 'z'),
			"!$&'()*+-.:[]_~".chars())
		.flatMapToInt(Function.identity())
		.forEach(allowedCharactersGeo::set);
		//@formatter:on
	}

	/**
	 * The characters which are allowed to exist unencoded inside of a TEL
	 * parameter name or value.
	 */
	private static final BitSet allowedCharactersTel = (BitSet) allowedCharactersGeo.clone();
	static {
		allowedCharactersTel.set('/');
	}

	private final BitSet allowedCharacters;
	private StringBuilder sb;

	private UriParameterBuilder(BitSet allowedCharacters) {
		this.allowedCharacters = allowedCharacters;
	}

	/**
	 * Creates a parameter builder for a TEL URI.
	 * @return the parameter builder
	 */
	public static UriParameterBuilder tel() {
		return new UriParameterBuilder(allowedCharactersTel);
	}

	/**
	 * Creates a parameter builder for a GEO URI.
	 * @return the parameter builder
	 */
	public static UriParameterBuilder geo() {
		return new UriParameterBuilder(allowedCharactersGeo);
	}

	/**
	 * Appends a parameter.
	 * @param name the parameter name
	 * @param value the parameter value
	 * @return this
	 */
	public UriParameterBuilder appendParameter(String name, String value) {
		/*
		 * Parameters are probably rarely ever used IRL, so lazily instantiate
		 * the string builder.
		 */
		if (sb == null) {
			sb = new StringBuilder();
		}

		sb.append(';');
		encode(name);
		sb.append('=');
		encode(value);
		return this;
	}

	private void encode(String value) {
		/*
		 * RFC 3966 and RFC 3986 require non-ASCII characters to be converted
		 * to UTF-8 before they are percent-encoded.
		 */
		for (byte b : value.getBytes(StandardCharsets.UTF_8)) {
			int c = b & 0xff;
			if (allowedCharacters.get(c)) {
				sb.append((char) c);
			} else {
				String hex = Integer.toString(c, 16);
				sb.append('%');
				if (hex.length() == 1) {
					/*
					 * Pad to two hex digits so the escape can be parsed back
					 * (e.g. tab => "%09", not "%9")
					 */
					sb.append('0');
				}
				sb.append(hex);
			}
		}
	}

	/**
	 * Returns the string of parameter name/value pairs. Always begins with a
	 * semicolon, unless no parameters were appended.
	 * @return the parameter string
	 */
	public String toString() {
		return (sb == null) ? "" : sb.toString();
	}
}
