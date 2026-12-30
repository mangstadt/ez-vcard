package ezvcard.util;

import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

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
 * Helper class for dealing with strings.
 * @author Michael Angstadt
 */
public final class StringUtils {
	/**
	 * The local computer's newline character sequence.
	 */
	public static final String NEWLINE = System.lineSeparator();

	/**
	 * Creates a copy of the given map, converting its keys and values to
	 * lowercase.
	 * @param map the map
	 * @return the copy with lowercase keys and values
	 */
	static Map<String, String> mapToLowercase(Map<String, String> map) {
		Map<String, String> lowerMap = new HashMap<>(map.size());
		map.forEach((key, value) -> lowerMap.put(toLowerCase(key), toLowerCase(value)));
		return lowerMap;
	}

	private static String toLowerCase(String s) {
		return (s == null) ? null : s.toLowerCase();
	}

	/**
	 * Compares two strings using case-insensitive equality, also checking for
	 * null.
	 * @param a the first string (can be null)
	 * @param b the second string (can be null)
	 * @return true if they are equal, false if not
	 */
	public static boolean equalsIgnoreCase(String a, String b) {
		return (a == null) ? b == null : a.equalsIgnoreCase(b);
	}

	/**
	 * Compares two string-based maps using case-insensitive equality, also
	 * checking for null.
	 * @param a the first map (can be null)
	 * @param b the second map (can be null)
	 * @return true if they are equal, false if not
	 */
	public static boolean equalsIgnoreCase(Map<String, String> a, Map<String, String> b) {
		if (a == null) return b == null;
		if (b == null) return a == null;
		if (a.size() != b.size()) return false;

		return mapToLowercase(a).equals(mapToLowercase(b));
	}

	/**
	 * Compares two lists of strings using case-insensitive equality and
	 * ignoring order. Also checks for null.
	 * @param a the first list (can be null)
	 * @param b the second list (can be null)
	 * @return true if they are equal, false if not
	 */
	public static boolean equalsIgnoreCaseIgnoreOrder(List<String> a, List<String> b) {
		if (a == null) return b == null;
		if (b == null) return a == null;
		if (a.size() != b.size()) return false;

		return listToLowerCaseAndSort(a).equals(listToLowerCaseAndSort(b));
	}

	private static List<String> listToLowerCaseAndSort(List<String> values) {
		//@formatter:off
		return values.stream()
			.map(String::toLowerCase)
			.sorted()
		.collect(Collectors.toList());
		//@formatter:on
	}

	/**
	 * Calls {@link Objects#hash}, replacing all String objects with lowercase
	 * versions.
	 * @param objects the objects to hash
	 * @return the hash code
	 */
	public static int hashIgnoreCase(Object... objects) {
		//@formatter:off
		IntStream.range(0, objects.length)
			.filter(i -> objects[i] instanceof String)
		.forEach(i -> objects[i] = ((String) objects[i]).toLowerCase());
		//@formatter:on

		return Objects.hash(objects);
	}

	/**
	 * Generates a case-insensitive hash code of a string-based map.
	 * @param map the map (can be null)
	 * @return the hash code or 0 if the map is null
	 */
	public static int hashIgnoreCase(Map<String, String> map) {
		return (map == null) ? 0 : mapToLowercase(map).hashCode();
	}

	/**
	 * Determines if the given string starts with the given prefix using
	 * case-insensitive comparison.
	 * @param string the string
	 * @param prefix the prefix
	 * @return true if it starts with the prefix, false if not
	 */
	public static boolean startsWithIgnoreCase(String string, String prefix) {
		if (prefix.length() > string.length()) {
			return false;
		}

		String actual = string.substring(0, prefix.length());
		return actual.equalsIgnoreCase(prefix);
	}

	/**
	 * <p>
	 * Decodes a base64 string, silently ignoring all invalid characters.
	 * </p>
	 * <p>
	 * Some vCard producers use multiple whitespace characters to indent folded
	 * base64 values. According to the 3.0 and 4.0 specs, these extra characters
	 * are to be considered part of the property value, so whitespace characters
	 * could be scattered throughout the string.
	 * </p>
	 * <p>
	 * Whitespace characters are not valid base64 characters.
	 * {@link Base64#getMimeDecoder} returns a decoder that silently ignores all
	 * invalid characters. It can still throw an exception for other reasons
	 * though.
	 * </p>
	 * <p>
	 * See the {@link Base64} class javadoc for descriptions of the different
	 * decoders.
	 * </p>
	 * @param encoded the base64-encoded value
	 * @return the decoded value
	 * @throws IllegalArgumentException if there is a problem decoding the value
	 */
	public static byte[] decodeBase64Lenient(String encoded) throws IllegalArgumentException {
		return Base64.getMimeDecoder().decode(encoded);
	}

	/**
	 * Encodes the given data in base64.
	 * @param data the data
	 * @return the base64 string
	 */
	public static String encodeBase64(byte[] data) {
		return Base64.getEncoder().encodeToString(data);
	}

	private static final Pattern hexPattern = Pattern.compile("(?i)(?:%[0-9a-f]{2})+");

	/**
	 * Decodes escaped characters in a URI parameter value.
	 * @param value the parameter value
	 * @return the decoded value
	 */
	public static String decodeUriParameterValue(String value) {
		Matcher m = hexPattern.matcher(value);
		StringBuffer sb = null;

		while (m.find()) {
			if (sb == null) {
				sb = new StringBuffer(value.length());
			}

			/*
			 * Escape special regex characters like backslashes and dollar
			 * signs.
			 */
			String replacement = Matcher.quoteReplacement(decodeHex(m.group()));

			m.appendReplacement(sb, replacement);
		}

		return (sb == null) ? value : m.appendTail(sb).toString();
	}

	/**
	 * Decodes a sequence of percent-encoded bytes.
	 * @param encoded the percent-encoded bytes (e.g. "%c3%a9")
	 * @return the decoded string
	 */
	private static String decodeHex(String encoded) {
		byte[] bytes = new byte[encoded.length() / 3];
		for (int i = 0; i < bytes.length; i++) {
			int start = i * 3 + 1;
			bytes[i] = (byte) Integer.parseInt(encoded.substring(start, start + 2), 16);
		}

		try {
			return StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString();
		} catch (CharacterCodingException e) {
			//previous versions of this library did not use UTF-8 (e.g. "%e9")
			return new String(bytes, StandardCharsets.ISO_8859_1);
		}
	}

	private StringUtils() {
		//hide
	}
}
