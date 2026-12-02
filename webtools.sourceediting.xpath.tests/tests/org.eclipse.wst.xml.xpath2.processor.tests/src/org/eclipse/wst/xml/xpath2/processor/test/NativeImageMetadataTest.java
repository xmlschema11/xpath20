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
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import junit.framework.TestCase;

import org.eclipse.wst.xml.xpath2.processor.DefaultEvaluator;

/**
 * The classes and methods listed in the GraalVM native-image metadata must
 * exist, otherwise a renaming breaks the native images silently.
 */
public class NativeImageMetadataTest extends TestCase {

	private static final String METADATA = "/META-INF/native-image/io.github.xmlschema11/xpath20/reflect-config.json";

	// one entry per line, with one method
	private static final Pattern ENTRY = Pattern.compile(
			"\"name\": \"([^\"]+)\", \"methods\": \\[\\{ \"name\": \"([^\"]+)\", \"parameterTypes\": \\[([^\\]]*)\\]");

	public void testReflectionEntries() throws Exception {
		// the class loader of the processor, which has the metadata also in OSGi
		InputStream in = DefaultEvaluator.class.getResourceAsStream(METADATA);
		assertNotNull(METADATA, in);
		int count = 0;
		BufferedReader reader = new BufferedReader(new InputStreamReader(in, "UTF-8"));
		try {
			String line;
			while ((line = reader.readLine()) != null) {
				if (line.indexOf("\"name\"") < 0) {
					continue;
				}
				Matcher m = ENTRY.matcher(line);
				assertTrue(line, m.find());
				Class type = Class.forName(m.group(1));
				List parameterTypes = new ArrayList();
				for (String parameter : m.group(3).split(",")) {
					parameter = parameter.trim();
					if (parameter.length() > 0) {
						parameterTypes.add(Class.forName(parameter.substring(1, parameter.length() - 1)));
					}
				}
				Class[] parameters = (Class[]) parameterTypes.toArray(new Class[parameterTypes.size()]);
				// public, as the code reaches them with getMethod and newInstance
				if ("<init>".equals(m.group(2))) {
					type.getConstructor(parameters);
				} else {
					type.getMethod(m.group(2), parameters);
				}
				count++;
			}
		} finally {
			reader.close();
		}
		assertTrue(count > 0);
	}
}
