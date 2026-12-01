/*******************************************************************************
 * Copyright (c) 2026 Michele Locati and others.
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *******************************************************************************/

package org.eclipse.wst.xml.xpath2.processor.test;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.xml.parsers.SAXParserFactory;

import junit.framework.AssertionFailedError;
import junit.framework.Test;
import junit.framework.TestSuite;

import org.custommonkey.xmlunit.XMLUnit;
import org.eclipse.core.runtime.Platform;
import org.eclipse.wst.xml.xpath2.processor.DefaultEvaluator;
import org.eclipse.wst.xml.xpath2.processor.DynamicContext;
import org.eclipse.wst.xml.xpath2.processor.DynamicError;
import org.eclipse.wst.xml.xpath2.processor.ResultSequence;
import org.eclipse.wst.xml.xpath2.processor.StaticError;
import org.eclipse.wst.xml.xpath2.processor.XPathParserException;
import org.eclipse.wst.xml.xpath2.processor.XercesLoader;
import org.eclipse.wst.xml.xpath2.processor.ast.XPath;
import org.eclipse.wst.xml.xpath2.processor.internal.function.FnCollection;
import org.eclipse.wst.xml.xpath2.processor.internal.types.QName;
import org.eclipse.wst.xml.xpath2.processor.internal.types.XSString;
import org.w3c.dom.Document;
import org.xml.sax.Attributes;
import org.xml.sax.InputSource;
import org.xml.sax.helpers.DefaultHandler;

/**
 * Runs the XPath 2.0 cases of the W3C XQuery Test Suite, as listed by its
 * catalog. The cases listed in xqts-known-failures.txt are expected to fail.
 */
public class XQTSCatalogTest extends AbstractPsychoPathTest {

	private static final String KNOWN_FAILURES = "xqts-known-failures.txt";

	private static final Pattern CONSTRUCTOR = Pattern.compile("<([\\w:.-]+)>\\s*\\{(.*)\\}\\s*</\\1>", Pattern.DOTALL);

	private static final String INSERT_END = "(: insert-end :)";

	/** the group of the cases for the static typing feature, which is optional and that the processor doesn't have */
	private static final String STATIC_TYPING = "StaticTyping";

	/** the URI of a collection of the catalog is this followed by its ID */
	private static final String COLLECTIONS = "http://www.w3.org/2005/xpath-functions/";

	/** the files of the documents of each collection of the catalog, by ID */
	private static Map<String, List<String>> collections;

	private Case testCase;
	private boolean knownFailure;

	public static Test suite() throws Exception {
		TestSuite suite = new TestSuite("XQTS catalog");
		Set<String> known = readKnownFailures();
		for (Case c : readCatalog()) {
			XQTSCatalogTest test = new XQTSCatalogTest();
			test.setName(c.name);
			test.testCase = c;
			test.knownFailure = known.remove(c.name);
			suite.addTest(test);
		}
		for (String name : known) {
			suite.addTest(TestSuite.warning(name + " is in " + KNOWN_FAILURES + " but not in the catalog"));
		}
		return suite;
	}

	protected void runTest() throws Throwable {
		String problem;
		try {
			problem = check(testCase);
		} catch (AssertionFailedError e) {
			problem = String.valueOf(e.getMessage());
		} catch (Exception e) {
			problem = e.toString();
		}
		if (knownFailure) {
			assertNotNull("It passes now: remove it from " + KNOWN_FAILURES, problem);
		} else if (problem != null) {
			fail(problem);
		}
	}

