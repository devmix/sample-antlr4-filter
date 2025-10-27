/*
 * Copyright (c) 2025, tekBlueprint, Sergey Grachev <sergey.grachev@yahoo.com>
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.github.devmix.sample.filter.antlr4;


import com.github.devmix.sample.filter.antlr4.query.FilterFieldRule;
import com.github.devmix.sample.filter.antlr4.query.FilterLogicalRule;
import com.github.devmix.sample.filter.antlr4.query.FilterRule;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.tree.TerminalNode;

import javax.annotation.Nullable;
import java.util.ArrayList;

/**
 * This class is responsible for compiling a filter string into an AST (Abstract Syntax Tree)
 * using the ANTLR4-generated parser and lexer.
 *
 * @author Sergey Grachev
 */
public final class QueryFilterCompiler extends QueryFilterBaseVisitor<FilterRule> {

    /**
     * Compiles a filter string into a FilterRule object.
     *
     * @param filter The filter string to compile.
     * @return A FilterRule object representing the parsed filter, or null if syntax errors are present.
     */
    @Nullable
    public static FilterRule compile(final String filter) {
        final var tokens = new CommonTokenStream(new QueryFilterLexer(CharStreams.fromString(filter)));
        final var parser = new QueryFilterParser(tokens);
        final var tree = parser.filter();
        if (parser.getNumberOfSyntaxErrors() > 0) {
            System.err.println("Syntax errors detected!");
            return null;
        }
//        System.out.println(tree.toStringTree(parser));
        return new QueryFilterCompiler().visit(tree);
    }

    /**
     * Visits a filter context and returns the corresponding FilterRule.
     *
     * @param ctx The filter context to visit.
     * @return A FilterRule representing the parsed filter.
     */
    @Override
    public FilterRule visitFilter(final QueryFilterParser.FilterContext ctx) {
        return visit(ctx.expr());
    }

    /**
     * Visits a logical expression context and returns the corresponding FilterRule.
     *
     * @param ctx The logical expression context to visit.
     * @return A FilterRule representing the parsed logical expression.
     */
    @Override
    public FilterRule visitLogicalExpr(final QueryFilterParser.LogicalExprContext ctx) {
        final var left = visit(ctx.left);
        final var right = visit(ctx.right);
        final var operator = logicalOperatorOf(ctx.op);

        // flatten same-operator groups for cleaner AST

        final var rules = new ArrayList<FilterRule>();
        if (left instanceof final FilterLogicalRule l && l.getOperator().equals(operator)) {
            rules.addAll(l.getFilters());
        } else {
            rules.add(left);
        }

        if (right instanceof final FilterLogicalRule r && r.getOperator().equals(operator)) {
            rules.addAll(r.getFilters());
        } else {
            rules.add(right);
        }

        return new FilterLogicalRule(operator, rules);
    }

    /**
     * Visits a parenthesized expression context and returns the corresponding FilterRule.
     *
     * @param ctx The parenthesized expression context to visit.
     * @return A FilterRule representing the parsed parenthesized expression.
     */
    @Override
    public FilterRule visitParenExpr(final QueryFilterParser.ParenExprContext ctx) {
        return visit(ctx.expr());
    }

    /**
     * Visits a comparison expression context and returns the corresponding FilterRule.
     *
     * @param ctx The comparison expression context to visit.
     * @return A FilterRule representing the parsed comparison expression.
     */
    @Override
    public FilterRule visitCompareExpr(final QueryFilterParser.CompareExprContext ctx) {
        final var field = ctx.field().getText();
        final var operator = compareOperatorOf(ctx.op);
        final var value = parseValue(ctx.value().getText(), ctx.value().type);
        return new FilterFieldRule(field, operator, value);
    }

    /**
     * Visits a null check expression context and returns the corresponding FilterRule.
     *
     * @param ctx The null check expression context to visit.
     * @return A FilterRule representing the parsed null check expression.
     */
    @Override
    public FilterRule visitNullCheckExpr(final QueryFilterParser.NullCheckExprContext ctx) {
        final var field = ctx.field().getText();
        final var operator = compareOperatorOf(ctx.op);
        return new FilterFieldRule(field, operator);
    }

