package de.m_marvin.mathengine.parsing;

import java.math.MathContext;
import java.util.ArrayList;
import java.util.EmptyStackException;
import java.util.List;
import java.util.Stack;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import de.m_marvin.mathengine.MathematicalEvaluationException;
import de.m_marvin.mathengine.MathematicalExpressionException;
import de.m_marvin.mathengine.NoSuchMathObjectException;
import de.m_marvin.mathengine.compute.base.MathAssignment;
import de.m_marvin.mathengine.compute.base.MathExpression;
import de.m_marvin.mathengine.compute.base.MathFunction;
import de.m_marvin.mathengine.compute.base.MathObject;
import de.m_marvin.mathengine.compute.base.MathOperator;
import de.m_marvin.mathengine.compute.base.MathText;

public class MathInfixParser<C extends MathText.EvaluationContext, A extends MathAssignment, F extends MathFunction, X extends MathOperator, O extends MathObject> {
	
	/**
	 * Only relevant for parsing, there exist four types of terms (or tokens):<br>
	 * - numeric: A numerical constant<br>
	 * - label: A text label naming a variable or function<br>
	 * - operator: A mathematical operator, excluding brackets and separators<br>
	 * - structure: Brackets and argument separators<br>
	 */
	public static enum TokenType {
		NUMERIC(c -> c >= '0' && c <= '9', c -> c >= '0' && c <= '9' ||  c == 'E' || c == 'e' || c == '.'),
		LABEL(c -> c >= 'A' && c <= 'Z' || c >= 'a' && c <= 'z', c -> c >= 'A' && c <= 'Z' || c >= 'a' && c <= 'z' || c >= '0' && c <= '9' || c == '_'),
		STRUCTURE(c -> c == '(' || c == ')' || c == '[' || c == ']' || c == ',' || c == ':', c -> false),
		OPERATOR(c -> !(NUMERIC.test(c, true) || LABEL.test(c, true) || STRUCTURE.test(c, true)), c -> !(NUMERIC.test(c, true) || LABEL.test(c, true) || STRUCTURE.test(c, true)));
		
		private final Predicate<Character> firstCharPredicate;
		private final Predicate<Character> additonalCharPredicate;
		
		private TokenType(Predicate<Character> firstCharPredicate, Predicate<Character> additonalCharPredicate) {
			this.firstCharPredicate = firstCharPredicate;
			this.additonalCharPredicate = additonalCharPredicate;
		}
		
		/**
		 * Tests weather the provided char is valid for this term type.
		 * @param c The character to test
		 * @param first Weather it is the first character of this term
		 * @return true if and only if the character is valid
		 */
		public boolean test(char c, boolean first) {
			return first ? this.firstCharPredicate.test(c) : this.additonalCharPredicate.test(c);
		}
		
		/**
		 * Finds the first term type which the character is valid for, searched is in this order: numeric > label > structure > operator
		 * @param c The character to search for
		 * @param first Weather it is the first character of this term
		 * @return The first term type the character is valid for
		 */
		public static TokenType ofChar(char c, boolean first) {
			for (var t : TokenType.values())
				if (t.test(c, first)) return t;
			return OPERATOR;
		}
		
	}
	
	public static <C extends MathText.EvaluationContext, A extends MathAssignment, F extends MathFunction, X extends MathOperator, O extends MathObject> MathInfixParser<C, A, F, X, O> forText(MathText<C, A, F, X, O> text) {
		return new MathInfixParser<C, A, F, X, O>();
	}
	
	public MathText<C, A, F, X, O> parseInfixText(MathText<C, A, F, X, O> text, String infixText) {
		return parseInfixTextLines(text, Stream.of(infixText.split(";")));
	}
	
	public MathText<C, A, F, X, O> parseInfixTextLines(MathText<C, A, F, X, O> text, Stream<String> infixLines) {
		infixLines.forEach(line -> parseInfixTextLine(text, line));
		return text;
	}
	
	@SuppressWarnings("unchecked")
	public O parseInfixTextLine(MathText<C, A, F, X, O> text, String infixStr) {
		
		Matcher m;
		if ((m = FUNCTION_PATTERN.matcher(infixStr)).find()) {
			return (O) parseInfixFunction(text, m);
		} else if ((m = ASSIGNMENT_PATTERN.matcher(infixStr)).find()) {
			return (O) parseInfixAssignment(text, m);
		} else {
			return text.defineResult(parseInfixExpression(text, infixStr));
		}
		
	}

	public static final Pattern FUNCTION_PATTERN = Pattern.compile("(\\w+)\\s*\\(\\s*(\\w+(?:\\s*,\\s*\\w+)*)\\s*\\)\\s*:=\\s*(.*)", Pattern.DOTALL);
	
