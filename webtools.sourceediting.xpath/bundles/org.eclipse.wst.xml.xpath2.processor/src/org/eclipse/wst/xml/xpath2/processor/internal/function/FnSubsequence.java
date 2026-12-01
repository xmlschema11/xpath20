/*******************************************************************************
 * Copyright (c) 2005, 2010 Andrea Bittau, University College London, and others
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * which accompanies this distribution, and is available at
 * http://www.eclipse.org/legal/epl-v10.html
 *
 * Contributors:
 *     Andrea Bittau - initial API and implementation from the PsychoPath XPath 2.0
 *     David Carver - bug 262765 - eased restriction on data type...convert numerics to XSDouble.
 *     Jesper S Moller - bug 285806 - fixed fn:subsequence for indexes starting before 1
 *     Mukul Gandhi - bug 280798 - PsychoPath XPath 2.0 support for JDK 1.4
 *     Mukul Gandhi - bug 338999 - improving compliance of function 'fn:subsequence'. implementing full arity support.
 *******************************************************************************/

package org.eclipse.wst.xml.xpath2.processor.internal.function;

import java.util.Collection;
import java.util.Iterator;

import org.eclipse.wst.xml.xpath2.processor.DynamicError;
import org.eclipse.wst.xml.xpath2.processor.ResultSequence;
import org.eclipse.wst.xml.xpath2.processor.ResultSequenceFactory;
import org.eclipse.wst.xml.xpath2.processor.internal.types.AnyType;
import org.eclipse.wst.xml.xpath2.processor.internal.types.NumericType;
import org.eclipse.wst.xml.xpath2.processor.internal.types.QName;
import org.eclipse.wst.xml.xpath2.processor.internal.types.XSDouble;

/**
 * Returns the contiguous sequence of items in the value of $sourceSeq beginning
 * at the position indicated by the value of $startingLoc and continuing for the
 * number of items indicated by the value of $length. More specifically, returns
 * the items in $sourceString whose position $p obeys: - fn:round($startingLoc)
 * &lt;= $p &lt; fn:round($startingLoc) + fn:round($length)
 */
public class FnSubsequence extends Function {
	
	/**
	 * Constructor for FnSubsequence.
	 */
	public FnSubsequence() {
		super(new QName("subsequence"), 2, 3);
	}

	/**
	 * Evaluate arguments.
	 * 
	 * @param args
	 *            argument expressions.
	 * @throws DynamicError
	 *             Dynamic error.
	 * @return Result of evaluation.
	 */
	public ResultSequence evaluate(Collection args) throws DynamicError {
		return subsequence(args);
	}

	/**
	 * Subsequence operation.
	 * 
	 * @param args
	 *            Result from the expressions evaluation.
	 * @throws DynamicError
	 *             Dynamic error.
	 * @return Result of fn:subsequence operation.
	 */
	public static ResultSequence subsequence(Collection args) throws DynamicError {		
		ResultSequence rs = ResultSequenceFactory.create_new();

		// get args
		Iterator citer = args.iterator();
		
		ResultSequence seq = (ResultSequence) citer.next();		
		if (seq.empty())
			return rs;
		
		ResultSequence startLoc = (ResultSequence) citer.next();
		ResultSequence length = null; 		
		if (citer.hasNext()) {
			length = (ResultSequence) citer.next(); 
		}

		AnyType at = startLoc.first();
		if (!(at instanceof NumericType)) {
			DynamicError.throw_type_error();
		}

		at = new XSDouble(at.string_value());

		// the positions p with round(start) <= p < round(start) + round(length)
		double start = Math.floor(((XSDouble) at).double_value() + 0.5);
		double end = Double.POSITIVE_INFINITY;

		if (length != null) {
			if (length.size() != 1)
				DynamicError.throw_type_error();
			at = length.first();
			if (!(at instanceof NumericType)) {
				DynamicError.throw_type_error();
			}
			at = new XSDouble(at.string_value());
			end = start + Math.floor(((XSDouble) at).double_value() + 0.5);
		}

		int pos = 1;
		for (Iterator seqIter = seq.iterator(); seqIter.hasNext();) {
			at = (AnyType) seqIter.next();
			if (pos >= start && pos < end)
				rs.add(at);
			pos++;
		}
		
		return rs;
		
	}
	
}
