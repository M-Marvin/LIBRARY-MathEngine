package de.m_marvin.mathengine.compute.stackeval;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EmptyStackException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Stack;

import de.m_marvin.mathengine.MathematicalEvaluationException;
import de.m_marvin.mathengine.NoSuchMathObjectException;
import de.m_marvin.mathengine.compute.base.MathText;

public class StackMathText implements MathText<StackMathText.EvaluationStack, StackMathAssignment, StackMathFunction, StackMathOperator, StackMathObject> {
	
	private final List<StackMathAssignment> assignments = new ArrayList< StackMathAssignment>();
	private final Map<String, StackMathObject> registry = new LinkedHashMap<String, StackMathObject>();
	private Optional<StackMathObject> expression = Optional.empty();
	
	@Override
	public StackMathText copyOps() {
		var copy = new StackMathText();
		copy.registry.putAll(this.registry);
		return copy;
	}
		
	@Override
	public void addStandardOperators() {
		
		registerObject(new StackMathDualOperator("+", 4, true, (B, A) -> A + B, (B, Bd, A, Ad) -> Ad + Bd));
		registerObject(new StackMathDualOperator("-", 4, true, (B, A) -> A - B, (B, Bd, A, Ad) -> Ad - Bd));
		registerObject(new StackMathDualOperator("*", 5, true, (B, A) -> A * B, (B, Bd, A, Ad) -> Ad * B + A * Bd));
		registerObject(new StackMathDualOperator("/", 5, true, (B, A) -> A / B, (B, Bd, A, Ad) -> (Ad * B + A * Bd) / (B * B)));
		registerObject(new StackMathDualOperator("^", 6, false, (B, A) -> Math.pow(A, B), (B, Bd, A, Ad) -> B * Math.pow(A, B - 1)));
		registerObject(new StackMathDualOperator("%", 5, false, (B, A) -> A % B, (B, Bd, A, Ad) -> { throw new MathematicalEvaluationException("modulo not differentiable"); }));
		
		registerObject(new StackMathDualOperator("=", 1, true, (B, A) -> Double.compare(A, B) == 0 ? 1.0 : 0.0, null));
		registerObject(new StackMathDualOperator(">", 1, true, (B, A) -> A > B ? 1.0 : 0.0, null));
		registerObject(new StackMathDualOperator("<", 1, true, (B, A) -> A < B ? 1.0 : 0.0, null));
		registerObject(new StackMathDualOperator(">=", 1, true, (B, A) -> A >= B ? 1.0 : 0.0, null));
		registerObject(new StackMathDualOperator("<=", 1, true, (B, A) -> A <= B ? 1.0 : 0.0, null));
		registerObject(new StackMathDualOperator("!=", 1, true, (B, A) -> Double.compare(A, B) != 0 ? 1.0 : 0.0, null));
		
		registerObject(new StackMathOperator("!", 6, false) {
			
			@Override
			public void evaluate(EvaluationStack stack, String variable) {
				try {
					double A = stack.getEvalstack().pop();
					stack.getEvalstack().push(A != 0.0 ? 0.0 : 1.0);
					stack.getDiffstack().push(stack.getEvalstack().peek());
				} catch (EmptyStackException e) {
					throw new MathematicalEvaluationException("lacking evalutation stack entries for operation: " + str());
				}
			}
			
		});
		
		registerObject(new StackMathDualOperator("&", 3, true, (B, A) -> (A != 0.0) && (B  != 0.0) ? 1.0 : 0.0, null));
		registerObject(new StackMathDualOperator("|", 2, true, (B, A) -> (A != 0.0) || (B != 0.0) ? 1.0 : 0.0, null));
		registerObject(new StackMathDualOperator("°", 2, true, (B, A) -> (A != 0.0) ^  (B != 0.0) ? 1.0 : 0.0, null));
		
		registerObject(new StackMathOperator("?", 0, true) {
			
			@Override
			public void evaluate(EvaluationStack stack, String variable) {
				try {
					double A = stack.getEvalstack().pop();
					double B = stack.getEvalstack().pop();
					double C = stack.getEvalstack().pop();
					double Ad = stack.getDiffstack().pop();
					double Bd = stack.getDiffstack().pop();
					double Cd = stack.getDiffstack().pop();
					stack.getEvalstack().push(C != 0.0 ? B : A);
					stack.getDiffstack().add(Cd != 0.0 ? Bd : Ad);
				} catch (EmptyStackException e) {
					throw new MathematicalEvaluationException("lacking evalutation stack entries for operation: " + str());
				}
			}
			
			@Override
			public boolean implicitBracket() {
				return true;
			}
			
		});
		
	}

