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

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.Singular;

import java.util.List;
import java.util.Objects;

/**
 * Represents a logical rule for filtering, which can be either AND or OR.
 *
 * @author Sergey Grachev
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public final class FilterLogicalRule implements FilterRule {

    /**
     * The operator for this logical rule, indicating whether it's an AND or OR operation.
     */
    @JsonProperty("op")
    private Operator operator;

    /**
     * A list of filter rules that are combined under this logical rule.
     */
    @Singular
    @JsonProperty("f")
    private List<FilterRule> filters;

    public FilterLogicalRule(final List<FilterRule> filters) {
        this.filters = filters;
    }

    /**
     * Enum representing the logical operators for filter rules.
     */
    public enum Operator {
        AND, OR
    }

    public static FilterLogicalRule or(final FilterRule... rules) {
        return new FilterLogicalRule(Operator.OR, List.of(rules));
    }

    public static FilterLogicalRule and(final FilterRule... rules) {
        return new FilterLogicalRule(Operator.AND, List.of(rules));
    }

    @Override
    public boolean equals(final Object object) {
        if (!(object instanceof final FilterLogicalRule that)) {
            return false;
        }
        return operator == that.operator && Objects.equals(filters, that.filters);
    }

    @Override
    public int hashCode() {
        return Objects.hash(operator, filters);
    }
}