	/**
	 * @return null if the case gives one of the results that the catalog allows
	 */
	private String check(Case c) throws Exception {
		if (c.inputs.size() > 2) {
			return "more than two input documents";
		}
		String inputFile = c.inputs.isEmpty() ? "/TestSources/emptydoc.xml" : c.inputs.get(0);
		if (c.inputs.size() == 2) {
			load2DOMDocument(bundle.getEntry(inputFile), bundle.getEntry(c.inputs.get(1)));
		} else {
			loadDOMDocument(bundle.getEntry(inputFile));
		}
		DynamicContext dc = setupDynamicContext(getGrammar());
		for (int i = 0; i < c.uriVariables.size(); i += 2) {
			String target = c.uriVariables.get(i + 1);
			String uri = collections.containsKey(target) ? COLLECTIONS + target : bundle.getEntry(target).toString();
			dc.set_variable(new QName(c.uriVariables.get(i)), new XSString(uri));
		}
		if (c.usesCollections) {
			dc.set_collections(loadCollections(c.defaultCollection));
		}
		String xpath = expression("/Queries/XQuery/" + c.filePath + c.query + ".xq", inputFile);

		// XPath has no element constructors: <a>{ expression }</a> is tested as expression
		String wrapper = null;
		Matcher constructor = CONSTRUCTOR.matcher(xpath);
		if (constructor.matches()) {
			wrapper = constructor.group(1);
			xpath = constructor.group(2).trim();
		}

		ResultSequence rs;
		try {
			XPath path = compileXPath(dc, xpath);
			// an input document is the value of a variable: only a context item gives a context
			rs = new DefaultEvaluator(dc, c.contextItem ? domDoc : null).evaluate(path);
		} catch (XPathParserException e) {
			return checkError(c, e.code(), xpath);
		} catch (StaticError e) {
			return checkError(c, e.code(), xpath);
		} catch (DynamicError e) {
			return checkError(c, e.code(), xpath);
		}

		String text = buildResultString(rs);
		String xml;
		try {
			xml = buildXMLResultString(rs);
		} catch (Exception e) {
			xml = text;
		}
		if (wrapper != null) {
			text = "<" + wrapper + ">" + text + "</" + wrapper + ">";
			xml = "<" + wrapper + ">" + xml + "</" + wrapper + ">";
		}
		if (c.outputs.isEmpty()) {
			return "expected the error " + c.errors + " but got: " + text + " | " + xpath;
		}
		String firstExpected = null;
		for (Output output : c.outputs) {
			// these two can't be checked automatically
			if ("Ignore".equals(output.compare) || "Inspect".equals(output.compare)) {
				return null;
			}
			String file = "/ExpectedTestResults/" + c.filePath + output.file;
			String expected = readExpected(file);
			if (firstExpected == null) {
				firstExpected = expected;
			}
			if (expected.equals(text) || expected.equals(xml)) {
				return null;
			}
			if (!"Text".equals(output.compare) && (sameXML(expected, xml) || sameSerialization(file, xml))) {
				return null;
			}
			// fn:unordered may return the items in any order
			if (xpath.indexOf("unordered") != -1 && sameItems(expected, text)) {
				return null;
			}
		}
		return "expected: " + firstExpected + " but got: " + text + " | " + xpath;
	}

	private static String checkError(Case c, String code, String xpath) {
		if (c.errors.contains("*") || c.errors.contains(code)) {
			return null;
		}
		if (c.errors.isEmpty()) {
			return "unexpected error " + code + " | " + xpath;
		}
		return "error " + code + " instead of " + c.errors + " | " + xpath;
	}

	/**
	 * The expression of a query: what follows its header, read as XQuery reads it.
	 */
	private String expression(String xqFile, String inputFile) throws IOException {
		// it also sets the namespaces and the base URI that the query declares
		extractXPathExpressionNoEscape(xqFile, inputFile);
		String body = read(xqFile).replace("\r\n", "\n").replace('\r', '\n');
		int header = body.lastIndexOf(INSERT_END);
		if (header != -1) {
			body = body.substring(header + INSERT_END.length()).trim();
		} else {
			while (body.startsWith("(:")) {
				body = body.substring(commentEnd(body)).trim();
			}
		}
		return resolveReferencesInLiterals(body);
	}

	/**
	 * XQuery resolves the character and entity references only in the string literals.
	 */
	private static String resolveReferencesInLiterals(String query) {
		StringBuilder result = new StringBuilder(query.length());
		char quote = 0;
		for (int i = 0; i < query.length(); i++) {
			char ch = query.charAt(i);
			if (quote == 0) {
				if (query.startsWith("(:", i)) {
					int end = i + commentEnd(query.substring(i));
					result.append(query, i, end);
					i = end - 1;
					continue;
				}
				if (ch == '"' || ch == '\'') {
					quote = ch;
				}
			} else if (ch == quote) {
				if (query.startsWith("" + quote + quote, i)) {
					result.append(quote);
					i++;
				} else {
					quote = 0;
				}
			} else if (ch == '&') {
				int end = query.indexOf(';', i);
				String resolved = end == -1 ? null : resolveReference(query.substring(i + 1, end));
				if (resolved != null) {
					// a quote that ends up in the literal must be escaped
					result.append(resolved.equals(String.valueOf(quote)) ? resolved + resolved : resolved);
					i = end;
					continue;
				}
			}
			result.append(ch);
		}
		return result.toString();
	}