	@Override
	public void addStandardConstants() {
		
		defineAssignment("pi", null, null, makeLiteral(Math.PI));
		defineAssignment("e", null, null, makeLiteral(Math.E));
		defineAssignment("tau", null, null, makeLiteral(Math.TAU));
		
	}

	@Override
	public void addStandardFunctions() {
		
		registerObject(new StackMathSingleFunction("sin", (x) -> Math.sin(x), (x, xd) -> Math.cos(x) * xd));
		registerObject(new StackMathSingleFunction("cos", (x) -> Math.cos(x), (x, xd) -> -Math.sin(x) * xd));
		registerObject(new StackMathSingleFunction("tan", (x) -> Math.tan(x), (x, xd) -> (1 + Math.pow(Math.tan(x), 2)) * xd));
		registerObject(new StackMathSingleFunction("asin", (x) -> Math.asin(x), (x, xd) -> (1 / Math.sqrt(1 - Math.pow(x, 2))) * xd));
		registerObject(new StackMathSingleFunction("acos", (x) -> Math.acos(x), (x, xd) -> (-1 / Math.sqrt(1 - Math.pow(x, 2))) * xd));
		registerObject(new StackMathSingleFunction("atan", (x) -> Math.atan(x), (x, xd) -> (1 / (1 + Math.pow(x, 2))) * xd));
		
		registerObject(new StackMathSingleFunction("log", (x) -> Math.log(x), (x, xd) -> (1 / x) * xd));
		registerObject(new StackMathSingleFunction("log10", (x) -> Math.log10(x), (x, xd) -> (1 / (x * Math.log(10))) * xd));
		registerObject(new StackMathSingleFunction("exp", (x) -> Math.exp(x), (x, xd) -> Math.exp(x) * xd));
		registerObject(new StackMathSingleFunction("sqrt", (x) -> Math.sqrt(x), (x, xd) -> (0.5 * Math.pow(x, -1.5)) * xd));
		registerObject(new StackMathDualFunction("pow", (B, A) -> Math.pow(A, B), (B, Bd, A, Ad) -> (B * Math.pow(A, B - 1) * Ad) + (Math.pow(A, B) * Math.log(A) * Bd)));
		
		registerObject(new StackMathSingleFunction("abs", (X) -> Math.abs(X), (X, Xd) -> X < 0 ? -Xd : Xd));
		registerObject(new StackMathSingleFunction("ceil", (x) -> Math.ceil(x), (x, xd) -> 0.0));
		registerObject(new StackMathSingleFunction("floor", (x) -> Math.floor(x), (x, xd) -> 0.0));
		registerObject(new StackMathSingleFunction("round", (x) -> Math.round(x), (x, xd) -> 0.0));
		registerObject(new StackMathDualFunction("min", (B,  A) -> Math.min(A, B), (B, Bd, A, Ad) -> A <= B ? Ad : Bd));
		registerObject(new StackMathDualFunction("max", (B,  A) -> Math.max(A, B), (B, Bd, A, Ad) -> A >= B ? Ad : Bd));
		
		registerObject(new StackMathSingleFunction("sign", (x) -> Math.signum(x), (x, xd) -> 0.0));
		
	}
	
	@Override
	public void registerObjects(Collection<StackMathObject> objects) {
		objects.forEach(obj -> this.registry.put(obj.str(), obj));
	}
	
	@Override
	public StackMathObject makeLiteral(double value) {
		return new StackMathLiteral(value);
	}
	
