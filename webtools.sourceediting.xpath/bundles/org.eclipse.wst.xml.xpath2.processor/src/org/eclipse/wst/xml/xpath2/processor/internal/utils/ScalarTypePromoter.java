/*******************************************************************************
 * Copyright (c) 2009, 2010 Jesper Steen Moller, and others
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * which accompanies this distribution, and is available at
 * http://www.eclipse.org/legal/epl-v10.html
 *
 * Contributors:
 *     Jesper Steen Moller - initial API and implementation
 *     Mukul Gandhi - bug 280798 - PsychoPath XPath 2.0 support for JDK 1.4
 *******************************************************************************/

package org.eclipse.wst.xml.xpath2.processor.internal.utils;

import org.eclipse.wst.xml.xpath2.processor.internal.types.XSDayTimeDuration;
import org.eclipse.wst.xml.xpath2.processor.internal.types.XSYearMonthDuration;

public class ScalarTypePromoter extends NumericTypePromoter {

	protected boolean checkCombination(Class newType) {

		Class targetType = getTargetType();
		// a duration can only be added to a duration of the same type
		if (is_summable_duration(targetType) || is_summable_duration(newType)) {
			return targetType == newType;	
		}
		return super.checkCombination(newType);
	}

	protected Class substitute(Class typeToConsider) {
		if (is_summable_duration(typeToConsider)) {
			return typeToConsider;
		}

		return super.substitute(typeToConsider);
	}

	// xs:duration itself cannot be summed, only its two subtypes
	private static boolean is_summable_duration(Class type) {
		return type == XSDayTimeDuration.class || type == XSYearMonthDuration.class;
	}
	
}
