package de.m_marvin.mathengine.compute.stackeval;

import java.util.EmptyStackException;
import java.util.Objects;

import de.m_marvin.mathengine.MathematicalEvaluationException;
import de.m_marvin.mathengine.compute.stackeval.StackMathText.EvaluationStack;
import de.m_marvin.mathengine.functional.SingleOperation;
import de.m_marvin.mathengine.functional.SingleOperationDiff;

public class StackMathSingleFunction extends StackMathFunction {
	
	private final SingleOperation function;
	private final SingleOperationDiff functionDerivative;
	
	public StackMathSingleFunction(String name, SingleOperation function, SingleOperationDiff functionDerivative) {
		super(name);
		Objects.requireNonNull(function, "function");
		Objects.requireNonNull(functionDerivative, "functionDerivative");
		this.function = function;
		this.functionDerivative = functionDerivative;
	}
	
	@Override
	public void evaluate(EvaluationStack stack, String variable) {
		try {
			double x = stack.getEvalstack().pop();
			stack.getEvalstack().push(this.function.apply(x));
			if (variable == null) return;
			if (this.functionDerivative != null)
				stack.getDiffstack().push(this.functionDerivative.apply(x, stack.getDiffstack().pop()));
			else
				stack.getDiffstack().push(stack.getEvalstack().peek());
		} catch (EmptyStackException e) {
			throw new MathematicalEvaluationException("lacking evalutation stack entries for function: " + str());
		}
	}
	
}
