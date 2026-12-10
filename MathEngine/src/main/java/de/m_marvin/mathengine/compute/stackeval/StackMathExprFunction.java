package de.m_marvin.mathengine.compute.stackeval;

import java.util.EmptyStackException;
import java.util.List;
import java.util.Objects;

import de.m_marvin.mathengine.MathematicalEvaluationException;
import de.m_marvin.mathengine.compute.stackeval.StackMathText.EvaluationStack;

public class StackMathExprFunction extends StackMathFunction {

	private final List<String> parameters;
	private final StackMathObject expression;
	
	public StackMathExprFunction(String name, List<String> parameters, StackMathObject expression) {
		super(name);
		Objects.requireNonNull(parameters, "parameters");
		Objects.requireNonNull(expression, "expression");
		this.parameters = parameters;
		this.expression = expression;
	}
	
	@Override
	public void evaluate(EvaluationStack stack, String variable) {
		try {
			stack.moveVariables(this.parameters);
			this.expression.evaluate(stack, variable);
			stack.popVariables();
		} catch (EmptyStackException e) {
			throw new MathematicalEvaluationException("lacking evalutation stack entries for function: " + str());
		} catch (MathematicalEvaluationException e) {
			throw new MathematicalEvaluationException("failed to evaluate function expression: " + this.expression.str(), e);
		}
	}
	
	@Override
	public String toString() {
		return "Function{ " + str() + " := " + this.expression.str() + " }";
	}
	
}
