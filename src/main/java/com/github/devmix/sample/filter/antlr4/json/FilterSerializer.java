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

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;
import com.github.devmix.sample.filter.antlr4.query.FilterFieldRule;
import com.github.devmix.sample.filter.antlr4.query.FilterLogicalRule;
import com.github.devmix.sample.filter.antlr4.query.FilterRule;

import java.io.IOException;
import java.io.Serial;

/**
 * @author Sergey Grachev
 */
public final class FilterSerializer extends StdSerializer<FilterRule> {

    @Serial
    private static final long serialVersionUID = 19002905002047652L;


    public FilterSerializer() {
        super(FilterRule.class);
    }

    @Override
    public void serialize(final FilterRule filter, final JsonGenerator gen, final SerializerProvider provider) throws IOException {
        if (filter instanceof FilterFieldRule) {
            gen.writeObject(filter);
        } else if (filter instanceof final FilterLogicalRule logical) {
            gen.writeStartObject();
            gen.writeArrayFieldStart(logical.getOperator().name().toLowerCase());
            for (final var f : logical.getFilters()) {
                serialize(f, gen, provider);
            }
            gen.writeEndArray();
            gen.writeEndObject();
        }
    }
}