	/**
	 * Parses an single function defined as infix notation with the supplied context and constructs a new function object which can be evaluated.
	 * The created function instance is also added to the context so it can be used in further function that are being parsed with the same context.
	 * The variable list in the context will be cleared before parsing the function, and will contain the variables only of this function after completion.
	 * @param text The parsing context.
	 * @param infixStr The infix notation of the function
	 * @return The newly created function instance
	 * @throws MathematicalExpressionException If the function is malformed, note that not all cases of ill-formed function are captured, some will only show up during evaluation
	 */
	public F parseInfixFunction(MathText<C, A, F, X, O> text, String infixStr) {
		
		Matcher m = FUNCTION_PATTERN.matcher(infixStr);
		if (!m.find())
			throw new MathematicalExpressionException("not a valid function syntax: " + infixStr);
		
		return parseInfixFunction(text, m);
	}
	
	public F parseInfixFunction(MathText<C, A, F, X, O> text, Matcher infixMatch) {

		try {

//			ctx.clearVariablesUsed();
			
			String name = infixMatch.group(1);
			List<String> variables = Stream.of(infixMatch.group(2).split(",")).map(String::strip).toList();
			O expression = parseInfixExpression(text, infixMatch.group(3));
			
//			if (!variables.containsAll(ctx.variablesUsed()))
//				throw new MathematicalExpressionException("function expression uses undefined variables (used/defined): " + ctx.variablesUsed() + "/" + variables);
			
			return text.defineFunction(name, variables, expression);
			
		} catch (MathematicalExpressionException e) {
			throw new MathematicalExpressionException("unable to parse function expression: " + infixMatch.group(), e);
		}
		
	}

	/**
	 * The pattern which matches  infix constant assignments.
	 * A (matched) matcher created with this pattern can safely be passed to {@link MathExpression#parseAndEvaluateAssignment(Matcher, MathContext)}
	 */
	public static final Pattern ASSIGNMENT_PATTERN = Pattern.compile("(\\w+)(?:\\[(\\w+)\\])?(?:\\s+(\\w+)(?:\\[(\\w+)\\])?)?\\s*:=\\s*(.*)", Pattern.DOTALL);

	/**
	 * Attempts to match {@link MathExpression#ASSIGNMENT_PATTERN} on the input infix string and parse it as an assignment.
	 * @param text The math context to use
	 * @param infixStr The infix string to parse
	 * @return The expression which was evaluated and assigned to the constant
	 * @throws MathematicalExpressionException if the expression is malformed, note that not all cases of ill-formed expressions are captured, some will only show up during evaluation
	 * @throws MathematicalEvaluationException if the expression failed to evaluate into a concrete value for the assignment
	 */
	public A parseInfixAssignment(MathText<C, A, F, X, O> text, String infixStr) {
		
		Matcher m = ASSIGNMENT_PATTERN.matcher(infixStr);
		if (!m.find())
			throw new MathematicalExpressionException("not a valid assignment syntax: " + infixStr);
		
		return parseInfixAssignment(text, m);
	}

	/**
	 * Attempts to parse the match as an assignment.
	 * The expression of the assignment will be evaluated using the {@link MathContext} parameter map, and the result will be registered as constant.
	 * @param text The math context to use
	 * @param infixMatch The matcher, which has already been matched to the {@link MathExpression#ASSIGNMENT_PATTERN}
	 * @return The expression which was evaluated and assigned to the constant
	 * @throws MathematicalExpressionException if the expression is malformed, note that not all cases of ill-formed expressions are captured, some will only show up during evaluation
	 * @throws MathematicalEvaluationException if the expression failed to evaluate into a concrete value for the assignment
	 */
	public A parseInfixAssignment(MathText<C, A, F, X, O> text, Matcher infixMatch) {
		
		try {
			
			String varName1 = infixMatch.group(1);
			String deriveVar1 = infixMatch.group(2);
			
			String varName2 = infixMatch.group(3);
			String deriveVar2 = infixMatch.group(4);
			
			O expression = parseInfixExpression(text, infixMatch.group(5));
			
			if (varName2 != null) {

				if ((deriveVar1 != null) == (deriveVar2 != null))
					throw new MathematicalExpressionException("assignment can only compute value and/or partial drivative");
				
				return text.defineAssignment(deriveVar1 == null ? varName1 : varName2, deriveVar1 != null ? varName1 : varName2, deriveVar1 != null ? deriveVar1 : deriveVar2, expression);
				
			} else {

				return text.defineAssignment(deriveVar1 == null ? varName1 : null, deriveVar1 != null ? varName1 : null, deriveVar1 != null ? deriveVar1 : null, expression);
				
			}
			
		} catch (MathematicalEvaluationException e) {
			throw new MathematicalEvaluationException("unable to evaluate expression for assignment: " + infixMatch.group(), e);
		} catch (MathematicalExpressionException e) {
			throw new MathematicalExpressionException("unable to parse and evaluate assignment: " + infixMatch.group(), e);
		}
		
	}
	
