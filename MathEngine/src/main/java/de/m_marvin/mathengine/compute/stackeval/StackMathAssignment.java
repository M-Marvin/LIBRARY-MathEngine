package de.m_marvin.mathengine.compute.stackeval;

import java.util.EmptyStackException;
import java.util.Objects;

import de.m_marvin.mathengine.MathematicalEvaluationException;
import de.m_marvin.mathengine.compute.base.MathAssignment;
import de.m_marvin.mathengine.compute.stackeval.StackMathText.EvaluationStack;

public class StackMathAssignment extends StackMathObject implements MathAssignment {
	
	private final String resultName;
	private final String derivedName;
	private final String variable;
	private final StackMathObject expression;
	
	public StackMathAssignment(String resultName, String deriveName, String variable, StackMathObject expression) {
		Objects.requireNonNull(expression, "expression");
		if (deriveName != null)
			Objects.requireNonNull(variable, "variable");
		this.resultName = resultName;
		this.derivedName = deriveName;
		this.variable = variable;
		this.expression = expression;
	}
	
	@Override
	public String str() {
		StringBuffer sb = new StringBuffer();
		if (this.resultName != null)
			sb.append(this.resultName);
		if (this.resultName != null && this.derivedName != null)
			sb.append(',');
		if (this.derivedName != null)
			sb.append(this.derivedName).append('[').append(this.variable).append(']');
		sb.append(":=");
		return sb.toString();
	}

	@Override
	public void evaluate(EvaluationStack stack, String variable) {
		try {
			this.expression.evaluate(stack, this.variable);
			if (this.resultName != null)
				stack.assignVariable(this.resultName, stack.getEvalstack().pop());
			if (this.derivedName != null)
				stack.assignVariable(this.derivedName, stack.getDiffstack().pop());
		} catch (EmptyStackException e) {
			throw new MathematicalEvaluationException("evalutation stack underflow for assignment: " + str() + " " + this.expression.str());
		} catch (MathematicalEvaluationException e) {
			throw new MathematicalEvaluationException("failed to evaluate assignment expression: " + str() + " " + this.expression.str(), e);
		}
	}
	
	@Override
	public String toString() {
		return "Assignment{ " + str() + " }";
	}

}
