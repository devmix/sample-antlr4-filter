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

package com.github.devmix.sample.filter.antlr4.json;

import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.ObjectCodec;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import com.github.devmix.sample.filter.antlr4.query.FilterFieldRule;
import com.github.devmix.sample.filter.antlr4.query.FilterLogicalRule;
import com.github.devmix.sample.filter.antlr4.query.FilterRule;


import java.io.IOException;
import java.io.Serial;
import java.util.ArrayList;
import java.util.List;

/**
 * @author Sergey Grachev
 */
public class FilterDeserializer extends StdDeserializer<FilterRule> {

    @Serial
    private static final long serialVersionUID = 8106850017788450271L;

    public FilterDeserializer() {
        super(FilterRule.class);
    }

    @Override
    public FilterRule deserialize(final JsonParser p, final DeserializationContext ctxt) throws IOException, JacksonException {
        final JsonNode node = p.getCodec().readTree(p);

        if (node.has("and")) {
            final var filters = deserializeFilterArray(node.get("and"), p.getCodec());
            return new FilterLogicalRule(FilterLogicalRule.Operator.AND, filters);
        } else if (node.has("or")) {
            final var filters = deserializeFilterArray(node.get("or"), p.getCodec());
            return new FilterLogicalRule(FilterLogicalRule.Operator.OR, filters);
        } else {
            return p.getCodec().treeToValue(node, FilterFieldRule.class);
        }
    }


    private List<FilterRule> deserializeFilterArray(final JsonNode arrayNode, final ObjectCodec mapper) throws IOException {
        final List<FilterRule> filters = new ArrayList<>();
        for (final JsonNode item : arrayNode) {
            if (item.has("and") || item.has("or")) {
                filters.add(deserialize(item.traverse(mapper), null));
            } else {
                filters.add(mapper.treeToValue(item, FilterFieldRule.class));
            }
        }
        return filters;
    }

}
