package ezvcard.io.xml;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

import com.github.mangstadt.vinnie.LaciToken;

import ezvcard.VCardDataType;
import ezvcard.VCardVersion;
import ezvcard.util.XmlUtils;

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
 * Wraps xCard functionality around an XML {@link Element} object.
 * @author Michael Angstadt
 */
public class XCardElement {
	private final Document document;
	private final Element element;
	private final VCardVersion version;
	private final String namespace;

	/**
	 * Wraps an existing XML element.
	 * @param element the XML element
	 */
	public XCardElement(Element element) {
		this(element, VCardVersion.V4_0);
	}

	/**
	 * Wraps an existing XML element.
	 * @param element the XML element
	 * @param version the vCard version
	 */
	public XCardElement(Element element, VCardVersion version) {
		this.document = element.getOwnerDocument();
		this.element = element;
		this.version = version;
		namespace = version.getXmlNamespace();
	}

	/**
	 * Gets the value of the first child element with one of the given data
	 * types.
	 * @param dataTypes the data type(s) to look for (null signifies the
	 * "unknown" data type)
	 * @return the value or null if not found
	 */
	public String first(VCardDataType... dataTypes) {
		//@formatter:off
		return Arrays.stream(dataTypes)
			.map(XCardElement::toLocalName)
			.map(this::first)
			.filter(Objects::nonNull)
		.findFirst().orElse(null);
		//@formatter:on
	}

	/**
	 * Gets the value of the first child element with the given name. If there
	 * is only one value element and that element's value is empty, null is
	 * returned.
	 * @param name the name of the element
	 * @return the value or null if not found
	 */
	public String first(String name) {
		/*
		 * Do not use "Stream.findFirst" here. While a single empty element is
		 * considered a null value, multiple empty elements should be considered
		 * to be two "empty string" values. We need to retrieve the entire list
		 * of elements to determine this.
		 */
		List<String> values = all(name);
		return values.isEmpty() ? null : values.get(0);
	}

	/**
	 * Gets all the values of a given data type. If there is only one child
	 * element and that element's value is empty, an empty list is returned.
	 * @param dataType the data type to look for
	 * @return the values
	 */
	public List<String> all(VCardDataType dataType) {
		String dataTypeStr = toLocalName(dataType);
		return all(dataTypeStr);
	}

	/**
	 * Gets the value of all child elements that have the given name. If there
	 * is only one child element and that element's value is empty, an empty
	 * list is returned.
	 * @param localName the element name
	 * @return the values of the child elements
	 */
	public List<String> all(String localName) {
		//@formatter:off
		List<String> values = children()
			.filter(child -> localName.equals(child.getLocalName()))
			.filter(child -> namespace.equals(child.getNamespaceURI()))
			.map(Element::getTextContent)
		.collect(Collectors.toList());
		//@formatter:on

		/*
		 * xCard's Relax NG schema requires each property to have one-or-more
		 * value elements. Therefore, a single empty element is treated as
		 * "null" or "empty list" instead of "empty string" or
		 * "list with one empty string".
		 */
		if (values.size() == 1 && values.get(0).isEmpty()) {
			return Collections.emptyList();
		}

		return values;
	}

	/**
	 * Adds a value.
	 * @param dataType the data type or null for the "unknown" data type
	 * @param value the value
	 * @return the created element
	 */
	public Element append(VCardDataType dataType, String value) {
		String dataTypeStr = toLocalName(dataType);
		return append(dataTypeStr, value);
	}

	/**
	 * Adds a child element.
	 * @param name the name of the child element
	 * @param value the value of the child element.
	 * @return the created element
	 */
	public Element append(String name, String value) {
		Element child = document.createElementNS(namespace, name);
		child.setTextContent(value);
		element.appendChild(child);
		return child;
	}