	/**
	 * Parses an infix notation expression with the supplied {@link MathContext} and constructs a new expression object which can be evaluated.
	 * @param text The math context to use
	 * @param infixStr The infix expression
	 * @return The newly created expression instance
	 * @throws MathematicalExpressionException if the expression is malformed, note that not all cases of ill-formed expressions are captured, some will only show up during evaluation
	 */
	@SuppressWarnings("unchecked")
	public O parseInfixExpression(MathText<C, A, F, X, O> text, String infixStr) {
		
		List<O> postfix = new ArrayList<O>();
		Stack<MathObject> operators = new Stack<MathObject>();
		
		if (infixStr.startsWith("-"))
			postfix.add(text.makeLiteral(0));
		
		TokenType type = null;
		int i0 = 0;
		for (int i1 = 0; i1 <= infixStr.length(); i1++) {
			
			char c = i1 == infixStr.length() ? 0 : infixStr.charAt(i1);
			if (Character.isWhitespace(c))
				continue;
			boolean endOfTerm = type != null && !type.test(c, false) || i1 == infixStr.length();
			
			if (endOfTerm) {
				
				if (type == null)
					break;
				
				String str = infixStr.substring(i0, i1).strip();
				switch (type) {
				
				case NUMERIC:
					try {
						// push numerical literal to output
						postfix.add(text.makeLiteral(Double.parseDouble(str)));
					} catch (NumberFormatException e) {
						throw new MathematicalExpressionException(infixStr, i1, "number has no valid format", e);
					}
					break;
				case LABEL:
					try {
						operators.push(text.makeFunction(str));
					} catch (NoSuchMathObjectException e) {
						postfix.add(text.makeVariable(str));
					}
					break;
				case OPERATOR:
					try {
						X op = text.makeOperator(str);
						// push higher precedence operators to output up to the first explicit or implicit bracket
						while (!operators.isEmpty() && operators.peek().textType() != TokenType.STRUCTURE && (((MathOperator) operators.peek()).precedence() > op.precedence() || (((MathOperator) operators.peek()).precedence() == op.precedence() && op.leftAssociative())))
							postfix.add((O) operators.pop());
						// add operator to stack
						operators.push(op);
						// add implicit bracket if needed
						if (op.implicitBracket())
							operators.add(MathObject.IMPLICIT_BRACKET_PLACEHOLDER);
					} catch (NoSuchMathObjectException e) {
						throw new MathematicalExpressionException(infixStr, i1, "invalid operator", e);
					}
					break;
				case STRUCTURE:
					switch (str.charAt(0)) {
					case ',':
					case ':':
						try {
							// push all operators to output up to first explicit or implicit bracket
							while (/*!operators.isEmpty() &&*/ operators.peek().textType() != TokenType.STRUCTURE)
								postfix.add((O) operators.pop());
						} catch (EmptyStackException e) {
							// this exception is thrown under the assumption that there are no conditions in which multiple arguments before any operators or brackets are allowed.
							// examples for such conditions would be if the ? operator would first take its two cases and then the condition.
							throw new MathematicalExpressionException(infixStr, i1, "argument seperation outside brackets or implicit brackets");
						}
						break;
					case '(':
					case '[':
						// add explicit bracket to stack
						operators.add(MathObject.BRACKET_PLACEHOLDER);
						break;
					case ')':
					case ']':
						try {
							// push all operators to output up to first explicit bracket (discarding/closing implicit brackets within)
							while (operators.peek() != MathObject.BRACKET_PLACEHOLDER)
								if (operators.peek().textType() != TokenType.STRUCTURE)
									postfix.add((O) operators.pop());
								else
									operators.pop();
							// remove explicit bracket from stack
							operators.pop();
						} catch (EmptyStackException e) {
							throw new MathematicalExpressionException(infixStr, i1, "excess closing bracket");
						}
						// push function operator out if present immediately before the bracket
						if (!operators.isEmpty() && operators.peek().textType() == TokenType.LABEL)
							postfix.add((O) operators.pop());
						break;
					}
				}
				
			}
			
			if ((endOfTerm || type == null) && i1 != infixStr.length()) {
				i0 = i1;
				type = TokenType.ofChar(c, true);
			}
			
		}
		
		// push all remaining operators to output (discarding/closing implicit brackets within)
		while (!operators.isEmpty())
			if (operators.peek().textType() != TokenType.STRUCTURE)
				postfix.add((O) operators.pop());
			else
				operators.pop();
		
		return text.makeExpression(postfix);
		
	}
	
}
