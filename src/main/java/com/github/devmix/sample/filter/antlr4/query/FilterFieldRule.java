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

package com.github.devmix.sample.filter.antlr4.query;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.annotation.Nullable;
import java.util.Objects;

/**
 * Represents a filter rule for a specific field.
 *
 * @author Sergey Grachev
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class FilterFieldRule implements FilterRule {

    /**
     * The field name to which this rule applies.
     */
    @JsonProperty("field")
    private String field;

    /**
     * The operator used for comparison in this filter rule.
     */
    @JsonProperty("op")
    private Operator operator;

    /**
     * The value against which the field is compared.
     */
    @JsonProperty("value")
    private @Nullable Object value;

    public FilterFieldRule(final String field, final Operator operator) {
        this.field = field;
        this.operator = operator;
    }

    public static FilterFieldRule eq(final String field, final Object value) {
        return new FilterFieldRule(field, Operator.EQ, value);
    }

    public static FilterFieldRule ne(final String field, final Object value) {
        return new FilterFieldRule(field, Operator.NE, value);
    }

    public static FilterFieldRule ilike(final String field, final Object value) {
        return new FilterFieldRule(field, Operator.ILIKE, value);
    }

    public static FilterFieldRule gt(final String field, final Object value) {
        return new FilterFieldRule(field, Operator.GT, value);
    }

    public static FilterFieldRule lt(final String field, final Object value) {
        return new FilterFieldRule(field, Operator.LT, value);
    }

    public static FilterFieldRule gte(final String field, final Object value) {
        return new FilterFieldRule(field, Operator.GTE, value);
    }

    public static FilterFieldRule lte(final String field, final Object value) {
        return new FilterFieldRule(field, Operator.LTE, value);
    }

    public static FilterFieldRule in(final String field, final Object value) {
        return new FilterFieldRule(field, Operator.IN, value);
    }

    public static FilterFieldRule nin(final String field, final Object value) {
        return new FilterFieldRule(field, Operator.NIN, value);
    }

    public static FilterFieldRule isNull(final String field) {
        return new FilterFieldRule(field, Operator.ISN);
    }

    public static FilterFieldRule isNotNull(final String field) {
        return new FilterFieldRule(field, Operator.ISNN);
    }

    @Override
    public boolean equals(final Object object) {
        if (!(object instanceof final FilterFieldRule that)) {
            return false;
        }
        return Objects.equals(field, that.field)
                && operator == that.operator
                && Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(field, operator, value);
    }

    /**
     * Enum representing the various operators used in filter rules.
     * Each operator defines a specific type of comparison or condition
     * that can be applied to a field.
     */
    public enum Operator {
        EQ, NE, LIKE, ILIKE, GT, LT, GTE, LTE, IN, NIN, ISN, ISNN
    }
}
