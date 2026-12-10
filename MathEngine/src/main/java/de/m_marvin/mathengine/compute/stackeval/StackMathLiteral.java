package de.m_marvin.mathengine.compute.stackeval;

import de.m_marvin.mathengine.compute.stackeval.StackMathText.EvaluationStack;
import de.m_marvin.mathengine.parsing.MathInfixParser.TokenType;

public class StackMathLiteral extends StackMathObject {

	private final double value;
	
	public StackMathLiteral(double value) {
		this.value = value;
	}
	
	@Override
	public String str() {
		return Double.toString(this.value);
	}

	@Override
	public void evaluate(EvaluationStack stack, String variable) {
		stack.getEvalstack().push(this.value);
		if (variable == null) return;
		stack.getDiffstack().push(0.0);
	}

	@Override
	public String toString() {
		return "Literal{ " + str() + " }";
	}
	
	@Override
	public TokenType textType() {
		return TokenType.NUMERIC;
	}
	
}