    /**
     * Visits a string pattern expression context and returns the corresponding FilterRule.
     *
     * @param ctx The string pattern expression context to visit.
     * @return A FilterRule representing the parsed string pattern expression.
     */
    @Override
    public FilterRule visitStringPatternExpr(final QueryFilterParser.StringPatternExprContext ctx) {
        final var field = ctx.field().getText();
        final var operator = compareOperatorOf(ctx.op);
        final var string = ctx.STRING();
        final var value = parseValue(string.getText(), string.getSymbol());
        return new FilterFieldRule(field, operator, value);
    }

    /**
     * Visits an "in" expression context and returns the corresponding FilterRule.
     *
     * @param ctx The "in" expression context to visit.
     * @return A FilterRule representing the parsed "in" expression.
     */
    @Override
    public FilterRule visitInExpr(final QueryFilterParser.InExprContext ctx) {
        final var field = ctx.field().getText();
        final var operator = compareOperatorOf(ctx.op);

        final var values = new ArrayList<Object>();
        final var valuesParser = ctx.valueList().value();
        for (final var valueParser : valuesParser) {
            values.add(parseValue(valueParser.getText(), valueParser.type));
        }

        return new FilterFieldRule(field, operator, values);
    }

    /**
     * Parses a value from its textual representation and token type.
     *
     * @param text  The text of the value to parse.
     * @param token The token type of the value.
     * @return The parsed value object.
     */
    @Nullable
    private Object parseValue(final @Nullable String text, final Token token) {
        final var type = token.getType();
        final Object value;
        if (text == null || type == QueryFilterParser.NULL) {
            value = null;
        } else if (type == QueryFilterParser.STRING) {
            value = text.substring(1, text.length() - 1);
        } else if (type == QueryFilterParser.BOOLEAN) {
            value = Boolean.valueOf(text);
        } else if (type == QueryFilterParser.FLOAT) {
            value = Double.valueOf(text);
        } else if (type == QueryFilterParser.INTEGER) {
            value = Long.valueOf(text);
        } else {
            value = null;
        }
        return value;
    }

    /**
     * Converts a token representing a logical operator into its corresponding FilterLogicalRule.Operator enum.
     *
     * @param op The token representing the logical operator.
     * @return The corresponding FilterLogicalRule.Operator enum.
     */
    private FilterLogicalRule.Operator logicalOperatorOf(final Token op) {
        final var type = op.getType();
        if (type == QueryFilterParser.AND) {
            return FilterLogicalRule.Operator.AND;
        }
        if (type == QueryFilterParser.OR) {
            return FilterLogicalRule.Operator.OR;
        }
        throw new UnsupportedOperationException("Logical operator '" + op.getText() + "' not implemented");
    }

    /**
     * Converts a token representing a comparison operator into its corresponding FilterFieldRule.Operator enum.
     *
     * @param op The token representing the comparison operator.
     * @return The corresponding FilterFieldRule.Operator enum.
     */
    private FilterFieldRule.Operator compareOperatorOf(final Token op) {
        return switch (op.getType()) {
            case QueryFilterParser.EQ -> FilterFieldRule.Operator.EQ;
            case QueryFilterParser.NE -> FilterFieldRule.Operator.NE;
            case QueryFilterParser.LIKE -> FilterFieldRule.Operator.LIKE;
            case QueryFilterParser.ILIKE -> FilterFieldRule.Operator.ILIKE;
            case QueryFilterParser.GT -> FilterFieldRule.Operator.GT;
            case QueryFilterParser.GTE -> FilterFieldRule.Operator.GTE;
            case QueryFilterParser.LT -> FilterFieldRule.Operator.LT;
            case QueryFilterParser.LTE -> FilterFieldRule.Operator.LTE;
            case QueryFilterParser.IN -> FilterFieldRule.Operator.IN;
            case QueryFilterParser.NOT_IN -> FilterFieldRule.Operator.NIN;
            case QueryFilterParser.IS_NULL -> FilterFieldRule.Operator.ISN;
            case QueryFilterParser.IS_NOT_NULL -> FilterFieldRule.Operator.ISNN;
            default ->
                    throw new UnsupportedOperationException("Compare operator '" + op.getText() + "' not implemented");
        };
    }
}
