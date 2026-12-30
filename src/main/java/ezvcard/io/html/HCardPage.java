package ezvcard.io.html;

import java.io.IOException;
import java.io.OutputStream;
import java.io.StringWriter;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.Temporal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import ezvcard.Ezvcard;
import ezvcard.VCard;
import ezvcard.io.scribe.ScribeIndex;
import ezvcard.parameter.ImageType;
import ezvcard.property.Photo;
import ezvcard.util.DataUri;
import ezvcard.util.Utf8Streams;
import ezvcard.util.VCardDateFormat;
import ezvcard.util.VCardFloatFormatter;
import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateException;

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
 * <p>
 * Writes {@link VCard} objects to a templated HTML page (hCard format).
 * </p>
 * <p>
 * <b>Example:</b>
 * </p>
 * 
 * <pre class="brush:java">
 * VCard vcard1 = ...
 * VCard vcard2 = ...
 * 
 * HCardPage page = new HCardPage();
 * page.add(vcard1);
 * page.add(vcard2);
 * 
 * File file = new File("hcard.html");
 * page.write(file);
 * </pre>
 * @author Michael Angstadt
 * @see <a
 * href="http://microformats.org/wiki/hcard">http://microformats.org/wiki/hcard</a>
 */
public class HCardPage {
	private final Template template;
	private final List<VCard> vcards = new ArrayList<>();

	/**
	 * Creates a new hCard page that uses the default template.
	 */
	public HCardPage() {
		Configuration cfg = new Configuration(Configuration.VERSION_2_3_23);
		cfg.setClassForTemplateLoading(HCardPage.class, "");
		cfg.setLocalizedLookup(false);
		cfg.setWhitespaceStripping(true);
		try {
			template = cfg.getTemplate("hcard-template.html");
		} catch (IOException e) {
			//should never be thrown because it's always on the classpath
			throw new UncheckedIOException(e);
		}
	}

	/**
	 * Creates a new hCard page using a custom template. See the <a href=
	 * "https://github.com/mangstadt/ez-vcard/blob/master/src/main/resources/ezvcard/io/html/hcard-template.html"
	 * >default template</a> for an example.
	 * @param template the template to use
	 */
	public HCardPage(Template template) {
		this.template = template;
	}

	/**
	 * Adds a vCard to the HTML page.
	 * @param vcard the vCard to add
	 */
	public void add(VCard vcard) {
		vcards.add(vcard);
	}

	/**
	 * Writes the HTML document to a string.
	 * @return the HTML document
	 * @throws TemplateException if there's a problem processing the template
	 */
	public String write() throws TemplateException {
		StringWriter sw = new StringWriter();
		try {
			write(sw);
		} catch (IOException e) {
			//should never thrown because we're writing to a string
			throw new UncheckedIOException(e);
		}
		return sw.toString();
	}

	/**
	 * Writes the HTML document to an output stream (using UTF-8).
	 * @param out the output stream
	 * @throws IOException if there's a problem writing to the output stream
	 * @throws TemplateException if there's a problem processing the template
	 */
	public void write(OutputStream out) throws IOException, TemplateException {
		write(Utf8Streams.writer(out));
	}

	/**
	 * Writes the HTML document to a file (using UTF-8).
	 * @param file the file
	 * @throws IOException if there's a problem writing to the file
	 * @throws TemplateException if there's a problem processing the template
	 */
	public void write(Path file) throws IOException, TemplateException {
		try (Writer writer = Utf8Streams.writer(file)) {
			write(writer);
		}
	}

	/**
	 * Writes the HTML document to a writer.
	 * @param writer the writer
	 * @throws IOException if there's a problem writing to the writer
	 * @throws TemplateException if there's a problem processing the template
	 */
	public void write(Writer writer) throws IOException, TemplateException {
		Map<String, Object> map = new HashMap<>();
		map.put("vcards", vcards);
		map.put("utils", new TemplateUtils());
		map.put("translucentBg", readImage("translucent-bg.png", ImageType.PNG));
		map.put("noProfile", readImage("no-profile.png", ImageType.PNG));
		map.put("ezVCardVersion", Ezvcard.VERSION);
		map.put("ezVCardUrl", Ezvcard.URL);
		map.put("scribeIndex", new ScribeIndex());

		template.process(map, writer);
		writer.flush();
	}

	/**
	 * Reads an image from the classpath.
	 * @param name the file name, relative to this class
	 * @param mediaType the media type of the image
	 * @return the image
	 * @throws IOException if there's a problem reading the image
	 */
	private Photo readImage(String name, ImageType mediaType) throws IOException {
		return new Photo(getClass().getResourceAsStream(name), mediaType);
	}

	/**
	 * Utility functions for the freemarker template.
	 */
	public static class TemplateUtils {
		private final Pattern newlineRegex = Pattern.compile("\\r\\n|\\r|\\n");
		private final Pattern scriptUrlRegex = Pattern.compile("^(javascript|vbscript):", Pattern.CASE_INSENSITIVE);
		private final VCardFloatFormatter floatFormatter = new VCardFloatFormatter(6);

		public String base64(String contentType, byte[] data) {
			return new DataUri(contentType, data).toString();
		}

		public String lineBreaks(String value) {
			return newlineRegex.matcher(value).replaceAll("<br />");
		}

		/**
		 * Determines whether a URL can be used as a link. URLs that execute
		 * scripts are not safe.
		 * @param url the URL
		 * @return true if it is safe to use as a link, false if not
		 */
		public boolean isSafeUrl(String url) {
			/*
			 * Web browsers ignore whitespace and control characters inside of
			 * and in front of the URL scheme.
			 */
			String normalized = url.replaceAll("[\\x00-\\x20\\x7f-\\xa0]", "");
			return !scriptUrlRegex.matcher(normalized).find();
		}

		public String format(Temporal temporal, String format) {
			return format(temporal, format, ZoneOffset.UTC);
		}

		public String formatLocal(Temporal temporal, String format) {
			return format(temporal, format, ZoneId.systemDefault());
		}

		private String format(Temporal temporal, String format, ZoneId offset) {
			if (temporal instanceof Instant) {
				temporal = ((Instant) temporal).atZone(offset);
			}
			return DateTimeFormatter.ofPattern(format).format(temporal);
		}

		public String format(ZoneOffset offset) {
			return VCardDateFormat.BASIC.format(offset);
		}

		public String format(Double d) {
			return floatFormatter.format(d);
		}
	}
}