	@Override
	public StackMathObject makeVariable(String name) {
		return new StackMathVariable(name);
	}

	@Override
	public StackMathOperator makeOperator(String symbol) {
		StackMathObject object = this.registry.get(symbol);
		if (object instanceof StackMathOperator op)
			return op;
		throw new NoSuchMathObjectException(symbol);
	}

	@Override
	public StackMathFunction makeFunction(String name) {
		StackMathObject object = this.registry.get(name + "()");
		if (object instanceof StackMathFunction func)
			return func;
		throw new NoSuchMathObjectException(name);
	}

	@Override
	public StackMathExpression makeExpression(List<StackMathObject> postfix) {
		for (var o : postfix)
			Objects.requireNonNull(o, "postfix[]");
		return new StackMathExpression(postfix);
	}
	
	@Override
	public StackMathFunction defineFunction(String name, List<String> parameters, StackMathObject expression) {
		StackMathFunction function = new StackMathExprFunction(name, parameters, expression);
		this.registry.put(function.str(), function);
		return function;
	}
	
	@Override
	public StackMathAssignment defineAssignment(String resultName, String derivetiveName, String variable, StackMathObject expression) {
		StackMathAssignment assignment = new StackMathAssignment(resultName, derivetiveName, variable, expression);
		this.assignments.add(assignment);
		return assignment;
	}

	@Override
	public StackMathObject defineResult(StackMathObject expression) {
		this.expression = Optional.of(expression);
		return expression;
	}
	 
	@Override
	public Optional<ValueAndDerivative> evaluate(EvaluationStack context, String variable) {
		try {
			for (var assignment : this.assignments)
				assignment.evaluate(context, null);
			if (this.expression.isEmpty())
				return Optional.empty();
			this.expression.get().evaluate(context, variable);
			double value = context.getEvalstack().pop();
			double derivative = variable != null ? context.getDiffstack().pop() : 0.0;
			return Optional.of(new ValueAndDerivative(value, derivative));
		} catch (EmptyStackException e) {
			throw new MathematicalEvaluationException("evalutation stack underflow for text: " + toString());
		} catch (MathematicalEvaluationException e) {
			throw new MathematicalEvaluationException("failed to evaluate text: " + toString(), e);
		}
	}
	
	@Override
	public String toString() {
		StringBuffer sb = new StringBuffer();
		for (var a : this.assignments)
			sb.append(a.toString()).append('\n');
		for (var f : this.registry.values())
			if (f instanceof StackMathExprFunction)
				sb.append(f.toString()).append('\n');
		if (this.expression.isPresent())
			sb.append(this.expression.get().toString()).append('\n');
		return sb.toString();
	}
	
	public static class EvaluationStack implements MathText.EvaluationContext {
		
		private final Stack<Double> evalstack = new Stack<Double>();
		private final Stack<Double> diffstack = new Stack<Double>();
		
		private final Stack<Map<String, Double>> variables = new Stack<Map<String, Double>>();
		
		public Double readVariable(String name) {
			Double value;
			for (int i = this.variables.size(); i > 0; i--)
				if ((value = this.variables.get(i - 1).get(name)) != null)
					return value;
			return null;
		}
		
		public void assignVariable(String name, double value) {
			if (this.variables.isEmpty())
				pushVariables(new LinkedHashMap<String, Double>());
			this.variables.peek().put(name, value);
		}
		
		public void pushVariables(Map<String, Double> variables) {
			this.variables.push(variables);
		}
		
		public void moveVariables(Collection<String> variables) {
			Map<String, Double> map = new LinkedHashMap<String, Double>(variables.size());
			boolean isDerivating = !this.diffstack.isEmpty();
			for (String varname : variables) {
				map.put(varname, this.evalstack.pop());
				if (isDerivating)
					this.diffstack.pop();
			}
			this.variables.push(map);
		}
		
		public void popVariables() {
			this.variables.pop();
		}
		
		public Stack<Double> getEvalstack() {
			return evalstack;
		}
		
		public Stack<Double> getDiffstack() {
			return diffstack;
		}
		
	}

}