	/**
	 * Adds multiple child elements, each with the same name. If the given value
	 * list is empty, a single empty child element will be appended.
	 * @param name the name for all the child elements
	 * @param values the values of each child element
	 * @return the created elements
	 */
	public List<Element> append(String name, Collection<String> values) {
		/*
		 * xCard's Relax NG schema requires each property to have one-or-more
		 * value elements. Therefore, a single empty value element is written if
		 * a property does not have any values.
		 */
		Collection<String> list = values.isEmpty() ? Arrays.asList((String) null) : values;

		//@formatter:off
		return list.stream()
			.map(value -> append(name, value))
		.collect(Collectors.toList());
		//@formatter:on
	}

	/**
	 * Gets the owner document.
	 * @return the owner document
	 */
	public Document document() {
		return document;
	}

	/**
	 * Gets the wrapped XML element.
	 * @return the wrapped XML element
	 */
	public Element element() {
		return element;
	}

	/**
	 * Gets the vCard version.
	 * @return the vCard version
	 */
	public VCardVersion version() {
		return version;
	}

	/**
	 * Gets the child elements of the XML element.
	 * @return the child elements
	 */
	private Stream<Element> children() {
		return XmlUtils.toElementStream(element.getChildNodes());
	}

	/**
	 * Finds the first child element that has the xCard namespace and returns
	 * its data type and value. If no such element is found, the parent
	 * {@link XCardElement}'s text content, along with a null data type, is
	 * returned.
	 * @return the value and data type
	 */
	public XCardValue firstValue() {
		String elementNamespace = version.getXmlNamespace();

		//@formatter:off
		return children()
			.filter(child -> elementNamespace.equals(child.getNamespaceURI()))
			.filter(child -> !isParametersElement(child))
			.map(child -> {
				VCardDataType dataType = toDataType(child.getLocalName());
				String value = child.getTextContent();
				return new XCardValue(dataType, value);
			})
		.findFirst().orElseGet(() -> new XCardValue(null, getTextContentWithoutParameters()));
		//@formatter:on
	}

	private String getTextContentWithoutParameters() {
		Element copy = (Element) element.cloneNode(true);

		//@formatter:off
		XmlUtils.toElementStream(copy.getChildNodes())
			.filter(this::isParametersElement)
			.collect(Collectors.toList())
		.forEach(copy::removeChild);
		//@formatter:on

		return copy.getTextContent();
	}

	private boolean isParametersElement(Element child) {
		return namespace.equals(child.getNamespaceURI()) && "parameters".equals(child.getLocalName());
	}

	/**
	 * Gets the appropriate XML local name of a {@link VCardDataType} object.
	 * @param dataType the data type or null for "unknown"
	 * @return the local name (e.g. "text")
	 */
	private static String toLocalName(VCardDataType dataType) {
		return (dataType == null) ? "unknown" : dataType.getName().toLowerCase();
	}

	/**
	 * Converts an XML local name to the appropriate {@link VCardDataType}
	 * object.
	 * @param localName the local name (e.g. "text")
	 * @return the data type or null for "unknown"
	 */
	private static VCardDataType toDataType(String localName) {
		LaciToken dataTypeName = new LaciToken(localName);
		return dataTypeName.equalsIgnoreCase("unknown") ? null : VCardDataType.get(dataTypeName);
	}

	/**
	 * Represents the data type and value of a child element under an
	 * {@link XCardElement}.
	 */
	public static class XCardValue {
		private final VCardDataType dataType;
		private final String value;

		/**
		 * @param dataType the data type or null if "unknown"
		 * @param value the value
		 */
		public XCardValue(VCardDataType dataType, String value) {
			this.dataType = dataType;
			this.value = value;
		}

		/**
		 * Gets the data type
		 * @return the data type or null if "unknown"
		 */
		public VCardDataType getDataType() {
			return dataType;
		}

		/**
		 * Get the value.
		 * @return the value
		 */
		public String getValue() {
			return value;
		}
	}
}
