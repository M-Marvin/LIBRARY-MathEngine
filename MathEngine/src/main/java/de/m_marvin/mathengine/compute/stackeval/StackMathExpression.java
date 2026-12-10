package de.m_marvin.mathengine.compute.stackeval;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

import de.m_marvin.mathengine.MathematicalEvaluationException;
import de.m_marvin.mathengine.compute.base.MathExpression;
import de.m_marvin.mathengine.compute.stackeval.StackMathText.EvaluationStack;

public class StackMathExpression extends StackMathObject implements MathExpression {

	private final List<StackMathObject> postfixTerms;

	/**
	 * Constructs a new expression from the list of terms in postfix notation.
	 * @param postixTerms The terms for the expression
	 */
	public StackMathExpression(List<StackMathObject> postfixTerms) {
		Objects.requireNonNull(postfixTerms, "postfixTerms");
		this.postfixTerms = Collections.unmodifiableList(postfixTerms);
	}
	
	@Override
	public void evaluate(EvaluationStack stack, String variable) {
		try {
			for (StackMathObject f : this.postfixTerms) {
				f.evaluate(stack, variable);
			}
		} catch (MathematicalEvaluationException e) {
			throw new MathematicalEvaluationException("unable to evaluate incomplete or malformed expression: " + str(), e);
		}
	}
	
//	/**
//	 * Evaluates this expression using an new and empty evaluation stack and the supplied parameters.
//	 * @param parameters The parameters (variable values) for this evaluation
//	 * @return The result of this expression for the given parameters
//	 * @throws MathematicalEvaluationException If an exception during evaluation occurs, an example would be that this expression is an incomplete expression which can only be invoked as part of an another expression or a required parameters is missing
//	 */
//	public double evaluate(Map<String, Double> parameters) {
//		Stack<Double> evalstack = new Stack<Double>();
//		evaluate(evalstack, parameters);
//		if (evalstack.size() != 1)
//			throw new MathematicalEvaluationException("incomplete evaluation due to incomplete or malformed expression: " + str());
//		return evalstack.pop();
//	}
//	
//	/**
//	 * Evaluates this expression using an new empty evaluation stack and no parameters.
//	 * @return The result of this expression
//	 * @throws MathematicalEvaluationException If an exception during evaluation occurs, an example would be that this expression is an incomplete expression which can only be invoked as part of an another expression or an required parameters is missing
//	 */
//	public double evaluate() {
//		return evaluate(Collections.emptyMap());
//	}
//
//	/**
//	 * Result of an evaluation and derivation of an expression combined as an pair.
//	 */
//	public static record ValueAndDerivative(double value, double derivative) {}
	
	
	
//	/**
//	 * Evaluates the results of this expression and its partial derivative in respect to the given variable.
//	 * @param parameters The of parameters (variable values) for this evaluation
//	 * @param variable The variable for which the partial derivative should be computed
//	 */
//	public ValueAndDerivative evaluateAndDerive(Map<String, Double> parameters, String variable) {
//		Stack<Double> evalstack = new Stack<Double>();
//		Stack<Double> diffstack = new Stack<Double>();
//		evaluateAndDerive(evalstack, diffstack, parameters, variable);
//		if (evalstack.size() != 1)
//			throw new MathematicalEvaluationException("incomplete evaluation due to incomplete or malformed expression: " + str());
//		if (diffstack.size() != evalstack.size())
//			throw new IllegalStateException("evaluation stack and differentiation stack sizes differ, this indicates an implementation error in an mathematical function or operator");
//		return new ValueAndDerivative(evalstack.pop(), diffstack.pop());
//	}
	
	@Override
	public String str() {
		StringBuffer sb = new StringBuffer();
		for (var term : this.postfixTerms)
			sb.append(term.str()).append(" ");
		return sb.toString().strip();
	}

//	@Override
//	public TermType type() {
//		return TermType.LABEL;
//	}
	
	@Override
	public String toString() {
		return String.format("Expression{ %s }", str());
	}
	
}
