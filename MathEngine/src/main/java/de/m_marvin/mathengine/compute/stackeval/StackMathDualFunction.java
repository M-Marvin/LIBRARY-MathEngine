package de.m_marvin.mathengine.compute.stackeval;

import java.util.EmptyStackException;
import java.util.Objects;

import de.m_marvin.mathengine.MathematicalEvaluationException;
import de.m_marvin.mathengine.compute.stackeval.StackMathText.EvaluationStack;
import de.m_marvin.mathengine.functional.DualOperation;
import de.m_marvin.mathengine.functional.DualOperationDiff;

public class StackMathDualFunction extends StackMathFunction {
	
	private final DualOperation function;
	private final DualOperationDiff functionDerivative;
	
	public StackMathDualFunction(String name, DualOperation function, DualOperationDiff functionDerivative) {
		super(name);
		Objects.requireNonNull(function, "function");
		Objects.requireNonNull(functionDerivative, "functionDerivative");
		this.function = function;
		this.functionDerivative = functionDerivative;
	}
	
	@Override
	public void evaluate(EvaluationStack stack, String variable) {
		try {
			double B = stack.getEvalstack().pop();
			double A = stack.getEvalstack().pop();
			stack.getEvalstack().push(this.function.apply(B, A));
			if (variable == null) return;
			if (this.functionDerivative != null)
				stack.getDiffstack().push(this.functionDerivative.apply(B, stack.getDiffstack().pop(), A, stack.getDiffstack().pop()));
			else
				stack.getDiffstack().push(stack.getEvalstack().peek());
		} catch (EmptyStackException e) {
			throw new MathematicalEvaluationException("lacking evalutation stack entries for function: " + str());
		}
	}
	
}