	/**
	 * @return null if the name is not of a reference that XQuery knows
	 */
	private static String resolveReference(String name) {
		try {
			if (name.startsWith("#x")) {
				return new String(Character.toChars(Integer.parseInt(name.substring(2), 16)));
			}
			if (name.startsWith("#")) {
				return new String(Character.toChars(Integer.parseInt(name.substring(1))));
			}
		} catch (IllegalArgumentException e) {
			return null;
		}
		int index = Arrays.asList("lt", "gt", "amp", "quot", "apos").indexOf(name);
		return index == -1 ? null : String.valueOf("<>&\"'".charAt(index));
	}

	private static int commentEnd(String text) {
		int depth = 0;
		for (int i = 0; i < text.length() - 1; i++) {
			if (text.startsWith("(:", i)) {
				depth++;
				i++;
			} else if (text.startsWith(":)", i)) {
				depth--;
				i++;
				if (depth == 0) {
					return i + 1;
				}
			}
		}
		return text.length();
	}

	private String readExpected(String file) throws IOException {
		return unescape(read(file));
	}

	private String unescape(String text) {
		if (text.indexOf('&') != -1) {
			try {
				return resolveCharacterReferences(text);
			} catch (RuntimeException e) {
				return text;
			}
		}
		return text;
	}

	private String read(String file) throws IOException {
		InputStream in = bundle.getEntry(file).openStream();
		try {
			ByteArrayOutputStream bytes = new ByteArrayOutputStream();
			byte[] buffer = new byte[8192];
			for (int n = in.read(buffer); n != -1; n = in.read(buffer)) {
				bytes.write(buffer, 0, n);
			}
			return bytes.toString("UTF-8").trim();
		} finally {
			in.close();
		}
	}

	private Map<String, List<Document>> loadCollections(String defaultCollection) throws Exception {
		Map<String, List<Document>> loaded = new HashMap<String, List<Document>>();
		for (Map.Entry<String, List<String>> collection : collections.entrySet()) {
			List<Document> documents = new ArrayList<Document>();
			for (String file : collection.getValue()) {
				InputStream in = bundle.getEntry(file).openStream();
				try {
					documents.add(new XercesLoader().load(in));
				} finally {
					in.close();
				}
			}
			loaded.put(COLLECTIONS + collection.getKey(), documents);
			if (collection.getKey().equals(defaultCollection)) {
				loaded.put(FnCollection.DEFAULT_COLLECTION_URI, documents);
			}
		}
		return loaded;
	}

	/**
	 * The serialization of the expected document, to ignore how it is written.
	 */
	private boolean sameSerialization(String file, String actual) {
		try {
			return formatResultString(file).equals(actual);
		} catch (Exception e) {
			return false;
		}
	}

	private static boolean sameXML(String expected, String actual) {
		return similar("<r>" + expected + "</r>", "<r>" + actual + "</r>")
				// as whole documents, the whitespace around the root does not count
				|| similar(expected, actual);
	}

	private static boolean similar(String expected, String actual) {
		try {
			return XMLUnit.compareXML(expected, actual).similar();
		} catch (Exception e) {
			return false;
		}
	}

	private static boolean sameItems(String expected, String actual) {
		String[] a = expected.split("\\s+");
		String[] b = actual.split("\\s+");
		Arrays.sort(a);
		Arrays.sort(b);
		return Arrays.equals(a, b);
	}

	private static Set<String> readKnownFailures() throws IOException {
		Set<String> names = new TreeSet<String>();
		BufferedReader reader = new BufferedReader(new InputStreamReader(
				XQTSCatalogTest.class.getResourceAsStream(KNOWN_FAILURES), "UTF-8"));
		try {
			for (String line = reader.readLine(); line != null; line = reader.readLine()) {
				line = line.trim();
				if (line.length() != 0 && line.charAt(0) != '#') {
					names.add(line);
				}
			}
		} finally {
			reader.close();
		}
		return names;
	}

