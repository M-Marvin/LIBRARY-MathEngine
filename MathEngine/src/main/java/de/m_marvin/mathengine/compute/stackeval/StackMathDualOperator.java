package de.m_marvin.mathengine.compute.stackeval;

import java.util.EmptyStackException;
import java.util.Objects;

import de.m_marvin.mathengine.MathematicalEvaluationException;
import de.m_marvin.mathengine.compute.stackeval.StackMathText.EvaluationStack;
import de.m_marvin.mathengine.functional.DualOperation;
import de.m_marvin.mathengine.functional.DualOperationDiff;

public class StackMathDualOperator extends StackMathOperator {

	private final DualOperation operation;
	private final DualOperationDiff derivator;
	
	/**
	 * 
	 * @param symbol The string from which this operator is created
	 * @param precedence The precedence level of this operator, a higher level results in priority when deciding upon evaluation order
	 * @param leftassociative Weather this operator is left associative
	 * @param operation The operation to perform on the two operands
	 * @param derivator The operation to perform on the two operands when computing the derivative
	 */
	public StackMathDualOperator(String symbol, int precedence, boolean leftassoative, DualOperation operation, DualOperationDiff derivator) {
		super(symbol, precedence, leftassoative);
		Objects.requireNonNull(operation, "operation");
		this.operation = operation;
		this.derivator = derivator;
	}
	
	@Override
	public void evaluate(EvaluationStack stack, String variable) {
		try {
			double B = stack.getEvalstack().pop();
			double A = stack.getEvalstack().pop();
			stack.getEvalstack().push(this.operation.apply(B, A));
			if (variable == null) return;
			if (this.derivator != null)
				stack.getDiffstack().push(this.derivator.apply(B, stack.getDiffstack().pop(), A, stack.getDiffstack().pop()));
			else
				stack.getDiffstack().push(stack.getEvalstack().peek());
		} catch (EmptyStackException e) {
			throw new MathematicalEvaluationException("lacking evalutation stack entries for operation: " + str());
		}
	}

	@Override
	public String toString() {
		return "DualOperator{ " + str() + " }";
	}
	
}
