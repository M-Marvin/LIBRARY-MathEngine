package de.m_marvin.mathengine.compute.stackeval;

import java.util.Objects;

import de.m_marvin.mathengine.MathematicalEvaluationException;
import de.m_marvin.mathengine.compute.stackeval.StackMathText.EvaluationStack;
import de.m_marvin.mathengine.parsing.MathInfixParser.TokenType;

public class StackMathVariable extends StackMathObject {
	
	private final String name;
	
	public StackMathVariable(String name) {
		Objects.requireNonNull(name, "name");
		this.name = name;
	}
	
	@Override
	public String str() {
		return this.name;
	}

	@Override
	public void evaluate(EvaluationStack stack, String variable) {
		Double value = stack.readVariable(this.name);
		if (value == null)
			throw new MathematicalEvaluationException("undefined variable: " + this.name);
		stack.getEvalstack().push(value);
		if (variable == null) return;
		stack.getDiffstack().push(this.name.equals(variable) ? 1.0 : 0.0);
	}

	@Override
	public String toString() {
		return "Variable{ " + str() + " }";
	}
	
	@Override
	public TokenType textType() {
		return TokenType.LABEL;
	}
	
}
