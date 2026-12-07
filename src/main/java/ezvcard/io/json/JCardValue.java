package ezvcard.io.json;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import ezvcard.property.Categories;
import ezvcard.property.Note;
import ezvcard.property.StructuredName;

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
 * Holds the data type and value of a jCard property.
 * @author Michael Angstadt
 */
public class JCardValue {
	private final List<JsonValue> values;

	/**
	 * Creates a new jCard value.
	 * @param values the values
	 */
	public JCardValue(List<JsonValue> values) {
		this.values = Collections.unmodifiableList(values);
	}

	/**
	 * Creates a new jCard value.
	 * @param values the values
	 */
	public JCardValue(JsonValue... values) {
		this.values = Arrays.asList(values); //unmodifiable
	}

	/**
	 * Creates a single-valued value.
	 * @param value the value
	 * @return the jCard value
	 */
	public static JCardValue single(Object value) {
		return new JCardValue(new JsonValue(value));
	}

	/**
	 * Creates a multi-valued value.
	 * @param values the values
	 * @return the jCard value
	 */
	public static JCardValue multi(Object... values) {
		return multi(Arrays.asList(values));
	}

	/**
	 * Creates a multi-valued value.
	 * @param values the values
	 * @return the jCard value
	 */
	public static JCardValue multi(List<?> values) {
		//@formatter:off
		return new JCardValue(values.stream()
			.map(JsonValue::new)
		.collect(Collectors.toList()));
		//@formatter:on
	}

	/**
	 * <p>
	 * Creates a structured value.
	 * </p>
	 * <p>
	 * This method accepts a vararg of {@link Object} instances. {@link List}
	 * objects will be treated as multi-valued components. Null objects will be
	 * treated as empty components.
	 * </p>
	 * @param values the values
	 * @return the jCard value
	 */
	public static JCardValue structured(Object... values) {
		//@formatter:off
		return structured(Arrays.stream(values)
			.map(value -> (value instanceof List) ? (List<?>) value : Collections.singletonList(value))
		.collect(Collectors.toList()));
		//@formatter:on
	}

	/**
	 * Creates a structured value.
	 * @param values the values
	 * @return the jCard value
	 */
	public static JCardValue structured(List<List<?>> values) {
		List<JsonValue> array = values.stream().map(list -> {
			if (list.isEmpty()) {
				return new JsonValue("");
			}

			if (list.size() == 1) {
				Object value = list.get(0);
				if (value == null) {
					value = "";
				}
				return new JsonValue(value);
			}

			//@formatter:off
			return new JsonValue(list.stream()
				.map(value -> (value == null) ? "" : value)
				.map(JsonValue::new)
			.collect(Collectors.toList()));
			//@formatter:on
		}).collect(Collectors.toList());

		return new JCardValue(new JsonValue(array));
	}

	/**
	 * Gets all the JSON values.
	 * @return the JSON values
	 */
	public List<JsonValue> getValues() {
		return values;
	}

	/**
	 * Gets the value of a single-valued property (such as {@link Note}).
	 * @return the value or empty string if not found
	 */
	public String asSingle() {
		if (values.isEmpty()) {
			return "";
		}

		JsonValue first = values.get(0);
		if (isNullOrSingleValue(first)) {
			return singleJsonValueToString(first);
		}

		//get the first element of the array
		List<JsonValue> array = first.getArray();
		if (array != null && !array.isEmpty()) {
			Object obj = array.get(0).getValue();
			if (obj != null) {
				return obj.toString();
			}
		}

		return "";
	}

	/**
	 * Gets the value of a structured property (such as {@link StructuredName}).
	 * @return the values or empty list if not found
	 */
	public List<List<String>> asStructured() {
		return new StructuredValueConverter().convert();
	}

	private class StructuredValueConverter {
		public List<List<String>> convert() {
			if (values.isEmpty()) {
				return Collections.emptyList();
			}

			JsonValue first = values.get(0);

			//["gender", {}, "text", ["M", "text"] ]
			List<JsonValue> array = first.getArray();
			if (array != null) {
				return fromArray(array);
			}

			//get the first value if it's not enclosed in an array
			//["gender", {}, "text", "M"]
			Object obj = first.getValue();
			if (obj != null) {
				return Collections.singletonList(fromValue(obj));
			}

			//["gender", {}, "text", null]
			if (first.isNull()) {
				return Collections.singletonList(fromNull());
			}

			return Collections.emptyList();
		}

		private List<List<String>> fromArray(List<JsonValue> array) {
			//@formatter:off
			return array.stream()
				.filter(value -> !value.isObject())
				.map(this::fromArrayValue)
			.collect(Collectors.toList());
			//@formatter:on
		}

		private List<String> fromArrayValue(JsonValue value) {
			if (value.isNull()) {
				return fromNull();
			}

			Object obj = value.getValue();
			if (obj != null) {
				return fromValue(obj);
			}

			//@formatter:off
			List<String> component = value.getArray().stream()
				.filter(JCardValue.this::isNullOrSingleValue)
				.map(JCardValue.this::singleJsonValueToString)
			.collect(Collectors.toList());
			//@formatter:on

			if (component.size() == 1 && component.get(0).isEmpty()) {
				return Collections.emptyList();
			}
			return component;
		}

		private List<String> fromNull() {
			return Collections.emptyList();
		}

		private List<String> fromValue(Object obj) {
			String s = obj.toString();
			return s.isEmpty() ? Collections.emptyList() : Collections.singletonList(s);
		}
	}

	/**
	 * Gets the value of a multi-valued property (such as {@link Categories}).
	 * @return the values or empty list if none of the values are null or single
	 * values
	 */
	public List<String> asMulti() {
		//@formatter:off
		return values.stream()
			.filter(this::isNullOrSingleValue)
			.map(this::singleJsonValueToString)
		.collect(Collectors.toList());
		//@formatter:on
	}

	private boolean isNullOrSingleValue(JsonValue value) {
		return value.isNull() || value.isValue();
	}

	/**
	 * Returns the string version of the JSON value if it's a single value and
	 * an empty string for all other value types.
	 * @param value the JSON value
	 * @return the string value of the single value, or empty string if it's not
	 * a single value
	 */
	private String singleJsonValueToString(JsonValue value) {
		Object obj = value.getValue();
		return (obj == null) ? "" : obj.toString();
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) return true;
		if (obj == null) return false;
		if (getClass() != obj.getClass()) return false;
		JCardValue other = (JCardValue) obj;
		return Objects.equals(values, other.values);
	}

	@Override
	public int hashCode() {
		return Objects.hash(values);
	}
}