	private static List<Case> readCatalog() throws Exception {
		URL catalog = Platform.getBundle("org.w3c.xqts.testsuite").getEntry("/XQTSCatalog.xml");
		SAXParserFactory factory = SAXParserFactory.newInstance();
		factory.setNamespaceAware(true);
		CatalogHandler handler = new CatalogHandler();
		InputStream in = catalog.openStream();
		try {
			InputSource source = new InputSource(in);
			// the catalog may be split in several files
			source.setSystemId(catalog.toString());
			factory.newSAXParser().parse(source, handler);
		} finally {
			in.close();
		}
		collections = handler.collections;
		return handler.cases;
	}

	private static class Case {
		String name;
		String filePath;
		String query;
		/** the files of the input documents */
		List<String> inputs = new ArrayList<String>();
		/** pairs of variable name and file, or collection ID, whose URI is its value */
		List<String> uriVariables = new ArrayList<String>();
		boolean contextItem;
		boolean usesCollections;
		String defaultCollection;
		List<Output> outputs = new ArrayList<Output>();
		List<String> errors = new ArrayList<String>();
	}

	private static class Output {
		String compare;
		String file;
	}

	private static class CatalogHandler extends DefaultHandler {
		final List<Case> cases = new ArrayList<Case>();
		final Map<String, List<String>> collections = new HashMap<String, List<String>>();
		private final Map<String, String> sources = new HashMap<String, String>();
		private List<String> collection;
		private int groupDepth;
		/** the depth of the group of the static typing feature while inside it, or 0 */
		private int staticTypingDepth;
		private Case current;
		private Output output;
		private String variable;
		private boolean wanted;
		private final StringBuilder text = new StringBuilder();

		public void startElement(String uri, String localName, String qName, Attributes attributes) {
			text.setLength(0);
			if ("source".equals(localName)) {
				sources.put(attributes.getValue("ID"), "/" + attributes.getValue("FileName"));
			} else if ("collection".equals(localName)) {
				collection = new ArrayList<String>();
				collections.put(attributes.getValue("ID"), collection);
			} else if ("test-group".equals(localName)) {
				groupDepth++;
				if (staticTypingDepth == 0 && STATIC_TYPING.equals(attributes.getValue("name"))) {
					staticTypingDepth = groupDepth;
				}
			} else if ("test-case".equals(localName)) {
				current = null;
				if ("true".equals(attributes.getValue("is-XPath2"))) {
					current = new Case();
					current.name = attributes.getValue("name");
					current.filePath = attributes.getValue("FilePath");
				}
			} else if (current != null) {
				// the results for XQuery 1.1 are not for XPath 2.0
				String version = attributes.getValue("spec-version");
				wanted = version == null || version.indexOf("1.0") != -1;
				variable = attributes.getValue("variable");
				if ("query".equals(localName)) {
					current.query = attributes.getValue("name");
				} else if ("output-file".equals(localName)) {
					output = new Output();
					output.compare = attributes.getValue("compare");
				}
			}
		}

		public void characters(char[] ch, int start, int length) {
			text.append(ch, start, length);
		}

		public void endElement(String uri, String localName, String qName) {
			String value = text.toString().trim();
			if ("input-document".equals(localName) && collection != null) {
				collection.add(sources.get(value));
			} else if ("collection".equals(localName)) {
				collection = null;
			} else if ("test-group".equals(localName)) {
				if (groupDepth == staticTypingDepth) {
					staticTypingDepth = 0;
				}
				groupDepth--;
			}
			if (current == null) {
				return;
			}
			if ("test-case".equals(localName)) {
				// in that group, the cases that only expect this error are for the processors with static typing
				if (staticTypingDepth == 0 || !current.outputs.isEmpty()
						|| !current.errors.equals(Collections.singletonList("XPST0005"))) {
					cases.add(current);
				}
				current = null;
			} else if ("input-file".equals(localName)) {
				current.inputs.add(sources.get(value));
			} else if ("contextItem".equals(localName)) {
				current.inputs.add(sources.get(value));
				current.contextItem = true;
			} else if ("input-URI".equals(localName) && variable != null) {
				current.uriVariables.add(variable);
				if (collections.containsKey(value)) {
					current.uriVariables.add(value);
					current.usesCollections = true;
				} else {
					current.uriVariables.add(sources.get(value));
				}
			} else if ("defaultCollection".equals(localName)) {
				current.defaultCollection = value;
				current.usesCollections = true;
			} else if ("output-file".equals(localName) && wanted) {
				output.file = value;
				current.outputs.add(output);
			} else if ("expected-error".equals(localName) && wanted) {
				current.errors.add(value);
			}
		}
	}
}
